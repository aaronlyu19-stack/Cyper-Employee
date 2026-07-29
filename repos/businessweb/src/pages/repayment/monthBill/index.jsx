import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useMemo, useRef, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';

import { rightArrowV3 } from '../img';
import { queryMonthBill } from '../services';
import styles from './index.less';
import {
  REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT,
  REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT,
} from './trackPoint';

const formatBillCycle = (billCycle) => {
  if (billCycle) {
    const year = billCycle.slice(0, 4);
    const month = billCycle.slice(4);
    const monthText = month.startsWith('0') ? month.slice(1) : month; // 去除月份前面的0
    return `${year}年${monthText}月账单明细`;
  } else {
    return '月账单明细';
  }
};

const MonthBillPage = () => {
  const track = useTrack(REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.PAGE_NAME);

  const [activeTab, setActiveTab] = useState('normalBill'); // normalBill 和 amcBill

  const [monthBillData, setMonthBillData] = useState({});

  const billItmTrackFnList = useRef([]);

  const { hasAmcBill, isMainTab } = useMemo(() => {
    const { amcBillInfo } = monthBillData || {};
    const { billInfoList, topCardInfo } = amcBillInfo || {};
    const hasAmc =
      topCardInfo &&
      !!Object.keys(topCardInfo).length &&
      billInfoList.length > 0;
    const isMain = hasAmc ? activeTab === 'normalBill' : true; // 有amc时，对比key，否则默认是主tab
    return { hasAmcBill: hasAmc, isMainTab: isMain };
  }, [activeTab, monthBillData]);

  const getMonthBillData = () => {
    const queryMonthBillSuccess = (resp) => {
      const { data = {} } = resp;
      setMonthBillData(data);
    };

    const queryMonthBillFail = (error) => {
      console.log('error', error);
    };

    const { billMonth = '' } = composeParams();

    const params = {
      billMonth,
    };

    queryMonthBill(params).then(queryMonthBillSuccess, queryMonthBillFail);
  };

  const setNav = () => {
    const { billMonth: billMonthStr = '' } = composeParams();
    const navTitle = formatBillCycle(billMonthStr);

    if (!device.isInApp) {
      document.title = navTitle;
      return;
    }

    const backHandler = () => {
      ShuheAPI.popWindow();
    };

    adaptAPI.updateNavigationBar({
      backHandler,
      navTitle,
    });
  };

  const renderTopCardArea = () => {
    const { topCardInfo = {}, amcBillInfo = {} } = monthBillData || {};
    const { topCardInfo: amcTopCardInfo } = amcBillInfo;

    const { hadRepayAmt = '', pendingRepayAmt = '' } = isMainTab
      ? topCardInfo
      : amcTopCardInfo;
    const { billMonth = '' } = composeParams();
    const monthNum = parseInt(billMonth.slice(-2), 10);

    return (
      <>
        <TopTab
          hasAmcBill={hasAmcBill}
          isMainTab={isMainTab}
          setActiveTab={setActiveTab}
        />
        <div
          className={`${styles.topCardArea} ${
            hasAmcBill ? styles.topCardAreaWithTab : ''
          }`}
        >
          <div className={styles.amountDesc}>{`${monthNum}月待还金额(元)`}</div>
          <div className={styles.pendingRepayAmount}>{pendingRepayAmt}</div>
          {Boolean(hadRepayAmt) && (
            <div className={styles.hadRepayAmount}>{hadRepayAmt}</div>
          )}
        </div>
      </>
    );
  };

  const renderBillListArea = () => {
    const { billInfoList = [] } = monthBillData || {};

    const billNum = billInfoList.length;

    const renderBillItm = (itm, index) => {
      const {
        billDay = '',
        billPendingRepayAmt = '',
        lendTotalAmt = '',
        billRepayType = '',
        repayDayDesc: overdueTag = '',
        stageStr = '',
        orderBusinessType = '',
        orderNo = '',
        billCycle: queryMonth = '',
        orderStatus = '',
      } = itm;

      const isFreeRepay = billRepayType === 'FREE_REPAY';

      const isOverdue = orderStatus === 'EXCEED';

      const billItmTrack = () => {
        if (isFreeRepay) {
          track({
            eventKey:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.FREE_REPAY_TAG_EXPOSURE.key,
            eventType:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.FREE_REPAY_TAG_EXPOSURE
                .type,
            behaviorName:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.FREE_REPAY_TAG_EXPOSURE.value(),
          });
        }

        if (isOverdue) {
          track({
            eventKey:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.OVERDUE_TAG_EXPOSURE.key,
            eventType:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.OVERDUE_TAG_EXPOSURE.type,
            behaviorName:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.OVERDUE_TAG_EXPOSURE.value(),
          });
        }

        const originTrackExtraData =
          REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT.BILL_ITEM_EXPOSURE.extraData(
            {
              order_no: orderNo,
            },
          );

        track({
          eventKey:
            REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT.BILL_ITEM_EXPOSURE.key,
          eventName:
            REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT.BILL_ITEM_EXPOSURE.value(),
          eventType:
            REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT.BILL_ITEM_EXPOSURE.type,
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });
      };

      billItmTrackFnList.current.push(billItmTrack);

      const handleRightClick = () => {
        const isEnjoyPayBill = orderBusinessType === 'DCP';

        const originTrackExtraData =
          REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT.BILL_ITEM_RIGHT_CLICK.extraData(
            {
              order_no: orderNo,
            },
          );

        track({
          eventKey:
            REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT.BILL_ITEM_RIGHT_CLICK
              .key,
          eventName:
            REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT.BILL_ITEM_RIGHT_CLICK.value(),
          eventType:
            REPAYMENT_MONTH_BILL_PAGE_EXTRA_TRACK_POINT.BILL_ITEM_RIGHT_CLICK
              .type,
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });

        if (isEnjoyPayBill) {
          track({
            eventKey:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.DCP_DETAIL_ENTRY_CLICK.key,
            eventType:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.DCP_DETAIL_ENTRY_CLICK.type,
            behaviorName:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.DCP_DETAIL_ENTRY_CLICK.value(),
          });

          // 还享花账单走还享花账单主页
          let jumpUrl = `${window.origin}/businessweb/dcpBill`;
          if (device.mpaas) {
            jumpUrl = 'huanbei://mPaaS/dcpBill';
          }
          const queryParams = `?titleBarHidden=1&billTypeEnum=HISTORY&billMonthStr=${queryMonth}`;
          const jumpToDcpBillUrl = `${jumpUrl}${queryParams}`;
          console.log('jumpToDcpBillUrl2: ', jumpToDcpBillUrl);
          ShuheAPI.openUrl(jumpToDcpBillUrl);
        } else {
          track({
            eventKey:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.LOAN_DETAIL_ENTRY_CLICK.key,
            eventType:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.LOAN_DETAIL_ENTRY_CLICK
                .type,
            behaviorName:
              REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.LOAN_DETAIL_ENTRY_CLICK.value(),
          });

          // 普通账单走借款详情页
          const borrowDetailParams = `?orderNo=${orderNo}&titleBarHidden=1&enableRepaymentType=1`; // enableRepaymentType 标识当前为新版本,进入详情页携带该参数时，查询详情需携带repaymentType参数
          const borrowDetailUrlPath = `/businessweb/tradeRecord-loanDetail${borrowDetailParams}`;
          if (device.mpaas) {
            const encodeUrlPath = encodeURIComponent(borrowDetailUrlPath);
            const borrowDetailUrlInMpaas = `huanbei://lc/wm?relativeUrl=${encodeUrlPath}`;
            console.log('borrowDetailUrlInMpaas2: ', borrowDetailUrlInMpaas);
            // mpaas内让客户端帮忙拼接域名
            ShuheAPI.openUrl(borrowDetailUrlInMpaas);
          } else {
            const borrowDetailUrlInWeb = `${window.origin}${borrowDetailUrlPath}`;
            console.log('borrowDetailUrlInWeb2: ', borrowDetailUrlInWeb);
            ShuheAPI.openUrl(borrowDetailUrlInWeb);
          }
        }
      };

      return (
        <div key={index} className={styles.ItmBox}>
          <div className={styles.ItmTitleBox}>
            <div className={styles.day}>{billDay}</div>
            {isOverdue && Boolean(overdueTag) && (
              <div className={styles.overdueTag}>{overdueTag}</div>
            )}
            {isFreeRepay && <div className={styles.freeRepayTag}>灵活还款</div>}
          </div>
          <div className={styles.ItmContentBox}>
            <div className={styles.leftBox}>
              <div className={styles.lendAmt}>{lendTotalAmt}</div>
              <div
                className={styles.lendInfo}
              >{`${stageStr} ${billPendingRepayAmt}`}</div>
            </div>
            <div className={styles.rightBox} onClick={handleRightClick}>
              <div className={styles.desc}>详情</div>
              <img className={styles.icon} src={rightArrowV3} />
            </div>
          </div>
        </div>
      );
    };

    return (
      <>
        {billNum ? (
          <div
            className={`${styles.billListArea} ${
              isMainTab ? '' : styles.listHidden
            }`}
          >
            <div
              className={styles.billListAreaTitle}
            >{`当月共有账单${billNum}笔`}</div>
            <div className={styles.billListAreaContent}>
              {billInfoList.map(renderBillItm)}
            </div>
          </div>
        ) : null}
        <AmcBillListArea
          monthBillData={monthBillData}
          isMainTab={isMainTab}
          hasAmcBill={hasAmcBill}
        />
      </>
    );
  };

  const renderBottomArea = () => {
    const { billInfoList = [], amcBillInfo } = monthBillData || {};
    const { billInfoList: amcBillInfoList = [] } = amcBillInfo || {};

    const billN = isMainTab ? billInfoList.length : amcBillInfoList.length;

    return billN ? <div className={styles.bottomArea}>没有更多了</div> : null;
  };

  useEffect(() => {
    track({
      eventKey: REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.PAGE_EXPOSURE.key,
      eventType: REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.PAGE_EXPOSURE.type,
      behaviorName: REPAYMENT_MONTH_BILL_PAGE_TRACK_POINT.PAGE_EXPOSURE.value(),
    });

    setNav();
    getMonthBillData();
  }, []);

  useEffect(() => {
    // 优化曝光埋点逻辑
    billItmTrackFnList.current.forEach((fn) => fn && fn());
    billItmTrackFnList.current = [];
  }, [monthBillData]);

  return (
    <div className={styles.monthBillPage}>
      <div className={styles.dividerV2} />

      {renderTopCardArea()}

      <div className={styles.dividerV2} />

      {renderBillListArea()}

      <div className={styles.divider} />

      {renderBottomArea()}

      <div className={styles.dividerV2} />
    </div>
  );
};

