import './style.less';

import PropTypes from 'prop-types';
import { useEffect, useMemo, useRef, useState } from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';
import { composeParams } from '@/utils/composeParams';
import { formatNumber } from '@/utils/repaymentUtils';
import { onMonitorTrack } from '@/utils/track-normal';

import {
  NEW_CONFIRM_EVENT,
  REPAY_CONFIRM_POINT,
  REPAY_CONFIRM_SIX_POINT,
} from '../../../buriedPoint';
import { useAmcRepayment } from '../../../confirm/hooks/useAmcRepayment';
import { ARROW_ICON, TIP_ICON } from '../../../img';
import { bizTrack, timeFilter } from '../../../util';
import Marquee from '../Marquee';
import InfoDialog from './components/info-dialog';
import SubMoney from './components/sub-money';

const { onComponentTrack } = ComponentTrack;

/* 格式化 ¥xxx.xx形式的金额输出xxxxx分 */
const convertToCents = (amountStr) => {
  const amountPattern = /^¥\d{1,3}(,\d{3})*(\.\d{1,2})?$|^¥\d+(\.\d{1,2})?$/;
  if (amountPattern.test(amountStr)) {
    const numericPart = amountStr?.slice(1)?.replace(/,/g, '');
    const cents = parseFloat(numericPart) * 100;
    return Math.round(cents);
  } else {
    return 0;
  }
};

const prefixCls = 'repayment-confirm-detail-new';

/**
 * 还款详情组件
 * @param {Object} props
 * @param {Object} props.dataSource - 还款数据源，包含还款金额、溢缴款、提前结清提示等信息
 * @param {Object} props.couponInfo - 优惠券信息，包含优惠券面额等
 * @param {boolean} props.overpaySelect - 是否选择使用溢缴款
 * @param {number} props.countDown - 倒计时结束时间戳（毫秒）
 * @param {Function} props.countOver - 倒计时结束的回调函数
 * @param {Function} props.onChangeAmount - 修改还款金额的回调函数
 * @param {Object} props.amountRef - 实际还款金额的引用对象
 * @param {Function} props.setTipModalVisible - 打开提示弹窗的回调函数
 * @param {Function} props.onCouponModalChange - 打开优惠券弹窗的回调函数
 * @param {number} props.hasUseableCoupon - 可用优惠券数量
 */
