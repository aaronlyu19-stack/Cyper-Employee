import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

import { debounce } from '@/utils/repaymentUtils';

import RepayResult from '../../../components/repay/Result';
import { withModal } from '../../../hoc';

const prefixCls = 'wechat-pay-modal';
function WechatPay({ dataSource, onSubmit }) {
  const { primaryTitleMarkDown, secondaryTitleMarkDown } = dataSource;
  const repayResultData = { ...dataSource };
  Reflect.deleteProperty(repayResultData, 'repayResultBannerInfo');

  return (
    <div className={`${prefixCls}`}>
      <div className={`${prefixCls}-title`}>
        <div
          className={`${prefixCls}-title__main`}
          dangerouslySetInnerHTML={{ __html: primaryTitleMarkDown }}
        />
        <div
          className={`${prefixCls}-title__sub`}
          dangerouslySetInnerHTML={{ __html: secondaryTitleMarkDown }}
        />
      </div>
      <div className={`${prefixCls}-content`}>
        <RepayResult dataSource={repayResultData} />
      </div>
      <div className={`${prefixCls}-button`}>
        <div className="button" onClick={debounce(onSubmit)}>
          去微信还款
        </div>
      </div>
    </div>
  );
}

WechatPay.propTypes = {
  dataSource: PropTypes.shape(),
  onSubmit: PropTypes.func,
};

export default withModal(WechatPay);
