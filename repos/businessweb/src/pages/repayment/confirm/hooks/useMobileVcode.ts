import { useMemoizedFn } from '@shuhecomp/hooks';
import { useRef, useState } from 'react';

import { RepayVcodeV2Ref } from '../components/RepayVcodeV2';

interface UseMobileVcodeOptions {
  /** 验证码变化回调 */
  onVcodeChange?: (value: string) => void;
}

interface UseMobileVcodeReturn {
  /** 弹窗显示状态 */
  visible: boolean;
  /** 验证码输入值 */
  vcodeValue: string;
  /** 验证码错误信息 */
  vcodeErrorMsg: string;
  /** 验证码组件 ref */
  vcodeRef: React.RefObject<RepayVcodeV2Ref>;
  /** 显示弹窗 */
  showPopup: () => void;
  /** 隐藏弹窗 */
  hidePopup: () => void;
  /** 设置验证码值 */
  setVcodeValue: (value: string) => void;
  /** 设置错误信息 */
  setVcodeErrorMsg: (msg: string) => void;
  /** 清空验证码 */
  clearVcode: () => void;
  /** 重置状态 */
  reset: () => void;
}

/**
 * 手机验证码弹窗逻辑 Hook
 * 负责控制弹窗显示/隐藏和验证码数据收集
 */
export const useMobileVcode = (
  options: UseMobileVcodeOptions = {},
): UseMobileVcodeReturn => {
  const { onVcodeChange } = options;

  // 弹窗显示状态
  const [visible, setVisible] = useState(false);
  // 验证码输入值
  const [vcodeValue, setVcodeValue] = useState('');
  // 验证码错误信息
  const [vcodeErrorMsg, setVcodeErrorMsg] = useState('');
  // 验证码组件 ref
  const vcodeRef = useRef<RepayVcodeV2Ref>(null);

  // 显示弹窗
  const showPopup = useMemoizedFn(() => {
    setVisible(true);
  });

  // 隐藏弹窗
  const hidePopup = useMemoizedFn(() => {
    setVisible(false);
  });

  // 设置验证码值
  const handleSetVcodeValue = useMemoizedFn((value: string) => {
    setVcodeValue(value);
    // 输入验证码时,如果有错误信息则清除
    setVcodeErrorMsg((prevError) => (value && prevError ? '' : prevError));
    onVcodeChange?.(value);
  });

  // 清空验证码
  const clearVcode = useMemoizedFn(() => {
    setVcodeValue('');
    setVcodeErrorMsg('');
    vcodeRef.current?.setInputValue?.('');
  });

  // 重置状态
  const reset = useMemoizedFn(() => {
    setVisible(false);
    setVcodeValue('');
    setVcodeErrorMsg('');
    vcodeRef.current?.setInputValue?.('');
  });

  return {
    visible,
    vcodeValue,
    vcodeErrorMsg,
    vcodeRef,
    showPopup,
    hidePopup,
    setVcodeValue: handleSetVcodeValue,
    setVcodeErrorMsg,
    clearVcode,
    reset,
  };
};
