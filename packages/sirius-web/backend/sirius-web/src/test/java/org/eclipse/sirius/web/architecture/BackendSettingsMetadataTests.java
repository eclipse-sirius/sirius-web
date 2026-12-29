/*******************************************************************************
 * Copyright (c) 2026 Obeo.
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Obeo - initial API and implementation
 *******************************************************************************/
package org.eclipse.sirius.web.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.ParserConfigurationException;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.xml.sax.SAXException;

/**
 * Checks the Eclipse settings of the backend Maven reactor against the shared templates.
 *
 * @author sbegaudeau
 */
public class BackendSettingsMetadataTests {

    private static final String SETTINGS_DIRECTORY = ".settings";

    private static final Set<String> LOCAL_PREFERENCES = Set.of("org.eclipse.m2e.core.prefs", "org.springframework.ide.eclipse.boot.prefs");

    // The default Eclipse catch-block template prints the exception stack trace.
    @SuppressWarnings("checkstyle:illegal.regex.badpractices")
    private static final Map<String, String> SETTINGS = Map.ofEntries(
            Map.entry(".settings/org.eclipse.core.resources.prefs", """
                    eclipse.preferences.version=1
                    encoding//src/main/java=UTF-8
                    encoding//src/main/resources=UTF-8
                    encoding//src/test/java=UTF-8
                    encoding//src/test/resources=UTF-8
                    encoding/<project>=UTF-8
                    """),
            Map.entry(".settings/org.eclipse.core.runtime.prefs", """
                    #Mon Sep 24 15:04:19 CEST 2007
                    eclipse.preferences.version=1
                    line.separator=\\n
                    """),
            Map.entry(".settings/org.eclipse.jdt.apt.core.prefs", """
                    eclipse.preferences.version=1
                    org.eclipse.jdt.apt.aptEnabled=false
                    """),
            Map.entry(".settings/org.eclipse.jdt.core.prefs", """
                    eclipse.preferences.version=1
                    org.eclipse.jdt.core.builder.annotationPath.allLocations=disabled
                    org.eclipse.jdt.core.compiler.annotation.inheritNullAnnotations=disabled
                    org.eclipse.jdt.core.compiler.annotation.missingNonNullByDefaultAnnotation=ignore
                    org.eclipse.jdt.core.compiler.annotation.nonnull=org.eclipse.jdt.annotation.NonNull
                    org.eclipse.jdt.core.compiler.annotation.nonnull.secondary=
                    org.eclipse.jdt.core.compiler.annotation.nonnullbydefault=org.eclipse.jdt.annotation.NonNullByDefault
                    org.eclipse.jdt.core.compiler.annotation.nonnullbydefault.secondary=
                    org.eclipse.jdt.core.compiler.annotation.nullable=org.eclipse.jdt.annotation.Nullable
                    org.eclipse.jdt.core.compiler.annotation.nullable.secondary=
                    org.eclipse.jdt.core.compiler.annotation.nullanalysis=disabled
                    org.eclipse.jdt.core.compiler.codegen.inlineJsrBytecode=enabled
                    org.eclipse.jdt.core.compiler.codegen.methodParameters=generate
                    org.eclipse.jdt.core.compiler.codegen.targetPlatform=21
                    org.eclipse.jdt.core.compiler.codegen.unusedLocal=preserve
                    org.eclipse.jdt.core.compiler.compliance=21
                    org.eclipse.jdt.core.compiler.debug.lineNumber=generate
                    org.eclipse.jdt.core.compiler.debug.localVariable=generate
                    org.eclipse.jdt.core.compiler.debug.sourceFile=generate
                    org.eclipse.jdt.core.compiler.problem.APILeak=warning
                    org.eclipse.jdt.core.compiler.problem.annotatedTypeArgumentToUnannotated=info
                    org.eclipse.jdt.core.compiler.problem.annotationSuperInterface=warning
                    org.eclipse.jdt.core.compiler.problem.assertIdentifier=error
                    org.eclipse.jdt.core.compiler.problem.autoboxing=ignore
                    org.eclipse.jdt.core.compiler.problem.comparingIdentical=warning
                    org.eclipse.jdt.core.compiler.problem.deadCode=warning
                    org.eclipse.jdt.core.compiler.problem.deprecation=warning
                    org.eclipse.jdt.core.compiler.problem.deprecationInDeprecatedCode=disabled
                    org.eclipse.jdt.core.compiler.problem.deprecationWhenOverridingDeprecatedMethod=disabled
                    org.eclipse.jdt.core.compiler.problem.discouragedReference=warning
                    org.eclipse.jdt.core.compiler.problem.emptyStatement=warning
                    org.eclipse.jdt.core.compiler.problem.enablePreviewFeatures=disabled
                    org.eclipse.jdt.core.compiler.problem.enumIdentifier=error
                    org.eclipse.jdt.core.compiler.problem.explicitlyClosedAutoCloseable=ignore
                    org.eclipse.jdt.core.compiler.problem.fallthroughCase=warning
                    org.eclipse.jdt.core.compiler.problem.fatalOptionalError=disabled
                    org.eclipse.jdt.core.compiler.problem.fieldHiding=ignore
                    org.eclipse.jdt.core.compiler.problem.finalParameterBound=warning
                    org.eclipse.jdt.core.compiler.problem.finallyBlockNotCompletingNormally=warning
                    org.eclipse.jdt.core.compiler.problem.forbiddenReference=warning
                    org.eclipse.jdt.core.compiler.problem.hiddenCatchBlock=warning
                    org.eclipse.jdt.core.compiler.problem.includeNullInfoFromAsserts=disabled
                    org.eclipse.jdt.core.compiler.problem.incompatibleNonInheritedInterfaceMethod=warning
                    org.eclipse.jdt.core.compiler.problem.incompleteEnumSwitch=warning
                    org.eclipse.jdt.core.compiler.problem.indirectStaticAccess=ignore
                    org.eclipse.jdt.core.compiler.problem.localVariableHiding=ignore
                    org.eclipse.jdt.core.compiler.problem.methodWithConstructorName=warning
                    org.eclipse.jdt.core.compiler.problem.missingDefaultCase=warning
                    org.eclipse.jdt.core.compiler.problem.missingDeprecatedAnnotation=ignore
                    org.eclipse.jdt.core.compiler.problem.missingEnumCaseDespiteDefault=disabled
                    org.eclipse.jdt.core.compiler.problem.missingHashCodeMethod=ignore
                    org.eclipse.jdt.core.compiler.problem.missingOverrideAnnotation=ignore
                    org.eclipse.jdt.core.compiler.problem.missingOverrideAnnotationForInterfaceMethodImplementation=enabled
                    org.eclipse.jdt.core.compiler.problem.missingSerialVersion=warning
                    org.eclipse.jdt.core.compiler.problem.missingSynchronizedOnInheritedMethod=ignore
                    org.eclipse.jdt.core.compiler.problem.noEffectAssignment=warning
                    org.eclipse.jdt.core.compiler.problem.noImplicitStringConversion=warning
                    org.eclipse.jdt.core.compiler.problem.nonExternalizedStringLiteral=ignore
                    org.eclipse.jdt.core.compiler.problem.nonnullParameterAnnotationDropped=warning
                    org.eclipse.jdt.core.compiler.problem.nonnullTypeVariableFromLegacyInvocation=warning
                    org.eclipse.jdt.core.compiler.problem.nullAnnotationInferenceConflict=error
                    org.eclipse.jdt.core.compiler.problem.nullReference=warning
                    org.eclipse.jdt.core.compiler.problem.nullSpecViolation=error
                    org.eclipse.jdt.core.compiler.problem.nullUncheckedConversion=warning
                    org.eclipse.jdt.core.compiler.problem.overridingPackageDefaultMethod=warning
                    org.eclipse.jdt.core.compiler.problem.parameterAssignment=ignore
                    org.eclipse.jdt.core.compiler.problem.pessimisticNullAnalysisForFreeTypeVariables=warning
                    org.eclipse.jdt.core.compiler.problem.possibleAccidentalBooleanAssignment=ignore
                    org.eclipse.jdt.core.compiler.problem.potentialNullReference=warning
                    org.eclipse.jdt.core.compiler.problem.potentiallyUnclosedCloseable=ignore
                    org.eclipse.jdt.core.compiler.problem.rawTypeReference=warning
                    org.eclipse.jdt.core.compiler.problem.redundantNullAnnotation=warning
                    org.eclipse.jdt.core.compiler.problem.redundantNullCheck=warning
                    org.eclipse.jdt.core.compiler.problem.redundantSpecificationOfTypeArguments=ignore
                    org.eclipse.jdt.core.compiler.problem.redundantSuperinterface=ignore
                    org.eclipse.jdt.core.compiler.problem.reportMethodCanBePotentiallyStatic=ignore
                    org.eclipse.jdt.core.compiler.problem.reportMethodCanBeStatic=ignore
                    org.eclipse.jdt.core.compiler.problem.reportPreviewFeatures=warning
                    org.eclipse.jdt.core.compiler.problem.specialParameterHidingField=disabled
                    org.eclipse.jdt.core.compiler.problem.staticAccessReceiver=warning
                    org.eclipse.jdt.core.compiler.problem.suppressOptionalErrors=disabled
                    org.eclipse.jdt.core.compiler.problem.suppressWarnings=enabled
                    org.eclipse.jdt.core.compiler.problem.suppressWarningsNotFullyAnalysed=info
                    org.eclipse.jdt.core.compiler.problem.syntacticNullAnalysisForFields=disabled
                    org.eclipse.jdt.core.compiler.problem.syntheticAccessEmulation=ignore
                    org.eclipse.jdt.core.compiler.problem.terminalDeprecation=warning
                    org.eclipse.jdt.core.compiler.problem.typeParameterHiding=warning
                    org.eclipse.jdt.core.compiler.problem.unavoidableGenericTypeProblems=enabled
                    org.eclipse.jdt.core.compiler.problem.uncheckedTypeOperation=warning
                    org.eclipse.jdt.core.compiler.problem.unclosedCloseable=warning
                    org.eclipse.jdt.core.compiler.problem.undocumentedEmptyBlock=ignore
                    org.eclipse.jdt.core.compiler.problem.unhandledWarningToken=ignore
                    org.eclipse.jdt.core.compiler.problem.unlikelyCollectionMethodArgumentType=warning
                    org.eclipse.jdt.core.compiler.problem.unlikelyCollectionMethodArgumentTypeStrict=disabled
                    org.eclipse.jdt.core.compiler.problem.unlikelyEqualsArgumentType=info
                    org.eclipse.jdt.core.compiler.problem.unnecessaryElse=ignore
                    org.eclipse.jdt.core.compiler.problem.unnecessaryTypeCheck=ignore
                    org.eclipse.jdt.core.compiler.problem.unqualifiedFieldAccess=ignore
                    org.eclipse.jdt.core.compiler.problem.unstableAutoModuleName=warning
                    org.eclipse.jdt.core.compiler.problem.unusedDeclaredThrownException=ignore
                    org.eclipse.jdt.core.compiler.problem.unusedDeclaredThrownExceptionExemptExceptionAndThrowable=enabled
                    org.eclipse.jdt.core.compiler.problem.unusedDeclaredThrownExceptionIncludeDocCommentReference=enabled
                    org.eclipse.jdt.core.compiler.problem.unusedDeclaredThrownExceptionWhenOverriding=disabled
                    org.eclipse.jdt.core.compiler.problem.unusedExceptionParameter=ignore
                    org.eclipse.jdt.core.compiler.problem.unusedImport=warning
                    org.eclipse.jdt.core.compiler.problem.unusedLabel=warning
                    org.eclipse.jdt.core.compiler.problem.unusedLocal=warning
                    org.eclipse.jdt.core.compiler.problem.unusedObjectAllocation=ignore
                    org.eclipse.jdt.core.compiler.problem.unusedParameter=ignore
                    org.eclipse.jdt.core.compiler.problem.unusedParameterIncludeDocCommentReference=enabled
                    org.eclipse.jdt.core.compiler.problem.unusedParameterWhenImplementingAbstract=disabled
                    org.eclipse.jdt.core.compiler.problem.unusedParameterWhenOverridingConcrete=disabled
                    org.eclipse.jdt.core.compiler.problem.unusedPrivateMember=warning
                    org.eclipse.jdt.core.compiler.problem.unusedTypeParameter=ignore
                    org.eclipse.jdt.core.compiler.problem.unusedWarningToken=warning
                    org.eclipse.jdt.core.compiler.problem.varargsArgumentNeedCast=warning
                    org.eclipse.jdt.core.compiler.processAnnotations=disabled
                    org.eclipse.jdt.core.compiler.release=enabled
                    org.eclipse.jdt.core.compiler.source=21
                    org.eclipse.jdt.core.formatter.align_assignment_statements_on_columns=false
                    org.eclipse.jdt.core.formatter.align_fields_grouping_blank_lines=2147483647
                    org.eclipse.jdt.core.formatter.align_type_members_on_columns=false
                    org.eclipse.jdt.core.formatter.align_variable_declarations_on_columns=false
                    org.eclipse.jdt.core.formatter.align_with_spaces=false
                    org.eclipse.jdt.core.formatter.alignment_for_additive_operator=16
                    org.eclipse.jdt.core.formatter.alignment_for_annotations_on_enum_constant=0
                    org.eclipse.jdt.core.formatter.alignment_for_annotations_on_field=49
                    org.eclipse.jdt.core.formatter.alignment_for_annotations_on_local_variable=49
                    org.eclipse.jdt.core.formatter.alignment_for_annotations_on_method=49
                    org.eclipse.jdt.core.formatter.alignment_for_annotations_on_package=49
                    org.eclipse.jdt.core.formatter.alignment_for_annotations_on_parameter=0
                    org.eclipse.jdt.core.formatter.alignment_for_annotations_on_type=49
                    org.eclipse.jdt.core.formatter.alignment_for_arguments_in_allocation_expression=16
                    org.eclipse.jdt.core.formatter.alignment_for_arguments_in_annotation=16
                    org.eclipse.jdt.core.formatter.alignment_for_arguments_in_enum_constant=16
                    org.eclipse.jdt.core.formatter.alignment_for_arguments_in_explicit_constructor_call=16
                    org.eclipse.jdt.core.formatter.alignment_for_arguments_in_method_invocation=16
                    org.eclipse.jdt.core.formatter.alignment_for_arguments_in_qualified_allocation_expression=16
                    org.eclipse.jdt.core.formatter.alignment_for_assertion_message=0
                    org.eclipse.jdt.core.formatter.alignment_for_assignment=0
                    org.eclipse.jdt.core.formatter.alignment_for_bitwise_operator=16
                    org.eclipse.jdt.core.formatter.alignment_for_compact_if=16
                    org.eclipse.jdt.core.formatter.alignment_for_compact_loops=16
                    org.eclipse.jdt.core.formatter.alignment_for_conditional_expression=80
                    org.eclipse.jdt.core.formatter.alignment_for_conditional_expression_chain=0
                    org.eclipse.jdt.core.formatter.alignment_for_enum_constants=0
                    org.eclipse.jdt.core.formatter.alignment_for_expressions_in_array_initializer=16
                    org.eclipse.jdt.core.formatter.alignment_for_expressions_in_for_loop_header=0
                    org.eclipse.jdt.core.formatter.alignment_for_logical_operator=16
                    org.eclipse.jdt.core.formatter.alignment_for_method_declaration=0
                    org.eclipse.jdt.core.formatter.alignment_for_module_statements=16
                    org.eclipse.jdt.core.formatter.alignment_for_multiple_fields=16
                    org.eclipse.jdt.core.formatter.alignment_for_multiplicative_operator=16
                    org.eclipse.jdt.core.formatter.alignment_for_parameterized_type_references=0
                    org.eclipse.jdt.core.formatter.alignment_for_parameters_in_constructor_declaration=16
                    org.eclipse.jdt.core.formatter.alignment_for_parameters_in_method_declaration=16
                    org.eclipse.jdt.core.formatter.alignment_for_record_components=16
                    org.eclipse.jdt.core.formatter.alignment_for_relational_operator=0
                    org.eclipse.jdt.core.formatter.alignment_for_resources_in_try=80
                    org.eclipse.jdt.core.formatter.alignment_for_selector_in_method_invocation=16
                    org.eclipse.jdt.core.formatter.alignment_for_shift_operator=0
                    org.eclipse.jdt.core.formatter.alignment_for_string_concatenation=16
                    org.eclipse.jdt.core.formatter.alignment_for_superclass_in_type_declaration=16
                    org.eclipse.jdt.core.formatter.alignment_for_superinterfaces_in_enum_declaration=16
                    org.eclipse.jdt.core.formatter.alignment_for_superinterfaces_in_record_declaration=16
                    org.eclipse.jdt.core.formatter.alignment_for_superinterfaces_in_type_declaration=16
                    org.eclipse.jdt.core.formatter.alignment_for_throws_clause_in_constructor_declaration=16
                    org.eclipse.jdt.core.formatter.alignment_for_throws_clause_in_method_declaration=16
                    org.eclipse.jdt.core.formatter.alignment_for_type_annotations=0
                    org.eclipse.jdt.core.formatter.alignment_for_type_arguments=0
                    org.eclipse.jdt.core.formatter.alignment_for_type_parameters=0
                    org.eclipse.jdt.core.formatter.alignment_for_union_type_in_multicatch=16
                    org.eclipse.jdt.core.formatter.blank_lines_after_imports=1
                    org.eclipse.jdt.core.formatter.blank_lines_after_last_class_body_declaration=0
                    org.eclipse.jdt.core.formatter.blank_lines_after_package=1
                    org.eclipse.jdt.core.formatter.blank_lines_before_abstract_method=1
                    org.eclipse.jdt.core.formatter.blank_lines_before_field=1
                    org.eclipse.jdt.core.formatter.blank_lines_before_first_class_body_declaration=0
                    org.eclipse.jdt.core.formatter.blank_lines_before_imports=1
                    org.eclipse.jdt.core.formatter.blank_lines_before_member_type=1
                    org.eclipse.jdt.core.formatter.blank_lines_before_method=1
                    org.eclipse.jdt.core.formatter.blank_lines_before_new_chunk=1
                    org.eclipse.jdt.core.formatter.blank_lines_before_package=0
                    org.eclipse.jdt.core.formatter.blank_lines_between_import_groups=1
                    org.eclipse.jdt.core.formatter.blank_lines_between_statement_group_in_switch=0
                    org.eclipse.jdt.core.formatter.blank_lines_between_type_declarations=1
                    org.eclipse.jdt.core.formatter.brace_position_for_annotation_type_declaration=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_anonymous_type_declaration=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_array_initializer=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_block=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_block_in_case=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_constructor_declaration=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_enum_constant=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_enum_declaration=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_lambda_body=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_method_declaration=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_record_constructor=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_record_declaration=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_switch=end_of_line
                    org.eclipse.jdt.core.formatter.brace_position_for_type_declaration=end_of_line
                    org.eclipse.jdt.core.formatter.comment.align_tags_descriptions_grouped=false
                    org.eclipse.jdt.core.formatter.comment.align_tags_names_descriptions=false
                    org.eclipse.jdt.core.formatter.comment.clear_blank_lines_in_block_comment=true
                    org.eclipse.jdt.core.formatter.comment.clear_blank_lines_in_javadoc_comment=false
                    org.eclipse.jdt.core.formatter.comment.count_line_length_from_starting_position=false
                    org.eclipse.jdt.core.formatter.comment.format_block_comments=true
                    org.eclipse.jdt.core.formatter.comment.format_header=false
                    org.eclipse.jdt.core.formatter.comment.format_html=true
                    org.eclipse.jdt.core.formatter.comment.format_javadoc_comments=true
                    org.eclipse.jdt.core.formatter.comment.format_line_comments=true
                    org.eclipse.jdt.core.formatter.comment.format_source_code=true
                    org.eclipse.jdt.core.formatter.comment.indent_parameter_description=true
                    org.eclipse.jdt.core.formatter.comment.indent_root_tags=true
                    org.eclipse.jdt.core.formatter.comment.indent_tag_description=false
                    org.eclipse.jdt.core.formatter.comment.insert_new_line_before_root_tags=insert
                    org.eclipse.jdt.core.formatter.comment.insert_new_line_between_different_tags=do not insert
                    org.eclipse.jdt.core.formatter.comment.insert_new_line_for_parameter=insert
                    org.eclipse.jdt.core.formatter.comment.line_length=120
                    org.eclipse.jdt.core.formatter.comment.new_lines_at_block_boundaries=true
                    org.eclipse.jdt.core.formatter.comment.new_lines_at_javadoc_boundaries=true
                    org.eclipse.jdt.core.formatter.comment.preserve_white_space_between_code_and_line_comments=false
                    org.eclipse.jdt.core.formatter.compact_else_if=true
                    org.eclipse.jdt.core.formatter.continuation_indentation=2
                    org.eclipse.jdt.core.formatter.continuation_indentation_for_array_initializer=2
                    org.eclipse.jdt.core.formatter.disabling_tag=@formatter\\:off
                    org.eclipse.jdt.core.formatter.enabling_tag=@formatter\\:on
                    org.eclipse.jdt.core.formatter.format_guardian_clause_on_one_line=false
                    org.eclipse.jdt.core.formatter.format_line_comment_starting_on_first_column=true
                    org.eclipse.jdt.core.formatter.indent_body_declarations_compare_to_annotation_declaration_header=true
                    org.eclipse.jdt.core.formatter.indent_body_declarations_compare_to_enum_constant_header=true
                    org.eclipse.jdt.core.formatter.indent_body_declarations_compare_to_enum_declaration_header=true
                    org.eclipse.jdt.core.formatter.indent_body_declarations_compare_to_record_header=true
                    org.eclipse.jdt.core.formatter.indent_body_declarations_compare_to_type_header=true
                    org.eclipse.jdt.core.formatter.indent_breaks_compare_to_cases=true
                    org.eclipse.jdt.core.formatter.indent_empty_lines=false
                    org.eclipse.jdt.core.formatter.indent_statements_compare_to_block=true
                    org.eclipse.jdt.core.formatter.indent_statements_compare_to_body=true
                    org.eclipse.jdt.core.formatter.indent_switchstatements_compare_to_cases=true
                    org.eclipse.jdt.core.formatter.indent_switchstatements_compare_to_switch=true
                    org.eclipse.jdt.core.formatter.indentation.size=4
                    org.eclipse.jdt.core.formatter.insert_new_line_after_annotation_on_enum_constant=insert
                    org.eclipse.jdt.core.formatter.insert_new_line_after_annotation_on_field=insert
                    org.eclipse.jdt.core.formatter.insert_new_line_after_annotation_on_local_variable=insert
                    org.eclipse.jdt.core.formatter.insert_new_line_after_annotation_on_method=insert
                    org.eclipse.jdt.core.formatter.insert_new_line_after_annotation_on_package=insert
                    org.eclipse.jdt.core.formatter.insert_new_line_after_annotation_on_parameter=do not insert
                    org.eclipse.jdt.core.formatter.insert_new_line_after_annotation_on_type=insert
                    org.eclipse.jdt.core.formatter.insert_new_line_after_label=do not insert
                    org.eclipse.jdt.core.formatter.insert_new_line_after_opening_brace_in_array_initializer=do not insert
                    org.eclipse.jdt.core.formatter.insert_new_line_after_type_annotation=do not insert
                    org.eclipse.jdt.core.formatter.insert_new_line_at_end_of_file_if_missing=insert
                    org.eclipse.jdt.core.formatter.insert_new_line_before_catch_in_try_statement=do not insert
                    org.eclipse.jdt.core.formatter.insert_new_line_before_closing_brace_in_array_initializer=do not insert
                    org.eclipse.jdt.core.formatter.insert_new_line_before_else_in_if_statement=do not insert
                    org.eclipse.jdt.core.formatter.insert_new_line_before_finally_in_try_statement=do not insert
                    org.eclipse.jdt.core.formatter.insert_new_line_before_while_in_do_statement=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_additive_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_and_in_type_parameter=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_arrow_in_switch_case=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_arrow_in_switch_default=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_assignment_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_at_in_annotation=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_at_in_annotation_type_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_bitwise_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_closing_angle_bracket_in_type_arguments=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_closing_angle_bracket_in_type_parameters=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_closing_brace_in_block=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_closing_paren_in_cast=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_colon_in_assert=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_colon_in_case=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_colon_in_conditional=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_colon_in_for=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_colon_in_labeled_statement=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_allocation_expression=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_annotation=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_array_initializer=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_constructor_declaration_parameters=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_constructor_declaration_throws=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_enum_constant_arguments=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_enum_declarations=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_explicitconstructorcall_arguments=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_for_increments=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_for_inits=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_method_declaration_parameters=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_method_declaration_throws=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_method_invocation_arguments=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_multiple_field_declarations=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_multiple_local_declarations=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_parameterized_type_reference=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_record_components=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_superinterfaces=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_switch_case_expressions=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_type_arguments=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_comma_in_type_parameters=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_ellipsis=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_lambda_arrow=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_logical_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_multiplicative_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_not_operator=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_angle_bracket_in_parameterized_type_reference=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_angle_bracket_in_type_arguments=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_angle_bracket_in_type_parameters=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_brace_in_array_initializer=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_bracket_in_array_allocation_expression=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_bracket_in_array_reference=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_annotation=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_cast=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_catch=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_constructor_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_enum_constant=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_for=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_if=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_method_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_method_invocation=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_parenthesized_expression=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_record_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_switch=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_synchronized=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_try=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_opening_paren_in_while=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_postfix_operator=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_prefix_operator=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_question_in_conditional=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_question_in_wildcard=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_after_relational_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_semicolon_in_for=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_semicolon_in_try_resources=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_shift_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_string_concatenation=insert
                    org.eclipse.jdt.core.formatter.insert_space_after_unary_operator=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_additive_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_and_in_type_parameter=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_arrow_in_switch_case=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_arrow_in_switch_default=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_assignment_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_at_in_annotation_type_declaration=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_bitwise_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_angle_bracket_in_parameterized_type_reference=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_angle_bracket_in_type_arguments=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_angle_bracket_in_type_parameters=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_brace_in_array_initializer=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_bracket_in_array_allocation_expression=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_bracket_in_array_reference=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_annotation=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_cast=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_catch=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_constructor_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_enum_constant=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_for=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_if=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_method_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_method_invocation=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_parenthesized_expression=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_record_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_switch=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_synchronized=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_try=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_closing_paren_in_while=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_colon_in_assert=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_colon_in_case=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_colon_in_conditional=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_colon_in_default=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_colon_in_for=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_colon_in_labeled_statement=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_allocation_expression=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_annotation=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_array_initializer=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_constructor_declaration_parameters=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_constructor_declaration_throws=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_enum_constant_arguments=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_enum_declarations=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_explicitconstructorcall_arguments=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_for_increments=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_for_inits=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_method_declaration_parameters=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_method_declaration_throws=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_method_invocation_arguments=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_multiple_field_declarations=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_multiple_local_declarations=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_parameterized_type_reference=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_record_components=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_superinterfaces=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_switch_case_expressions=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_type_arguments=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_comma_in_type_parameters=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_ellipsis=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_lambda_arrow=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_logical_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_multiplicative_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_angle_bracket_in_parameterized_type_reference=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_angle_bracket_in_type_arguments=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_angle_bracket_in_type_parameters=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_annotation_type_declaration=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_anonymous_type_declaration=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_array_initializer=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_block=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_constructor_declaration=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_enum_constant=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_enum_declaration=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_method_declaration=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_record_constructor=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_record_declaration=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_switch=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_brace_in_type_declaration=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_bracket_in_array_allocation_expression=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_bracket_in_array_reference=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_bracket_in_array_type_reference=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_annotation=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_annotation_type_member_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_catch=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_constructor_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_enum_constant=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_for=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_if=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_method_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_method_invocation=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_parenthesized_expression=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_record_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_switch=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_synchronized=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_try=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_opening_paren_in_while=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_parenthesized_expression_in_return=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_parenthesized_expression_in_throw=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_postfix_operator=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_prefix_operator=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_question_in_conditional=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_question_in_wildcard=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_relational_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_semicolon=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_semicolon_in_for=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_semicolon_in_try_resources=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_before_shift_operator=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_string_concatenation=insert
                    org.eclipse.jdt.core.formatter.insert_space_before_unary_operator=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_between_brackets_in_array_type_reference=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_between_empty_braces_in_array_initializer=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_between_empty_brackets_in_array_allocation_expression=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_between_empty_parens_in_annotation_type_member_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_between_empty_parens_in_constructor_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_between_empty_parens_in_enum_constant=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_between_empty_parens_in_method_declaration=do not insert
                    org.eclipse.jdt.core.formatter.insert_space_between_empty_parens_in_method_invocation=do not insert
                    org.eclipse.jdt.core.formatter.join_lines_in_comments=true
                    org.eclipse.jdt.core.formatter.join_wrapped_lines=true
                    org.eclipse.jdt.core.formatter.keep_annotation_declaration_on_one_line=one_line_if_empty
                    org.eclipse.jdt.core.formatter.keep_anonymous_type_declaration_on_one_line=one_line_if_empty
                    org.eclipse.jdt.core.formatter.keep_code_block_on_one_line=one_line_never
                    org.eclipse.jdt.core.formatter.keep_else_statement_on_same_line=false
                    org.eclipse.jdt.core.formatter.keep_empty_array_initializer_on_one_line=false
                    org.eclipse.jdt.core.formatter.keep_enum_constant_declaration_on_one_line=one_line_if_empty
                    org.eclipse.jdt.core.formatter.keep_enum_declaration_on_one_line=one_line_if_empty
                    org.eclipse.jdt.core.formatter.keep_if_then_body_block_on_one_line=one_line_never
                    org.eclipse.jdt.core.formatter.keep_imple_if_on_one_line=false
                    org.eclipse.jdt.core.formatter.keep_lambda_body_block_on_one_line=one_line_never
                    org.eclipse.jdt.core.formatter.keep_loop_body_block_on_one_line=one_line_never
                    org.eclipse.jdt.core.formatter.keep_method_body_on_one_line=one_line_never
                    org.eclipse.jdt.core.formatter.keep_record_constructor_on_one_line=one_line_never
                    org.eclipse.jdt.core.formatter.keep_record_declaration_on_one_line=one_line_never
                    org.eclipse.jdt.core.formatter.keep_simple_do_while_body_on_same_line=false
                    org.eclipse.jdt.core.formatter.keep_simple_for_body_on_same_line=false
                    org.eclipse.jdt.core.formatter.keep_simple_getter_setter_on_one_line=false
                    org.eclipse.jdt.core.formatter.keep_simple_while_body_on_same_line=false
                    org.eclipse.jdt.core.formatter.keep_then_statement_on_same_line=false
                    org.eclipse.jdt.core.formatter.keep_type_declaration_on_one_line=one_line_never
                    org.eclipse.jdt.core.formatter.lineSplit=200
                    org.eclipse.jdt.core.formatter.never_indent_block_comments_on_first_column=false
                    org.eclipse.jdt.core.formatter.never_indent_line_comments_on_first_column=false
                    org.eclipse.jdt.core.formatter.number_of_blank_lines_after_code_block=0
                    org.eclipse.jdt.core.formatter.number_of_blank_lines_at_beginning_of_code_block=0
                    org.eclipse.jdt.core.formatter.number_of_blank_lines_at_beginning_of_method_body=0
                    org.eclipse.jdt.core.formatter.number_of_blank_lines_at_end_of_code_block=0
                    org.eclipse.jdt.core.formatter.number_of_blank_lines_at_end_of_method_body=0
                    org.eclipse.jdt.core.formatter.number_of_blank_lines_before_code_block=0
                    org.eclipse.jdt.core.formatter.number_of_empty_lines_to_preserve=1
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_annotation=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_catch_clause=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_enum_constant_declaration=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_for_statment=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_if_while_statement=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_lambda_declaration=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_method_delcaration=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_method_invocation=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_record_declaration=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_switch_statement=common_lines
                    org.eclipse.jdt.core.formatter.parentheses_positions_in_try_clause=common_lines
                    org.eclipse.jdt.core.formatter.put_empty_statement_on_new_line=false
                    org.eclipse.jdt.core.formatter.tabulation.char=space
                    org.eclipse.jdt.core.formatter.tabulation.size=4
                    org.eclipse.jdt.core.formatter.text_block_indentation=0
                    org.eclipse.jdt.core.formatter.use_on_off_tags=true
                    org.eclipse.jdt.core.formatter.use_tabs_only_for_leading_indentations=false
                    org.eclipse.jdt.core.formatter.wrap_before_additive_operator=true
                    org.eclipse.jdt.core.formatter.wrap_before_assertion_message_operator=true
                    org.eclipse.jdt.core.formatter.wrap_before_assignment_operator=false
                    org.eclipse.jdt.core.formatter.wrap_before_bitwise_operator=true
                    org.eclipse.jdt.core.formatter.wrap_before_conditional_operator=true
                    org.eclipse.jdt.core.formatter.wrap_before_logical_operator=true
                    org.eclipse.jdt.core.formatter.wrap_before_multiplicative_operator=true
                    org.eclipse.jdt.core.formatter.wrap_before_or_operator_multicatch=true
                    org.eclipse.jdt.core.formatter.wrap_before_relational_operator=true
                    org.eclipse.jdt.core.formatter.wrap_before_shift_operator=true
                    org.eclipse.jdt.core.formatter.wrap_before_string_concatenation=true
                    org.eclipse.jdt.core.formatter.wrap_outer_expressions_when_nested=true
                    org.eclipse.jdt.core.javaFormatter=org.eclipse.jdt.core.defaultJavaFormatter
                    """),
            Map.entry(".settings/org.eclipse.jdt.ui.prefs", """
                    cleanup.add_default_serial_version_id=true
                    cleanup.add_generated_serial_version_id=false
                    cleanup.add_missing_annotations=true
                    cleanup.add_missing_deprecated_annotations=true
                    cleanup.add_missing_methods=false
                    cleanup.add_missing_nls_tags=false
                    cleanup.add_missing_override_annotations=true
                    cleanup.add_missing_override_annotations_interface_methods=true
                    cleanup.add_serial_version_id=false
                    cleanup.always_use_blocks=true
                    cleanup.always_use_parentheses_in_expressions=false
                    cleanup.always_use_this_for_non_static_field_access=true
                    cleanup.always_use_this_for_non_static_method_access=true
                    cleanup.convert_functional_interfaces=false
                    cleanup.convert_to_enhanced_for_loop=false
                    cleanup.correct_indentation=true
                    cleanup.format_source_code=true
                    cleanup.format_source_code_changes_only=false
                    cleanup.insert_inferred_type_arguments=false
                    cleanup.make_local_variable_final=true
                    cleanup.make_parameters_final=false
                    cleanup.make_private_fields_final=true
                    cleanup.make_type_abstract_if_missing_method=false
                    cleanup.make_variable_declarations_final=false
                    cleanup.never_use_blocks=false
                    cleanup.never_use_parentheses_in_expressions=true
                    cleanup.organize_imports=true
                    cleanup.qualify_static_field_accesses_with_declaring_class=true
                    cleanup.qualify_static_member_accesses_through_instances_with_declaring_class=true
                    cleanup.qualify_static_member_accesses_through_subtypes_with_declaring_class=true
                    cleanup.qualify_static_member_accesses_with_declaring_class=false
                    cleanup.qualify_static_method_accesses_with_declaring_class=true
                    cleanup.remove_private_constructors=true
                    cleanup.remove_redundant_modifiers=false
                    cleanup.remove_redundant_semicolons=false
                    cleanup.remove_redundant_type_arguments=true
                    cleanup.remove_trailing_whitespaces=true
                    cleanup.remove_trailing_whitespaces_all=true
                    cleanup.remove_trailing_whitespaces_ignore_empty=false
                    cleanup.remove_unnecessary_casts=true
                    cleanup.remove_unnecessary_nls_tags=true
                    cleanup.remove_unused_imports=true
                    cleanup.remove_unused_local_variables=false
                    cleanup.remove_unused_private_fields=true
                    cleanup.remove_unused_private_members=false
                    cleanup.remove_unused_private_methods=true
                    cleanup.remove_unused_private_types=true
                    cleanup.sort_members=false
                    cleanup.sort_members_all=false
                    cleanup.use_anonymous_class_creation=false
                    cleanup.use_blocks=false
                    cleanup.use_blocks_only_for_return_and_throw=false
                    cleanup.use_lambda=true
                    cleanup.use_parentheses_in_expressions=false
                    cleanup.use_this_for_non_static_field_access=true
                    cleanup.use_this_for_non_static_field_access_only_if_necessary=false
                    cleanup.use_this_for_non_static_method_access=true
                    cleanup.use_this_for_non_static_method_access_only_if_necessary=false
                    cleanup_profile=_Sirius
                    cleanup_settings_version=2
                    eclipse.preferences.version=1
                    editor_save_participant_org.eclipse.jdt.ui.postsavelistener.cleanup=true
                    formatter_profile=_Sirius
                    formatter_settings_version=21
                    org.eclipse.jdt.ui.ignorelowercasenames=true
                    org.eclipse.jdt.ui.importorder=com;fr;java;javax;org;
                    org.eclipse.jdt.ui.javadoc=true
                    org.eclipse.jdt.ui.ondemandthreshold=99
                    org.eclipse.jdt.ui.staticondemandthreshold=99
                    org.eclipse.jdt.ui.text.custom_code_templates=<?xml version\\="1.0" encoding\\="UTF-8" standalone\\="no"?><templates><template autoinsert\\="false" context\\="gettercomment_context" deleted\\="false" description\\="Comment for getter method" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.gettercomment" name\\="gettercomment"/><template autoinsert\\="false" context\\="settercomment_context" deleted\\="false" description\\="Comment for setter method" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.settercomment" name\\="settercomment"/><template autoinsert\\="false" context\\="constructorcomment_context" deleted\\="false" description\\="Comment for created constructors" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.constructorcomment" name\\="constructorcomment"/><template autoinsert\\="false" context\\="filecomment_context" deleted\\="false" description\\="Comment for created Java files" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.filecomment" name\\="filecomment">/*******************************************************************************\\n * Copyright (c) ${year} Obeo.\\n * This program and the accompanying materials\\n * are made available under the terms of the Eclipse Public License v2.0\\n * which accompanies this distribution, and is available at\\n * https\\://www.eclipse.org/legal/epl-2.0/\\n *\\n * SPDX-License-Identifier\\: EPL-2.0\\n *\\n * Contributors\\:\\n *     Obeo - initial API and implementation\\n *******************************************************************************/</template><template autoinsert\\="false" context\\="typecomment_context" deleted\\="false" description\\="Comment for created types" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.typecomment" name\\="typecomment">/**\\n * @author ${user}\\n */</template><template autoinsert\\="true" context\\="fieldcomment_context" deleted\\="false" description\\="Comment for fields" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.fieldcomment" name\\="fieldcomment">/**\\n * \\n */</template><template autoinsert\\="true" context\\="methodcomment_context" deleted\\="false" description\\="Comment for non-overriding methods" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.methodcomment" name\\="methodcomment">/**\\n * ${tags}\\n */</template><template autoinsert\\="false" context\\="overridecomment_context" deleted\\="false" description\\="Comment for overriding methods" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.overridecomment" name\\="overridecomment"/><template autoinsert\\="true" context\\="delegatecomment_context" deleted\\="false" description\\="Comment for delegate methods" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.delegatecomment" name\\="delegatecomment">/**\\n * ${tags}\\n * ${see_to_target}\\n */</template><template autoinsert\\="true" context\\="newtype_context" deleted\\="false" description\\="Newly created files" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.newtype" name\\="newtype">${filecomment}\\n${package_declaration}\\n\\n${typecomment}\\n${type_declaration}</template><template autoinsert\\="true" context\\="classbody_context" deleted\\="false" description\\="Code in new class type bodies" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.classbody" name\\="classbody">\\n</template><template autoinsert\\="true" context\\="interfacebody_context" deleted\\="false" description\\="Code in new interface type bodies" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.interfacebody" name\\="interfacebody">\\n</template><template autoinsert\\="true" context\\="enumbody_context" deleted\\="false" description\\="Code in new enum type bodies" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.enumbody" name\\="enumbody">\\n</template><template autoinsert\\="true" context\\="annotationbody_context" deleted\\="false" description\\="Code in new annotation type bodies" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.annotationbody" name\\="annotationbody">\\n</template><template autoinsert\\="false" context\\="catchblock_context" deleted\\="false" description\\="Code in new catch blocks" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.catchblock" name\\="catchblock">${exception_var}.printStackTrace();</template><template autoinsert\\="false" context\\="methodbody_context" deleted\\="false" description\\="Code in created method stubs" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.methodbody" name\\="methodbody">${body_statement}</template><template autoinsert\\="false" context\\="constructorbody_context" deleted\\="false" description\\="Code in created constructor stubs" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.constructorbody" name\\="constructorbody">${body_statement}</template><template autoinsert\\="true" context\\="getterbody_context" deleted\\="false" description\\="Code in created getters" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.getterbody" name\\="getterbody">return ${field};</template><template autoinsert\\="true" context\\="setterbody_context" deleted\\="false" description\\="Code in created setters" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.setterbody" name\\="setterbody">${field} \\= ${param};</template><template autoinsert\\="true" context\\="modulecomment_context" deleted\\="false" description\\="Comment for modules" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.modulecomment" name\\="modulecomment">/**\\n * @author ${user}\\n *\\n * ${tags}\\n */</template><template autoinsert\\="true" context\\="recordbody_context" deleted\\="false" description\\="Code in new record type bodies" enabled\\="true" id\\="org.eclipse.jdt.ui.text.codetemplates.recordbody" name\\="recordbody">\\n</template></templates>
                    sp_cleanup.add_all=false
                    sp_cleanup.add_default_serial_version_id=true
                    sp_cleanup.add_generated_serial_version_id=false
                    sp_cleanup.add_missing_annotations=true
                    sp_cleanup.add_missing_deprecated_annotations=true
                    sp_cleanup.add_missing_methods=false
                    sp_cleanup.add_missing_nls_tags=false
                    sp_cleanup.add_missing_override_annotations=true
                    sp_cleanup.add_missing_override_annotations_interface_methods=true
                    sp_cleanup.add_serial_version_id=false
                    sp_cleanup.always_use_blocks=true
                    sp_cleanup.always_use_parentheses_in_expressions=false
                    sp_cleanup.always_use_this_for_non_static_field_access=true
                    sp_cleanup.always_use_this_for_non_static_method_access=true
                    sp_cleanup.array_with_curly=false
                    sp_cleanup.arrays_fill=false
                    sp_cleanup.bitwise_conditional_expression=false
                    sp_cleanup.boolean_literal=false
                    sp_cleanup.boolean_value_rather_than_comparison=false
                    sp_cleanup.break_loop=false
                    sp_cleanup.collection_cloning=false
                    sp_cleanup.comparing_on_criteria=false
                    sp_cleanup.comparison_statement=false
                    sp_cleanup.controlflow_merge=false
                    sp_cleanup.convert_functional_interfaces=false
                    sp_cleanup.convert_to_enhanced_for_loop=false
                    sp_cleanup.convert_to_enhanced_for_loop_if_loop_var_used=false
                    sp_cleanup.convert_to_switch_expressions=false
                    sp_cleanup.correct_indentation=false
                    sp_cleanup.do_while_rather_than_while=false
                    sp_cleanup.double_negation=false
                    sp_cleanup.else_if=false
                    sp_cleanup.embedded_if=false
                    sp_cleanup.evaluate_nullable=false
                    sp_cleanup.extract_increment=false
                    sp_cleanup.format_source_code=false
                    sp_cleanup.format_source_code_changes_only=false
                    sp_cleanup.hash=false
                    sp_cleanup.if_condition=false
                    sp_cleanup.insert_inferred_type_arguments=false
                    sp_cleanup.instanceof=false
                    sp_cleanup.instanceof_keyword=false
                    sp_cleanup.invert_equals=false
                    sp_cleanup.join=false
                    sp_cleanup.lazy_logical_operator=false
                    sp_cleanup.make_local_variable_final=true
                    sp_cleanup.make_parameters_final=false
                    sp_cleanup.make_private_fields_final=true
                    sp_cleanup.make_type_abstract_if_missing_method=false
                    sp_cleanup.make_variable_declarations_final=false
                    sp_cleanup.map_cloning=false
                    sp_cleanup.merge_conditional_blocks=false
                    sp_cleanup.multi_catch=false
                    sp_cleanup.never_use_blocks=false
                    sp_cleanup.never_use_parentheses_in_expressions=true
                    sp_cleanup.no_string_creation=false
                    sp_cleanup.no_super=false
                    sp_cleanup.number_suffix=false
                    sp_cleanup.objects_equals=false
                    sp_cleanup.on_save_use_additional_actions=true
                    sp_cleanup.one_if_rather_than_duplicate_blocks_that_fall_through=false
                    sp_cleanup.operand_factorization=false
                    sp_cleanup.organize_imports=true
                    sp_cleanup.overridden_assignment=false
                    sp_cleanup.overridden_assignment_move_decl=false
                    sp_cleanup.plain_replacement=false
                    sp_cleanup.precompile_regex=false
                    sp_cleanup.primitive_comparison=false
                    sp_cleanup.primitive_parsing=false
                    sp_cleanup.primitive_rather_than_wrapper=false
                    sp_cleanup.primitive_serialization=false
                    sp_cleanup.pull_out_if_from_if_else=false
                    sp_cleanup.pull_up_assignment=false
                    sp_cleanup.push_down_negation=false
                    sp_cleanup.qualify_static_field_accesses_with_declaring_class=false
                    sp_cleanup.qualify_static_member_accesses_through_instances_with_declaring_class=true
                    sp_cleanup.qualify_static_member_accesses_through_subtypes_with_declaring_class=true
                    sp_cleanup.qualify_static_member_accesses_with_declaring_class=false
                    sp_cleanup.qualify_static_method_accesses_with_declaring_class=false
                    sp_cleanup.reduce_indentation=false
                    sp_cleanup.redundant_comparator=false
                    sp_cleanup.redundant_falling_through_block_end=false
                    sp_cleanup.remove_private_constructors=true
                    sp_cleanup.remove_redundant_modifiers=false
                    sp_cleanup.remove_redundant_semicolons=false
                    sp_cleanup.remove_redundant_type_arguments=true
                    sp_cleanup.remove_trailing_whitespaces=true
                    sp_cleanup.remove_trailing_whitespaces_all=true
                    sp_cleanup.remove_trailing_whitespaces_ignore_empty=false
                    sp_cleanup.remove_unnecessary_array_creation=false
                    sp_cleanup.remove_unnecessary_casts=true
                    sp_cleanup.remove_unnecessary_nls_tags=true
                    sp_cleanup.remove_unused_imports=true
                    sp_cleanup.remove_unused_local_variables=false
                    sp_cleanup.remove_unused_method_parameters=false
                    sp_cleanup.remove_unused_private_fields=true
                    sp_cleanup.remove_unused_private_members=false
                    sp_cleanup.remove_unused_private_methods=true
                    sp_cleanup.remove_unused_private_types=true
                    sp_cleanup.return_expression=false
                    sp_cleanup.simplify_lambda_expression_and_method_ref=false
                    sp_cleanup.single_used_field=false
                    sp_cleanup.sort_members=false
                    sp_cleanup.sort_members_all=false
                    sp_cleanup.standard_comparison=false
                    sp_cleanup.static_inner_class=false
                    sp_cleanup.strictly_equal_or_different=false
                    sp_cleanup.stringbuffer_to_stringbuilder=false
                    sp_cleanup.stringbuilder=false
                    sp_cleanup.stringbuilder_for_local_vars=false
                    sp_cleanup.stringconcat_to_textblock=false
                    sp_cleanup.substring=false
                    sp_cleanup.switch=false
                    sp_cleanup.system_property=false
                    sp_cleanup.system_property_boolean=false
                    sp_cleanup.system_property_file_encoding=false
                    sp_cleanup.system_property_file_separator=false
                    sp_cleanup.system_property_line_separator=false
                    sp_cleanup.system_property_path_separator=false
                    sp_cleanup.ternary_operator=false
                    sp_cleanup.try_with_resource=false
                    sp_cleanup.unlooped_while=false
                    sp_cleanup.unreachable_block=false
                    sp_cleanup.use_anonymous_class_creation=false
                    sp_cleanup.use_autoboxing=false
                    sp_cleanup.use_blocks=false
                    sp_cleanup.use_blocks_only_for_return_and_throw=false
                    sp_cleanup.use_directly_map_method=false
                    sp_cleanup.use_lambda=true
                    sp_cleanup.use_parentheses_in_expressions=false
                    sp_cleanup.use_string_is_blank=false
                    sp_cleanup.use_this_for_non_static_field_access=true
                    sp_cleanup.use_this_for_non_static_field_access_only_if_necessary=false
                    sp_cleanup.use_this_for_non_static_method_access=true
                    sp_cleanup.use_this_for_non_static_method_access_only_if_necessary=false
                    sp_cleanup.use_unboxing=false
                    sp_cleanup.use_var=false
                    sp_cleanup.useless_continue=false
                    sp_cleanup.useless_return=false
                    sp_cleanup.valueof_rather_than_instantiation=false
                    """),
            Map.entry(".settings/org.springframework.ide.eclipse.prefs", """
                    boot.validation.initialized=true
                    eclipse.preferences.version=1
                    """)
    );

