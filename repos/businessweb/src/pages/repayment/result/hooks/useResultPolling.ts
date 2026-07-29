import { useMemoizedFn } from '@shuhecomp/hooks';
import { Toast } from '@shuhecomp/polyfill-js';
import { useEffect, useRef, useState } from 'react';

import { REPAY_RESULT } from '../../contant';
import { getSoldRepayResult } from '../../services';
import type { IRepayStatus } from '../constants';
import { REPAY_STATUS } from '../constants';
import type { IButtonInfo, ISoldRepayResultData } from '../types';
import type {
  ICooperationResultDataSource,
  ICooperationSuccessInfo,
  IResetResultInfo,
  IResultObj,
  IStatusHandlerContext,
  IStatusHandlerResult,
} from './types';

// ─── 状态处理器 Map ───────────────────────────────────────────

type StatusHandler = (
  resultStatus: IRepayStatus,
  ctx: IStatusHandlerContext,
) => IStatusHandlerResult | null;

const handleSuccess: StatusHandler = (resultStatus, ctx) => ({
  resultInfo: { status: resultStatus, describe: ctx.cachedData.describe },
  buttons: ctx.cachedData.buttonInfo || [],
  successInfo: {
    repayResultSuccessInfo: ctx.cachedData.repayResultInfo,
    isSuccess: true,
  },
  terminal: true,
});

const handleFailed: StatusHandler = (resultStatus, ctx) => ({
  resultInfo: { status: resultStatus, describe: ctx.cachedData.describe },
  buttons: ctx.cachedData.buttonInfo || [],
  terminal: true,
});

const handlePaying: StatusHandler = (resultStatus, ctx) => {
  // 倒计时未结束，继续轮询
  if (!ctx.countdown || ctx.countdown > 1 || !ctx.isHandling) return null;
  // 倒计时已到底且仍在 handling，展示当前状态
  return {
    resultInfo: {
      status: ctx.cachedData.status || resultStatus,
      describe: ctx.cachedData.describe,
    },
    buttons: ctx.cachedData.buttonInfo || [],
    terminal: false,
  };
};

const STATUS_HANDLERS: Record<IRepayStatus, StatusHandler> = {
  [REPAY_STATUS.REPAY_SUCCESS]: handleSuccess,
  [REPAY_STATUS.REPAY_FAILED]: handleFailed,
  [REPAY_STATUS.REPAY_PAYING]: handlePaying,
};

// ─── Hook 参数与返回值 ───────────────────────────────────────

interface UseResultPollingParams {
  cachedData: ICooperationResultDataSource;
  repayLogId: string;
  countdown: number | null;
}

interface UseResultPollingResult {
  handling: boolean;
  changeHandling: (isHanding?: boolean) => void;
  loop: boolean;
  btnsBox: IButtonInfo[];
  resultObj: IResultObj;
  resetResultInfo: IResetResultInfo;
  successInfo: ICooperationSuccessInfo;
}

// ─── useResultPolling ────────────────────────────────────────

export const useResultPolling = (
  params: UseResultPollingParams,
): UseResultPollingResult => {
  const { cachedData, repayLogId, countdown } = params;

  const terminalRef = useRef(false);
  const handlingRef = useRef(true);
  const mountedRef = useRef(true);
  const [successInfo, setSuccessInfo] = useState<ICooperationSuccessInfo>({});
  const [handling, setHandling] = useState(true);
  const [btnsBox, setBtnsBox] = useState<IButtonInfo[]>([]);
  const [loop, setLoop] = useState(true);
  const [resetResultInfo, setResetResultInfo] = useState<IResetResultInfo>({
    status: REPAY_STATUS.REPAY_PAYING,
    describe: '',
  });
  const [resultObj, setResultObj] = useState<IResultObj>(
    REPAY_RESULT[REPAY_STATUS.REPAY_PAYING] || {},
  );

  // 同步 handling 到 ref，避免闭包陷阱
  useEffect(() => {
    handlingRef.current = handling;
  }, [handling]);

  // 卸载标记
  useEffect(() => {
    return () => {
      mountedRef.current = false;
    };
  }, []);

  const changeHandling = useMemoizedFn((isHanding = false) => {
    // isHanding为false时，则倒计时面板消失，为了衔接还款结果状态的icon的动画效果，需要延迟1秒钟消失面板
    const time = isHanding ? 0 : 1000;
    setTimeout(() => {
      if (mountedRef.current) {
        setHandling(isHanding);
      }
    }, time);
  });

  /** 应用状态处理结果到 UI 状态 */
  const applyResult = useMemoizedFn(
    (resultStatus: IRepayStatus, handlerResult: IStatusHandlerResult) => {
      setBtnsBox(handlerResult.buttons);
      setResultObj(REPAY_RESULT[resultStatus] || {});
      setResetResultInfo(handlerResult.resultInfo);
      if (handlerResult.successInfo) {
        setSuccessInfo(handlerResult.successInfo);
      }
      changeHandling(false);
      setLoop(false);
    },
  );

  const pollRepayResult = useMemoizedFn(
    (data: ICooperationResultDataSource, cur: number | null) => {
      if (!cur) return;
      getSoldRepayResult({ repayLogId })
        .then(({ data: res }: { data: ISoldRepayResultData }) => {
          if (!mountedRef.current) return;
          // 已有终态结果，丢弃过期的并发响应
          if (terminalRef.current) return;

          const { status: resultStatus } = res;
          const handler = STATUS_HANDLERS[resultStatus];
          if (!handler) return;

          const handlerResult = handler(resultStatus, {
            cachedData: data,
            countdown: cur,
            isHandling: handlingRef.current,
          });

          if (!handlerResult) return;

          if (handlerResult.terminal) {
            terminalRef.current = true;
          }
          applyResult(resultStatus, handlerResult);
        })
        .catch(({ message }: { message?: string }) => {
          if (!mountedRef.current) return;
          Toast.info(message || '系统异常，请稍后再试');
          changeHandling(false);
        });
    },
  );

  useEffect(() => {
    if (!terminalRef.current && loop) {
      pollRepayResult(cachedData, countdown);
    }
  }, [cachedData, countdown, loop]);

  return {
    handling,
    changeHandling,
    loop,
    btnsBox,
    resultObj,
    resetResultInfo,
    successInfo,
  };
};
