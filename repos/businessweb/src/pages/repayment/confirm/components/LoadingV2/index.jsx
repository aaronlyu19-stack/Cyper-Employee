import './style.less';

import React from 'react';

import loadingIconV2 from './img/loadingV2.png';

const LoadingV2 = () => {
  const prefixCls = 'repayment-confirm-loading-v2';

  return (
    <div className={prefixCls}>
      <img className={`${prefixCls}-icon`} src={loadingIconV2} alt="" />
      <span className={`${prefixCls}-text`}>加载中…</span>
    </div>
  );
};

export default LoadingV2;
