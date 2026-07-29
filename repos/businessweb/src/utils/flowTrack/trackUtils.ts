import ShuheAPI from '@shuhejs/shuheapi';

import { isDev } from '../env';
import { EVENT_TYPE, TRACK_FIELD } from './constants';
import { getFlowIdSmart } from './flowIdStorage';

export interface TrackParams {
  [key: string]: any;
}

/**
 * 埋点上报，自动注入 flowId
 * 如果获取不到 flowId 会打印警告并跳过上报
 */
export const flowTrack = (params: TrackParams) => {
  const flowId = getFlowIdSmart();

  if (!flowId) {
    console.warn('[flowTrack] 获取 flowId 失败');
    return;
  }

  const fullParams = {
    ...params,
    [TRACK_FIELD.FLOW_ID]: flowId,
  };

  if (isDev) {
    console.group('[flowTrack] 打印埋点参数');
    console.log('flowId:', flowId);
    console.log('埋点参数:', fullParams);
    console.groupEnd();
  }

  ShuheAPI.track({
    eventType: EVENT_TYPE.CLICK,
    ...fullParams,
  });
};
