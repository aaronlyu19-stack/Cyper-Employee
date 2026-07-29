import './style.less';

import PropTypes from 'prop-types';
import React, { useEffect, useState } from 'react';

import { REPAY_CONFIRM_POINT } from '../../../buriedPoint';
import { ModalSettle, ModalTip } from '../../../components';
import { bizTrack } from '../../../util';
import { AmountInput } from '../../components';
import useCheckSubmit from '../../hooks/useCheckSubmit';

const ExceedRepay = (props) => {
  const prefixCls = 'repayment-confirm-exceed-repay-view';

  const {
    dataSource: {
      repaymentType,
      productType,
      repayAmount,
      minRepayAmount,
      maxRepayAmount,
      repaymentList,
      billCycleList,
      repayToken,
      inputDefaultValue,
    } = {},
    pastRepayTools, // 旧的支付方式列表
  } = props;

  const [amount, setAmount] = useState(repayAmount);
  const [isAllClicked, setIsAllClicked] = useState(true);

  const { tipVisible, settleVisible, modalConfig, checkSubmit } =
    useCheckSubmit();

  useEffect(() => {
    bizTrack(REPAY_CONFIRM_POINT.AMOUNT_EXPOSE);
  }, []);

  const checkBtnDisabled = () => {
    if (amount == null || isNaN(amount)) {
      return true;
    } else {
      return false;
    }
  };

  const onSubmit = () => {
    if (checkBtnDisabled()) {
      return;
    }

    bizTrack(REPAY_CONFIRM_POINT.AMOUNT_CONFIRM_CLICK);

    const params = {
      billCycleList,
      repaymentList,
      productType,
      repaymentType,
      repayToken,
      repayAmount: amount,
      supportPayTypeList: pastRepayTools?.current || [],
    };
    if (!isAllClicked) params.manualAmountFlag = true; // 如果全部还按钮点击过，则不算手动输入
    checkSubmit(params, (data) => {
      bizTrack(REPAY_CONFIRM_POINT.AMOUNT_CONFIRM_SUCCESS);
      if (!isAllClicked) data.manualAmountFlag = true; // 如果全部还按钮点击过，则不算手动输入
      props.onSubmit && props.onSubmit(data, params);
    });
  };

  const getBtnClassName = () => {
    let className = `${prefixCls}-btn`;

    if (checkBtnDisabled()) {
      className += ` ${prefixCls}-btn-disabled`;
    }

    return className;
  };

  const onChange = (inputAmount, repayAllClicked) => {
    setIsAllClicked(repayAllClicked); // 是否全部还按钮点击过
    setAmount(inputAmount);
  };

  return (
    <div className={prefixCls}>
      <AmountInput
        minAmount={minRepayAmount}
        maxAmount={maxRepayAmount}
        amount={inputDefaultValue}
        onChange={onChange}
      />
      <div className={getBtnClassName()} onClick={onSubmit}>
        确定
      </div>
      <ModalTip visible={tipVisible} {...modalConfig} />
      <ModalSettle visible={settleVisible} {...modalConfig} />
    </div>
  );
};

ExceedRepay.propTypes = {
  dataSource: PropTypes.shape({
    repaymentType: PropTypes.string,
    repayAmount: PropTypes.number,
    repaymentList: PropTypes.any,
    billCycleList: PropTypes.any,
  }),
};

export default ExceedRepay;
