import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useRef, useState } from 'react';

import { updateNavigationBar } from '@/lib/adaptAPI';
import { useTrack } from '@/utils';

import MonthSelectPopup from '../components/monthSelectPopup';
import { getDcpBillRecord } from '../services';
import { TRACK_POINT } from '../trackPoint';
import { getYearMonth } from '../utils/getYearMonth';
import { openUrlByEnv } from '../utils/openurlBaseEnv';
import DOWN_ICON from './assets/img/downIcon.png';
import EMPTY_ICON from './assets/img/emptyIcon.png';
import RECORD_ITEM_ICON from './assets/img/recordItemIcon.png';
import styles from './style.less';

const formatDataList = (oldData, newData, oldPageIndex, newPageIndex) => {
  if (newPageIndex === oldPageIndex + 1) {
    const allList = oldData?.concat(newData);
    return allList?.filter((item, index, self) => {
      return self.findIndex((t) => t?.billId === item?.billId) === index;
    });
  } else {
    return oldData;
  }
};

const PAGE_NAME = '还享花交易记录页';

const BillRecord = (props) => {
  const track = useTrack(PAGE_NAME);

  const [currentMonth, setCurrentMonth] = useState(getYearMonth()); // 当前选中的月信息
  const [dataSource, setDataSource] = useState({}); // 选中月当前数据
  const [currentPage, setCurrentPage] = useState(0); // 当前页数
  const [recordList, setRecordList] = useState([]); // 所有datalist
  const [popupVisible, setPopupVisible] = useState(false); // 月选择器弹窗

  const fetchDataRef = useRef({ needfetch: false });
  const timerRef = useRef({ timer: null });

  useEffect(() => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_RECORD_PAGE_EXPLOSURE.key,
      eventType: TRACK_POINT.DCP_BILL_RECORD_PAGE_EXPLOSURE.type,
      behaviorName: TRACK_POINT.DCP_BILL_RECORD_PAGE_EXPLOSURE.value,
    });

    document.title = '交易记录';
    updateNavigationBar({
      navTitle: '交易记录',
      backHandler: () => {
        track({
          eventKey: TRACK_POINT.DCP_BILL_RECORD_NAV_BACK_CLICK.key,
          eventType: TRACK_POINT.DCP_BILL_RECORD_NAV_BACK_CLICK.type,
          behaviorName: TRACK_POINT.DCP_BILL_RECORD_NAV_BACK_CLICK.value,
        });

        ShuheAPI.popWindow();
      },
    });
    // 初始化时请求当月数据
    getTransData();
  }, []);

  const onSelectChange = (year, month) => {
    const currMonth = getYearMonth(year, month);
    setCurrentMonth(currMonth);
    // 选择的月改变后重置所有状态
    setDataSource({});
    setCurrentPage(0);
    setRecordList([]);
    fetchDataRef.current = { needfetch: false };
    timerRef.current?.timer && clearInterval(timerRef.current.timer);
    // 请求数据(当前选中月，第1页)
    getTransData(currMonth?.[0], 1, 0, []);
  };

  const getTransData = (
    queryMonth,
    pageIndex,
    realCurrentPage,
    realRecordList,
  ) => {
    // 仅在切换月份是传入参数，以保证state同步
    const thisCurrentpage =
      realCurrentPage !== undefined ? realCurrentPage : currentPage;
    const thisRecordList =
      realRecordList !== undefined ? realRecordList : recordList;
    const params = {
      queryMonth: queryMonth || currentMonth[0],
      pageIndex: pageIndex || currentPage + 1,
    };
    getDcpBillRecord(params)
      .then((res) => {
        // console.log('debug-res1', res, params, thisCurrentpage);
        const { transDetailsList, pageIndex: resPageIndex } = res?.data || {};
        if (transDetailsList && resPageIndex === thisCurrentpage + 1) {
          const newList = formatDataList(
            thisRecordList,
            transDetailsList,
            thisCurrentpage,
            resPageIndex,
          );
          setRecordList(newList);
          setCurrentPage(resPageIndex);
          setDataSource(res?.data);
        } else {
          console.log('debug-pageerr', res?.data);
        }
      })
      .catch((err) => {
        console.log('debug-fetchListerr', err);
      });
  };

  const handleScroll = (e) => {
    // 当存在下一页时才请求数据
    if (dataSource?.hasNextPage) {
      if (timerRef.current.timer) {
        clearInterval(timerRef.current.timer);
      }
      e.persist();
      const newTimer = setTimeout(() => {
        const bottom =
          e.target.scrollHeight - e.target.scrollTop <=
          e.target.clientHeight + 3;
        if (bottom) {
          console.log('debug-scroll--已经滚动到底部！');
          // 请求下一页数据
          getTransData();
        }
      }, 300);
      timerRef.current = { timer: newTimer };
    }
  };

  const renderRecord = (record) => {
    const {
      merchantName,
      merchantLogo,
      transTime, // 交易时间
      transAmt,
      transAmtStr,
      transStatus,
      transStatusDesc,
      tag,
      billId,
      billNo,
    } = record;

    const handleBillRecordItemClick = () => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_RECORD_CLICK.key,
        eventType: TRACK_POINT.DCP_BILL_RECORD_CLICK.type,
        behaviorName: TRACK_POINT.DCP_BILL_RECORD_CLICK.value,
      });

      const params = {
        billNo,
        billId,
        title: merchantName,
        amt: transAmt, // 单位：分
        statusDesc: transStatusDesc,
        status: transStatus,
      };
      openUrlByEnv({
        params,
        mpaasUrl: 'huanbei://mPaaS/dcpBillRecordDetail',
        webUrl: 'dcp-bill-record-detail',
      });
    };

    return (
      <div
        key={billId}
        className={styles.BillRecordItem}
        onClick={handleBillRecordItemClick}
      >
        <div className={styles.BillRecordItemLeft}>
          <img src={merchantLogo || RECORD_ITEM_ICON} />
        </div>
        <div className={styles.BillRecordItemContent}>
          <div className={styles.BillRecordItemMainText}>
            <div className={styles.ItemName}>{merchantName || '-'}</div>
            {tag && <div className={styles.ItemTag}>{tag}</div>}
            <div className={styles.ItemAmount}>{transAmtStr}</div>
          </div>
          <div className={styles.BillRecordItemSubText}>
            <div className={styles.ItemTime}>{transTime || '-'}</div>
            <div
              className={styles.ItemStatus}
              style={{ color: transStatus === 'FAILURE' ? '#E02020' : '' }}
              // eslint-disable-next-line react/no-danger
              dangerouslySetInnerHTML={{
                __html: transStatusDesc,
              }}
            />
          </div>
        </div>
      </div>
    );
  };

  const handleMonthSelectClick = () => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_RECORD_MONTH_SELECT_CLICK.key,
      eventType: TRACK_POINT.DCP_BILL_RECORD_MONTH_SELECT_CLICK.type,
      behaviorName: TRACK_POINT.DCP_BILL_RECORD_MONTH_SELECT_CLICK.value,
    });

    setPopupVisible(true);
  };

  return (
    <div
      className={styles.BillRecord}
      style={{
        height: popupVisible ? '100vh' : '',
        overflow: popupVisible ? 'hidden' : '',
      }}
    >
      <div className={styles.BillRecordTop}>
        <div className={styles.MonthSelect} onClick={handleMonthSelectClick}>
          {`${currentMonth?.[1]?.year || '-'}年${
            currentMonth?.[1]?.month || '-'
          }月`}
          <img className={styles.MonthSelectIcon} src={DOWN_ICON} />
        </div>
        {/* <div className={styles.BillAllAmount}>
          {dataSource?.totalAmtStr || '-'}
        </div> */}
      </div>
      {recordList && recordList?.length ? (
        <>
          <div className={styles.BillRecordListBox} onScroll={handleScroll}>
            <div className={styles.BillRecordList}>
              {recordList?.map((record) => renderRecord(record))}
            </div>
            {dataSource?.hasNextPage ? (
              <div className={styles.BottomTips}>Loading···</div>
            ) : (
              <div className={styles.BottomTips}>
                {dataSource?.bottomTips || '我是有底线的～'}
              </div>
            )}
          </div>
        </>
      ) : (
        <div className={styles.BillRecordListBox}>
          <div className={styles.BillRecordList}>
            <div className={styles.BillRecordEmptyImg}>
              <img src={EMPTY_ICON} alt="" />
            </div>
            <div className={styles.BillRecordEmptyText}>暂无交易记录</div>
          </div>
        </div>
      )}
      <MonthSelectPopup
        visible={popupVisible}
        onClose={() => {
          setPopupVisible(false);
        }}
        maskClosable
        initValue={currentMonth?.[1]}
        onSelectChange={onSelectChange}
      />
    </div>
  );
};

export default BillRecord;
