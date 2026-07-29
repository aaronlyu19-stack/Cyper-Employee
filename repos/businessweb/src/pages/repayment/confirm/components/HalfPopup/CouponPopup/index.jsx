import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

import { formatNumber } from '@/utils/repaymentUtils';

import { COUPONNOUSE_ICON, COUPONUSE_ICON } from '../../../../img';
import HalfPopup from '../index';
import SELECTED_BG from './imgs/selected.png';
import UNSELECTED_BG from './imgs/unselected.png';

const prefixCls = 'half-modal-coupon';

function CouponPopup(props) {
  const { popup, visible, onCancel, dataSource, couponData, onChoose } = props;
  const getCouponInfo = (data) => {
    const {
      name,
      // subTitle,
      couponId,
      effectiveTimeslot,
      desp,
      effective,
      valueStr,
      value,
      // couponItem,
    } = data;
    return (
      <div
        className={`${prefixCls}-content-coupon
        ${effective ? '' : ` ${prefixCls}-content-coupon-disabled`}
        `}
        style={{
          backgroundImage:
            couponData && couponData.couponId === couponId
              ? `url(${SELECTED_BG})`
              : `url(${UNSELECTED_BG})`,
        }}
        onClick={() => effective && onChoose(data)}
      >
        <div className={`${prefixCls}-content-coupon-text`}>
          <div
            className="line1"
            dangerouslySetInnerHTML={{ __html: `${valueStr}${name}` }}
          />
          <div className="line2">
            <div className="line2-time">
              <span>{effectiveTimeslot || '-'}</span>
            </div>

            <div className="line2-value">
              可减
              <span className="line2-value-number">
                {formatNumber(value / 100, 2, ',')}
              </span>
              元
              {/* 可<span className="line2-value-number">{couponItem}</span>元 */}
            </div>
          </div>
          <div className="line3" />
          <div
            className="line4"
            dangerouslySetInnerHTML={{
              __html: desp || '即用券，享优惠',
            }}
          />
        </div>
        {effective ? (
          <img
            className={`${prefixCls}-content-coupon-icon`}
            src={
              couponData && couponData.couponId === couponId
                ? COUPONUSE_ICON
                : COUPONNOUSE_ICON
            }
            alt=""
          />
        ) : (
          ''
        )}
      </div>
    );
  };

  const renderCouponList = () => {
    return (
      <>
        {dataSource
          ?.filter((itm) => itm.effective)
          .map((itm) => getCouponInfo(itm))}
        <div
          className={`${prefixCls}-not-coupon
          ${couponData ? '' : ` ${prefixCls}-content-coupon-selected`}
          `}
          onClick={() => onChoose(null)}
        >
          <span className={`${prefixCls}-not-coupon-name`}>不使用优惠券</span>
          <img
            className={`${prefixCls}-not-coupon-icon`}
            src={!couponData ? COUPONUSE_ICON : COUPONNOUSE_ICON}
            alt=""
          />
        </div>
        {/*  不可用优惠券不展示 */}
        {/* {dataSource
          ?.filter((itm) => !itm.effective)
          .map((itm) => getCouponInfo(itm))} */}
      </>
    );
  };
  return (
    <HalfPopup
      popup={popup}
      visible={visible}
      title={'请选择优惠券'}
      onCancel={onCancel}
      content={renderCouponList()}
    />
  );
}

CouponPopup.propTypes = {
  popup: PropTypes.any,
  visible: PropTypes.bool,
  onCancel: PropTypes.func,
  dataSource: PropTypes.arrayOf(PropTypes.object),
  couponData: PropTypes.any,
  onChoose: PropTypes.func,
};

export default CouponPopup;