export default MonthBillPage;

const TopTab = ({ hasAmcBill, isMainTab, setActiveTab: setTab }) => {
  return hasAmcBill ? (
    <div className={styles.cardTabArea}>
      <div
        onClick={() => setTab?.('normalBill')}
        className={`${styles.cardTab} ${isMainTab ? styles.activeTab : ''}`}
      >
        应还账单
      </div>
      <div
        onClick={() => setTab?.('amcBill')}
        className={`${styles.cardTab} ${isMainTab ? '' : styles.activeTab}`}
      >
        其他服务费
      </div>
    </div>
  ) : null;
};

const AmcBillListArea = ({ monthBillData, isMainTab }) => {
  const { amcBillInfo } = monthBillData || {};
  const { billInfoList = [] } = amcBillInfo || {};

  const billNum = billInfoList?.length;

  const renderBillItm = (itm, index) => {
    const {
      billDay = '',
      // billPendingRepayAmt = '',
      lendTotalAmt = '',
      // billRepayType = '',
      // repayDayDesc: overdueTag = '',
      // stageStr = '',
      orderBusinessType = '',
      orderNo = '',
      billCycle: queryMonth = '',
      // orderStatus = '',
      billPendingDesc,
    } = itm;

    // const isFreeRepay = billRepayType === 'FREE_REPAY';

    // const isOverdue = orderStatus === 'EXCEED';

    const handleRightClick = () => {
      const isEnjoyPayBill = orderBusinessType === 'DCP';

      if (isEnjoyPayBill) {
        // 还享花账单走还享花账单主页
        let jumpUrl = `${window.origin}/businessweb/dcpBill`;
        if (device.mpaas) {
          jumpUrl = 'huanbei://mPaaS/dcpBill';
        }
        const queryParams = `?titleBarHidden=1&billTypeEnum=HISTORY&billMonthStr=${queryMonth}`;
        const jumpToDcpBillUrl = `${jumpUrl}${queryParams}`;
        ShuheAPI.openUrl(jumpToDcpBillUrl);
      } else {
        // 普通账单走借款详情页
        const borrowDetailParams = `?orderNo=${orderNo}&titleBarHidden=1`;
        const borrowDetailUrlPath = `/businessweb/tradeRecord-amcDetail${borrowDetailParams}`;
        if (device.mpaas) {
          const encodeUrlPath = encodeURIComponent(borrowDetailUrlPath);
          const borrowDetailUrlInMpaas = `huanbei://lc/wm?relativeUrl=${encodeUrlPath}`;
          // mpaas内让客户端帮忙拼接域名
          ShuheAPI.openUrl(borrowDetailUrlInMpaas);
        } else {
          const borrowDetailUrlInWeb = `${window.origin}${borrowDetailUrlPath}`;
          ShuheAPI.openUrl(borrowDetailUrlInWeb);
        }
      }
    };

    return (
      <div key={index} className={styles.ItmBox}>
        <div className={styles.ItmTitleBox}>
          <div className={styles.day}>{billDay}</div>
          {/* {isOverdue && Boolean(overdueTag) && (
            <div className={styles.overdueTag}>{overdueTag}</div>
          )} */}
          {/* {isFreeRepay && <div className={styles.freeRepayTag}>灵活还款</div>} */}
        </div>
        <div className={styles.ItmContentBox}>
          <div className={styles.leftBox}>
            <div className={styles.lendAmt}>{lendTotalAmt}</div>
            <div className={styles.lendInfo}>{billPendingDesc}</div>
          </div>
          <div className={styles.rightBox} onClick={handleRightClick}>
            <div className={styles.desc}>详情</div>
            <img className={styles.icon} src={rightArrowV3} />
          </div>
        </div>
      </div>
    );
  };

  return billNum ? (
    <div
      className={`${styles.billListArea} ${isMainTab ? styles.listHidden : ''}`}
    >
      <div
        className={styles.billListAreaTitle}
      >{`当月共有服务费账单${billNum}笔`}</div>
      <div className={styles.billListAreaContent}>
        {billInfoList.map(renderBillItm)}
      </div>
    </div>
  ) : null;
};
