/*******************************************************************************
 * Copyright (c) 2021, 2026 Obeo.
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
package org.eclipse.sirius.components.view.form;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc --> A representation of the model object '<em><b>Flexbox Container Description</b></em>'. <!--
 * end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getChildren <em>Children</em>}</li>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getFlexDirection <em>Flex
 * Direction</em>}</li>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getIsEnabledExpression <em>Is Enabled
 * Expression</em>}</li>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getBorderStyle <em>Border
 * Style</em>}</li>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getConditionalBorderStyles
 * <em>Conditional Border Styles</em>}</li>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getFlexboxJustifyContent <em>Flexbox
 * Justify Content</em>}</li>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getFlexboxAlignItems <em>Flexbox Align
 * Items</em>}</li>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getMargin <em>Margin</em>}</li>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getPadding <em>Padding</em>}</li>
 * <li>{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getGap <em>Gap</em>}</li>
 * </ul>
 *
 * @model
 * @generated
 * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription()
 */
public interface FlexboxContainerDescription extends WidgetDescription {

    /**
     * Returns the value of the '<em><b>Children</b></em>' containment reference list. The list contents are of type
     * {@link org.eclipse.sirius.components.view.form.FormElementDescription}. <!-- begin-user-doc --> <!-- end-user-doc
     * -->
     *
     * @return the value of the '<em>Children</em>' containment reference list.
     * @model containment="true"
     * @generated
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_Children()
     */
    EList<FormElementDescription> getChildren();

    /**
     * Returns the value of the '<em><b>Flex Direction</b></em>' attribute. The default value is <code>"row"</code>. The
     * literals are from the enumeration {@link org.eclipse.sirius.components.view.form.FlexDirection}. <!--
     * begin-user-doc --> <!-- end-user-doc -->
     *
     * @return the value of the '<em>Flex Direction</em>' attribute.
     * @model default="row" required="true"
     * @generated
     * @see org.eclipse.sirius.components.view.form.FlexDirection
     * @see #setFlexDirection(FlexDirection)
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_FlexDirection()
     */
    FlexDirection getFlexDirection();

    /**
     * Sets the value of the
     * '{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getFlexDirection <em>Flex
     * Direction</em>}' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @param value
     *         the new value of the '<em>Flex Direction</em>' attribute.
     * @generated
     * @see org.eclipse.sirius.components.view.form.FlexDirection
     * @see #getFlexDirection()
     */
    void setFlexDirection(FlexDirection value);

    /**
     * Returns the value of the '<em><b>Is Enabled Expression</b></em>' attribute. <!-- begin-user-doc --> <!--
     * end-user-doc -->
     *
     * @return the value of the '<em>Is Enabled Expression</em>' attribute.
     * @model dataType="org.eclipse.sirius.components.view.InterpretedExpression"
     * @generated
     * @see #setIsEnabledExpression(String)
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_IsEnabledExpression()
     */
    String getIsEnabledExpression();

    /**
     * Sets the value of the
     * '{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getIsEnabledExpression <em>Is Enabled
     * Expression</em>}' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @param value
     *         the new value of the '<em>Is Enabled Expression</em>' attribute.
     * @generated
     * @see #getIsEnabledExpression()
     */
    void setIsEnabledExpression(String value);

    /**
     * Returns the value of the '<em><b>Border Style</b></em>' containment reference. <!-- begin-user-doc --> <!--
     * end-user-doc -->
     *
     * @return the value of the '<em>Border Style</em>' containment reference.
     * @model containment="true"
     * @generated
     * @see #setBorderStyle(ContainerBorderStyle)
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_BorderStyle()
     */
    ContainerBorderStyle getBorderStyle();

    /**
     * Sets the value of the '{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getBorderStyle
     * <em>Border Style</em>}' containment reference. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @param value
     *         the new value of the '<em>Border Style</em>' containment reference.
     * @generated
     * @see #getBorderStyle()
     */
    void setBorderStyle(ContainerBorderStyle value);

