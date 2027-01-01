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

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import org.eclipse.emf.common.util.WrappedException;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xml.type.InvalidDatatypeValueException;
import org.eclipse.sirius.components.core.api.IEditingContext;
import org.eclipse.sirius.components.core.api.IObjectSearchService;

/**
 * Used to check that the payloads of the changes of a commit can be applied, before modifying the project.
 *
 * @author mbats
 */
public class RestChangesValidator {

    private static final String ID_PROPERTY = "@id";

    private final IObjectSearchService objectSearchService;

    public RestChangesValidator(IObjectSearchService objectSearchService) {
        this.objectSearchService = Objects.requireNonNull(objectSearchService);
    }

    public boolean areValid(IEditingContext editingContext, Map<EObject, Map<String, Object>> newObjects, Map<EObject, Map<String, Object>> objectsToUpdate) {
        var newObjectsById = new HashMap<String, EObject>();
        newObjects.forEach((newObject, payload) -> {
            if (payload.get(ID_PROPERTY) instanceof String id) {
                newObjectsById.put(id, newObject);
            }
        });
        return Stream.of(newObjects, objectsToUpdate)
                .map(Map::entrySet)
                .flatMap(Collection::stream)
                .allMatch(change -> change.getValue().entrySet().stream()
                        .allMatch(property -> this.isValid(editingContext, change.getKey(), property, newObjectsById)));
    }

    private boolean isValid(IEditingContext editingContext, EObject eObject, Map.Entry<String, Object> property, Map<String, EObject> newObjectsById) {
        var valid = true;
        var value = property.getValue();
        var eStructuralFeature = eObject.eClass().getEStructuralFeature(property.getKey());
        if (value != null && eStructuralFeature != null && !eStructuralFeature.isTransient()) {
            Collection<?> values = List.of(value);
            if (eStructuralFeature.isMany() && value instanceof Collection<?> collection) {
                values = collection;
            }

            if (eStructuralFeature instanceof EAttribute eAttribute) {
                valid = values.stream().filter(Objects::nonNull).allMatch(attributeValue -> this.isAttributeValueValid(eAttribute, attributeValue));
            } else if (eStructuralFeature instanceof EReference eReference) {
                valid = eReference.isMany() == value instanceof Collection<?>
                        && values.stream().allMatch(reference -> this.isReferenceValid(editingContext, eReference, reference, newObjectsById));
            }
        }
        return valid;
    }

    private boolean isAttributeValueValid(EAttribute eAttribute, Object value) {
        var valid = !(value instanceof Collection<?>) && !(value instanceof Map<?, ?>);
        if (valid) {
            try {
                EcoreUtil.createFromString(eAttribute.getEAttributeType(), value.toString());
            } catch (IllegalArgumentException | IndexOutOfBoundsException | InvalidDatatypeValueException | WrappedException exception) {
                // The exception depends on the type of the attribute and on the factory of the metamodel
                valid = false;
            }
        }
        return valid;
    }

    /**
     * The referenced object should have the expected type, and either exist or be created by the same commit.
     */
    private boolean isReferenceValid(IEditingContext editingContext, EReference eReference, Object reference, Map<String, EObject> newObjectsById) {
        if (reference instanceof Map<?, ?> map && map.get(ID_PROPERTY) instanceof String id) {
            return this.objectSearchService.getObject(editingContext, id)
                    .or(() -> Stream.ofNullable(newObjectsById.get(id)).map(Object.class::cast).findFirst())
                    .filter(eReference.getEReferenceType()::isInstance)
                    .isPresent();
        }
        return false;
    }
}
