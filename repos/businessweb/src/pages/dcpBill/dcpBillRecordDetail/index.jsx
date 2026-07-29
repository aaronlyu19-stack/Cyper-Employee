/* eslint-disable react/no-danger */
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import { updateNavigationBar } from '@/lib/adaptAPI';
import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';
import { formatNumber } from '@/utils/repaymentUtils';

import { getBillRecordDetail } from '../services';
import { TRACK_POINT } from '../trackPoint';
import { openUrlByEnv } from '../utils/openurlBaseEnv';
import ARROW_ICON from './assets/img/arrowLeftIcon.png';
import styles from './style.less';

const PAGE_NAME = '还享花订单信息页';

const BillRecordDetail = (props) => {
  const track = useTrack(PAGE_NAME);

  const allParams = composeParams();

  const [dataSource, setDataSource] = useState({}); // 选中交易记录数据

  useEffect(() => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_RECORD_DETAIL_PAGE_EXPLOSURE.key,
      eventType: TRACK_POINT.DCP_BILL_RECORD_DETAIL_PAGE_EXPLOSURE.type,
      behaviorName: TRACK_POINT.DCP_BILL_RECORD_DETAIL_PAGE_EXPLOSURE.value,
    });

    document.title = '交易详情';
    updateNavigationBar({
      navTitle: '交易详情',
      backHandler: () => {
        track({
          eventKey: TRACK_POINT.DCP_BILL_RECORD_DETAIL_NAV_BACK_CLICK.key,
          eventType: TRACK_POINT.DCP_BILL_RECORD_DETAIL_NAV_BACK_CLICK.type,
          behaviorName: TRACK_POINT.DCP_BILL_RECORD_DETAIL_NAV_BACK_CLICK.value,
        });

        ShuheAPI.popWindow();
      },
    });
    getData();
  }, []);

  const getData = () => {
    const params = {
      billId: allParams?.billId,
    };
    getBillRecordDetail(params)
      .then((res) => {
        console.log('debug-res-record-detail1', res);
        setDataSource(res?.data || {});
      })
      .catch((err) => {
        console.log('debug-fetchListerr', err);
      });
  };

  const renderItem = (data) => {
    const { label, value, arrowLeft, jumpParams, bold, tag } = data || {};
    if (!value) {
      return null;
    }

    const handleItemRightClick = () => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_RECORD_DETAIL_ORDER_DETAIL_CLICK.key,
        eventType: TRACK_POINT.DCP_BILL_RECORD_DETAIL_ORDER_DETAIL_CLICK.type,
        behaviorName:
          TRACK_POINT.DCP_BILL_RECORD_DETAIL_ORDER_DETAIL_CLICK.value,
      });

      if (arrowLeft && jumpParams) {
        openUrlByEnv(jumpParams);
      }
    };

    return (
      <div className={styles.subDetailItem}>
        <div className={styles.itemLeft}>{label}</div>
        <div className={styles.itemRight} onClick={handleItemRightClick}>
          {tag && <div className={styles.itemTag}>{tag}</div>}
          <div
            style={{ fontWeight: bold ? 'bold' : '' }}
            dangerouslySetInnerHTML={{
              __html: value,
            }}
          />
          {arrowLeft && (
            <img className={styles.itemRightIcon} src={ARROW_ICON} alt="" />
          )}
        </div>
      </div>
    );
  };

  const renderFunderBar = () => {
    const { assetBankName: funder = '' } = dataSource || {};

    return (
      Boolean(funder) && (
        <div className={`${styles.subDetail} ${styles.subDetailTop}`}>
          {renderItem({
            label: '资金提供方',
            value: funder,
          })}
        </div>
      )
    );
  };

  const isReturned = dataSource?.hadRefund;
  const isFailBill = allParams?.status === 'FAILURE';

  return (
    <div className={styles.BillRecordDetail}>
      <div className={styles.mainDetail}>
        <div className={styles.mainTitle}>{allParams?.title || '-'}</div>
        <div
          className={styles.mainAmt}
          dangerouslySetInnerHTML={{
            __html: allParams?.amt
              ? formatNumber(Number(allParams?.amt) / 100, 2, ',')
              : '-',
          }}
        />
        <div
          className={styles.mainStatus}
          style={{ color: isFailBill ? '#E02020' : '' }}
          dangerouslySetInnerHTML={
            isReturned
              ? {
                  __html: '已退货',
                }
              : {
                  __html: allParams?.statusDesc || '-',
                }
          }
        />
      </div>
      <div className={styles.subDetail}>
        {renderItem({
          label: '交易时间',
          value: dataSource?.transTime,
        })}
        {renderItem({
          label: '分期',
          value: dataSource?.totalStage,
          arrowLeft: allParams?.status === 'SUCCESS',
          // 跳转账单详情页
          jumpParams: {
            params: {
              billId: allParams?.billId,
              billNo: allParams?.billNo,
              billType: 'NORMAL',
            },
            mpaasUrl: 'huanbei://mPaaS/dcpBillDetailV2',
            webUrl: 'dcpBill-detailV2',
          },
        })}
        {/* 失败状态的订单不展示年化综合息费率 */}
        {isFailBill
          ? null
          : renderItem({
              label: '年化综合息费率',
              value: dataSource?.feeRate,
            })}
        {renderItem({
          label: '优惠',
          value: dataSource?.discountValue,
          bold: true,
          tag: dataSource?.discountTag,
        })}
        {renderItem({
          label: '订单号',
          // value: allParams?.billId,
          value: dataSource?.orderNo,
        })}
      </div>

      {renderFunderBar()}
    </div>
  );
};

export default BillRecordDetail;
