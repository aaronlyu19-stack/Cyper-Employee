import './style.less';

import PropTypes from 'prop-types';
import React, { useEffect } from 'react';

import { bizTrack } from '../../../util';
import noticIcon from './img/noticIcon.png';

const AmountDetail = (props) => {
  const prefixCls = 'repayment-confirm-amount-detail-v2';
  const { dataSource } = props;

  useEffect(() => {
    if (dataSource?.nextRepayTimeTips) {
      bizTrack(`输入还款金额页_${dataSource?.nextRepayTimeTips}_元素曝光`, {
        eventType: '$show',
        eventKey: '88b183bc-2f2d-4a57-a0a3-f00d773499f5',
      });
    }
  }, [dataSource]);

  return dataSource ? (
    <div className={prefixCls}>
      <div className={`${prefixCls}-content`}>
        {dataSource.realTotPrincipal && (
          <div className={`${prefixCls}-item`}>
            <span className={`${prefixCls}-label`}>还款本金</span>
            <span className={`${prefixCls}-value`}>
              {dataSource.realTotPrincipal}
            </span>
          </div>
        )}
        {dataSource.realTotFee && (
          <div className={`${prefixCls}-item`}>
            <span className={`${prefixCls}-label`}>应还利息</span>
            <span className={`${prefixCls}-value`}>
              {dataSource.realTotFee}
            </span>
          </div>
        )}
        {dataSource.realTotWarrantyFee && (
          <div className={`${prefixCls}-item`}>
            <span className={`${prefixCls}-label`}>应还保费/担保费</span>
            <span className={`${prefixCls}-value`}>
              {dataSource.realTotWarrantyFee}
            </span>
          </div>
        )}
        <div className={`${prefixCls}-item-total`}>
          <span className={`${prefixCls}-label`}>本次还款总金额</span>
          <div className={`${prefixCls}-value`}>
            <div>{dataSource.repayAmount}</div>
          </div>
        </div>
        {dataSource?.disCountDescription && (
          <div className={`${prefixCls}-tips`}>
            {dataSource?.disCountDescription}
          </div>
        )}
      </div>
      {dataSource?.nextRepayTimeTips && (
        <div className={`${prefixCls}-bottom`}>
          <img className={`${prefixCls}-bottom-icon`} src={noticIcon} />
          <div
            className={`${prefixCls}-bottom-text`}
            dangerouslySetInnerHTML={{
              __html: dataSource?.nextRepayTimeTips,
            }}
          />
        </div>
      )}
    </div>
  ) : null;
};

AmountDetail.propTypes = {
  dataSource: PropTypes.shape({
    realTotPrincipal: PropTypes.string,
    realTotFee: PropTypes.string,
    realTotWarrantyFee: PropTypes.string,
    repayAmount: PropTypes.string,
  }),
};

export default AmountDetail;
