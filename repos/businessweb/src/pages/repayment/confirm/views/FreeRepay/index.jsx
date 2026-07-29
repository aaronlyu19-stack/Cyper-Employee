import './style.less';

import { Toast } from '@shuhecomp/polyfill-js';
import PropTypes from 'prop-types';
import React, { useEffect, useRef, useState } from 'react';

import { REPAY_CONFIRM_POINT } from '../../../buriedPoint';
import { ModalSettle, ModalTip } from '../../../components';
import { freePayRetrial } from '../../../services';
import { bizTrack } from '../../../util';
import {
  AmountInputV2,
  LoadingV2,
  RepayDetailV2,
  RepayPlanV2,
} from '../../components';
import useCheckSubmit from '../../hooks/useCheckSubmit';

const FreeRepay = (props) => {
  const prefixCls = 'repayment-confirm-free-repay-view';

  const {
    dataSource: {
      repaymentType,
      productType,
      minRepayAmount,
      maxRepayAmount,
      repaymentList,
      billCycleList,
      repayToken,
      inputDefaultValue,
    } = {},
    pastRepayTools, // 旧的支付方式列表
    orderTypeCache, // 订单类型
  } = props;

  const amountRef = useRef(null);
  const lastRetrialRef = useRef(null);
  const amountInputRef = useRef(null);
  const [showLoading, setShowLoading] = useState(false);
  const [retrialData, setRetrialData] = useState(null);
  const [isAllClicked, setIsAllClicked] = useState(false);

  const { tipVisible, settleVisible, modalConfig, checkSubmit } =
    useCheckSubmit();

  // 试算
  const trial = (inputAmount, isAllClicked1) => {
    setShowLoading(true);
    setRetrialData(null);
    const params = {
      billCycleList,
      repaymentList,
      repaymentType,
      repayAmount: inputAmount,
      trialSubType: orderTypeCache,
    };

    if (!isAllClicked1) params.manualAmountFlag = true; // 灵活还款场景，如果全部还按钮点击过，则不算手动输入
    freePayRetrial(params)
      .then((res = {}) => {
        const { data = {} } = res;
        lastRetrialRef.current = inputAmount;
        setShowLoading(false);
        setRetrialData(data);
      })
      .catch((res) => {
        setShowLoading(false);

        // 用户输入的金额计算出的剩余本金小于资金配置中心配置的剩余本金最小值时，输入框下面提示
        if (res.code === 150043) {
          amountInputRef.current &&
            amountInputRef.current.setErrTips(res?.message || '');
        } else {
          Toast.info(res?.message || '系统异常，请稍后再试');
        }
      });
  };

  const onChange = (inputAmount, repayAllClicked) => {
    setIsAllClicked(repayAllClicked); // 是否全部还按钮点击过
    if (inputAmount !== amountRef.current) {
      amountRef.current = inputAmount;
    }

    if (inputAmount === null) {
      lastRetrialRef.current = null;
      setRetrialData(null);
    } else if (inputAmount !== lastRetrialRef.current) {
      // 如果上次有成功试算此金额，不再重复试算
      trial(inputAmount, repayAllClicked);
    }
  };

  const checkBtnDisabled = () => {
    // 输入框中有值，且这个值经过试算了，且和最新一个试算过的值一致，可提交
    if (
      amountRef.current &&
      amountRef.current === lastRetrialRef.current &&
      retrialData
    ) {
      return false;
    } else {
      return true;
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
      repayAmount: amountRef.current,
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

  useEffect(() => {
    bizTrack(REPAY_CONFIRM_POINT.AMOUNT_EXPOSE);

    if (inputDefaultValue) {
      amountRef.current = inputDefaultValue;
      trial(inputDefaultValue, true); // 有默认值时，按全部归还点过
    }
  }, []);

  const haveRepayPlan = Boolean(retrialData?.repayPlans?.length);

  return (
    <>
      <div className={prefixCls}>
        <AmountInputV2
          ref={amountInputRef}
          minAmount={minRepayAmount}
          maxAmount={maxRepayAmount}
          amount={inputDefaultValue}
          onChange={onChange}
        />
        {showLoading && <LoadingV2 />}
        {retrialData && <RepayDetailV2 dataSource={retrialData} />}
        {haveRepayPlan && (
          <RepayPlanV2
            dataSource={retrialData?.repayPlans}
            repayPlanDesc={retrialData?.repayPlanDescription}
          />
        )}
        <ModalTip visible={tipVisible} {...modalConfig} />
        <ModalSettle visible={settleVisible} {...modalConfig} />
      </div>
      <div className={`${prefixCls}-btn-box`}>
        <div className={getBtnClassName()} onClick={onSubmit}>
          确定
        </div>
      </div>
    </>
  );
};

FreeRepay.propTypes = {
  dataSource: PropTypes.shape({
    repaymentType: PropTypes.string,
    repayAmount: PropTypes.number,
    repaymentList: PropTypes.any,
    billCycleList: PropTypes.any,
  }),
  orderTypeCache: PropTypes.string,
};

export default FreeRepay;
