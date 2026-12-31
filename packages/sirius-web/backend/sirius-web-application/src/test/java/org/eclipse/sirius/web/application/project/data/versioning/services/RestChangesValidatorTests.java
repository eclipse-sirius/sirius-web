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
package org.eclipse.sirius.web.application.project.data.versioning.services;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the validation of the changes of a commit.
 *
 * @author mbats
 */
@SuppressWarnings("checkstyle:MultipleStringLiterals")
public class RestChangesValidatorTests {

    private static final Map<String, Object> EXISTING_OBJECT = Map.of("@id", "existing");

    private static final Map<String, Object> EXISTING_OBJECT_OF_ANOTHER_TYPE = Map.of("@id", "other");

    private static final Map<String, Object> UNKNOWN_OBJECT = Map.of("@id", "unknown");

    private EObject eObject;

    private RestChangesValidator validator;

    @BeforeEach
    public void beforeEach() {
        var kind = EcoreFactory.eINSTANCE.createEEnum();
        kind.setName("Kind");
        var literal = EcoreFactory.eINSTANCE.createEEnumLiteral();
        literal.setName("first");
        kind.getELiterals().add(literal);

        var eClass = EcoreFactory.eINSTANCE.createEClass();
        eClass.setName("Sample");
        eClass.getEStructuralFeatures().addAll(List.of(
                this.feature(EcoreFactory.eINSTANCE.createEAttribute(), "count", EcorePackage.Literals.EINT, 1),
                this.feature(EcoreFactory.eINSTANCE.createEAttribute(), "counts", EcorePackage.Literals.EINT, -1),
                this.feature(EcoreFactory.eINSTANCE.createEAttribute(), "kind", kind, 1),
                this.feature(EcoreFactory.eINSTANCE.createEAttribute(), "date", EcorePackage.Literals.EDATE, 1),
                this.feature(EcoreFactory.eINSTANCE.createEReference(), "sample", eClass, 1),
                this.feature(EcoreFactory.eINSTANCE.createEReference(), "samples", eClass, -1)));
        var ePackage = EcoreFactory.eINSTANCE.createEPackage();
        ePackage.getEClassifiers().addAll(List.of(eClass, kind));

        this.eObject = EcoreUtil.create(eClass);
        var objects = Map.<String, Object>of("existing", EcoreUtil.create(eClass), "other", ePackage);
        this.validator = new RestChangesValidator(new IObjectSearchService.NoOp() {
            @Override
            public Optional<Object> getObject(IEditingContext editingContext, String objectId) {
                return Optional.ofNullable(objects.get(objectId));
            }
        });
    }

    private EStructuralFeature feature(EStructuralFeature eStructuralFeature, String name, EClassifier type, int upperBound) {
        eStructuralFeature.setName(name);
        eStructuralFeature.setEType(type);
        eStructuralFeature.setUpperBound(upperBound);
        return eStructuralFeature;
    }

    @Test
    @DisplayName("Given attribute values, when a change is validated, then the values should match the type of the attribute")
    public void givenAttributeValuesWhenAChangeIsValidatedThenTheValuesShouldMatchTheTypeOfTheAttribute() {
        assertThat(this.isValid("count", 1)).isTrue();
        assertThat(this.isValid("count", "1")).isTrue();
        assertThat(this.isValid("count", null)).isTrue();
        assertThat(this.isValid("count", "text")).isFalse();
        assertThat(this.isValid("count", List.of(1))).isFalse();
        assertThat(this.isValid("count", Map.of("value", 1))).isFalse();

        assertThat(this.isValid("counts", List.of())).isTrue();
        assertThat(this.isValid("counts", Arrays.asList(1, null, "2"))).isTrue();
        assertThat(this.isValid("counts", List.of(1, "text"))).isFalse();

        assertThat(this.isValid("kind", "first")).isTrue();
        assertThat(this.isValid("kind", "unknown")).isFalse();

        assertThat(this.isValid("date", "2026-12-31")).isTrue();
        assertThat(this.isValid("date", "text")).isFalse();
    }

    @Test
    @DisplayName("Given references, when a change is validated, then the referenced objects should exist and have the expected type")
    public void givenReferencesWhenAChangeIsValidatedThenTheReferencedObjectsShouldExistAndHaveTheExpectedType() {
        assertThat(this.isValid("sample", EXISTING_OBJECT)).isTrue();
        assertThat(this.isValid("sample", null)).isTrue();
        assertThat(this.isValid("sample", UNKNOWN_OBJECT)).isFalse();
        assertThat(this.isValid("sample", EXISTING_OBJECT_OF_ANOTHER_TYPE)).isFalse();
        assertThat(this.isValid("sample", "existing")).isFalse();
        assertThat(this.isValid("sample", List.of(EXISTING_OBJECT))).isFalse();

        assertThat(this.isValid("samples", List.of())).isTrue();
        assertThat(this.isValid("samples", List.of(EXISTING_OBJECT))).isTrue();
        assertThat(this.isValid("samples", List.of(EXISTING_OBJECT, UNKNOWN_OBJECT))).isFalse();
        assertThat(this.isValid("samples", List.of(EXISTING_OBJECT_OF_ANOTHER_TYPE))).isFalse();
        assertThat(this.isValid("samples", EXISTING_OBJECT)).isFalse();
    }

    @Test
    @DisplayName("Given a reference to an object created by the same commit, when the changes are validated, then its type is checked too")
    public void givenAReferenceToAnObjectCreatedByTheSameCommitWhenTheChangesAreValidatedThenItsTypeIsCheckedToo() {
        Map<EObject, Map<String, Object>> changes = Map.of(this.eObject, Map.of("sample", Map.of("@id", "new")));

        assertThat(this.validator.areValid(new IEditingContext.NoOp(), Map.of(EcoreUtil.create(this.eObject.eClass()), Map.of("@id", "new")), changes)).isTrue();
        assertThat(this.validator.areValid(new IEditingContext.NoOp(), Map.of(EcoreFactory.eINSTANCE.createEPackage(), Map.of("@id", "new")), changes)).isFalse();
    }

    @Test
    @DisplayName("Given an unknown property, when a change is validated, then the property is ignored")
    public void givenAnUnknownPropertyWhenAChangeIsValidatedThenThePropertyIsIgnored() {
        assertThat(this.isValid("unknown", "value")).isTrue();
    }

    private boolean isValid(String name, Object value) {
        var payload = new HashMap<String, Object>();
        payload.put(name, value);
        return this.validator.areValid(new IEditingContext.NoOp(), Map.of(), Map.of(this.eObject, payload));
    }
}
