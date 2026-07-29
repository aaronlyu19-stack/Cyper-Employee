/**
 * 验证码输入内容组件（受控）
 * 纯展示组件，倒计时和发码逻辑由外层 Hook 管理
 */
import { useMemoizedFn } from '@shuhecomp/hooks';
import { splitVcode } from '@shuhejs/utils';
import { useEffect, useRef, useState } from 'react';

import styles from './index.less';

export interface VcodeContentProps {
  /** 手机号 */
  mobile?: string;
  /** 错误信息 */
  errorMsg?: string;
  /** 倒计时按钮文案（如 "60s" 或 "重新发送"） */
  countdownText?: string;
  /** 是否可以点击重发 */
  canResend?: boolean;
  /** 重发验证码回调 */
  onResend?: () => void;
  /** 提交回调 */
  onSubmit: (vcode: string) => void;
  /** 验证码变化回调 */
  onVcodeChange?: (vcode: string) => void;
  /** 是否显示更换手机号入口 */
  showChangeMobile?: boolean;
  /** 更换手机号回调 */
  onChangeMobile?: () => void;
}

export const VcodeContent = (props: VcodeContentProps) => {
  const {
    mobile = '',
    errorMsg = '',
    countdownText = '重新发送',
    canResend = true,
    onResend,
    onSubmit,
    onVcodeChange,
    showChangeMobile = false,
    onChangeMobile,
  } = props;

  const [inputValue, setInputValue] = useState('');
  const inputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    onVcodeChange?.(inputValue);
  }, [inputValue, onVcodeChange]);

  // 挂载时自动聚焦
  useEffect(() => {
    inputRef.current?.focus();
  }, []);

  const onInputChange = useMemoizedFn(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      setInputValue(splitVcode(e.target.value.replace(/[^\d]/g, '')));
    },
  );

  const clearInput = useMemoizedFn(() => {
    setInputValue('');
  });

  return (
    <div className={styles.cooperationRepayVcodeContent}>
      {/* 第一行：发送提示和重发按钮 */}
      <div className={styles.cooperationRepayVcodeContentLine1}>
        <div>已发送验证码至 {mobile}</div>
        <div
          className={`${styles.cooperationRepayVcodeContentLine1Btn} ${
            canResend ? styles.notSend : styles.hasSend
          }`}
          onClick={canResend ? onResend : undefined}
        >
          {countdownText}
        </div>
      </div>

      {/* 第二行：输入框和提交按钮 */}
      <div className={styles.cooperationRepayVcodeContentLine2}>
        <input
          value={inputValue}
          onChange={onInputChange}
          className={`${styles.cooperationRepayVcodeContentLine2Input} rr-mask`}
          type="tel"
          ref={inputRef}
          maxLength={16}
          placeholder="请输入验证码"
        />
        {inputValue.length > 0 && (
          <div
            className={styles.cooperationRepayVcodeContentLine2Clearicon}
            onTouchStart={clearInput}
            onMouseDown={clearInput}
          >
            <div className={styles.clearIcon} />
          </div>
        )}
        <div
          className={styles.cooperationRepayVcodeContentLine2Btn}
          onClick={() => onSubmit(inputValue)}
        >
          提交
        </div>
      </div>

      {/* 第三行：分隔线 */}
      <div className={styles.cooperationRepayVcodeContentLine3} />

      {/* 第四行：错误信息和更换手机号 */}
      <div className={styles.cooperationRepayVcodeContentLine4}>
        <div
          className={styles.cooperationRepayVcodeContentLine4Errormsg}
          style={{ visibility: errorMsg ? 'visible' : 'hidden' }}
        >
          {errorMsg || '\u00A0'}
        </div>
        {showChangeMobile && (
          <div
            className={styles.cooperationRepayVcodeContentLine4ChangeMobile}
            onClick={onChangeMobile}
          >
            更换手机号
          </div>
        )}
      </div>
    </div>
  );
};
