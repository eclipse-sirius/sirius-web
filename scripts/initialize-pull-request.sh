#!/usr/bin/env bash

# Copyright (c) 2026 Obeo.
# This program and the accompanying materials
# are made available under the terms of the Eclipse Public License v2.0
# which accompanies this distribution, and is available at
# https://www.eclipse.org/legal/epl-2.0/
#
# SPDX-License-Identifier: EPL-2.0

set -euo pipefail

repository="$(jq -r '.repository.full_name' <<< "${GITHUB_EVENT}")"
owner="$(jq -r '.repository.owner.login' <<< "${GITHUB_EVENT}")"
name="$(jq -r '.repository.name' <<< "${GITHUB_EVENT}")"
number="$(jq -r '.pull_request.number' <<< "${GITHUB_EVENT}")"
pr_path="/repos/${repository}/pulls/${number}"
pr="$(gh api --method GET "${pr_path}")"

missing_labels=()
if ! jq -e 'any(.labels[]?; .name | startswith("queue:"))' <<< "${pr}" > /dev/null; then
  missing_labels+=("queue: triage")
fi
if ! jq -e 'any(.labels[]?; .name | startswith("review-window:"))' <<< "${pr}" > /dev/null; then
  missing_labels+=("review-window: unscheduled")
fi
if (( ${#missing_labels[@]} > 0 )); then
  printf '%s\n' "${missing_labels[@]}" | jq -R . | jq -s '{ labels: . }' |
    gh api --method POST "/repos/${repository}/issues/${number}/labels" --input - > /dev/null
fi

if jq -e '.milestone == null' <<< "${pr}" > /dev/null; then
  head_repository="$(jq -r '.head.repo.full_name // empty' <<< "${pr}")"
  head_sha="$(jq -r '.head.sha' <<< "${pr}")"
  if [[ -z "${head_repository}" ]]; then
    echo "::error::The pull request head repository is unavailable"
    exit 1
  fi

  changelog="$(gh api --method GET "/repos/${head_repository}/contents/CHANGELOG.adoc?ref=${head_sha}" --jq .content | base64 --decode)"
  version="$(awk '/^== / { sub(/^== /, ""); print; exit }' <<< "${changelog}")"
  if [[ -z "${version}" ]]; then
    echo "::error::The changelog has no release heading (== version)"
    exit 1
  fi

  milestone_number="$(gh api --paginate --method GET "/repos/${repository}/milestones" \
    -f state=all \
    -f per_page=100 |
    jq -r --arg title "${version}" '.[] | select(.title == $title) | .number')"
  if [[ -z "${milestone_number}" ]]; then
    echo "::error::No milestone matches the changelog release ${version}"
    exit 1
  fi
  jq -n --argjson milestone "${milestone_number}" '{ milestone: $milestone }' |
    gh api --method PATCH "/repos/${repository}/issues/${number}" --input - > /dev/null
fi

issue_numbers=()
commits="$(gh api --paginate --method GET "${pr_path}/commits" -f per_page=100)"
while IFS= read -r issue_number; do
  issue_numbers+=("${issue_number}")
done < <(jq -r '.[] | .commit.message | split("\n")[] | select(test("^Bug: https://github[.]com/eclipse-sirius/(sirius-web|sirius-components)/issues/[0-9]+$")) | split("/")[-1]' <<< "${commits}")

body="$(jq -r '.body // ""' <<< "${pr}")"
references=""
seen_issues=" "
for issue_number in "${issue_numbers[@]}"; do
  if [[ "${seen_issues}" == *" ${issue_number} "* ]]; then
    continue
  fi
  seen_issues+="${issue_number} "
  reference_pattern="(^|[^[:alnum:]_])(close(s|d)?|fix(es|ed)?|resolve(s|d)?)[[:space:]]+(#${issue_number}|https://github[.]com/${repository}/issues/${issue_number})([^[:digit:]]|$)"
  if ! grep -Eiq "${reference_pattern}" <<< "${body}"; then
    if [[ -n "${references}" ]]; then
      references+=$'\n'
    fi
    references+="Fixes #${issue_number}"
  fi
done
if [[ -n "${references}" ]]; then
  if [[ -n "${body}" ]]; then
    body+=$'\n\n'
  fi
  body+="${references}"
  jq -n --arg body "${body}" '{ body: $body }' |
    gh api --method PATCH "${pr_path}" --input - > /dev/null
fi
