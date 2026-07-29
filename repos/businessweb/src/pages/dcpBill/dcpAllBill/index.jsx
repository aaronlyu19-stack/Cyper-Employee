/* eslint-disable react/no-danger */
/* eslint-disable import/extensions */
/* eslint-disable no-nested-ternary */
import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';
import React, { useEffect, useRef, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { composeParams } from '@/utils/composeParams';
import { showToast, useTrack } from '@/utils/index';

import { ModalSettle } from '../../repayment/components';
import { submitRepayAudit } from '../../repayment/services';
import YearSelectPopup from '../components/yearSelectPopup';
import {
  fastRepayCheckWithtype,
  getMyBillData,
  getMyHistoryBillData,
  setMemory,
} from '../services';
import { TRACK_POINT } from '../trackPoint';
import { openUrlByEnv } from '../utils/openurlBaseEnv';
import ARROW_ICON from './assets/img/arrowLeftIcon.png';
import DOWN_ICON from './assets/img/downIcon.png';
import styles from './style.less';

const getYear = (queryMonth) => {
  // 若参数存在，取参数中的年份
  if (queryMonth) {
    const year = parseInt(queryMonth.substring(0, queryMonth.length - 2), 10);
    return year;
  }
  return new Date().getFullYear();
};

const PAGE_NAME = '还享花全部账单页';

function App() {
  const track = useTrack(PAGE_NAME);

  const allParams = composeParams();

  const [currentYear, setCurrentYear] = useState(
    getYear(allParams?.queryMonth),
  );
  const [popupVisible, setPopupVisible] = useState(false);

  const [dataSource, setDataSource] = useState(null);
  const isLoading = useRef(false);

  // 弹窗控制
  const [isShowReason, setShowReason] = useState(false);
  const [modalConfig, setModalConfig] = useState({});
  const [settleModalInfo, setSettleModalInfo] = useState({});
  const [settleModalVisibal, setSettleModalVisible] = useState(false);
  // 全部结清相关
  const jumpEventList = useRef(null);

  const getData = () => {
    isLoading.current = true;
    Loading.show('加载中');
    getMyBillData({ pageNo: 1 })
      .then((res) => {
        const { hisBillDetail = {} } = res?.data || {};
        setDataSource(hisBillDetail);
        const { yearNo } = hisBillDetail;
        if (yearNo) setCurrentYear(yearNo);
      })
      .catch((err) => {
        const { message } = err || {};
        Toast.info(message || '网络不给力，请稍后重试');
      })
      .finally(() => {
        Loading.hide();
        isLoading.current = false;
      });
  };

  useEffect(() => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_ALL_BILL_PAGE_EXPLOSURE.key,
      eventType: TRACK_POINT.DCP_BILL_ALL_BILL_PAGE_EXPLOSURE.type,
      behaviorName: TRACK_POINT.DCP_BILL_ALL_BILL_PAGE_EXPLOSURE.value,
    });

    document.title = '全部账单';
    adaptAPI.updateNavigationBar({
      navTitle: '全部账单',
      backHandler: () => {
        track({
          eventKey: TRACK_POINT.DCP_BILL_ALL_BILL_NAV_BACK_CLICK.key,
          eventType: TRACK_POINT.DCP_BILL_ALL_BILL_NAV_BACK_CLICK.type,
          behaviorName: TRACK_POINT.DCP_BILL_ALL_BILL_NAV_BACK_CLICK.value,
        });

        ShuheAPI.popWindow();
      },
    });
    getData();
    if (device.isInApp) adaptAPI.pageDidBecomeVisible(getData);
  }, []);

  const handleEarlySettle = ({ earlySettleOrderNoList, popInfo }) => {
    const {
      backgroundImageUrl,
      message,
      orderDesc,
      title,
      positiveInfo,
      negativeInfo,
    } = popInfo || {};
    const buttons = [];

    const onBtnClick = (name, action) => {
      // onTrack(`${pageName}_确认还款_提前结清拦截弹窗_${title}_${name}_点击`);
      if (action === 'SUBMIT_AUDIT') {
        Loading.show('加载中');
        submitRepayAudit({ earlySettleOrderNoList })
          .then((resp) => {
            Loading.hide();
            handleEarlySettle(resp.data);
            setShowReason(false);
          })
          .catch((e) => {
            Loading.hide();
            setShowReason(false);
          });
      } else {
        setShowReason(false);
      }
    };
    [negativeInfo, positiveInfo].forEach((itm) => {
      if (itm) {
        const { text, action } = itm || {};
        buttons.push({
          name: text,
          onClick: () => onBtnClick(text, action),
        });
      }
    });
    const config = {
      bgUrl: backgroundImageUrl,
      title,
      content: message,
      desc: orderDesc,
      buttons,
    };
    // onTrack(`${pageName}_确认还款_提前结清拦截弹窗_${title}_曝光`);
    setShowReason(true);
    setModalConfig(config);
  };
  const modalConfigSetting = (data = {}) => {
    const { title = '', message = '' } = data;
    const buttons = [
      {
        name: '继续还款',
        onClick: () => {
          setSettleModalVisible(false);
          ShuheAPI.openUrl(jumpEventList.current);
        },
      },
      {
        name: '再想想',
        onClick: () => setSettleModalVisible(false),
      },
    ];
    const config = {
      title,
      content: message,
      buttons,
    };
    setSettleModalInfo(config);
  };
  // 跳转到确认页
  const urlToConfirmPage = (url) => {
    const { queryObj = {} } = parseUrl(url);
    const { billtype } = queryObj;
    Loading.show();
    fastRepayCheckWithtype({ type: billtype })
      .then(({ data }) => {
        const { confirmInfo } = data;
        if (data.showDialog) {
          handleEarlySettle(data);
          Loading.hide();
        } else {
          const newData = JSON.stringify(data);
          setMemory({ key: newData }).then(({ data: res }) => {
            const { key } = res;
            // TODO: 是否要替换成mpaas链接
            let urlToConfirm = url;
            if (url.indexOf('http') > -1) {
              const encodeUrl = encodeURIComponent(url);
              urlToConfirm = `huanbei://wm?relativeUrl=${encodeUrl}&confirmKey=${key}&__beginFlow=1`;
            } else {
              const { queryObj: tmpQueryObj, url: tmpUrl } = parseUrl(url);
              const { url: resUrl } = parseUrl(tmpUrl, {
                confirmKey: key,
                __beginFlow: 1,
                ...tmpQueryObj,
              });
              urlToConfirm = resUrl;
            }
            Loading.hide();
            // 若有拦截弹窗提示，显示弹窗，保存跳转url参数
            if (confirmInfo) {
              jumpEventList.current = urlToConfirm;
              modalConfigSetting(confirmInfo);
              setSettleModalVisible(true);
              return;
            }
            ShuheAPI.openUrl(urlToConfirm);
          });
        }
      })
      .catch(({ message }) => {
        Loading.hide();
        Toast.info(message);
      });
  };

  const getYearData = (year) => {
    const thisYear = year || currentYear;
    Loading.show();
    getMyHistoryBillData({ yearNo: thisYear })
      .then((res) => {
        // console.log('debug-res', res);
        Loading.hide();
        setDataSource({
          ...dataSource,
          ...(res?.data || {}),
          monthBillInfoList: res?.data?.monthBillInfoList || [],
        });
        // setDataSource(res?.data);
        setCurrentYear(thisYear);
      })
      .catch(({ msg }) => {
        Loading.hide();
        showToast(msg || '系统忙不过来了，请稍后再试');
      });
  };

  const onSelectChange = (year) => {
    // setCurrentYear(year);
    getYearData(year);
  };

  const handleYearsSelectClick = () => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_ALL_BILL_YEARS_SELECT_CLICK.key,
      eventType: TRACK_POINT.DCP_BILL_ALL_BILL_YEARS_SELECT_CLICK.type,
      behaviorName: TRACK_POINT.DCP_BILL_ALL_BILL_YEARS_SELECT_CLICK.value,
    });

    setPopupVisible(true);
  };

  const renderMonthBillInfoList = (data) => {
    if (!data) {
      return <div className={styles.noDataText}>暂无数据</div>;
    }
    const { monthBillInfoList = [], showEntrance } = data || {};

    const handleRepaymentBtnClick = () => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_ALL_BILL_REPAYMENT_BUTTON_CLICK.key,
        eventType: TRACK_POINT.DCP_BILL_ALL_BILL_REPAYMENT_BUTTON_CLICK.type,
        behaviorName:
          TRACK_POINT.DCP_BILL_ALL_BILL_REPAYMENT_BUTTON_CLICK.value,
      });

      urlToConfirmPage(dataSource?.allRepaymentUrl);
    };

    return (
      <>
        {monthBillInfoList?.length ? (
          <div className={styles.mainContentBox}>
            <div className={styles.mainContentList}>
              {monthBillInfoList?.map((item, index) => {
                const {
                  billMonthStr,
                  billRepayAmountDesc,
                  cardTitle,
                  statusDesc,
                } = item || {};
                // 是否为无账单
                const inNoBill =
                  billRepayAmountDesc?.includes('0.00') &&
                  statusDesc?.includes('无账单');

                const handleBillItemRightClick = () => {
                  track({
                    eventKey:
                      TRACK_POINT.DCP_BILL_ALL_BILL_CHECK_MONTH_BILL_CLICK.key,
                    eventType:
                      TRACK_POINT.DCP_BILL_ALL_BILL_CHECK_MONTH_BILL_CLICK.type,
                    behaviorName:
                      TRACK_POINT.DCP_BILL_ALL_BILL_CHECK_MONTH_BILL_CLICK
                        .value,
                  });

                  if (inNoBill) return;
                  openUrlByEnv({
                    params: {
                      billMonthStr,
                      titleBarHidden: 1,
                    },
                    mpaasUrl: 'huanbei://mPaaS/dcpBill',
                    webUrl: 'dcp-month-bill',
                  });
                };

                return (
                  <div className={styles.billItem} key={index}>
                    <div
                      className={styles.billItemLeft}
                      dangerouslySetInnerHTML={{
                        __html: cardTitle || '-',
                      }}
                    />
                    <div
                      className={styles.billItemRight}
                      onClick={handleBillItemRightClick}
                    >
                      <div className={styles.billItemRightText}>
                        {!inNoBill && (
                          <div
                            className={styles.amtText}
                            dangerouslySetInnerHTML={{
                              __html: `¥${billRepayAmountDesc}` || '-',
                            }}
                          />
                        )}
                        <div
                          className={styles.statusText}
                          dangerouslySetInnerHTML={{
                            __html: statusDesc || '-',
                          }}
                        />
                      </div>
                      <div
                        className={styles.billItemRightIcon}
                        style={{ visibility: inNoBill ? 'hidden' : '' }}
                      >
                        <img src={ARROW_ICON} alt="" />
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
            <div className={styles.BottomTips}>我是有底线的～</div>
          </div>
        ) : (
          <div className={styles.mainContentBox}>
            <div className={styles.noDataText}>暂无账单</div>
          </div>
        )}
        {showEntrance && (
          <div
            className={`${styles.repayEnteance} ${
              device?.ios || (device.hos && device.mpaas)
                ? styles.safeBottom
                : ''
            }`}
            onClick={handleRepaymentBtnClick}
          >
            全部结清
          </div>
        )}
      </>
    );
  };

  return (
    <div className={styles.allMonthBillContainer}>
      <div className={styles.mainContentTop}>
        <div className={styles.yearSelect} onClick={handleYearsSelectClick}>
          {`${currentYear || '-'}年`}
          <img className={styles.yearSelectIcon} src={DOWN_ICON} />
        </div>
        <div className={styles.BillAllAmount}>
          总待还金额 ¥{dataSource?.remainTotalAmount || '-'}
        </div>
      </div>
      {renderMonthBillInfoList(dataSource)}
      <YearSelectPopup
        moreDateArea={1}
        visible={popupVisible}
        onClose={() => {
          setPopupVisible(false);
        }}
        maskClosable
        initValue={currentYear}
        onSelectChange={onSelectChange}
        limitDateArea={{
          maxYearNo: dataSource?.maxYearNo,
          minYearNo: dataSource?.minYearNo,
        }}
      />
      <ModalSettle visible={isShowReason} {...modalConfig} />
      <ModalSettle visible={settleModalVisibal} {...settleModalInfo} />
    </div>
  );
}

export default App;