    @TestFactory
    public List<DynamicTest> backendMavenModulesHaveConsistentSettingsMetadata() throws IOException, ParserConfigurationException, SAXException {
        var reactor = new BackendMavenReactor();
        return reactor.tests((module, project) -> () -> this.assertSettings(module, reactor.packaging(project)));
    }

    private void assertSettings(Path module, String packaging) throws IOException {
        var settings = module.resolve(SETTINGS_DIRECTORY);
        if ("pom".equals(packaging) || module.endsWith(BackendMavenReactor.COVERAGE_MODULE)) {
            assertThat(settings).doesNotExist();
            return;
        }

        assertThat(settings).isDirectory();
        var differences = new ArrayList<String>();
        for (var file : SETTINGS.keySet().stream().sorted().toList()) {
            var path = module.resolve(file);
            if (!Files.isRegularFile(path)) {
                differences.add(file + " is missing or is not a regular file");
            } else if (!Files.readString(path).equals(SETTINGS.get(file))) {
                differences.add(file + " differs from the template");
            }
        }

        try (var files = Files.list(settings)) {
            files.filter(path -> !LOCAL_PREFERENCES.contains(path.getFileName().toString()))
                    .map(path -> SETTINGS_DIRECTORY + "/" + path.getFileName())
                    .filter(path -> !SETTINGS.containsKey(path))
                    .sorted()
                    .forEach(path -> differences.add(path + " is unexpected"));
        }
        assertThat(differences).as("Eclipse settings in %s", module).isEmpty();
    }
}