function Detail({
  dataSource,
  couponInfo,
  overpaySelect,
  countDown,
  countOver,
  onChangeAmount,
  amountRef,
  setTipModalVisible, // 打开提示弹窗
  onCouponModalChange, // 打开优惠券
  hasUseableCoupon, // 是否有可用优惠券
}) {
  const {
    overpayment = {},
    earlySettleTip = {},
    rebateAmount = 0,
    showEarlySettleFee = false,
    rebateTip = '',
    rebateTipExplain = '',
  } = dataSource;
  const { overpaymentAmount = 0 } = overpayment;

  const { detailDesc, mainAmount, subAmount, mainAmountTips, subAmountTips } =
    useAmcRepayment({ dataSource });

  /**
   * 计算总还款金额
   * 总金额 = 主金额(normalRepayAmount) + 辅金额(amcPayAmount)
   * 注意:这里只是计算总金额,不包含优惠券、溢缴款等抵扣
   * @returns {number} 总金额(分)
   */
  const totalAmount = useMemo(() => {
    return (mainAmount || 0) + (subAmount || 0);
  }, [mainAmount, subAmount]);

  const [timeLoad, setTimeLoad] = useState(null);
  const leaveTimeRef = useRef();
  const timerRef = useRef();

  /**
   * 计算实际展示金额
   * 计算逻辑：主金额 - 优惠券金额
   * @returns {number} 计算后的金额（分），最小为0
   */
  const displayAmount = useMemo(() => {
    let result = mainAmount || 0;

    // 扣除优惠券金额
    const couponValue = couponInfo?.value || 0;
    result -= couponValue;

    // 确保金额不为负数
    return Math.max(result, 0);
  }, [mainAmount, couponInfo?.value]);
  useEffect(() => {
    if (countDown) {
      timerRef.current = setInterval(() => {
        leaveTimeRef.current = Number(
          ((countDown - Date.now()) / 1000).toFixed(0),
        );
        if (leaveTimeRef.current > 0) {
          const time = timeFilter(leaveTimeRef.current);
          setTimeLoad(time);
        } else {
          countOver();
          setTimeLoad(null);
          clearInterval(timerRef.current);
        }
      }, 1000);
    } else {
      clearInterval(timerRef.current);
      setTimeLoad(null);
    }

    return () => {
      clearInterval(timerRef.current);
      setTimeLoad(null);
    };
  }, [countDown]);

  useEffect(() => {
    // 因为要传实际金额，所以在这里处理溢缴款计算逻辑
    let thisAmount = totalAmount;
    if (overpaySelect) {
      thisAmount -= overpaymentAmount;
    }
    thisAmount = thisAmount > 0 ? thisAmount : 0;
    amountRef.current = thisAmount; // 实际提交的金额
  }, [totalAmount, amountRef, overpaySelect, overpaymentAmount]);

  useEffect(() => {
    if (showEarlySettleFee) {
      bizTrack(
        REPAY_CONFIRM_SIX_POINT.POINT_2.eventName,
        REPAY_CONFIRM_SIX_POINT.POINT_2,
      );
    }

    if (rebateAmount > 0) {
      bizTrack(
        REPAY_CONFIRM_SIX_POINT.POINT_3.eventName,
        REPAY_CONFIRM_SIX_POINT.POINT_3,
      );
    }
  }, []);

  const handleChangeAmount = () => {
    onComponentTrack('click_change_repay_amount');
    bizTrack(REPAY_CONFIRM_POINT.CHANGE_AMOUNT);
    onChangeAmount && onChangeAmount();
  };

  const renderNoticBar = (otherStyle = {}) => {
    if (!Object.keys(earlySettleTip).length) return null;

    const { backgroundColor, tipMarkDown } = earlySettleTip;

    const bgStyle = { backgroundColor: `${backgroundColor}`, ...otherStyle };

    bizTrack(
      REPAY_CONFIRM_SIX_POINT.POINT_1.eventName,
      REPAY_CONFIRM_SIX_POINT.POINT_1,
    );

    return (
      <div className={`${prefixCls}-marquee-box`} style={bgStyle}>
        <Marquee text={tipMarkDown} />
      </div>
    );
  };

  const [amtDetailsCollapse, setAmtDetailsCollapse] = useState(true);
  const renderRepayAmtDetails = (data, coupon, collapse, handleCouponModal) => {
    const { repayAmtDetails } = data || {};
    // 本金、息费、提前结清手续费
    const { feeItemList = [] } = repayAmtDetails || {};
    // 优惠券信息
    const { value } = coupon || {};

    const showListContext = feeItemList?.length > 0; // 当feeItemList有元素时，展示其中的明细内容，不再使用外层的三个费项（capitalAmt、interestFeeAmt、earlySettleFeeAmt）展示
    // 初始折叠的费项
    const collapseItemList = feeItemList?.filter(
      (item) => item?.feeFold === true,
    );
    // 初始折叠的费项在点击‘明细’后才会展示。 当collapseItemList 无元素时，不展示查看明细的按钮
    const detailBtnVisible = Boolean(
      repayAmtDetails && showListContext && collapseItemList?.length > 0,
    );
    return (
      <>
        {/* 虚线分割 有费项组成或优惠券时展示 */}
        {showListContext || hasUseableCoupon ? (
          <div className={`${prefixCls}-devide-dashed`} />
        ) : null}
        {/* 仅需要支持列表形式的费项组成 : 新版本费项组成，feeItemList字段 */}
        {feeItemList?.map((feeItem, index) => {
          const { feeAmountDisplay, feeDescription } = feeItem || {};
          return (
            <div
              className={`${prefixCls}-amount-detail-item ${
                feeItem?.feeFold && detailBtnVisible && collapse
                  ? `${prefixCls}-amount-detail-fold`
                  : ''
              }`}
              key={index}
            >
              <span>{feeDescription || '-'}</span>
              <span>{feeAmountDisplay || '-'}</span>
            </div>
          );
        })}
        {/* 优惠券 */}
        {hasUseableCoupon ? (
          <div
            className={`${prefixCls}-amount-detail-item`}
            onClick={() => {
              handleCouponModal && handleCouponModal(true);
            }}
          >
            <span>优惠券</span>
            {value ? (
              <div className={`${prefixCls}-amount-detail-item-right`}>
                <span style={{ color: '#FF673F' }}>
                  减 ¥{formatNumber(value / 100, 2, ',')}{' '}
                </span>
                <img src={ARROW_ICON} alt="" />
              </div>
            ) : (
              <div className={`${prefixCls}-amount-detail-item-right`}>
                <span>不使用优惠券</span>
                <img src={ARROW_ICON} alt="" />
              </div>
            )}
          </div>
        ) : (
          ''
        )}
        {/* 费项组成和展开按钮之间的分割线 条件：1未展开 2存在展开按钮 3“优惠券有展示” */}
        {collapse && detailBtnVisible && hasUseableCoupon ? (
          <div className={`${prefixCls}-amount-detail-items-bottom-line`} />
        ) : (
          ''
        )}
        {/* 展开按钮 */}
        {collapse && detailBtnVisible ? (
          <div
            onClick={() => {
              setAmtDetailsCollapse(false);
              bizTrack(
                NEW_CONFIRM_EVENT.POINT_2.eventName,
                NEW_CONFIRM_EVENT.POINT_2,
              );
            }}
            className={`${prefixCls}-amount-detail-item ${prefixCls}-amount-detail-expend-btn`}
          >
            点击查看金额明细
          </div>
        ) : null}
      </>
    );
  };

  /* onMonitorTrack 监控金额 组成 不相等的问题 */
  const monitorTimer = useRef(null);
  const onMonitor = (isEqual) => {
    clearInterval(monitorTimer.current);
    if (!isEqual) {
      const timer = setTimeout(() => {
        const allParams = composeParams();

        onMonitorTrack({
          eventName: `监控告警_次数_还款支付页金额明细与头部还款金额不一致`,
          eventParams: {
            content: `uid: ${allParams?.p_u}、repayToken: ${dataSource?.repayToken}`,
          },
        });
        clearTimeout(timer);
      }, 1000);
      monitorTimer.current = timer;
    }
  };
  useEffect(() => {
    const { repayAmtDetails } = dataSource || {};
    if (!repayAmtDetails) {
      return;
      /* 无repayAmtDetails轻资产 不上报该埋点 */
    }
    /*
      费项列表
    */
    const { feeItemList = [] } = repayAmtDetails || {};
    /*
      优惠券信息 （单位分）
    */
    const { value = 0 } = couponInfo || {};
    try {
      // 仅支持新费项字段：计算新费项组成和优惠券
      if (feeItemList?.length > 0) {
        const feeItemListAmount = feeItemList?.reduce(
          (acc, item) =>
            Number(acc) + convertToCents(item?.feeAmountDisplay || 0),
          0,
        );
        const isEqual = mainAmount === Number(feeItemListAmount) - value;

        onMonitor(isEqual);
      }
    } catch (error) {
      console.error('金额组成监控计算错误:', error);
    }
  }, [mainAmount, dataSource, couponInfo]);
  return (
    <>
      {renderNoticBar()}
      <div className={`${prefixCls}-detail-sapce`} />
      <div
        className={`${prefixCls} repayment-flex-center`}
        style={{ paddingBottom: rebateTip?.length > 0 ? '0px' : '' }}
      >
        <div className={`${prefixCls}-desc`}>{detailDesc}</div>
        <div className={`${prefixCls}-mount`}>
          <span>{formatNumber(displayAmount / 100, 2, ',')}</span>
          {/* 新灰度时，如果辅金额有提示弹窗，则主金额不需要提示弹窗 */}
          {!!mainAmountTips && <InfoDialog content={mainAmountTips} />}
          {dataSource &&
            (dataSource.repayOrderType === 'FREE_REPAY_DATE_AFTER_TODAY' ||
              dataSource.repayOrderType === 'PART_REPAY_DATE_EXCEED') && (
              <div
                className={`${prefixCls}-change-amount`}
                onClick={handleChangeAmount}
              >
                修改金额
              </div>
            )}
        </div>
        {!!subAmountTips && (
          <SubMoney amount={subAmount} infoContent={subAmountTips} />
        )}
        {/* 剩余支付时间 */}
        {timeLoad && (
          // {true && (
          <div className={`${prefixCls}-countdown`}>
            {' '}
            您已发起支付宝还款，剩余支付时间为
            <span className={`${prefixCls}-countdown__time`}>{timeLoad}</span>
          </div>
        )}

        <div className={`${prefixCls}-amount-detail`}>
          {renderRepayAmtDetails(
            dataSource,
            couponInfo,
            amtDetailsCollapse,
            onCouponModalChange,
          )}
        </div>

        {/* 返现提示 */}
        {rebateTip?.length > 0 && (
          <div className={`${prefixCls}-settle`}>
            <div className={`${prefixCls}-settle-space`} />
            <div className={`${prefixCls}-settle-title`}>
              返现提醒
              <img
                src={TIP_ICON}
                alt=""
                onClick={() => {
                  setTipModalVisible &&
                    setTipModalVisible({
                      content: rebateTipExplain,
                    });
                }}
              />
            </div>
            <div
              className={`${prefixCls}-settle-text`}
              dangerouslySetInnerHTML={{
                __html: rebateTip,
              }}
            />
          </div>
        )}
      </div>
    </>
  );
}

