/**
 * @title: plan
 * @date 20210325
 * @description: 根据类型 渲染对应的业务组件
 *
 */
import loadable from '@loadable/component';
import React from 'react';

import { COMPONENT_TYPE, EVENT_KEY } from '@/pages/dcp/dcphome/constants/index';

const { COMPONENT_TYPE_KEYS, FIXED_COMPONENT_TYPE_KEYS } = COMPONENT_TYPE;
const Banner = loadable(() => import('./Banner'));
const FinancialCard = loadable(() => import('./FinancialCard'));
const ShortcutEntry = loadable(() => import('./ShortcutEntry'));
const SpaceLine = loadable(() => import('./SpaceLine'));
const TitleBar = loadable(() => import('./TitleBar'));
const Images = loadable(() => import('@/components/Images'));
const PopUpV2 = loadable(() => import('@/components/PopupV2'));

const imageExposureEventKey = EVENT_KEY.IMAGE_EXPOSURE;
const financialCardExposureEventKey = '';
const bannerExposureEventKey = EVENT_KEY.BANNER_EXPOSURE;

const PLAN = {
  [COMPONENT_TYPE_KEYS.IMAGE]: {
    callback: (data, jumpAndTrack, pageData) => (
      <Images
        domId={`img-adaptive-component-${data?.componentOrder}`}
        exposureParams={{
          label: data.label,
          pageData,
          eventParams: {
            contCode: data?.componentOrder,
            componentType: data?.componentType,
          },
          eventKey: imageExposureEventKey,
        }}
        dataSource={data}
        jumpAndTrack={jumpAndTrack}
      />
    ),
  },
  [COMPONENT_TYPE_KEYS.FINANCIAL_CARD_V2]: {
    callback: (data, jumpAndTrack, pageData) => (
      <FinancialCard
        domId={`financial-card-component-${data?.componentOrder}`}
        exposureParams={{
          label: '金融卡片',
          pageData,
          eventKey: financialCardExposureEventKey,
        }}
        dataSource={data}
        jumpAndTrack={jumpAndTrack}
      />
    ),
  },
  [COMPONENT_TYPE_KEYS.SHORTCUT_ENTRY]: {
    callback: (data, jumpAndTrack) => (
      <ShortcutEntry dataSource={data} jumpAndTrack={jumpAndTrack} />
    ),
  },
  [COMPONENT_TYPE_KEYS.BANNER]: {
    callback: (data, jumpAndTrack, pageData) => (
      <Banner
        domId={`banner-component-${data?.componentOrder}`}
        exposureParams={{
          label: data.label,
          pageData,
          eventParams: {
            contCode: data?.componentOrder,
            componentType: data?.componentType,
          },
          eventKey: bannerExposureEventKey,
        }}
        dataSource={data}
        jumpAndTrack={jumpAndTrack}
      />
    ),
  },
  [COMPONENT_TYPE_KEYS.SPACE_LINE]: {
    callback: (data, jumpAndTrack) => (
      <SpaceLine dataSource={data} jumpAndTrack={jumpAndTrack} />
    ),
  },
  [COMPONENT_TYPE_KEYS.TITLE_BAR]: {
    callback: (data, jumpAndTrack, pageData, renderTitleBar) => (
      <TitleBar
        dataSource={data}
        jumpAndTrack={jumpAndTrack}
        renderTitleBar={renderTitleBar}
      />
    ),
  },
  [FIXED_COMPONENT_TYPE_KEYS.POPUP_V2]: {
    callback: (data, jumpAndTrack) => (
      <PopUpV2 dataSource={data} jumpAndTrack={jumpAndTrack} />
    ),
  },
};

export default PLAN;
