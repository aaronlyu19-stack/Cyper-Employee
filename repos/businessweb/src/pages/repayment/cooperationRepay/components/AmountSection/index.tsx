/**
 * AmountSection - 金额输入区域组件
 * 包含了 AmountInputV2 的所有功能
 */

import { useMemoizedFn } from '@shuhecomp/hooks';
import { device } from '@shuhejs/device';
import {
  forwardRef,
  useEffect,
  useImperativeHandle,
  useRef,
  useState,
} from 'react';

import { useAmountInput } from './hooks/useAmountInput';
import { useAmountValidation } from './hooks/useAmountValidation';
import {
  centToYuan,
  parseAmount,
  stringifyAmount,
  // yuanToCent,
} from './hooks/utils';
import styles from './index.less';

// ============================================
// 类型定义
// ============================================

export interface AmountSectionProps {
  /** 还款金额（分） */
  repayAmount: number;
  /** 最大金额（分） */
  maxAmount: number;
  /** 最小金额（分） */
  minAmount?: number;
  /** 输入框是否默认激活 */
  initialActive?: boolean;
  /** 金额变化回调 */
  onAmountChange: (value: number | null) => void;
  /** 输入框失焦回调（金额单位：分） */
  onBlur?: (value: number | null) => void;
}

export interface AmountSectionRef {
  /** 设置错误提示 */
  setErrTips: (error: string) => void;
  /** 获取焦点 */
  focus: () => void;
  /** 设置输入值 */
  setValue: (value: number) => void;
}

interface AmountInputHandle {
  focus: () => void;
  setValue: (value: string) => void;
}

// ============================================
// AmountInput 子组件
// ============================================

interface AmountInputProps {
  defaultValue?: string;
  placeholder?: string;
  isActive: boolean;
  onEdit?: () => void;
  onInputChange?: (value: number | null) => void;
  onBlur?: (value: number | null, activeState?: boolean) => void;
}

const AmountInput = forwardRef<AmountInputHandle, AmountInputProps>(
  (props, ref) => {
    const {
      defaultValue = '',
      placeholder = '',
      isActive,
      onEdit,
      onBlur: onBlurProp,
      onInputChange: onInputChangeProp,
    } = props;

    const [value, setValue] = useState(defaultValue);
    const inputRef = useRef<HTMLInputElement>(null);

    /**
     * 获取焦点
     */
    const onFocus = useMemoizedFn(() => {
      const parsedValue = stringifyAmount(parseAmount(value) || '');
      setValue(parsedValue);
    });

    /**
     * 失去焦点
     */
    const onBlur = useMemoizedFn(() => {
      const parsedValue = parseAmount(value);
      // 不在这里格式化，交给 handleInputBlur 统一处理
      onBlurProp?.(parsedValue);
    });

    /**
     * 输入变化
     */
    const onChange = useMemoizedFn((e: React.ChangeEvent<HTMLInputElement>) => {
      const val = e.target.value;
      setValue(val);
      const parsedValue = parseAmount(val);
      // 仅用于本地验证，不触发父组件更新
      onInputChangeProp?.(parsedValue);
    });

    /**
     * 点击输入区域
     */
    const onClick = useMemoizedFn((e: React.MouseEvent) => {
      if (!isActive) {
        e.preventDefault();
        e.stopPropagation();
        return;
      }
      inputRef.current?.focus();
    });

    /**
     * 清除输入
     */
    const onClear = useMemoizedFn((e: React.TouchEvent | React.MouseEvent) => {
      // 阻止 touchstart 后再触发 mousedown，避免双次执行
      e.preventDefault();
      setValue('');
      // 清除时需要触发父组件更新，而不是只做本地验证
      onInputChangeProp?.(null);
      onBlurProp?.(null, true);
    });

    /**
     * 暴露方法给父组件
     */
    useImperativeHandle(ref, () => ({
      focus: () => {
        inputRef.current?.focus();
      },
      setValue: (val: string) => {
        if (!isNaN(Number(val))) {
          setValue(val);
        }
      },
    }));

    const onKeyPress = (e) => {
      // 点击了软键盘中的（完成/开始）按钮，和输入框失焦效果一样
      if (e && e.charCode === 13) {
        inputRef.current?.blur();
      }
    };

    return (
      <div className={styles.inputWrapper}>
        <input
          ref={inputRef}
          value={value}
          placeholder={placeholder}
          className={`${styles.input} ${!isActive ? styles.inputReadonly : ''}`}
          type={device.ios ? 'number' : 'tel'}
          readOnly={!isActive}
          onFocus={onFocus}
          onChange={onChange}
          onBlur={onBlur}
          onKeyPress={onKeyPress}
          onClick={onClick}
        />
        {isActive && (
          <span
            className={styles.closeIcon}
            onTouchStart={onClear}
            onMouseDown={onClear}
          />
        )}
        {!isActive && (
          <span className={styles.editButton} onClick={onEdit}>
            修改金额
          </span>
        )}
      </div>
    );
  },
);

