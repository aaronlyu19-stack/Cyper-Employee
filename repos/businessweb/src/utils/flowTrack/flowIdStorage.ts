import { composeParams } from '../composeParams';
import { isDev } from '../env';
import { TRACK_FIELD } from './constants';

let currentFlowId: string | undefined;

/** 保存 flowId 到内存 */
export const saveFlowId = (flowId: string): void => {
  currentFlowId = flowId;

  if (isDev) {
    console.log('[flowIdStorage] 保存 flowId:', flowId);
  }
};

/** 从内存获取 flowId */
export const getFlowId = (): string | undefined => {
  return currentFlowId;
};

/** 从内存移除 flowId */
export const removeFlowId = (): void => {
  currentFlowId = undefined;

  if (isDev) {
    console.log('[flowIdStorage] 清除 flowId');
  }
};

/** 从 URL 参数中获取 flowId */
export const getFlowIdFromUrl = (): string | undefined => {
  try {
    const params = composeParams();
    return params?.[TRACK_FIELD.FLOW_ID] || undefined;
  } catch (error) {
    console.error('[flowIdStorage] getFlowIdFromUrl 失败:', error);
    return undefined;
  }
};

/**
 * 智能获取 flowId
 * 优先级：URL 参数 > 内存
 * 如果 URL 中有 flowId，会自动同步到内存
 */
export const getFlowIdSmart = (): string | undefined => {
  const flowIdFromUrl = getFlowIdFromUrl();
  if (flowIdFromUrl) {
    // 同步到内存
    if (flowIdFromUrl !== currentFlowId) {
      saveFlowId(flowIdFromUrl);
    }
    return flowIdFromUrl;
  }

  return getFlowId();
};
