import { device } from '@shuhejs/device';
import { useEffect, useMemo } from 'react';

import { NOTICE_ICON } from '../../../images';
import { NOTICE_ACTICE_MAP, REPAY_STATUS_MAP } from '../../constant';
import styles from './style.less';

export const compareAppVersion = () => {
  /** 非app环境 无法添加日程 */
  if (!device.isInApp) {
    return false;
  }
  /**
   * app环境
   * 判断内部版本号
   * 支持日历的版本或最新版本
   * ios
   * 还享花版本：3.24.0  1053201
   * 还享借版本：3.20.0   1053202
   * 还呗：1053400（最新）
   * android
   * 还享花版本：3.25.0  1053302（最新）
   * 还享借版本：3.21.0   1053303（最新）
   * 还呗：1053301
   */
  if (device?.innerVersion && Number(device?.innerVersion) < 1053202) {
    return false;
  }
  return true;
};

export const formatNoticeBarData = (
  dataSource: any,
  needAddRepayNotice: boolean,
  calendarData: any,
) => {
  const endData = [];
  const { repayRemindItem, middleRepayButtonInfoItem, orderStatus } =
    dataSource || {};
  // 引导栏信息
  if (middleRepayButtonInfoItem?.itemGuideTips) {
    endData.push({
      icon: middleRepayButtonInfoItem?.itemGuideIconUrl,
      text: middleRepayButtonInfoItem?.itemGuideTips,
      btntext: middleRepayButtonInfoItem?.buttonName,
      orderStatus,
      actionType: NOTICE_ACTICE_MAP.TO_REPAY,
    });
  }
  // 提醒添加info
  if (
    repayRemindItem?.repayRemindAddTips &&
    needAddRepayNotice &&
    calendarData &&
    compareAppVersion()
  ) {
    endData.push({
      icon: repayRemindItem?.repayRemindIconUrl,
      text: repayRemindItem?.repayRemindAddTips,
      btntext: '去添加',
      actionType: NOTICE_ACTICE_MAP.TO_ADD_DATE,
    });
  }
  // console.log('debug-list', endData);
  return endData;
};

export const NoticeBarCom = ({
  track,
  trackExtra,
  dataSource,
  data = {},
  actions = {},
}: any) => {
  const { icon, text, btntext, orderStatus, actionType } = data;

  const handleClick = () => {
    if (orderStatus) {
      if (orderStatus === REPAY_STATUS_MAP.OVERDATE) {
        track('page134_32_684');
        track('page81_8_818');
      }
      if (orderStatus === REPAY_STATUS_MAP.REPAY_PROCESS_REMIND) {
        track('page134_39_691');
      }
      if (
        orderStatus !== REPAY_STATUS_MAP.OVERDATE &&
        orderStatus !== REPAY_STATUS_MAP.REPAY_PROCESS_REMIND
      ) {
        track('page134_31_683');
        const { middleRepayButtonInfoItem = {} } = dataSource || {};
        const { pendingRepayPlanNoList = [] } = middleRepayButtonInfoItem;
        trackExtra?.('page81_3_813', {
          stage_no: pendingRepayPlanNoList,
        });
      }
    }
    // 处理中，无操作
    if (orderStatus === REPAY_STATUS_MAP.REPAY_PROCESS_REMIND) {
      return;
    }
    const action = actions?.[actionType];
    action && action(true); // 为还款操作时 - 传入true，此时会依据该提示栏信息提交期望还款的期数
  };

  const getExtraClass = (baseClass: string) => {
    if (actionType === NOTICE_ACTICE_MAP.TO_ADD_DATE) {
      return `${styles[baseClass]} ${styles?.[`${baseClass}Reverse`]}`;
    }
    if (orderStatus === REPAY_STATUS_MAP.REPAY_PROCESS_REMIND) {
      return `${styles[baseClass]} ${styles?.[`${baseClass}Disable`]}`;
    }
    if (orderStatus === REPAY_STATUS_MAP.OVERDATE) {
      return `${styles[baseClass]} ${styles?.[`${baseClass}Warn`]}`;
    }
    return styles[baseClass];
  };

  useEffect(() => {
    /*
      逾期的还款栏位曝光
    */
    if (orderStatus === REPAY_STATUS_MAP.OVERDATE) {
      track('page134_29_681');
      const { middleRepayButtonInfoItem = {} } = dataSource || {};
      const { pendingRepayPlanNoList = [] } = middleRepayButtonInfoItem;
      trackExtra?.('page81_2_812', {
        stage_no: pendingRepayPlanNoList,
      });
    }
    if (orderStatus === REPAY_STATUS_MAP.REPAY_PROCESS_REMIND) {
      track('page134_38_690');
    }
    /*
      非逾期的还款栏位曝光
    */
    if (
      orderStatus &&
      orderStatus !== REPAY_STATUS_MAP.OVERDATE &&
      orderStatus !== REPAY_STATUS_MAP.REPAY_PROCESS_REMIND
    ) {
      track('page134_30_682');
    }
  }, []);

  return (
    <div className={getExtraClass('noticeContainer')}>
      <img className={styles.noticeIcon} src={icon || NOTICE_ICON} />
      <div
        className={styles.noticeText}
        dangerouslySetInnerHTML={{
          __html: text,
        }}
      />
      <div
        className={getExtraClass('noticeBtn')}
        data-testid={
          actionType === NOTICE_ACTICE_MAP.TO_REPAY
            ? 'loan-detail-middle-repay-button'
            : undefined
        }
        onClick={handleClick}
      >
        {btntext}
      </div>
    </div>
  );
};

const NoticeBarComs = (props: any) => {
  const {
    loanDetailStore = {},
    dataSource = {},
    actions = {},
    track,
    trackExtra,
  } = props;
  const { orderStatus } = dataSource;
  const noticeList = useMemo(() => {
    const { needAddRepayNotice, calendarData } = loanDetailStore;
    return formatNoticeBarData(dataSource, needAddRepayNotice, calendarData);
  }, [dataSource, loanDetailStore]);

  if (
    [
      REPAY_STATUS_MAP.CLEAR,
      REPAY_STATUS_MAP.FAILED,
      REPAY_STATUS_MAP.PROCESSING,
    ].includes(orderStatus)
  ) {
    return null;
  }
  return (
    <>
      {noticeList?.map((item: any, index: number) => {
        if (!item) {
          return null;
        }
        return (
          <NoticeBarCom
            key={`noticeBar_${index}`}
            data={item}
            actions={actions}
            track={track}
            trackExtra={trackExtra}
            dataSource={dataSource}
          />
        );
      })}
    </>
  );
};
export default NoticeBarComs;
