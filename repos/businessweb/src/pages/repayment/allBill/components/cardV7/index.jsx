import ShuheAPI from '@shuhejs/shuheapi';
import PropTypes from 'prop-types';
import React, { useEffect } from 'react';

import ComponentTrack from '@/lib/component-track/componentTrack';
import { useTrack } from '@/utils';

import { doubtIconV2, logIcon } from '../../../img';
import { REPAYMENT_ALL_BILL_PAGE_TRACK_POINT } from '../../trackPoint';
import styles from './index.less';

const { onComponentTrack } = ComponentTrack;

function Card(props) {
  const track = useTrack(REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.PAGE_NAME);

  const { channel = '' } = ShuheAPI.allParams() || ShuheAPI.getUrlParams();

  const {
    dataSource,
    timeoutModalClick,
    hasBorrowingRecord, // 表示当前tab的是否有“借还记录”入口
  } = props;
  const {
    totalRepayAmtStr = '',
    pendingRepayCntStr = '',
    queryFailTips = '',
  } = dataSource || {};

  const handleBorrowRecord = () => {
    track({
      eventKey:
        REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.TRADE_RECORD_ENTRY_CLICK.key,
      eventType:
        REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.TRADE_RECORD_ENTRY_CLICK.type,
      behaviorName:
        REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.TRADE_RECORD_ENTRY_CLICK.value(),
    });

    onComponentTrack('click_repay_record', {
      url: `huanbei://lc/loanTradeRecords?tab=REPAY&channel=${channel}`,
    });
    ShuheAPI.openUrl(
      `huanbei://lc/loanTradeRecords?tab=REPAY&channel=${channel}`,
    );
  };

  useEffect(() => {
    if (hasBorrowingRecord) {
      track({
        eventKey:
          REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.TRADE_RECORD_ENTRY_EXPOSURE.key,
        eventType:
          REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.TRADE_RECORD_ENTRY_EXPOSURE.type,
        behaviorName:
          REPAYMENT_ALL_BILL_PAGE_TRACK_POINT.TRADE_RECORD_ENTRY_EXPOSURE.value(),
      });
    }
  }, [hasBorrowingRecord]);

  return (
    <div className={styles.cardV7}>
      <div className={styles.info}>
        <div className={styles.overview}>
          {hasBorrowingRecord ? (
            <div
              className={styles.borrowingRecord}
              onClick={handleBorrowRecord}
            >
              <img
                className={styles.borrowingRecordIcon}
                src={logIcon}
                alt=""
              />
              <span className={styles.borrowingRecordText}>借还记录</span>
            </div>
          ) : null}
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
            <span className={styles.integer}>{totalRepayAmtStr || '0.00'}</span>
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
};

Card.defaultProps = {
  dataSource: {},
  timeoutModalClick: () => {},
  hasBorrowingRecord: false,
};

export default Card;
