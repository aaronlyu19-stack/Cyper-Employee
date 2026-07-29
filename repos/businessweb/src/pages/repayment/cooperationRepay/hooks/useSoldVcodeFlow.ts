/**
 * 出让订单动码签约流程 Hook
 * REQ-34684
 *
 * 职责：管理发码→验码→提交的完整流程，包括倒计时状态
 */
import { useMemoizedFn } from '@shuhecomp/hooks';
import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { useEffect, useRef, useState } from 'react';

import { sendVcode, verifySoldVcode } from '@/pages/repayment/services';
import type { ISendVcodeData } from '@/pages/repayment/types';
import { composeParams } from '@/utils/composeParams';

import { ErrorMessages, VCODE_SCENE, VCODE_SUB_SCENE } from '../constants';
import { usePageTrack } from '../track/v1';
import { handleError } from '../utils';

interface UseSoldVcodeFlowParams {
  /** 分期订单号 */
  stageOrderNo: string;
  /** 验码成功后的回调（由调用方传入，如：继续提交还款） */
  onSuccess: () => Promise<void>;
}

export interface VcodeFlowState {
  /** 弹窗是否可见 */
  visible: boolean;
  /** 接口返回的明文手机号 */
  mobile: string;
  /** 错误信息 */
  errorMsg: string;
  /** 倒计时按钮文案（如 "60s" 或 "重新发送"） */
  countdownText: string;
  /** 是否可以点击重发 */
  canResend: boolean;
  /** 关闭弹窗 */
  handleCancel: () => void;
  /** 弹窗内提交验证码 */
  handleConfirm: (vcode: string) => void;
  /** 重发验证码 */
  handleResend: () => Promise<void>;
  /** 验证码输入变化 */
  handleVcodeChange: (value: string) => void;
}

export interface UseSoldVcodeFlowResult {
  /** 弹窗相关状态和回调，直接透传给 MobileVcodePopup */
  vcodeFlow: VcodeFlowState;
  /**
   * 发码判断
   * @param cardId 银行卡ID
   * @returns true=需要验码（弹窗已打开），false=无需验码，null=发码失败
   */
  handleSendVcode: (cardId: string) => Promise<boolean | null>;
}

const TOTAL_COUNTDOWN = 60;

