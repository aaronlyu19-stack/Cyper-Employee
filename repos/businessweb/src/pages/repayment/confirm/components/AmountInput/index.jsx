import './style.less';

import { device } from '@shuhejs/device';
import PropTypes from 'prop-types';
import React, {
  forwardRef,
  useImperativeHandle,
  useMemo,
  useRef,
  useState,
} from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';

import { REPAY_CONFIRM_POINT } from '../../../buriedPoint';
import { bizTrack } from '../../../util';

const { onComponentTrack } = ComponentTrack;

// 显示2位小数
const formatAmount = (amount) => {
  amount = String(amount);

  if (isNaN(amount) || amount.trim() === '') {
    return '';
  }

  const [integer, decimal] = amount.split('.');

  if (integer && decimal && decimal.length > 2) {
    amount = `${integer}.${decimal.slice(0, 2)}`;
  }

  return Number(amount).toFixed(2);
};

// 去除小数都是0的部分
const parseAmount = (amount) => {
  amount = String(amount);

  if (isNaN(amount) || amount.trim() === '') {
    return null;
  }

  return parseFloat(amount);
};

const stringifyAmount = (amount) => {
  amount = String(amount);

  return isNaN(amount) ? '' : amount;
};

const Input = forwardRef((props, ref) => {
  const { defaultValue = '', placeholder = '' } = props;
  const [value, setValue] = useState(defaultValue);
  const [showClose, setShowClose] = useState(false);
  const focusTime = useRef(0);
  const inputRef = useRef();
  const prefixCls = 'repayment-confirm-input';

  const onFocus = () => {
    onComponentTrack('focus_repay_amount');
    const parseedValue = stringifyAmount(parseAmount(value));
    setValue(parseedValue);
    if (parseedValue) {
      setShowClose(true);
    }
    bizTrack(REPAY_CONFIRM_POINT.AMOUNT_FOCUS);
    focusTime.current = new Date().getTime();
  };

  const onClick = () => {
    inputRef.current.focus();
  };

  const onBlur = () => {
    const parseedValue = parseAmount(value);
    const formatedValue = formatAmount(value);
    setValue(formatedValue);
    setShowClose(false);
    props.onBlur && props.onBlur(parseedValue);
    const endTime = new Date().getTime();
    const timecost = endTime - focusTime.current;
    onComponentTrack('blur_repay_amount', { timecost });
    bizTrack(REPAY_CONFIRM_POINT.AMOUNT_EDITED);
  };

  const onChange = (e) => {
    const val = e.target.value;
    const parseedValue = parseAmount(val);

    if (val) {
      setShowClose(true);
    }

    setValue(val);
    props.onChange && props.onChange(parseedValue, false);
  };

  const onKeyPress = (e) => {
    // 点击了软键盘中的（完成/开始）按钮，和输入框失焦效果一样
    if (e && e.charCode === 13) {
      inputRef.current.blur();
    }
  };

  const onClear = () => {
    setValue('');
    setShowClose(false);
    props.onChange && props.onChange(null, false);
    props.onBlur && props.onBlur(null);
  };

  useImperativeHandle(ref, () => ({
    focus: () => {
      inputRef.current.focus();
    },
    setValue: (val) => {
      if (!isNaN(val)) {
        const formatedValue = formatAmount(val);
        setValue(formatedValue);
      }
    },
  }));

  return (
    <div className={`${prefixCls}-wrapper`}>
      <input
        ref={inputRef}
        value={value}
        placeholder={placeholder}
        className={`${prefixCls}-input`}
        type={device.ios ? 'number' : 'tel'}
        onFocus={onFocus}
        onChange={onChange}
        onClick={onClick}
        onBlur={onBlur}
        onKeyPress={onKeyPress}
      />
      {showClose && (
        <span
          className={`${prefixCls}-close`}
          onTouchStart={onClear}
          onMouseDown={onClear}
        />
      )}
    </div>
  );
});

