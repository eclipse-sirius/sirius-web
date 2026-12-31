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
package org.eclipse.sirius.web.application.object.services;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IIdentityService;
import org.eclipse.sirius.components.core.api.IObjectSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the serialization and deserialization of the attributes in the REST API.
 *
 * @author mbats
 */
public class EObjectRestSerializationTests {

    private static final String NAME = "name";

    private static final String VALUES = "values";

    private static final String INITIAL_NAME = "initial";

    private EAttribute nameAttribute;

    private EAttribute valuesAttribute;

    private EObject eObject;

    @BeforeEach
    public void beforeEach() {
        this.nameAttribute = EcoreFactory.eINSTANCE.createEAttribute();
        this.nameAttribute.setName(NAME);
        this.nameAttribute.setEType(EcorePackage.Literals.ESTRING);

        this.valuesAttribute = EcoreFactory.eINSTANCE.createEAttribute();
        this.valuesAttribute.setName(VALUES);
        this.valuesAttribute.setEType(EcorePackage.Literals.EINT);
        this.valuesAttribute.setUpperBound(-1);

        var eClass = EcoreFactory.eINSTANCE.createEClass();
        eClass.setName("Sample");
        eClass.getEStructuralFeatures().addAll(List.of(this.nameAttribute, this.valuesAttribute));
        var ePackage = EcoreFactory.eINSTANCE.createEPackage();
        ePackage.getEClassifiers().add(eClass);

        this.eObject = EcoreUtil.create(eClass);
        this.eObject.eSet(this.nameAttribute, INITIAL_NAME);
        this.eObject.eSet(this.valuesAttribute, List.of(1, 2));
    }

    @Test
    @DisplayName("Given a payload with null attributes, when it is deserialized, then the attributes are unset")
    public void givenPayloadWithNullAttributesWhenItIsDeserializedThenTheAttributesAreUnset() {
        var payload = new HashMap<String, Object>();
        payload.put(NAME, null);
        payload.put(VALUES, null);
        this.deserialize(payload);

        assertThat(this.eObject.eIsSet(this.nameAttribute)).isFalse();
        assertThat(this.eObject.eIsSet(this.valuesAttribute)).isFalse();
    }

    @Test
    @DisplayName("Given a payload with a multivalued attribute, when it is deserialized, then the values are replaced")
    public void givenPayloadWithMultivaluedAttributeWhenItIsDeserializedThenTheValuesAreReplaced() {
        this.deserialize(Map.of(VALUES, List.of(3, "4")));
        assertThat(this.eObject.eGet(this.valuesAttribute)).isEqualTo(List.of(3, 4));

        this.deserialize(Map.of(VALUES, List.of()));
        assertThat(this.eObject.eGet(this.valuesAttribute)).isEqualTo(List.of());
    }

    @Test
    @DisplayName("Given an object, when its serialized form is deserialized, then the object is not modified")
    public void givenObjectWhenItsSerializedFormIsDeserializedThenTheObjectIsNotModified() {
        var payload = new EObjectRestSerializer(new IIdentityService.NoOp()).toMap(this.eObject);
        assertThat(payload).containsEntry(NAME, INITIAL_NAME).containsEntry(VALUES, List.of("1", "2"));

        this.deserialize(payload);
        assertThat(this.eObject.eGet(this.nameAttribute)).isEqualTo(INITIAL_NAME);
        assertThat(this.eObject.eGet(this.valuesAttribute)).isEqualTo(List.of(1, 2));
    }

    private void deserialize(Map<String, Object> payload) {
        new EObjectRestDeserializer(new IObjectSearchService.NoOp()).fromMap(new IEditingContext.NoOp(), payload, this.eObject, new HashMap<>(), new HashSet<>());
    }
}