export const useSoldVcodeFlow = (
  params: UseSoldVcodeFlowParams,
): UseSoldVcodeFlowResult => {
  const { stageOrderNo, onSuccess } = params;
  const { uid = '' } = composeParams();
  const { trackSendVcode, trackVerifyVcode } = usePageTrack();

  // 弹窗状态
  const [visible, setVisible] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');
  const [mobile, setMobile] = useState('');

  // 倒计时状态
  const [countdown, setCountdown] = useState(0);
  const countdownRef = useRef<NodeJS.Timeout | null>(null);

  // 发码返回的数据。验码要回传 seqNo，重发成功后也会刷新这里。
  const vcodeDataRef = useRef<ISendVcodeData | null>(null);

  // 弹窗内重发拿不到银行卡上下文，保留首次发码的 cardId 供重发复用。
  const currentCardIdRef = useRef('');

  // 防止用户快速连点造成并发请求。
  const resendLock = useRef(false);
  const verifyLock = useRef(false);

  // 派生状态
  const canResend = countdown === 0;
  const countdownText = countdown > 0 ? `${countdown}s` : '重新发送';

  /** 启动倒计时 */
  const startCountdown = useMemoizedFn(() => {
    if (countdownRef.current) {
      clearInterval(countdownRef.current);
    }
    setCountdown(TOTAL_COUNTDOWN - 1);
    countdownRef.current = setInterval(() => {
      setCountdown((t) => {
        if (t <= 1) {
          clearInterval(countdownRef.current!);
          countdownRef.current = null;
          return 0;
        }
        return t - 1;
      });
    }, 1000);
  });

  /** 停止倒计时 */
  const stopCountdown = useMemoizedFn(() => {
    if (countdownRef.current) {
      clearInterval(countdownRef.current);
      countdownRef.current = null;
    }
    setCountdown(0);
  });

  /** 释放验码锁 */
  const releaseVerifyLock = useMemoizedFn(() => {
    verifyLock.current = false;
  });

  /** 释放重发锁 */
  const releaseResendLock = useMemoizedFn(() => {
    resendLock.current = false;
  });

  useEffect(() => {
    return () => stopCountdown();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  /** 调用发码接口（内部复用） */
  const doSendVcode = useMemoizedFn(async (cardId: string) => {
    const resp = await sendVcode({
      scene: VCODE_SCENE,
      subScene: VCODE_SUB_SCENE,
      cardId,
    });

    const { code, data, message } = resp || {};
    if (code !== 0 || !data) {
      return {
        success: false,
        message: message || ErrorMessages.VCODE_SEND_FAILED,
      };
    }

    vcodeDataRef.current = data;
    setMobile(data.mobile || '');
    return { success: true, needVerifyCode: data.needVerifyCode };
  });

  /**
   * 发码判断：首次点击确认还款时调用
   * @returns true=需要验码，false=无需验码，null=发码失败
   */
  const handleSendVcode = useMemoizedFn(
    async (cardId: string): Promise<boolean | null> => {
      currentCardIdRef.current = cardId;

      try {
        Loading.show();
        const result = await doSendVcode(cardId);

        trackSendVcode({
          uid,
          time: Date.now(),
          orderNo: stageOrderNo,
          result: result.success ? 'success' : 'fail',
          needVerifyCode: result.needVerifyCode,
        });

        if (!result.success) {
          Toast.info(result.message!);
          return null;
        }

        if (!result.needVerifyCode) {
          return false;
        }

        if (!vcodeDataRef.current?.seqNo) {
          Toast.info(ErrorMessages.VCODE_SEND_FAILED);
          return null;
        }

        setErrorMsg('');
        startCountdown();
        setVisible(true);
        return true;
      } catch (error) {
        handleError(error, ErrorMessages.VCODE_SEND_FAILED);
        return null;
      } finally {
        Loading.hide();
      }
    },
  );

  /** 重发验证码 */
  const handleResend = useMemoizedFn(async () => {
    if (resendLock.current) return;

    const cardId = currentCardIdRef.current;
    if (!cardId) {
      setErrorMsg(ErrorMessages.VCODE_SEND_FAILED);
      return;
    }

    resendLock.current = true;

    try {
      Loading.show();
      const result = await doSendVcode(cardId);

      if (!result.success) {
        setErrorMsg(result.message!);
        return;
      }

      if (!result.needVerifyCode || !vcodeDataRef.current?.seqNo) {
        setErrorMsg(ErrorMessages.VCODE_SEND_FAILED);
        return;
      }

      setErrorMsg('');
      startCountdown();
    } catch (error) {
      setErrorMsg(ErrorMessages.VCODE_SEND_FAILED);
    } finally {
      Loading.hide();
      releaseResendLock();
    }
  });

  /** 弹窗内提交验证码 */
  const handleConfirm = useMemoizedFn(async (vcode: string) => {
    if (!vcode || vcode.length < 4) {
      setErrorMsg(ErrorMessages.VCODE_TOO_SHORT);
      return;
    }

    if (verifyLock.current) return;
    verifyLock.current = true;

    try {
      Loading.show();
      const seqNo = vcodeDataRef.current?.seqNo || '';
      const resp = await verifySoldVcode({ vcode, seqNo });

      const { code, message } = resp || {};

      trackVerifyVcode({
        uid,
        time: Date.now(),
        orderNo: stageOrderNo,
        result: code === 0 ? 'success' : 'fail',
      });

      if (code === 0) {
        setVisible(false);
        setErrorMsg('');
        await onSuccess();
      } else {
        setErrorMsg(message || ErrorMessages.VCODE_VERIFY_FAILED);
      }
    } catch (error: any) {
      setErrorMsg(error?.message || ErrorMessages.VCODE_VERIFY_FAILED);
    } finally {
      Loading.hide();
      releaseVerifyLock();
    }
  });

  /** 关闭弹窗（清 interval 但不重置 countdown 值，避免动画期间文案跳变） */
  const handleCancel = useMemoizedFn(() => {
    setVisible(false);
    setErrorMsg('');
    if (countdownRef.current) {
      clearInterval(countdownRef.current);
      countdownRef.current = null;
    }
  });

  /** 验证码输入变化时清除错误信息 */
  const handleVcodeChange = useMemoizedFn((value: string) => {
    if (value && errorMsg) {
      setErrorMsg('');
    }
  });

  return {
    vcodeFlow: {
      visible,
      mobile,
      errorMsg,
      countdownText,
      canResend,
      handleCancel,
      handleConfirm,
      handleResend,
      handleVcodeChange,
    },
    handleSendVcode,
  };
};
