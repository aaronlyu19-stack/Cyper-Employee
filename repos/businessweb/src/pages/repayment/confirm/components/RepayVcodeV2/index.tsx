import { splitVcode } from '@shuhejs/utils';
import React, {
  forwardRef,
  useEffect,
  useImperativeHandle,
  useRef,
  useState,
} from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';

import { REPAY_CONFIRM_POINT } from '../../../buriedPoint';
import { CLEAR_ICON } from '../../../img';
import { bizTrack } from '../../../util';
import styles from './index.less';

interface RepayVcodeV2Props {
  /** 手机号 */
  mobile: string;
  /** 验证码变化回调 */
  onVcodeChange: (value: string) => void;
  /** 提交回调 */
  onSubmit: () => void;
  /** 错误信息 */
  errorMsg?: string;
}

export interface RepayVcodeV2Ref {
  /** 聚焦输入框 */
  onFocusInput: () => void;
  /** 设置输入框值 */
  setInputValue: (value: string) => void;
}

const { onComponentTrack } = ComponentTrack;

const RepayVcodeV2 = forwardRef<RepayVcodeV2Ref, RepayVcodeV2Props>(
  (props, ref) => {
    const { mobile, onVcodeChange, onSubmit, errorMsg } = props;

    const [inputValue, setInputValue] = useState('');
    const [focusStartTime, setFocusStartTime] = useState(0);
    const inputRef = useRef<HTMLInputElement>(null);

    useEffect(() => {
      setInputValue('');
    }, [mobile]);

    useEffect(() => {
      onVcodeChange(inputValue);
      // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [inputValue]);

    useImperativeHandle(ref, () => ({
      onFocusInput: onInputClick,
      setInputValue,
    }));

    const onInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
      const { value } = e.target;
      setInputValue(splitVcode(value));
    };

    const onInputClick = () => {
      inputRef.current?.focus();
    };

    const onFocus = () => {
      const startTime = new Date().getTime();
      setFocusStartTime(startTime);
      onComponentTrack('focus_input_verify_code');
      bizTrack(REPAY_CONFIRM_POINT.POINT_14);
    };

    const onBlur = () => {
      const endTime = new Date().getTime();
      const timecost = endTime - focusStartTime;
      onComponentTrack('blur_input_verify_code', {
        timecost,
        bizKey: 'repayment',
      });
      bizTrack(REPAY_CONFIRM_POINT.POINT_15);
    };

    const clearInput = () => {
      setInputValue('');
    };

    return (
      <div className={styles.container}>
        <div className={styles.header}>已发送验证码至 {mobile}</div>
        <div className={styles.inputWrapper}>
          <input
            onInput={(e) => {
              const target = e.target as HTMLInputElement;
              target.value = target.value.replace(/[^\d]/g, '');
              return e;
            }}
            onFocus={onFocus}
            onBlur={onBlur}
            value={inputValue}
            onChange={onInputChange}
            onClick={onInputClick}
            className={`${styles.input} rr-mask`}
            type="tel"
            ref={inputRef}
            maxLength={16}
            placeholder="请输入验证码"
          />
          {String(inputValue)?.length ? (
            <div
              className={styles.clearIcon}
              onTouchStart={clearInput}
              onMouseDown={clearInput}
            >
              <img src={CLEAR_ICON} alt="" />
            </div>
          ) : (
            ''
          )}
          <div className={styles.submitButton} onClick={onSubmit}>
            提交
          </div>
        </div>
        <div className={styles.divider} />
        {errorMsg && (
          <div className={styles.errorWrapper}>
            <div className={styles.errorMessage}>{errorMsg}</div>
          </div>
        )}
      </div>
    );
  },
);

RepayVcodeV2.displayName = 'RepayVcodeV2';

export default RepayVcodeV2;
