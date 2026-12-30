/*******************************************************************************
 * Copyright (c) 2024, 2025 Obeo.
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
package org.eclipse.sirius.components.emf.tables;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.sirius.components.tables.descriptions.PaginatedData;

/**
 * Used to navigate in a tree of EMF objects using a cursor based approach.
 *
 * @author sbegaudeau
 */
public class CursorBasedNavigationServices {

    public PaginatedData collect(EObject self, EObject cursor, String direction, int size) {
        return this.collect(self, cursor, direction, size, object -> true);
    }

    public PaginatedData collect(EObject self, EObject cursor, String direction, int size, Predicate<EObject> filterPredicate) {
        var rootEObject = self;
        if (cursor != null) {
            rootEObject = cursor;
        }

        boolean isPrevDirection = "PREV".equalsIgnoreCase(direction);

        Iterator<EObject> iterator = new ForwardTreeIterator(rootEObject, cursor == null, filterPredicate);
        if (isPrevDirection) {
            iterator = new BackwardTreeIterator(rootEObject, false, filterPredicate);
        }

        int count = 0;
        List<Object> result = new ArrayList<>();
        while (count < size && iterator.hasNext()) {
            result.add(iterator.next());
            count = count + 1;
        }
        if (isPrevDirection) {
            Collections.reverse(result);
        }
        boolean hasPreviousPage;
        if (isPrevDirection) {
            hasPreviousPage = iterator.hasNext();
        } else {
            hasPreviousPage = cursor != null;
        }
        boolean hasNextPage;
        if (isPrevDirection) {
            hasNextPage = true;
        } else {
            hasNextPage = count == size && iterator.hasNext();
        }
        return new PaginatedData(result, hasPreviousPage, hasNextPage, -1);
    }

    public PaginatedData toPaginatedData(List<Object> objects, Object cursor, String direction, int size) {
        List<Object> subList = new ArrayList<>();
        boolean hasPrevious = false;
        boolean hasNext = false;

        if (cursor != null) {
            int cursorIndex = objects.indexOf(cursor);
            if (cursorIndex >= 0) {
                if ("NEXT".equals(direction)) {
                    int startIndex = cursorIndex + 1;
                    if (startIndex == objects.size() && size > 0) {
                        // The rows after the cursor were removed. Show the last available page.
                        startIndex = Math.max(objects.size() - size, 0);
                    }
                    int endIndex = Math.min(startIndex + size, objects.size());
                    subList = objects.subList(startIndex, endIndex);
                    hasPrevious = startIndex > 0;
                    hasNext = endIndex < objects.size();
                } else if ("PREV".equalsIgnoreCase(direction)) {
                    int startIndex = Math.max(cursorIndex - size, 0);
                    // If the rows before the cursor were removed, show the first available page.
                    int endIndex = cursorIndex == 0 && size > 0 ? Math.min(size, objects.size()) : cursorIndex;
                    subList = objects.subList(startIndex, endIndex);
                    hasPrevious = startIndex > 0;
                    hasNext = endIndex < objects.size();
                }
            }
        } else {
            int endIndex = Math.min(size, objects.size());
            subList = objects.subList(0, endIndex);
            hasNext = endIndex < objects.size();
        }

        return new PaginatedData(subList, hasPrevious, hasNext, objects.size());
    }

    public PaginatedData toPaginatedData(List<Object> objects) {
        return new PaginatedData(objects, false, false, objects.size());
    }
}
