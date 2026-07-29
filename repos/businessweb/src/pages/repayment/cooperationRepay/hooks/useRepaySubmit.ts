/**
 * 还款提交逻辑 Hook
 * REQ-34684: 新增动码签约流程
 */
import { useMemoizedFn } from '@shuhecomp/hooks';
import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';
import { useRef, useState } from 'react';

import { setMemory, submitSoldRepay } from '@/pages/repayment/services';
import type { ISoldCardItem } from '@/pages/repayment/types';
import { composeParams } from '@/utils/composeParams';
import { isDev } from '@/utils/env';

import { AmountLimit, ErrorMessages } from '../constants';
import { usePageTrack } from '../track/v1';
import type { IInitData } from '../types';
import { formatAmount, handleError } from '../utils';
import { type VcodeFlowState, useSoldVcodeFlow } from './useSoldVcodeFlow';

interface UseRepaySubmitParams {
  stageOrderNo: string;
}

interface UseRepaySubmitResult {
  /** 是否正在提交 */
  submitting: boolean;
  /** 提交前校验 */
  validateBeforeSubmit: (
    amountValid: boolean,
    repayAmount: number,
    maxAmount: number,
    selectedCard: ISoldCardItem | null,
    minAmount?: number,
  ) => boolean;
  /** 确认还款（含动码验证流程） */
  onConfirmRepay: (
    initData: IInitData,
    repayAmount: number,
    selectedCard: ISoldCardItem,
  ) => Promise<void>;
  /** 验码流程状态，透传给 MobileVcodePopup */
  vcodeFlow: VcodeFlowState;
}

/**
 * 还款提交逻辑Hook
 * 负责发码判断、验码、还款提交，提交成功后 setMemo 存储结果并跳转结果页
 */
export const useRepaySubmit = (
  params: UseRepaySubmitParams,
): UseRepaySubmitResult => {
  const { stageOrderNo } = params;
  const { uid = '' } = composeParams();
  const { trackDeduct } = usePageTrack();
  const [submitting, setSubmitting] = useState<boolean>(false);
  const submitLock = useRef<boolean>(false);

  // 暂存提交参数，验码成功后使用
  const pendingSubmitRef = useRef<{
    initData: IInitData;
    repayAmount: number;
    selectedCard: ISoldCardItem;
  } | null>(null);

  const jumpToResultPage = useMemoizedFn((saveData: any) => {
    const dataJsonStr = JSON.stringify(saveData);

    const setMemorySuccess = ({ data: saveResult = { key: '' } }) => {
      const { key: resultKey } = saveResult;
      if (!resultKey) {
        Toast.info(ErrorMessages.SUBMIT_FAILED);
        return;
      }

      const resultPagePath = `${isDev ? '' : '/businessweb'}/repayment-result`;
      const { mockScenario } = composeParams();

      const jumpUrlParams = {
        pageId: 'repayment_result',
        surveyPageId: 'repayment_result',
        resultKey,
        fromCooperationRepay: 1,
        mockScenario: isDev ? mockScenario : undefined,
      };

      const { url: resultUrl } = parseUrl(
        `${window.origin}${resultPagePath}`,
        jumpUrlParams,
      );

      device.isInApp
        ? ShuheAPI.openUrl(resultUrl, null, {
            dismissSelf: true,
          })
        : ShuheAPI.openUrl(resultUrl, null, {
            replace: true,
          });
    };

    const setMemoryError = (err: any) => {
      console.warn('setMemory failed:', err);
      Toast.info(ErrorMessages.SUBMIT_FAILED);
    };

    return setMemory({ key: dataJsonStr }).then(
      setMemorySuccess,
      setMemoryError,
    );
  });

  /** 释放提交锁 */
  const releaseSubmitLock = useMemoizedFn(() => {
    setSubmitting(false);
    submitLock.current = false;
  });

  /** 执行提交还款 */
  const doSubmit = useMemoizedFn(
    async (
      initData: IInitData,
      repayAmount: number,
      selectedCard: ISoldCardItem,
    ) => {
      try {
        Loading.show();
        const { data: submitRes } = await submitSoldRepay({
          stageOrderNo,
          repayAmount,
          cardId: selectedCard.cardId,
          soldToCode: initData.soldToCode,
          maxRepayAmount: initData.maxRepayAmount,
        });

        trackDeduct({
          uid,
          time: Date.now(),
          orderNo: stageOrderNo,
          amount: repayAmount,
          result: submitRes ? 'success' : 'fail',
        });

        if (submitRes) {
          await jumpToResultPage(submitRes);
        } else {
          Toast.info(ErrorMessages.SUBMIT_FAILED);
        }
      } catch (error) {
        handleError(error, ErrorMessages.SUBMIT_FAILED);
      } finally {
        Loading.hide();
        releaseSubmitLock();
      }
    },
  );

  /** 验码成功后继续提交 */
  const handleVcodeSuccess = useMemoizedFn(async () => {
    const pending = pendingSubmitRef.current;
    if (!pending) return;

    if (submitLock.current) return;
    submitLock.current = true;
    setSubmitting(true);

    await doSubmit(pending.initData, pending.repayAmount, pending.selectedCard);
  });

  // 验码流程 Hook
  const { vcodeFlow, handleSendVcode } = useSoldVcodeFlow({
    stageOrderNo,
    onSuccess: handleVcodeSuccess,
  });

  /** 提交前校验 */
  const validateBeforeSubmit = (
    amountValid: boolean,
    repayAmount: number,
    maxAmount: number,
    selectedCard: ISoldCardItem | null,
    minAmount: number = AmountLimit.MIN,
  ): boolean => {
    if (!repayAmount || repayAmount <= 0) {
      Toast.info(ErrorMessages.AMOUNT_EMPTY);
      return false;
    }
    if (repayAmount < minAmount) {
      Toast.info(ErrorMessages.AMOUNT_TOO_LOW);
      return false;
    }
    if (repayAmount > maxAmount) {
      Toast.info(
        ErrorMessages.AMOUNT_TOO_HIGH.replace(
          '{maxAmount}',
          formatAmount(maxAmount),
        ),
      );
      return false;
    }
    if (!amountValid) {
      Toast.info(ErrorMessages.AMOUNT_INVALID);
      return false;
    }
    if (!selectedCard) {
      Toast.info(ErrorMessages.NO_CARD);
      return false;
    }
    if (selectedCard.available !== true) {
      Toast.info(ErrorMessages.CARD_LIMIT_EXCEED);
      return false;
    }
    return true;
  };

  /**
   * 确认还款（含动码验证流程）
   * 1. 调发码接口判断是否需要验码
   * 2. 无需验码 → 直接提交
   * 3. 需要验码 → 弹窗（后续由 handleConfirm → onSuccess 继续提交）
   */
  const onConfirmRepay = useMemoizedFn(
    async (
      initData: IInitData,
      repayAmount: number,
      selectedCard: ISoldCardItem,
    ) => {
      if (submitLock.current) return;
      submitLock.current = true;
      setSubmitting(true);

      // 暂存提交参数
      pendingSubmitRef.current = { initData, repayAmount, selectedCard };

      // 发码判断（直接传 cardId）
      const needVerify = await handleSendVcode(selectedCard.cardId);

      if (needVerify === null) {
        releaseSubmitLock();
        return;
      }

      if (needVerify === true) {
        releaseSubmitLock();
        return;
      }

      // 无需验码，直接提交
      await doSubmit(initData, repayAmount, selectedCard);
    },
  );

  return {
    submitting,
    validateBeforeSubmit,
    onConfirmRepay,
    vcodeFlow,
  };
};
