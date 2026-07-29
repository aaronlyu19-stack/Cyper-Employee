import { useMemoizedFn } from '@shuhecomp/hooks';
import { Loading, Toast } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import { useMemo, useRef, useState } from 'react';

import { closeRepayOrder, submitRepay, verifyRepayVcode } from '../../services';
import { RepayConfirmDataSource, RepaySubmitResult } from './types';
import { useMobileVcode } from './useMobileVcode';
import { useVcodeCountdown } from './useVcodeCountdown';

const CLOSE_ORDER_REASON = {
  USER_CANCEL: 'USER_CANCEL',
  TIMEOUT: 'TIMEOUT',
} as const;

interface UseRepayVcodeFlowOptions {
  repayCheckSubmitData: RepayConfirmDataSource;
  onGoResultPage: (data: RepaySubmitResult) => void;
}

/**
 * 还款增验动码完整流程 Hook
 * 封装了提交还款 → 增验动码 → 验证结果 → 挽留弹窗的完整链路
 */
export const useRepayVcodeFlow = (options: UseRepayVcodeFlowOptions) => {
  const { repayCheckSubmitData, onGoResultPage } = options;
  const { repayToken } = repayCheckSubmitData;

  // 验证码控制器
  const vcodeController = useMobileVcode();

  // 保存还款提交结果
  const submitResultRef = useRef<RepaySubmitResult>({});

  // 挽留弹窗显示状态
  const [showRetainModal, setShowRetainModal] = useState(false);

  // 防重复提交标记
  const isSubmittingRef = useRef(false);
  const isVerifyingRef = useRef(false);

  /**
   * 统一的关单并退出方法
   * useMemoizedFn 保证引用稳定，总能访问最新的 repayToken
   */
  const closeOrderAndExit = useMemoizedFn(
    ({
      message,
      duration = 3000,
      callback,
      cancelReason = CLOSE_ORDER_REASON.TIMEOUT,
    }) => {
      Toast.info(message, null, duration, () => {
        closeRepayOrder({
          repayToken,
          repayApplyNo: submitResultRef.current.repayApplyNo,
          cancelReason,
        }).finally(() => {
          ShuheAPI.popWindow();
          callback?.();
        });
      });
    },
  );

  /**
   * 倒计时完成处理
   */
  const handleCountdownComplete = useMemoizedFn(() => {
    closeOrderAndExit({
      message: '验证码过期，请等待资金方处理完成后重新发起还款',
    });
  });

  // 倒计时管理
  const { destroy: destroyCountdown } = useVcodeCountdown({
    isActive: vcodeController.visible,
    onComplete: handleCountdownComplete,
    duration: submitResultRef.current.postVcodeTimeout,
  });

  /**
   * 提交还款（带增验逻辑）
   */
  const submitWithVcode = useMemoizedFn(async (params: any) => {
    // 防重复提交
    if (isSubmittingRef.current) {
      console.warn('还款正在提交中，请勿重复操作');
      return { needVerify: false, data: null, isRepeated: true };
    }

    try {
      isSubmittingRef.current = true;

      // 停止已有的倒计时
      destroyCountdown();

      const resp = await submitRepay(params);
      const { data = {} } = resp || {};
      const { needPostVcode: needVerify } = data;

      // 保存提交结果
      submitResultRef.current = data;

      // 如果需要增验动码,弹出验证码输入框
      if (needVerify) {
        // vcodeController.showPopup();
        return { needVerify: true, data };
      }
      return { needVerify: false, data };
    } finally {
      // 确保标记被重置
      isSubmittingRef.current = false;
    }
  });

  /**
   * 处理验证失败
   */
  const handleVerifyFailed = useMemoizedFn(() => {
    Toast.info(
      '资金方验证失败，请等待资金方处理完成后重新发起还款',
      null,
      3000,
      () => {
        ShuheAPI.popWindow();
      },
    );
  });

  /**
   * 验证动码
   */
  const verifyVcode = useMemoizedFn(async (): Promise<boolean> => {
    // 防重复提交
    if (isVerifyingRef.current) {
      console.warn('验证码正在验证中，请勿重复操作');
      return false;
    }

    if (vcodeController.vcodeValue.length < 4) {
      vcodeController.setVcodeErrorMsg('验证码不能少于4个字符');
      return false;
    }

    try {
      isVerifyingRef.current = true;
      Loading.show();

      // 停止已有的倒计时
      destroyCountdown();

      const { data: verifyResult } = await verifyRepayVcode({
        repayApplyNo: submitResultRef.current.repayApplyNo,
        repayToken,
        vCode: vcodeController.vcodeValue,
      });

      // 增验校验成功，跳转结果页
      if (verifyResult?.status === 'SUCCESS') {
        onGoResultPage(submitResultRef.current);
        return true;
      } else {
        // 增验校验失败，toast提示并关单
        handleVerifyFailed();
        return false;
      }
    } catch (error) {
      handleVerifyFailed();
      return false;
    } finally {
      Loading.hide();
      // 确保标记被重置
      isVerifyingRef.current = false;
    }
  });

  /**
   * 处理取消（显示挽留弹窗）
   */
  const handleCancel = useMemoizedFn(() => {
    setShowRetainModal(true);
  });

  /**
   * 确认取消还款
   */
  const confirmCancel = useMemoizedFn(() => {
    setShowRetainModal(false);
    closeOrderAndExit({
      message: '已取消本次还款',
      cancelReason: CLOSE_ORDER_REASON.USER_CANCEL,
      callback: () => {
        vcodeController.hidePopup();
        vcodeController.reset();
      },
    });
    destroyCountdown();
  });

  /**
   * 继续还款
   */
  const continueRepay = useMemoizedFn(() => {
    setShowRetainModal(false);
  });

  // 挽留弹窗配置
  const retainModalConfig = useMemo(
    () => ({
      title: '温馨提示',
      content: '您将取消本次还款，取消后需等待资金方处理完成后再次发起还款',
      buttons: [
        {
          name: '确认取消',
          type: 'default' as const,
          onClick: confirmCancel,
        },
        {
          name: '继续还款',
          type: 'primary' as const,
          onClick: continueRepay,
        },
      ],
    }),
    [confirmCancel, continueRepay],
  );

  return {
    vcodeController,
    showRetainModal,
    retainModalConfig,
    submitWithVcode,
    verifyVcode,
    handleCancel,
    maskMobile: submitResultRef.current.maskedMobile,
  };
};