Detail.propTypes = {
  /** 还款数据源，包含还款金额、溢缴款、提前结清提示等信息 */
  dataSource: PropTypes.shape(),
  /** 优惠券信息，包含优惠券面额等 */
  // eslint-disable-next-line react/forbid-prop-types
  couponInfo: PropTypes.any,
  /** 是否选择使用溢缴款 */
  overpaySelect: PropTypes.bool,
  /** 倒计时结束时间戳（毫秒） */
  countDown: PropTypes.number,
  /** 倒计时结束的回调函数 */
  countOver: PropTypes.func,
  /** 修改还款金额的回调函数 */
  onChangeAmount: PropTypes.func,
  /** 实际还款金额的引用对象 */
  amountRef: PropTypes.shape({ current: PropTypes.number }),
  /** 打开提示弹窗的回调函数 */
  setTipModalVisible: PropTypes.func,
  /** 打开优惠券弹窗的回调函数 */
  onCouponModalChange: PropTypes.func,
  /** 可用优惠券数量 */
  hasUseableCoupon: PropTypes.number,
};

Detail.defaultProps = {
  dataSource: {},
  couponInfo: null,
  overpaySelect: false,
  countDown: null,
  countOver: () => {},
  onChangeAmount: () => {},
  amountRef: { current: 0 },
  setTipModalVisible: () => {},
  onCouponModalChange: () => {},
  hasUseableCoupon: 0,
};

export default Detail;
