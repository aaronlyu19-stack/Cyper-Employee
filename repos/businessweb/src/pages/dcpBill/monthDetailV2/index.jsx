import './index.less';

import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useRef, useState } from 'react';

import { TipsModal } from '@/components';
import adaptAPI from '@/lib/adaptAPI';
import { setPageDidVisibleCallback, useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';

import EarlySettleDialog from '../components/reapyDialog';
import {
  clearBg,
  moreInfoIcon,
  overdue,
  rightArrowIcon,
  tagIcon,
} from '../imgs';
import {
  getMyBillMonthDetailDataV2,
  setMemory,
  submitRepayBill,
} from '../services';
import { TRACK_POINT } from '../trackPoint';

const BILL_STATUS_MAP = {
  CLEAR: 'CLEAR', // 结清
  UN_CLEAR: 'UN_CLEAR', // 未结清
  OVERDUE: 'OVERDUE', // 逾期
  THIRD_PAYING: 'THIRD_PAYING', // 还款中
};

const REPAY_DAY_STATUS_MAP = {
  CURRENT_DAY: 'CURRENT_DAY', // 当天
  AFTER_REPAY_DAY: 'AFTER_REPAY_DAY', // 还款日之后-逾期
  BEFORE_REPAY_DAY: 'BEFORE_REPAY_DAY', // 还款日之前
};

const PAGE_NAME = '还享花账单详情页';

const DcpMonthDetailV2 = () => {
  const prefixCls = 'dcpMonthDetailV2';
  const track = useTrack(PAGE_NAME);

  const [monthBillDetailData, setMonthBillDetailData] = useState({});
  const [tipsModalVisible, setTipsModalVisible] = useState(false);
  const tipsModalConfig = useRef({});
  const [earlyRepayData, setEarlyRepayData] = useState();

  const getMonthBillDetailPageData = () => {
    const getMyBillMonthDetailDataV2Success = (resp) => {
      const { data = {} } = resp || {};
      const { topCardInfo = {} } = data || {};
      const { topTitle = '' } = topCardInfo || {};
      setNav(topTitle || '本月详情');
      setMonthBillDetailData(data);
    };

    const getMyBillMonthDetailDataV2Fail = (err) => {
      console.log(err);
      Toast.info(err?.message || '系统繁忙，请重试');
    };

    const { queryMonth } = composeParams();
    getMyBillMonthDetailDataV2({
      queryMonth,
    }).then(getMyBillMonthDetailDataV2Success, getMyBillMonthDetailDataV2Fail);
  };

  const setNav = (title) => {
    document.title = title;
    adaptAPI.updateNavigationBar({
      navTitle: title || '',
      backHandler: () => {
        track({
          eventKey: TRACK_POINT.DCP_BILL_MONTH_DETAIL_NAV_BACK_CLICK.key,
          eventType: TRACK_POINT.DCP_BILL_MONTH_DETAIL_NAV_BACK_CLICK.type,
          behaviorName: TRACK_POINT.DCP_BILL_MONTH_DETAIL_NAV_BACK_CLICK.value,
        });

        ShuheAPI.popWindow();
      },
    });
  };

  const submitDataAndJumpToRepayConfirmPage = () => {
    const submitSuccess = (resp) => {
      const { data = {} } = resp || {};
      if (data?.showDialog) {
        setEarlyRepayData({
          data,
          productType: billParams?.productType,
        });
        return false;
      }
      const setMemoSuccess = (res) => {
        const { data: memoData = {} } = res || {};
        const { key = '' } = memoData || {};

        let jumpUrlToConfirmPage = `${window.origin}/businessweb/repayment-confirm?confirmKey=${key}`;

        if (device.mpaas) {
          jumpUrlToConfirmPage = `huanbei://mPaaS/repaymentConfirm?confirmKey=${key}`;
        }

        // console.log('jumpUrlToConfirmPage 3: ', jumpUrlToConfirmPage);

        ShuheAPI.openUrl(jumpUrlToConfirmPage, null, { beginFlow: true });
      };

      const setMemoFail = (err) => {
        Toast.info(err?.message || '系统异常，请稍后再试', '', 1000);
      };

      const saveData = JSON.stringify(data);
      setMemory({
        key: saveData,
      }).then(setMemoSuccess, setMemoFail);
    };

    const submitFail = (err) => {
      Toast.info(err?.message || '系统繁忙，请重试', '', 1000);
    };

    const {
      currentMonthPendingRepayInfo = {},
      topCardInfo = {},
      thirdPaying = false,
    } = monthBillDetailData || {};
    const { billCycle = [] } = currentMonthPendingRepayInfo || {};
    const { pendingRepayTotalAmt = 0 } = topCardInfo || {};

    const billCycleList = Array.from(billCycle);
    const PRODUCT_TYPE = 'ENJOY_PAY';

    const billParams = {
      billCycleList,
      productType: PRODUCT_TYPE,
      totalAmount: pendingRepayTotalAmt,
      displayReserve: false,
    };

    // console.log('billParams: ', billParams);

    const isPending = thirdPaying;
    if (isPending) {
      // 有分期在还款中，不提交
      Toast.info('您有还款处理中的订单，请勿重复发起还款');
      return;
    }

    Loading.show();
    submitRepayBill(billParams)
      .then(submitSuccess, submitFail)
      .finally(Loading.hide);
  };

  const renderTopRepayInfoCard = () => {
    const topCardPrefixCls = `${prefixCls}-topCard`;
    const topCardPrefixClsV2 = `${prefixCls}-topCardClear`;

    const {
      topCardInfo = {},
      billStatus = '',
      hadRepayAmtInfo = {},
    } = monthBillDetailData || {};
    const {
      topLeftTitle = '',
      repayDate = '',
      pendingRepayTotalAmtStr = '',
    } = topCardInfo;

    const { repayAmtStr = '', repayExplain } = hadRepayAmtInfo || {};

    const isClear = BILL_STATUS_MAP.CLEAR === billStatus;

    const isOverdue = BILL_STATUS_MAP.OVERDUE === billStatus;

    const handleIconClick = () => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_MONTH_DETAIL_REPAY_AMOUNT_CLICK.key,
        eventType: TRACK_POINT.DCP_BILL_MONTH_DETAIL_REPAY_AMOUNT_CLICK.type,
        behaviorName:
          TRACK_POINT.DCP_BILL_MONTH_DETAIL_REPAY_AMOUNT_CLICK.value,
      });

      tipsModalConfig.current = {
        position: 'center',
        content: repayExplain,
        btns: [{ text: '知道了', onClick: () => setTipsModalVisible(false) }],
      };
      setTipsModalVisible(true);
    };

    if (isClear) {
      return (
        <div className={topCardPrefixClsV2}>
          <div className={`${topCardPrefixClsV2}-imgBox`}>
            <img
              className={`${topCardPrefixClsV2}-imgBox__img`}
              src={clearBg}
            />
          </div>
          <div className={`${topCardPrefixClsV2}-title`}>账单已结清</div>
        </div>
      );
    } else {
      const repayDataStyle = {
        color: isOverdue ? '#E02020' : '#FF673F',
      };

      return (
        <div className={topCardPrefixCls}>
          {isOverdue && (
            <img className={`${topCardPrefixCls}-overdueImg`} src={overdue} />
          )}
          {topLeftTitle && (
            <div className={`${topCardPrefixCls}-title`}>{topLeftTitle}</div>
          )}
          {pendingRepayTotalAmtStr && (
            <div className={`${topCardPrefixCls}-value`}>
              {pendingRepayTotalAmtStr}
            </div>
          )}
          <div className={`${topCardPrefixCls}-descArea`}>
            {repayAmtStr && (
              <div
                className={`${topCardPrefixCls}-descArea__pendingRepayTotalAmtStr`}
              >
                {repayAmtStr}
              </div>
            )}
            {repayExplain && (
              <div className={`${topCardPrefixCls}-descArea__iconBox`}>
                <img
                  src={moreInfoIcon}
                  className={`${topCardPrefixCls}-descArea__icon`}
                  onClick={handleIconClick}
                />
              </div>
            )}
            {repayDate && (
              <div
                className={`${topCardPrefixCls}-descArea__repayDate`}
                style={repayDataStyle}
              >
                {repayDate}
              </div>
            )}
          </div>
        </div>
      );
    }
  };

  const renderContentListItm = (itm, idx, origin) => {
    const contentListItmCls = `${prefixCls}-contentList-itm`;
    const isLast = idx === origin.length - 1;
    const {
      stageStr = '',
      repayTimeStr = '',
      repayAmtStr = '',
      merchantName = '',
      hadRepayAmtStr = '',
    } = itm || {};

    const repayAmtDesc = hadRepayAmtStr || repayTimeStr;

    const handleClickCellRight = (i) => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_MONTH_DETAIL_ORDER_DETAIL_CLICK.key,
        eventType: TRACK_POINT.DCP_BILL_MONTH_DETAIL_ORDER_DETAIL_CLICK.type,
        behaviorName:
          TRACK_POINT.DCP_BILL_MONTH_DETAIL_ORDER_DETAIL_CLICK.value,
      });

      const { billId = '', billNo = '', billType = 'NORMAL' } = i || {};
      const queryParams = `billId=${billId}&billNo=${billNo}&billType=${billType}`;
      let jumpToBillDetailV2 = `${window.origin}/businessweb/dcpBill-detailV2?${queryParams}`;
      if (device.mpaas) {
        jumpToBillDetailV2 = `huanbei://mPaaS/dcpBillDetailV2?${queryParams}`;
      }

      // console.log('jumpToBillDetailV2: ', jumpToBillDetailV2);
      ShuheAPI.openUrl(jumpToBillDetailV2);
    };

    return (
      <div key={idx} className={contentListItmCls}>
        <div
          className={`${contentListItmCls}-cell`}
          style={isLast ? { borderBottom: 'none' } : {}}
        >
          <div className={`${contentListItmCls}-cell__left`}>
            <div className={`${contentListItmCls}-cell__left-desc`}>
              {stageStr} {merchantName || ''}
            </div>
            {Boolean(repayAmtDesc) && (
              <div className={`${contentListItmCls}-cell__left-repayTime`}>
                {repayAmtDesc}
              </div>
            )}
          </div>
          <div
            className={`${contentListItmCls}-cell__right`}
            onClick={() => handleClickCellRight(itm)}
          >
            <div className={`${contentListItmCls}-cell__right-amountContainer`}>
              <div
                className={`${contentListItmCls}-cell__right-amountContainer__value`}
              >
                {repayAmtStr}
              </div>
            </div>
            <div className={`${contentListItmCls}-cell__right-arrowContainer`}>
              <img
                className={`${contentListItmCls}-cell__right-arrowImg`}
                src={rightArrowIcon}
              />
            </div>
          </div>
        </div>
      </div>
    );
  };

  const renderContentList = () => {
    const contentListCls = `${prefixCls}-contentList`;

    const {
      currentMonthPendingRepayInfo = {},
      hadRepayAmtInfo = {},
      billStatus = '',
    } = monthBillDetailData || {};

    const { pendingRepayInfoList = [] } = currentMonthPendingRepayInfo || {};
    const { repayAmtStr = '' } = hadRepayAmtInfo || {};

    const isCleared = BILL_STATUS_MAP.CLEAR === billStatus;

    return (
      <div className={contentListCls}>
        {Boolean(pendingRepayInfoList.length) && (
          <div className={`${contentListCls}-listHeader`}>
            <div className={`${contentListCls}-listHeader__left`}>{`${
              isCleared ? '本月已还' : '本月待还'
            }`}</div>
            {isCleared && repayAmtStr && (
              <div className={`${contentListCls}-listHeader__right`}>
                {repayAmtStr}
              </div>
            )}
          </div>
        )}
        {pendingRepayInfoList.map(renderContentListItm)}
      </div>
    );
  };

  const renderBottomArea = (btnName) => {
    const bottomAreaCls = `${prefixCls}-bottomArea`;

    const handleEarlyRepaySubmitClick = () => {
      submitDataAndJumpToRepayConfirmPage();
    };

    return (
      <div className={bottomAreaCls}>
        <div className={`${bottomAreaCls}-btnBox`}>
          <div
            className={`${bottomAreaCls}-btnBox__btn`}
            onClick={handleEarlyRepaySubmitClick}
          >
            {btnName || '提前还款'}
          </div>
        </div>
      </div>
    );
  };

  const renderBottomBtn = () => {
    const bottomBtnCls = `${prefixCls}-bottomBtn`;
    const { bottomButton = {} } = monthBillDetailData || {};
    const {
      repayDayStatus = '',
      topRightTag = '',
      buttonName = '',
    } = bottomButton || {};

    const isOverdue = REPAY_DAY_STATUS_MAP.AFTER_REPAY_DAY === repayDayStatus;

    const handleSubmitClick = () => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_MONTH_DETAIL_REPAYMENT_BUTTON_CLICK.key,
        eventType:
          TRACK_POINT.DCP_BILL_MONTH_DETAIL_REPAYMENT_BUTTON_CLICK.type,
        behaviorName:
          TRACK_POINT.DCP_BILL_MONTH_DETAIL_REPAYMENT_BUTTON_CLICK.value,
      });

      submitDataAndJumpToRepayConfirmPage();
    };

    return (
      <div className={bottomBtnCls}>
        <div className={`${bottomBtnCls}-btn`} onClick={handleSubmitClick}>
          <div className={`${bottomBtnCls}-btn__desc`}>
            {buttonName || '立即还款'}
          </div>
          {isOverdue && topRightTag && (
            <div className={`${bottomBtnCls}-btn__btnTag`}>
              <div className={`${bottomBtnCls}-btn__btnTag__desc`}>
                {topRightTag}
              </div>
              <img
                className={`${bottomBtnCls}-btn__btnTag__img`}
                src={tagIcon}
              />
            </div>
          )}
        </div>
      </div>
    );
  };

  const renderBottomBtnArea = () => {
    const { bottomButton = {}, billStatus = '' } = monthBillDetailData || {};
    const { repayDayStatus = '', buttonName = '' } = bottomButton || {};
    const isOverdue = REPAY_DAY_STATUS_MAP.AFTER_REPAY_DAY === repayDayStatus;
    const isClear = BILL_STATUS_MAP.CLEAR === billStatus;
    const isTodayRepay = REPAY_DAY_STATUS_MAP.CURRENT_DAY === repayDayStatus;
    const isEarlyRepay =
      REPAY_DAY_STATUS_MAP.BEFORE_REPAY_DAY === repayDayStatus;

    if (isClear) {
      return <div />;
    }

    if (isOverdue || isTodayRepay) {
      return renderBottomBtn();
    }

    if (isEarlyRepay) {
      return renderBottomArea(buttonName);
    }
  };

  const renderSafeArea = () => {
    const safeAreaCls = `${prefixCls}-safeArea`;
    return <div className={safeAreaCls} />;
  };

  useEffect(() => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_MONTH_DETAIL_PAGE_EXPLOSURE.key,
      eventType: TRACK_POINT.DCP_BILL_MONTH_DETAIL_PAGE_EXPLOSURE.type,
      behaviorName: TRACK_POINT.DCP_BILL_MONTH_DETAIL_PAGE_EXPLOSURE.value,
    });

    setNav();

    setPageDidVisibleCallback(getMonthBillDetailPageData);

    getMonthBillDetailPageData();
  }, []);

  return (
    <div className={prefixCls}>
      {renderTopRepayInfoCard()}
      {renderContentList()}
      {renderBottomBtnArea()}
      {renderSafeArea()}
      {tipsModalVisible && <TipsModal {...tipsModalConfig.current} />}
      <EarlySettleDialog
        earlyRepayData={earlyRepayData}
        setEarlyRepayData={setEarlyRepayData}
      />
    </div>
  );
};

export default DcpMonthDetailV2;
