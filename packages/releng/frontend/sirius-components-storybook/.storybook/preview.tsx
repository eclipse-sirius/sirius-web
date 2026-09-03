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
import { theme } from '@eclipse-sirius/sirius-components-core';
import CssBaseline from '@mui/material/CssBaseline';
import { ThemeProvider } from '@mui/material/styles';
import { Preview } from '@storybook/react-vite';
import i18next from 'i18next';
import { I18nextProvider, initReactI18next } from 'react-i18next';
import coreEn from '../../../../core/backend/sirius-components-collaborative/src/main/resources/i18n/en/sirius-components-core.json';
import coreFr from '../../../../core/backend/sirius-components-collaborative/src/main/resources/i18n/fr/sirius-components-core.json';

const i18n = i18next.createInstance();
i18n.use(initReactI18next).init({
  lng: 'en',
  fallbackLng: 'en',
  initAsync: false,
  resources: {
    en: {
      'sirius-components-core': coreEn,
    },
    fr: {
      'sirius-components-core': coreFr,
    },
  },
});

const preview: Preview = {
  decorators: [
    (Story) => {
      return (
        <I18nextProvider i18n={i18n}>
          <ThemeProvider theme={theme}>
            <CssBaseline />
            <Story />
          </ThemeProvider>
        </I18nextProvider>
      );
    },
  ],
};

export default preview;