AmountInput.displayName = 'AmountInput';

// ============================================
// AmountSection 主组件
// ============================================

const AmountSection = forwardRef<AmountSectionRef, AmountSectionProps>(
  (props, ref) => {
    const {
      repayAmount,
      maxAmount,
      minAmount = 100, // 默认最低1元（100分）
      initialActive = true,
      onAmountChange,
      onBlur: onBlurProp,
    } = props;

    const inputRef = useRef<AmountInputHandle>(null);
    const [isActive, setIsActive] = useState(initialActive);

    // 金额验证
    const {
      errTips,
      normalTips,
      hasTips,
      initTips,
      validateAmount,
      setCustomErrTips,
    } = useAmountValidation({
      minAmount,
      maxAmount,
    });

    // 金额输入
    const { handleInputChange, handleInputBlur } = useAmountInput({
      minAmount,
      maxAmount,
      validateAmount,
      onChange: onAmountChange,
    });

    /**
     * 点击"修改金额"按钮
     */
    const handleEdit = useMemoizedFn(() => {
      setIsActive(true);
      // 延迟聚焦，确保 readOnly 已被移除
      setTimeout(() => {
        inputRef.current?.focus();
      }, 0);
    });

    /**
     * 失去焦点，切换回非激活态，通知父组件刷新
     */
    const handleBlur = useMemoizedFn(
      (val: number | null, activeState = false) => {
        // 无输入金额时保持激活态，避免切回"修改金额"按钮
        setIsActive(activeState || val === null);
        // 使用修正后的金额通知父组件，避免传入超额的原始值
        const correctedAmount = handleInputBlur(val, (v) =>
          inputRef.current?.setValue(v),
        );
        onBlurProp?.(correctedAmount);
      },
    );

    /**
     * 初始化提示 & 自动聚焦
     */
    useEffect(() => {
      initTips();
      if (initialActive) {
        setTimeout(() => {
          handleEdit();
        }, 300);
      }

      // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [initialActive]);

    /**
     * 暴露方法给父组件
     */
    useImperativeHandle(ref, () => ({
      setErrTips: (error: string) => {
        setCustomErrTips(error);
      },
      focus: () => {
        inputRef.current?.focus();
      },
      setValue: (value: number) => {
        const yuanValue = centToYuan(value);
        inputRef.current?.setValue(yuanValue);
      },
    }));

    return (
      <div className={styles.amountSection}>
        <div className={styles.label}>应还金额 (元)</div>

        <div className={styles.field}>
          <AmountInput
            ref={inputRef}
            defaultValue={centToYuan(repayAmount)}
            placeholder="请输入还款金额"
            isActive={isActive}
            onEdit={handleEdit}
            onInputChange={handleInputChange}
            onBlur={handleBlur}
          />
        </div>

        <div
          className={styles.info}
          style={hasTips ? {} : { marginTop: '0px' }}
        >
          {errTips && <div className={styles.error}>{errTips}</div>}
          {normalTips && <div className={styles.tips}>{normalTips}</div>}
        </div>
      </div>
    );
  },
);

AmountSection.displayName = 'AmountSection';

export { AmountSection };
