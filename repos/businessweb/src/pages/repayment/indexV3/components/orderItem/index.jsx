import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useRef, useState } from 'react';

import { Dialog2 } from '@/components';
import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';

import { ModalTip } from '../../../components';
import {
  infoDetailIcon,
  negotiateRepayIcon,
  noteIcon,
  rightArrowV2,
} from '../../../img';
import {
  REPAYMENT_PAGE_EXTRA_TRACK_POINT,
  REPAYMENT_PAGE_TRACK_POINT,
} from '../../trackPoint';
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

const OrderItem = (props) => {
  const track = useTrack(REPAYMENT_PAGE_TRACK_POINT.PAGE_NAME);
  const { dataSource, onRepayBtn, checkAmcNeedPopup, showAmcRepayModal } =
    props;
  const { billRepayInfoList: stageList = [] } = dataSource || {};

  const tipModalConfig = useRef({});
  const [tipModalVisible, setTipModalVisible] = useState(false);

  const orderTitleTrackFnList = useRef([]);

  const stageItmTrackFnList = useRef([]);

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
    const {
      billTitle = '',
      billType = '',
      apiChannelName: assetBankName = '',
      apiIcon: assetBankLogo = '',
      apiDesc: assetTips = '',
      billRepayInfoList: repayInfoList = [],
      orderNo = '',
      isFreeRepay = false,
      freeRepayTagDesc = '',
    } = dataSource || {};

    const isNegotiateRepay = repayInfoList.some((itm) => itm.negotiateRepay);

    const isEnjoyPay = billType === BILL_TYPE_MAP.ENJOY_PAY;

    const orderTitleTrack = () => {
      if (!isEnjoyPay) {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_REPAY_PLAN_ENTRY_EXPOSURE.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_REPAY_PLAN_ENTRY_EXPOSURE.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_REPAY_PLAN_ENTRY_EXPOSURE.value(),
        });
      }

      if (isNegotiateRepay) {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_NEGOTIATE_FLAG_EXPOSURE.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_NEGOTIATE_FLAG_EXPOSURE.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_NEGOTIATE_FLAG_EXPOSURE.value(),
        });
      }
    };

    orderTitleTrackFnList.current.push(orderTitleTrack);

    const handleAssetTipClick = () => {
      generateTipModalConfig(assetTips);
      setTipModalVisible(true);
    };

    const handleBillTitleRightClick = () => {
      const order_no = orderNo || '';
      const stage_no = repayInfoList?.map((itm) => itm.pendingNo || '');
      if (isEnjoyPay) {
        const originTrackExtraData =
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_DCP_ENTRY_CLICK.extraData(
            { order_no, stage_no },
          );

        track({
          eventKey:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_DCP_ENTRY_CLICK.key,
          eventType:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_DCP_ENTRY_CLICK.type,
          behaviorName:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_DCP_ENTRY_CLICK.value(),
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });

        // 还享花账单走还享花账单主页
        const { billCycle: billMonthStr = '' } = repayInfoList[0] || {}; // 取账期信息
        let jumpUrl = `${window.location.origin}/businessweb/dcpBill`;
        if (device.mpaas) {
          jumpUrl = 'huanbei://mPaaS/dcpBill';
        }
        const queryParams = `?titleBarHidden=1&billTypeEnum=HISTORY&billMonthStr=${billMonthStr}`;
        const jumpToDcpBillUrl = `${jumpUrl}${queryParams}`;
        console.log('jumpToDcpBillUrl: ', jumpToDcpBillUrl);
        ShuheAPI.openUrl(jumpToDcpBillUrl);
      } else {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_REPAY_PLAN_ENTRY_CLICK.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_REPAY_PLAN_ENTRY_CLICK.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_REPAY_PLAN_ENTRY_CLICK.value(),
        });

        const originTrackExtraData =
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_PLAN_ENTRY_CLICK.extraData(
            { order_no, stage_no },
          );

        track({
          eventKey:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_PLAN_ENTRY_CLICK
              .key,
          eventType:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_PLAN_ENTRY_CLICK
              .type,
          behaviorName:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_PLAN_ENTRY_CLICK.value(),
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });

        // 普通账单走借款详情页
        const { channel = '' } = composeParams();
        const borrowDetailParams = `orderNo=${orderNo}&channel=${channel}&titleBarHidden=1&enableRepaymentType=1`; // enableRepaymentType 标识当前为新版本,进入详情页携带该参数时，查询详情需携带repaymentType参数
        const borrowDetailUrlPath = `/businessweb/tradeRecord-loanDetail?${borrowDetailParams}`;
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
      }
    };

    return (
      <div
        className={`${styles.orderTitleBox} ${
          isNegotiateRepay ? styles.orderTitleBoxNegotiateRepayBg : ''
        }`}
      >
        <div
          className={styles.assetInfoBox}
          style={assetBankName ? {} : hiddenStyl}
          onClick={handleAssetTipClick}
        >
          <img className={styles.assetLogo} src={assetBankLogo} />
          <span className={styles.assetText}>{assetBankName}</span>
          <img className={styles.assetIcon} src={infoDetailIcon} />
        </div>
        <div className={styles.orderTitleDivider} />
        <div className={styles.titleBox}>
          <div className={styles.titleLeft}>
            <img className={styles.noteIcon} src={noteIcon} />
            <div className={styles.leftText}>{billTitle}</div>
            <div
              className={styles.billRepayTypeTag}
              style={isFreeRepay ? {} : hiddenStyl}
            >
              {freeRepayTagDesc || '灵活还款'}
            </div>
          </div>
          <div
            className={styles.titleRight}
            onClick={handleBillTitleRightClick}
          >
            <div className={styles.rightText}>
              {isEnjoyPay ? '账单详情' : '还款计划'}
            </div>
            <img className={styles.rightIcon} src={rightArrowV2} />
          </div>
        </div>
        <img
          className={styles.negotiateRepayIcon}
          src={negotiateRepayIcon}
          style={isNegotiateRepay ? {} : hiddenStyl}
        />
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
      supportRepay = true,
      repayButtonUnSupportExplain = '',
      rebateDesc = '',
      hadRepayAmtStr = '',
      hadRepayAmtExplain = '',
      orderNo: trackON = '',
      pendingNo: trackStageNo = '',
      uncooperativeAsset = false,
    } = itm;

    const isRepayInit = planStatus === STAGE_REPAY_STATUS_MAP.THIRD_PAYING;

    const isOverdue = planStatus === STAGE_REPAY_STATUS_MAP.EXCEED;

    const stageItemTrack = () => {
      if (exceedDaysTag) {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_OVERDUE_TAG_EXPOSURE
              .key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_OVERDUE_TAG_EXPOSURE
              .type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_OVERDUE_TAG_EXPOSURE.value(),
        });
      }

      if (hadRepayAmtStr) {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_REPAID_ICON_EXPOSURE
              .key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_REPAID_ICON_EXPOSURE
              .type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_REPAID_ICON_EXPOSURE.value(),
        });
      }

      if (rebateDesc) {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_CASHBACK_EXPOSURE
              .key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_CASHBACK_EXPOSURE
              .type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_CASHBACK_EXPOSURE.value(),
        });
      }

      if (supportRepay) {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_REPAY_BUTTON_EXPOSURE.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_REPAY_BUTTON_EXPOSURE.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_REPAY_BUTTON_EXPOSURE.value(),
        });

        const originTrackExtraData =
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_BUTTON_EXPOSURE.extraData(
            { order_no: trackON, stage_no: [trackStageNo] },
          );

        track({
          eventKey:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_BUTTON_EXPOSURE
              .key,
          eventType:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_BUTTON_EXPOSURE
              .type,
          behaviorName:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_BUTTON_EXPOSURE.value(),
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });
      } else {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_GRAY_REPAY_BUTTON_EXPOSURE.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_GRAY_REPAY_BUTTON_EXPOSURE.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_GRAY_REPAY_BUTTON_EXPOSURE.value(),
        });

        const originTrackExtraData =
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_GRAY_REPAY_BUTTON_EXPOSURE.extraData(
            { order_no: trackON, stage_no: [trackStageNo] },
          );

        track({
          eventKey:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT
              .ORDER_ITEM_GRAY_REPAY_BUTTON_EXPOSURE.key,
          eventType:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT
              .ORDER_ITEM_GRAY_REPAY_BUTTON_EXPOSURE.type,
          behaviorName:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_GRAY_REPAY_BUTTON_EXPOSURE.value(),
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });
      }
    };

    stageItmTrackFnList.current.push(stageItemTrack);

    const handleRepayBtnClick = () => {
      if (supportRepay) {
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_REPAY_BUTTON_CLICK
              .key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_REPAY_BUTTON_CLICK
              .type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_REPAY_BUTTON_CLICK.value(),
        });

        const originTrackExtraData =
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_BUTTON_CLICK.extraData(
            { order_no: trackON, stage_no: [trackStageNo] },
          );

        track({
          eventKey:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_BUTTON_CLICK.key,
          eventType:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_BUTTON_CLICK.type,
          behaviorName:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_REPAY_BUTTON_CLICK.value(),
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });

        const overdueStageList = originStageList.filter(
          (overdueStage) =>
            overdueStage?.planStatus === STAGE_REPAY_STATUS_MAP.EXCEED,
        );
        onRepayBtn &&
          onRepayBtn({
            clickStage: itm,
            isOverdueStage: isOverdue,
            overdueStageList,
          });
      } else {
        // 先检查是否有 待还amc需弹窗，需要的话弹窗，并不执行后续逻辑
        const needAmcPopupData = checkAmcNeedPopup?.(itm);
        if (needAmcPopupData) {
          const { amcPopupInfo, needPayAmcItem } = needAmcPopupData;
          const { orderNo, pendingNo, stageNo, content } = needPayAmcItem || {};
          showAmcRepayModal?.({
            visible: true,
            config: {
              amcPopupInfo: {
                ...amcPopupInfo,
                content,
                submitData: {
                  repaymentList: [
                    {
                      orderNo,
                      pendingNo,
                      stageNo,
                    },
                  ],
                },
              },
            },
          });
          return;
        }
        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_GRAY_REPAY_BUTTON_CLICK.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_ORDER_ITEM_GRAY_REPAY_BUTTON_CLICK.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_ORDER_ITEM_GRAY_REPAY_BUTTON_CLICK.value(),
        });

        const originTrackExtraData =
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_GRAY_REPAY_BUTTON_CLICK.extraData(
            { order_no: trackON, stage_no: [trackStageNo] },
          );

        track({
          eventKey:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_GRAY_REPAY_BUTTON_CLICK
              .key,
          eventType:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_GRAY_REPAY_BUTTON_CLICK
              .type,
          behaviorName:
            REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_GRAY_REPAY_BUTTON_CLICK.value(),
          eventParams: device.mpaas ? originTrackExtraData : undefined,
          ...originTrackExtraData,
        });

        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT.DISABLE_REPAY_MODALE_EXPOSURE.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT.DISABLE_REPAY_MODALE_EXPOSURE.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.DISABLE_REPAY_MODALE_EXPOSURE.value(),
        });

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

        generateTipModalConfig(repayButtonUnSupportExplain || '暂时不支持还款');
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
            <span
              className={`${styles.stageTag} ${
                isOverdue ? styles.stageTagOverdue : ''
              }`}
              style={exceedDaysTag ? {} : hiddenStyl}
            >
              {exceedDaysTag}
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
        <div
          className={`${styles.stageRight} ${
            supportRepay ? '' : styles.repayDisable
          }`}
          onClick={handleRepayBtnClick}
        >
          {isRepayInit ? '还款处理中' : '还款'}
        </div>
      </div>
    );
  };

  useEffect(() => {
    // 优化曝光埋点发送逻辑
    orderTitleTrackFnList.current.forEach((fn) => fn && fn());
    stageItmTrackFnList.current.forEach((fn) => fn && fn());
    orderTitleTrackFnList.current = [];
    stageItmTrackFnList.current = [];

    if (dataSource) {
      const {
        orderNo: exposureTrackOrderNo = '',
        billRepayInfoList: stages = [],
      } = dataSource;
      const order_no = exposureTrackOrderNo || '';
      const stage_no = stages?.map((itm) => itm.pendingNo || '');

      const originTrackExtraData =
        REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_EXPOSURE.extraData({
          order_no,
          stage_no,
        });

      track({
        eventKey: REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_EXPOSURE.key,
        eventType: REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_EXPOSURE.type,
        behaviorName:
          REPAYMENT_PAGE_EXTRA_TRACK_POINT.ORDER_ITEM_EXPOSURE.value(),
        eventParams: device.mpaas ? originTrackExtraData : undefined,
        ...originTrackExtraData,
      });
    }
  }, [dataSource]);

  return (
    <div className={styles.orderItemBox}>
      {renderOrderTitle()}
      {stageList.map(renderStageItem)}
      <ModalTip visible={tipModalVisible} {...tipModalConfig.current} />
    </div>
  );
};

export default OrderItem;
