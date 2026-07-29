import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import PropTypes from 'prop-types';
import { useCallback, useEffect } from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';
import { useTrack } from '@/utils';

import { arrowRightWhiteIcon, doubtIconV2, logIcon } from '../../../img';
import { REPAYMENT_PAGE_TRACK_POINT } from '../../trackPoint';
import FeeTab from './feeTab';
import styles from './index.less';

const { onComponentTrack } = ComponentTrack;

function RightBtn(props) {
  const { btnText = '', handleClick = () => {} } = props;

  return (
    <div className={styles.borrowingRecord} onClick={handleClick}>
      <img className={styles.borrowingRecordIcon} src={logIcon} alt="" />
      <span className={styles.borrowingRecordText}>{btnText}</span>
    </div>
  );
}

function Card(props) {
  const track = useTrack(REPAYMENT_PAGE_TRACK_POINT.PAGE_NAME);

  const {
    dataSource,
    timeoutModalClick,
    hasBorrowingRecord,
    enableV4UI,
    setActiveTab,
    activeTab,
    amcBillInfo,
  } = props;

  const {
    billInfoList: amcBillInfoList = [],
    amcTabTag,
    topCardInfo: amcCardInfo,
  } = amcBillInfo;

  // 有amc费用待还时， 展示顶部tab切换
  const amcListExist =
    !!amcCardInfo?.pendingRepayCnt && !!amcBillInfoList.length;
  const isMainTab = activeTab === 'normalBill';

  useEffect(() => {
    // 当amc费不存在时，重置tab，只能展示 normalBill
    if (!amcListExist) {
      setActiveTab('normalBill');
    }
  }, [amcListExist, setActiveTab]);

  const getCardInfoClsByTab = useCallback(() => {
    const clsArr = [styles.info];
    // 存在顶部tab时，需要增加对应类名
    if (amcListExist) {
      if (isMainTab) {
        clsArr.push(styles.infoWithLeftTab);
      } else {
        clsArr.push(styles.infoWithRightTab);
      }
    }
    return clsArr.join(' ');
  }, [amcListExist, isMainTab]);

  const {
    pendingRepayCntStr = '',
    pendingRepayTotalAmtStr = '',
    deductTips = '',
    queryFailTips = '',
  } = (!isMainTab && amcListExist ? amcCardInfo : dataSource) || {};

  const renderRightBtn = () => {
    // 如果是其他费用tab，不展示右上角按钮
    if (!isMainTab && amcListExist) {
      return null;
    }
    if (enableV4UI) {
      const handleAllBillClick = () => {
        let jumpToAllBillPageUrl = `${window?.origin}/businessweb/repayment-allBill`;
        if (device.mpaas) {
          jumpToAllBillPageUrl = 'huanbei://mPaaS/repaymentAllBill';
        }
        ShuheAPI.openUrl(jumpToAllBillPageUrl);
      };

      return <RightBtn btnText={'全部账单'} handleClick={handleAllBillClick} />;
    } else if (hasBorrowingRecord) {
      const handleBorrowingRecordClick = () => {
        const { channel = '' } =
          ShuheAPI.allParams() || ShuheAPI.getUrlParams();

        onComponentTrack('click_repay_record', {
          url: `huanbei://lc/loanTradeRecords?tab=REPAY&channel=${channel}`,
        });

        track({
          eventKey:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_CARD_V6_TRADE_RECORD_ENTRY_CLICK.key,
          eventType:
            REPAYMENT_PAGE_TRACK_POINT
              .REPAYMENT_CARD_V6_TRADE_RECORD_ENTRY_CLICK.type,
          behaviorName:
            REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_CARD_V6_TRADE_RECORD_ENTRY_CLICK.value(),
        });

        ShuheAPI.openUrl(
          `huanbei://lc/loanTradeRecords?tab=REPAY&channel=${channel}`,
        );
      };

      return (
        <RightBtn
          btnText={'借还记录'}
          handleClick={handleBorrowingRecordClick}
        />
      );
    }

    return null;
  };

  const handleAddBankCard = () => {
    onComponentTrack('click_change_bank_card', {
      url: 'huanbei://mPaaS/cardList',
    });

    track({
      eventKey:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_CARD_V6_BIND_CARD_ENTRY_CLICK.key,
      eventType:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_CARD_V6_BIND_CARD_ENTRY_CLICK.type,
      behaviorName:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_CARD_V6_BIND_CARD_ENTRY_CLICK.value(
          deductTips || '系统将在还款日自动从您的还款卡扣款',
        ),
    });

    // 先判断是否为微信小程序webview内和mpaas环境
    if (device.mpaas || device.weWebview) {
      // mpaas和webview内用mpaas链接
      ShuheAPI.openUrl('huanbei://mPaaS/cardList');
    } else if (device.wechat && !device.weWebview) {
      // 如果是在公众号内，直接跳转在线银行卡页面
      ShuheAPI.openUrl(`${window.origin}/apphq/huanqi/eloan/lc/myBankCard`);
    } else {
      // 其余环境都为在线H5，用在线链接
      ShuheAPI.openUrl(`${window?.origin}/creditweb/card-list`);
    }
  };

  useEffect(() => {
    if (hasBorrowingRecord && !enableV4UI) {
      track({
        eventKey:
          REPAYMENT_PAGE_TRACK_POINT
            .REPAYMENT_CARD_V6_TRADE_RECORD_ENTRY_EXPOSURE.key,
        eventType:
          REPAYMENT_PAGE_TRACK_POINT
            .REPAYMENT_CARD_V6_TRADE_RECORD_ENTRY_EXPOSURE.type,
        behaviorName:
          REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_CARD_V6_TRADE_RECORD_ENTRY_EXPOSURE.value(),
      });
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [hasBorrowingRecord, enableV4UI]);

  useEffect(() => {
    track({
      eventKey:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_CARD_V6_BIND_CARD_ENTRY_EXPOSURE
          .key,
      eventType:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_CARD_V6_BIND_CARD_ENTRY_EXPOSURE
          .type,
      behaviorName:
        REPAYMENT_PAGE_TRACK_POINT.REPAYMENT_CARD_V6_BIND_CARD_ENTRY_EXPOSURE.value(
          deductTips || '系统将在还款日自动从您的还款卡扣款',
        ),
    });
  }, []);

  return (
    <div className={styles.cardV6}>
      {/* amc费用 tab展示区， 当amc费用列表不为空时，支持渲染tab，并增加切换功能。 */}
      <FeeTab
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        amcListExist={amcListExist}
        amcTabTag={amcTabTag}
      />
      <div className={getCardInfoClsByTab()}>
        <div className={styles.overview}>
          {renderRightBtn()}
          <div className={styles.countText}>
            <span>{pendingRepayCntStr || '共0笔'}</span>
            {queryFailTips ? (
              <span onClick={timeoutModalClick} className={styles.tipsBox}>
                {queryFailTips}
                <img className={styles.tipsBoxIcon} src={doubtIconV2} alt="" />
              </span>
            ) : null}
          </div>
          <div className={styles.amount}>
            <span className={styles.dollar}>¥</span>
            <span className={styles.integer}>
              {pendingRepayTotalAmtStr || '0.00'}
            </span>
          </div>
        </div>
        <div
          className={`${styles.dashedLine} ${
            amcListExist ? styles.dashedLineEmpty : ''
          }`}
        />
        <div className={styles.desc}>
          <span>{`${deductTips || '系统将在还款日自动从您的还款卡扣款'}`}</span>
          <div className={styles.rightDesc} onClick={handleAddBankCard}>
            <span>修改</span>
            <img className={styles.descIcon} src={arrowRightWhiteIcon} alt="" />
          </div>
        </div>
      </div>
    </div>
  );
}

Card.propTypes = {
  dataSource: PropTypes.shape(),
  timeoutModalClick: PropTypes.func,
  hasBorrowingRecord: PropTypes.bool,
  enableV4UI: PropTypes.bool,
};

Card.defaultProps = {
  dataSource: {},
  timeoutModalClick: () => {},
  hasBorrowingRecord: false,
  enableV4UI: false,
};

export default Card;
