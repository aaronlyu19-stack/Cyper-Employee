/* eslint-disable @typescript-eslint/no-unused-vars */
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useRef, useState } from 'react';

import { Dialog2 } from '@/components';
// import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';

import { ModalTip } from '../../../components';
import { infoDetailIcon, noteIcon, rightArrowV2 } from '../../../img';
import styles from './index.less';

const STAGE_REPAY_STATUS_MAP = {
  THIRD_PAYING: 'THIRD_PAYING', // 还款处理中
  EXCEED: 'EXCEED', // 逾期
};

const BILL_TYPE_MAP = {
  ENJOY_PAY: 'ENJOY_PAY', // 还享花账单
  LOAN: 'LOAN', // 普通账单
};

const hiddenStyl = {
  display: 'none',
};

const AmcOrderItem = (props) => {
  // const track = useTrack(REPAYMENT_PAGE_TRACK_POINT.PAGE_NAME);
  const { dataSource, onRepayBtn } = props;
  const { billRepayInfoList: stageList = [] } = dataSource || {};

  const tipModalConfig = useRef({});
  const [tipModalVisible, setTipModalVisible] = useState(false);

  const generateTipModalConfig = (content) => {
    const config = {
      content,
      buttons: [
        {
          name: '我知道了',
          onClick: () => {
            setTipModalVisible(false);
          },
        },
      ],
    };

    tipModalConfig.current = config;
  };

  const renderOrderTitle = () => {
    const { billTitle = '', billType = '', orderNo = '' } = dataSource || {};
    // const isNegotiateRepay = stageList.some((itm) => itm.negotiateRepay); // 是否为协商还款，amc中永远为false
    // const isEnjoyPay = billType === BILL_TYPE_MAP.ENJOY_PAY; // 是否为还享花账单，amc中永远为false

    const handleBillTitleRightClick = () => {
      // amc 账单 进入其他服务费详情
      const { channel = '' } = composeParams();
      const borrowDetailParams = `orderNo=${orderNo}&channel=${channel}&titleBarHidden=1`;
      const borrowDetailUrlPath = `/businessweb/tradeRecord-amcDetail?${borrowDetailParams}`; // TODO
      if (device.mpaas) {
        const encodeUrlPath = encodeURIComponent(borrowDetailUrlPath);
        const borrowDetailUrlInMpaas = `huanbei://lc/wm?relativeUrl=${encodeUrlPath}`;
        console.log('borrowDetailUrlInMpaas: ', borrowDetailUrlInMpaas);
        // mpaas内让客户端帮忙拼接域名
        ShuheAPI.openUrl(borrowDetailUrlInMpaas);
      } else {
        const borrowDetailUrlInWeb = `${window?.origin}${borrowDetailUrlPath}`;
        console.log('borrowDetailUrlInWeb: ', borrowDetailUrlInWeb);
        ShuheAPI.openUrl(borrowDetailUrlInWeb);
      }
    };

    return (
      <div className={`${styles.orderTitleBox}`}>
        <div className={styles.orderTitleDivider} />
        <div className={styles.titleBox} onClick={handleBillTitleRightClick}>
          <div className={styles.titleLeft}>
            <img className={styles.noteIcon} src={noteIcon} />
            <div className={styles.leftText}>{billTitle}</div>
            <img className={styles.arrowIcon} src={rightArrowV2} />
          </div>
        </div>
      </div>
    );
  };

  const renderStageItem = (itm, index, originStageList) => {
    const {
      currentBillRepayInfo = '',
      repayAmtStr = '',
      repayDateTag = '',
      exceedDaysTag = '',
      planStatus = '',
      supportPay = false, // 这里与普通账单不同，默认为false，只有true时才展示按钮
      repayButtonUnSupportExplain = '',
      rebateDesc = '',
      hadRepayAmtStr = '',
      hadRepayAmtExplain = '',
      orderNo: trackON = '',
      pendingNo: trackStageNo = '',
      uncooperativeAsset = false,
    } = itm;

    const isRepayInit = planStatus === STAGE_REPAY_STATUS_MAP.THIRD_PAYING; // 处理中

    const isOverdue = planStatus === STAGE_REPAY_STATUS_MAP.EXCEED; // 逾期

    const handleRepayBtnClick = () => {
      if (supportPay) {
        // 这里是找出全部逾期分期，用于合并还款，但amc还款暂未要求该逻辑，直接取选中的这一期，进行还款即可。
        // const overdueStageList = originStageList.filter(
        //   (overdueStage) =>
        //     overdueStage?.planStatus === STAGE_REPAY_STATUS_MAP.EXCEED,
        // );
        const overdueStageList = [];
        onRepayBtn?.({
          clickStage: itm,
          isOverdueStage: isOverdue,
          overdueStageList,
        });
      } else {
        // 不合作资方弹窗
        if (uncooperativeAsset) {
          Dialog2.show({
            content: (
              <div
                // eslint-disable-next-line react/no-danger
                dangerouslySetInnerHTML={{
                  __html: repayButtonUnSupportExplain,
                }}
              />
            ),
            title: '重要提示',
            confirmText: '我知道了',
            showCancelButton: false,
          });
          return;
        }
        generateTipModalConfig(repayButtonUnSupportExplain || '暂时不支持支付');
        setTipModalVisible(true);
      }
    };

    const handleInfoDetailClick = () => {
      generateTipModalConfig(hadRepayAmtExplain || '');
      setTipModalVisible(true);
    };

    return (
      <div key={index} className={styles.stageBox}>
        <div className={styles.stageLeft}>
          <div className={styles.stageInfoBox}>
            <div className={styles.stageInfo}>{currentBillRepayInfo}</div>
            <span
              className={`${styles.stageTag} ${
                isOverdue ? styles.stageTagOverdue : ''
              }`}
              style={exceedDaysTag ? {} : hiddenStyl}
            >
              {exceedDaysTag}
            </span>
          </div>
          <div className={styles.stageAmount}>
            <span className={styles.dollar}>¥</span>
            <span className={styles.amount}>{repayAmtStr}</span>
            <span
              className={styles.stageTag}
              style={repayDateTag ? {} : hiddenStyl}
            >
              {repayDateTag}
            </span>
          </div>
          {Boolean(rebateDesc) && (
            <div className={styles.stageRebateDesc}>{rebateDesc}</div>
          )}
          {Boolean(hadRepayAmtStr) && (
            <div
              className={styles.stageHadRepayAmt}
              onClick={handleInfoDetailClick}
            >
              <span className={styles.stageHadRepayAmtText}>
                {hadRepayAmtStr}
              </span>
              {Boolean(hadRepayAmtExplain) && (
                <img
                  className={styles.stageHadRepayAmtIcon}
                  src={infoDetailIcon}
                />
              )}
            </div>
          )}
        </div>
        {supportPay ? (
          <div className={`${styles.stageRight}`} onClick={handleRepayBtnClick}>
            {isRepayInit ? '处理中' : '支付'}
          </div>
        ) : null}
      </div>
    );
  };

  return (
    <div className={styles.amcOrderItemBox}>
      {renderOrderTitle()}
      {stageList.map(renderStageItem)}
      <ModalTip visible={tipModalVisible} {...tipModalConfig.current} />
    </div>
  );
};

export default AmcOrderItem;