    /**
     * Returns the value of the '<em><b>Conditional Border Styles</b></em>' containment reference list. The list
     * contents are of type {@link org.eclipse.sirius.components.view.form.ConditionalContainerBorderStyle}. <!--
     * begin-user-doc --> <!-- end-user-doc -->
     *
     * @return the value of the '<em>Conditional Border Styles</em>' containment reference list.
     * @model containment="true"
     * @generated
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_ConditionalBorderStyles()
     */
    EList<ConditionalContainerBorderStyle> getConditionalBorderStyles();

    /**
     * Returns the value of the '<em><b>Flexbox Justify Content</b></em>' attribute. The literals are from the
     * enumeration {@link org.eclipse.sirius.components.view.form.JustifyContent}. <!-- begin-user-doc --> <!--
     * end-user-doc -->
     *
     * @return the value of the '<em>Flexbox Justify Content</em>' attribute.
     * @model
     * @generated
     * @see org.eclipse.sirius.components.view.form.JustifyContent
     * @see #setFlexboxJustifyContent(JustifyContent)
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_FlexboxJustifyContent()
     */
    JustifyContent getFlexboxJustifyContent();

    /**
     * Sets the value of the
     * '{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getFlexboxJustifyContent <em>Flexbox
     * Justify Content</em>}' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @param value
     *         the new value of the '<em>Flexbox Justify Content</em>' attribute.
     * @generated
     * @see org.eclipse.sirius.components.view.form.JustifyContent
     * @see #getFlexboxJustifyContent()
     */
    void setFlexboxJustifyContent(JustifyContent value);

    /**
     * Returns the value of the '<em><b>Flexbox Align Items</b></em>' attribute. The literals are from the enumeration
     * {@link org.eclipse.sirius.components.view.form.AlignItems}. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @return the value of the '<em>Flexbox Align Items</em>' attribute.
     * @model
     * @generated
     * @see org.eclipse.sirius.components.view.form.AlignItems
     * @see #setFlexboxAlignItems(AlignItems)
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_FlexboxAlignItems()
     */
    AlignItems getFlexboxAlignItems();

    /**
     * Sets the value of the
     * '{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getFlexboxAlignItems <em>Flexbox
     * Align Items</em>}' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @param value
     *         the new value of the '<em>Flexbox Align Items</em>' attribute.
     * @generated
     * @see org.eclipse.sirius.components.view.form.AlignItems
     * @see #getFlexboxAlignItems()
     */
    void setFlexboxAlignItems(AlignItems value);

    /**
     * Returns the value of the '<em><b>Margin</b></em>' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @return the value of the '<em>Margin</em>' attribute.
     * @model
     * @generated
     * @see #setMargin(String)
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_Margin()
     */
    String getMargin();

    /**
     * Sets the value of the '{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getMargin
     * <em>Margin</em>}' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @param value
     *         the new value of the '<em>Margin</em>' attribute.
     * @generated
     * @see #getMargin()
     */
    void setMargin(String value);

    /**
     * Returns the value of the '<em><b>Padding</b></em>' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @return the value of the '<em>Padding</em>' attribute.
     * @model
     * @generated
     * @see #setPadding(String)
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_Padding()
     */
    String getPadding();

    /**
     * Sets the value of the '{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getPadding
     * <em>Padding</em>}' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @param value
     *         the new value of the '<em>Padding</em>' attribute.
     * @generated
     * @see #getPadding()
     */
    void setPadding(String value);

    /**
     * Returns the value of the '<em><b>Gap</b></em>' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @return the value of the '<em>Gap</em>' attribute.
     * @model
     * @generated
     * @see #setGap(String)
     * @see org.eclipse.sirius.components.view.form.FormPackage#getFlexboxContainerDescription_Gap()
     */
    String getGap();

    /**
     * Sets the value of the '{@link org.eclipse.sirius.components.view.form.FlexboxContainerDescription#getGap
     * <em>Gap</em>}' attribute. <!-- begin-user-doc --> <!-- end-user-doc -->
     *
     * @param value
     *         the new value of the '<em>Gap</em>' attribute.
     * @generated
     * @see #getGap()
     */
    void setGap(String value);

} // FlexboxContainerDescription
