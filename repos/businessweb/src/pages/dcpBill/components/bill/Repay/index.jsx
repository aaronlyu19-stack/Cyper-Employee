/* eslint-disable import/extensions */
import './style.less';

import { Loading } from '@shuhecomp/polyfill-js';
import PropTypes from 'prop-types';
import React from 'react';

import { debounce } from '@/utils/repaymentUtils';

import { onTrack } from '../../../dcpBillUtils';

function Repay({ pageName, dataSource, urlToConfirmPage }) {
  const prefixCls = 'bill-repay';
  const { buttonInfo = {}, repayAmountDesc, repayingTip } = dataSource;
  const { buttonDesc, disabled, url } = buttonInfo;

  const onRepayClick = () => {
    if (disabled || !url) return;
    Loading.show('加载中');
    onTrack(`${pageName}${buttonDesc}_点击`);

    urlToConfirmPage(url);
  };

  return (
    <div
      className={`${prefixCls}${
        Object.keys(dataSource).length ? '' : ' dcpBill-display-none'
      }`}
    >
      <div
        className={`${prefixCls}-top dcpBill-center-vertically${
          repayingTip ? '' : ' dcpBill-display-none'
        }`}
      >
        {repayingTip}
      </div>
      <div className={`${prefixCls}-btm dcpBill-center-end`}>
        <div
          className={`${prefixCls}-btm__desc number`}
          dangerouslySetInnerHTML={{ __html: repayAmountDesc }}
        />
        <div
          className={`${prefixCls}-btm__btn dcpBill-center-vertically${
            disabled ? ' disable-btn' : ''
          }`}
          onClick={debounce(onRepayClick, 1500)}
        >
          {buttonDesc}
        </div>
      </div>
    </div>
  );
}

Repay.propTypes = {
  pageName: PropTypes.string,
  dataSource: PropTypes.shape(),
  urlToConfirmPage: PropTypes.func,
};

Repay.defaultProps = {
  pageName: '',
  dataSource: {},
};

export default Repay;
