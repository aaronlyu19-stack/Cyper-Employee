import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useState } from 'react';

import { useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';

import MonthSelectPopup from '../components/monthSelectPopup';
import EarlySettleDialog from '../components/reapyDialog';
import { getDcpBillByMonth, setMemory, submitRepayBill } from '../services';
import { TRACK_POINT } from '../trackPoint';
import { getYearMonth } from '../utils/getYearMonth';
import { openUrlByEnv } from '../utils/openurlBaseEnv';
import ARROW_ICON from './assets/img/arrowLeftIcon.png';
import BG_IMG from './assets/img/bgImg.png';
import DOWN_ICON from './assets/img/downIcon.png';
import EMPTY_ICON from './assets/img/emptyIcon.png';
import TIPS_ICON from './assets/img/tipsIcon.png';
import AmtDetailPopup from './components/amtDetailPopup';
import NavBarCustom from './components/customNavVar';
import styles from './style.less';

const REPAY_STATUS_MAP = {
  CLEAR: 'CLEAR', // 结清
  UN_CLEAR: 'UN_CLEAR', // 未结清
  OVERDUE: 'OVERDUE', // 逾期
  NONE: 'NONE', // 无账单
  THIRD_PAYING: 'THIRD_PAYING', // 还款中
};

const OPEN_URL_MAP = {
  // 全部账单跳转
  allBill: ['huanbei://mPaaS/dcpBillAll', 'dcp-bill-all'],
  // 查看明细跳转
  detailView: ['huanbei://mPaaS/dcpBillMonthDetailV2', 'dcpBill-monthDetailV2'],
  // 还款跳转
  repaymentView: 'https://www.baidu.com',
};

const allParams = composeParams();
const parseYearMonth = (monthStr) => {
  if (monthStr) {
    const str = String(monthStr);
    const year = parseInt(str.substring(0, str.length - 2), 10);
    const month = parseInt(str.substring(str.length - 2), 10);
    return [year, month];
  } else {
    return [undefined, undefined];
  }
};
const initMonth = parseYearMonth(allParams?.billMonthStr);

const renderSubDetail = (data) => {
  const { myBillDownPartInfo } = data || {};
  const { repayAmtDetails } = myBillDownPartInfo || {};
  if (repayAmtDetails && repayAmtDetails?.length) {
    return (
      <>
        {repayAmtDetails?.map((item, index) => {
          const { itemCaption = '-', itemContent = '-' } = item;
          return (
            <div key={index} className={styles.subDetailItem}>
              <div className={styles.subItem1}>{itemCaption}</div>
              <div className={styles.subItem2}>{itemContent}</div>
            </div>
          );
        })}
      </>
    );
  } else {
    return null;
  }
};

const PAGE_NAME = '还享花账单主页面';

const MonthBill = (props) => {
  const track = useTrack(PAGE_NAME);

  const [currentMonth, setCurrentMonth] = useState(
    getYearMonth(initMonth[0], initMonth[1]),
  );
  const [dataOrigin, setDataOrigin] = useState(null);

  // 月选择弹窗控制
  const [popupVisible, setPopupVisible] = useState(false);
  // 金额组成弹窗控制
  const [amtPopupVisible, setAmtPopupVisible] = useState(false);

  const [earlyRepayData, setEarlyRepayData] = useState();
  useEffect(() => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_HOME_PAGE_EXPLOSURE.key,
      eventType: TRACK_POINT.DCP_BILL_HOME_PAGE_EXPLOSURE.type,
      behaviorName: TRACK_POINT.DCP_BILL_HOME_PAGE_EXPLOSURE.value,
    });

    document.title = '还享花账单';
    // android dmlife容器链接参数上加上 titleBarHidden=1 隐藏导航栏
    ShuheAPI.updateNavigationBar({
      navBarHidden: true,
      showWebFullScreen: true,
    });
  }, []);

  useEffect(() => {
    const params = {
      // month: currentMonth[0],
      queryMonth: currentMonth[0],
    };
    getDcpBillByMonth(params)
      .then((res) => {
        console.log('debug-res2', res);
        setDataOrigin(res?.data || null);
      })
      .catch((err) => {
        Toast.info(err?.message || '系统忙不过来了，请稍后重试');
      });
  }, [currentMonth]);

  const onSelectChange = (year, month) => {
    const currMonth = getYearMonth(year, month);
    setCurrentMonth(currMonth);
  };

  const onRepayCheckSuccess = (data, askParams) => {
    Loading.show();
    // 透传账单提交参数给还款确认页
    const saveData = JSON.stringify(data);
    const submitParams = JSON.stringify(askParams);
    window.localStorage.setItem('repayment-confirm-data', saveData);
    setMemory({ key: saveData, submitParams })
      .then((res) => {
        Loading.hide();
        const { key } = res?.data || {};
        const repayParams = {
          confirmKey: key,
          channel: allParams?.channel,
          beginFlow: true,
        };
        openUrlByEnv({
          params: repayParams,
          mpaasUrl: 'huanbei://mPaaS/repaymentConfirm',
          webUrl: 'repayment-confirm',
          options: { beginFlow: true },
        });
      })
      .catch((err) => {
        Loading.hide();
        console.log('debug-setmemory-err', err);
        Toast.info(err?.message || '系统忙不过来了，请稍后重试');
      });
  };
  const handleRepayment = async (data) => {
    const { thirdPaying = false } = data || {};

    const isPending = thirdPaying;

    if (isPending) {
      Toast.info('您有还款处理中的订单，请勿重复发起还款');
      return;
    }

    Loading.show();
    // 参数还款确认获取逻辑
    const params = {
      productType: 'ENJOY_PAY',
      billCycleList: [currentMonth?.[0]],
      totalAmount: dataOrigin?.myBillUpPartInfo?.repayAmt,
      displayReserve: false,
      repayEntrance: '',
      repaymentList: [],
      repaymentType: 'RECENT_DAY',
    };
    submitRepayBill(params)
      .then((resData) => {
        Loading.hide();
        console.log('debug-repaydata', resData);
        const { data, message } = resData || {};
        if (!data) {
          Toast.info(message || '系统忙不过来了，请稍后重试');
          return false;
        }
        if (data?.showDialog) {
          setEarlyRepayData({
            data,
            productType: params?.productType,
          });
          return false;
        }
        onRepayCheckSuccess(data, params);
      })
      .catch((err) => {
        Loading.hide();
        console.log('debug-repaydataerr', err);
        Toast.info(err?.message || '系统忙不过来了，请稍后重试');
      });
  };

  const renderMainContent = () => {
    const dataSource = dataOrigin;
    if (!dataSource) {
      return <div className={styles.noDataText}>暂无数据</div>;
    }
    const { repayStatus } = dataSource;
    const isNone = repayStatus === REPAY_STATUS_MAP.NONE;
    const isClear = repayStatus === REPAY_STATUS_MAP.CLEAR;

    // const onlyOneRepayDetails =
    //   dataSource?.myBillDownPartInfo?.repayAmtDetails?.length === 1;

    const handleTipsIconClick = () => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_HOME_AMOUNT_DESC_CLICK.key,
        eventType: TRACK_POINT.DCP_BILL_HOME_AMOUNT_DESC_CLICK.type,
        behaviorName: TRACK_POINT.DCP_BILL_HOME_AMOUNT_DESC_CLICK.value,
      });

      setAmtPopupVisible(true);
    };

    const handleRepaymentBtnClick = () => {
      const { buttonName = '' } = dataSource || {};
      track({
        eventKey: TRACK_POINT.DCP_BILL_HOME_REPAYMENT_BUTTON_CLICK.key,
        eventType: TRACK_POINT.DCP_BILL_HOME_REPAYMENT_BUTTON_CLICK.type,
        behaviorName: buttonName
          ? `还款按钮_${buttonName}_元素点击`
          : TRACK_POINT.DCP_BILL_HOME_REPAYMENT_BUTTON_CLICK.type,
      });

      handleRepayment(dataSource);
    };

    const handleCheckDetailClick = () => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_HOME_CHECK_DETAIL_CLICK.key,
        eventType: TRACK_POINT.DCP_BILL_HOME_CHECK_DETAIL_CLICK.type,
        behaviorName: TRACK_POINT.DCP_BILL_HOME_CHECK_DETAIL_CLICK.value,
      });

      const params = {
        queryMonth: currentMonth?.[0],
      };
      openUrlByEnv({
        params,
        mpaasUrl: OPEN_URL_MAP.detailView[0],
        webUrl: OPEN_URL_MAP.detailView[1],
      });
    };

    return (
      <>
        {isNone ? (
          <>
            <div className={styles.emptyIcon}>
              <img src={EMPTY_ICON} alt="" />
            </div>
            <div className={styles.emptyText}>暂无账单</div>
          </>
        ) : (
          <>
            {isClear ? (
              <div className={styles.mainCont}>
                <div className={styles.clearTitle}>已还清</div>
                <div className={styles.clearSubtitle}>非常优秀！请继续保持</div>
              </div>
            ) : (
              <div className={styles.mainCont}>
                {/* 标题 */}
                <div className={styles.mainContTitle}>
                  {dataSource?.myBillUpPartInfo?.title || '-'}
                </div>
                {/* 金额 */}
                <div className={styles.mainContAmt}>
                  {dataSource?.myBillUpPartInfo?.repayAmt || '-'}
                  <div
                    className={styles.tipsIcon}
                    onClick={handleTipsIconClick}
                  >
                    <img src={TIPS_ICON} />
                  </div>
                </div>
                {/* 日期或对应位置描述 */}
                <div
                  className={styles.mainContTimeDesc}
                  style={{
                    color:
                      repayStatus === REPAY_STATUS_MAP.OVERDUE ? '#E02020' : '',
                  }}
                >
                  {dataSource?.myBillUpPartInfo?.repayDateStr || '-'}
                </div>
              </div>
            )}
            {/* 分割线 */}
            <div className={styles.devideLine} />
            <div
              className={styles.subCont}
              style={{
                justifyContent: dataSource?.myBillDownPartInfo?.repayAmtDetails
                  ?.length
                  ? ''
                  : 'space-around',
              }}
            >
              {/* {onlyOneRepayDetails && (
                <div
                  style={{
                    width: '75px',
                    height: '20px',
                  }}
                />
              )} */}
              {renderSubDetail(dataSource)}
              <div
                className={`${styles.subDetailItem} ${styles.detailEnter}`}
                onClick={handleCheckDetailClick}
              >
                查看明细
                <img src={ARROW_ICON} />
              </div>
            </div>
            {/* 还款按钮 */}
            {isClear ? null : (
              <div
                className={styles.buttonName}
                onClick={handleRepaymentBtnClick}
              >
                {dataSource?.buttonName}
              </div>
            )}
          </>
        )}
      </>
    );
  };

  const handleMonthSelectClick = () => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_HOME_MONTH_SELECT_CLICK.key,
      eventType: TRACK_POINT.DCP_BILL_HOME_MONTH_SELECT_CLICK.type,
      behaviorName: TRACK_POINT.DCP_BILL_HOME_MONTH_SELECT_CLICK.value,
    });

    setPopupVisible(true);
  };

  const handleAllBillClick = () => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_HOME_ALL_BILL_CLICK.key,
      eventType: TRACK_POINT.DCP_BILL_HOME_ALL_BILL_CLICK.type,
      behaviorName: TRACK_POINT.DCP_BILL_HOME_ALL_BILL_CLICK.value,
    });

    const params = {
      queryMonth: currentMonth?.[0],
    };
    openUrlByEnv({
      params,
      mpaasUrl: OPEN_URL_MAP.allBill[0],
      webUrl: OPEN_URL_MAP.allBill[1],
    });
  };

  const handleBannerClick = () => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_HOME_BANNER_CLICK.key,
      eventType: TRACK_POINT.DCP_BILL_HOME_BANNER_CLICK.type,
      behaviorName: TRACK_POINT.DCP_BILL_HOME_BANNER_CLICK.value,
    });

    dataOrigin?.bannerInfo?.jumpUrl &&
      ShuheAPI.openUrl(dataOrigin.bannerInfo.jumpUrl);
  };

  const isNotMiniprogramWebview = !device.weWebview && !device.taroIframe;

  return (
    <div
      className={`${styles.pageBox} ${
        device.isInApp && device.ios ? '' : styles.pageBoxNoStatusBar
      }`}
      style={{ backgroundImage: `url(${BG_IMG})` }}
    >
      <div
        className={styles.topTagSpace}
        style={{
          height:
            device.isInApp && !(device.dmlife && device.android) ? '' : '0px',
        }}
      />
      {isNotMiniprogramWebview && (
        <NavBarCustom className={styles.navbarSpace} />
      )}
      <div className={styles.mainContent}>
        <div className={styles.mainContentTop}>
          <div className={styles.MonthSelect} onClick={handleMonthSelectClick}>
            {`${currentMonth?.[1]?.year || '-'}年${
              currentMonth?.[1]?.month || '-'
            }月`}
            <img className={styles.MonthSelectIcon} src={DOWN_ICON} />
          </div>
          <div className={styles.AllBill} onClick={handleAllBillClick}>
            全部账单
          </div>
        </div>
        <div className={styles.mainContainer}>{renderMainContent()}</div>
        {dataOrigin?.bannerInfo && (
          <div className={styles.adContainer} onClick={handleBannerClick}>
            <img src={dataOrigin?.bannerInfo?.bannerPicUrl} alt="" />
          </div>
        )}
        <MonthSelectPopup
          moreDateArea={1}
          visible={popupVisible}
          onClose={() => {
            setPopupVisible(false);
          }}
          maskClosable
          initValue={currentMonth?.[1]}
          onSelectChange={onSelectChange}
        />
        <AmtDetailPopup
          visible={amtPopupVisible}
          onClose={() => {
            setAmtPopupVisible(false);
          }}
          maskClosable
          dataSource={dataOrigin}
        />
        <EarlySettleDialog
          earlyRepayData={earlyRepayData}
          setEarlyRepayData={setEarlyRepayData}
        />
      </div>
    </div>
  );
};

export default MonthBill;