const AmountInput = forwardRef((props, ref) => {
  // 属性中的minAmount和maxAmount是以分为单位的金额，输入框中输入的金额是以元为单位的金额
  // 为避免JS浮点数计算精度问题，计算时保持以分为单位来操作，展示时转化为元
  const { minAmount = 0, maxAmount = 0, amount = 0 } = props;
  const minAmountInteger = useMemo(
    () => formatAmount(minAmount / 100),
    [minAmount],
  );
  const maxAmountInteger = useMemo(
    () => formatAmount(maxAmount / 100),
    [maxAmount],
  );
  const amountInteger = useMemo(
    () => (amount > 0 ? formatAmount(amount / 100) : ''),
    [amount],
  );
  const [inputAmount, setInputAmount] = useState(amount > 0 ? amount : 0);
  const [normalTips, setNormalTips] = useState(
    `总待还金额${maxAmountInteger}元(提前还款按日计息)，可归还全部或部分`,
  );
  const [errTips, setErrTips] = useState('');
  const inputRef = useRef(null);
  const prefixCls = 'repayment-confirm-amount';

  const setInputValue = (value) => {
    inputRef && inputRef.current && inputRef.current.setValue(value);
  };

  const onUpdateAmount = (value) => {
    if (value == null || value === '') {
      setInputAmount(0);
      setErrTips(`本次最低还款${minAmountInteger}元`);
      setNormalTips(
        `总待还金额${maxAmountInteger}元(提前还款按日计息)，可归还全部或部分`,
      );
      return;
    }

    const centAmount = parseInt(value * 100, 10); // 金额转化为分，同时去除小数部分（因为转化成元后最多只保留2位小数点）

    setInputAmount(centAmount);

    if (centAmount < minAmount) {
      setErrTips(`本次最低还款${minAmountInteger}元`);
    } else {
      setErrTips('');
    }

    if (centAmount > maxAmount) {
      setNormalTips(
        `本次最低还款${minAmountInteger}元，最高可还总金额${maxAmountInteger}元`,
      );
    } else {
      setNormalTips('');
    }
  };

  const onChangeAmount = (value) => {
    if (isNaN(value) || value == null) {
      setErrTips(`本次最低还款${minAmountInteger}元`);
      setNormalTips(
        `总待还金额${maxAmountInteger}元(提前还款按日计息)，可归还全部或部分`,
      );
      props.onChange && props.onChange(null, false);
      return;
    }

    const centAmount = parseInt(value * 100, 10); // 金额转化为分，同时去除小数部分（因为转化成元后最多只保留2位小数点）

    if (centAmount < minAmount) {
      // Toast.info(`本次还款最小金额为${minAmountInteger}元，请重新输入`);
      props.onChange && props.onChange(null, false);
      setInputValue('');
      setInputAmount(0);
      setNormalTips(
        `总待还金额${maxAmountInteger}元(提前还款按日计息)，可归还全部或部分`,
      );
      return;
    }

    if (centAmount > maxAmount) {
      // Toast.info(`本次最大还款金额为${maxAmountInteger}元，请重新输入`);
      props.onChange && props.onChange(maxAmount, false);
      setInputValue(maxAmountInteger);
      setInputAmount(maxAmount);
      return;
    }

    props.onChange && props.onChange(centAmount, false);
  };

  const onRepayAll = () => {
    onComponentTrack('click_repay_all');
    if (inputAmount !== maxAmount) {
      setInputValue(maxAmountInteger);
      setInputAmount(maxAmount);
      setErrTips('');
      setNormalTips('');
      props.onChange && props.onChange(maxAmount, true);
      bizTrack(REPAY_CONFIRM_POINT.AMOUNT_ALL_CLICK);
    }
  };

  useImperativeHandle(ref, () => ({
    setErrTips: (err) => {
      setErrTips(err);
    },
  }));

  return (
    <div className={prefixCls}>
      <div className={`${prefixCls}-label`}>还款金额 (元)</div>
      <div className={`${prefixCls}-field`}>
        <Input
          ref={inputRef}
          defaultValue={!isNaN(amountInteger) ? amountInteger : ''}
          placeholder={`最多可还${maxAmountInteger}`}
          onChange={onUpdateAmount}
          onBlur={onChangeAmount}
        />
        <div
          className={`${prefixCls}-all ${
            inputAmount === maxAmount
              ? 'repayment-confirm-amount-all-disabled'
              : ''
          }`}
          onClick={onRepayAll}
        >
          全部归还
        </div>
      </div>
      <div className={`${prefixCls}-info`}>
        {errTips && <div className={`${prefixCls}-error`}>{errTips}</div>}
        {normalTips && <div className={`${prefixCls}-tips`}>{normalTips}</div>}
      </div>
    </div>
  );
});

AmountInput.propTypes = {
  amount: PropTypes.number,
  minAmount: PropTypes.number,
  maxAmount: PropTypes.number,
  onChange: PropTypes.func,
};

export default AmountInput;
