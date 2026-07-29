import { Loading } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useCallback, useEffect, useRef, useState } from 'react';
import PullToRefresh from 'react-simple-pull-to-refresh';
import { connect } from 'umi';

import { ModalTip } from '@/components/NormalModal';
import { PullDownRefreshLoading } from '@/components/PullDownRefreshLoading';
import { onlineConsultIcon } from '@/images/commonIcon';
import adaptAPI from '@/lib/adaptAPI';
import { onThrottle } from '@/pages/dcp/lib';
import { useTrack } from '@/utils/index';
import { openUrlByEnv } from '@/utils/openurlBaseEnv';

import {
  formatEventData,
  getTrackData,
  getTrackPageName,
} from '../utils/autoTrackPoint/trackData_1';
// import { Swiper, SwiperItem } from '../components';
import RecordList from './components/recordList';
import { TAB_ITEM_KEYS, TAB_ITEMS } from './constant';
import styles from './index.less';

const trackDataRepay = getTrackData('tradeRecordHome');
const trackDataLoan = getTrackData('tradeRecordHomeLoan');
const trackData = { ...trackDataRepay, ...trackDataLoan };
// console.log('debug-trackData', trackData);

interface ITradeRecordPageProps {
  dispatch: any;
  tradeRecordHomeStore: any;
  loading: any;
}

const getTopmostElementInDiv = (divId: string, tabBarHeight: number) => {
  const container = document.getElementById(divId);
  if (!container) {
    console.error(`Container with id '${divId}' not found.`);
    return null;
  }
  const boxRect = container.getBoundingClientRect();
  let topmostElement = null;
  let topmostOffset = 9999;

  // 获取容器内的所有元素
  // const mainElements = container.getElementsByClassName('recordItemContent');
  const mainElements = [];
  const expandElements = container.getElementsByClassName(
    'expandRecordItemContent',
  );
  const elements = [...mainElements, ...expandElements];
  for (let i = 0; i < elements.length; i++) {
    const element = elements[i];
    // 获取元素相对于容器的位置
    const rect = element.getBoundingClientRect();
    // 检查元素是否在容器视口内
    if (rect.top >= boxRect.top && rect.top - boxRect.top < topmostOffset) {
      topmostOffset = rect.top - boxRect.top;
      topmostElement = element;
    }
  }
  return topmostElement &&
    topmostElement?.getBoundingClientRect().top - boxRect.top < 87
    ? topmostElement
    : null;
};

const parseDateString = (inputString: string) => {
  const regex = /^(\d{6})_([a-zA-Z]+)$/;
  const matchResult = inputString?.match(regex);

  if (matchResult) {
    const yearMonth = matchResult[1];
    const type = matchResult[2];
    return [yearMonth, type];
  } else {
    return null; // 或者返回一个特定的值表示输入不符合格式要求，例如：[]
  }
};

// 更新导航栏
const updateNav = (track: Function) => {
  document.title = '借还记录';
  const backHandler = () => {
    adaptAPI.callbackToInvokeModule();
  };
  const extraPra = {};
  if (device.android) {
    extraPra.imageName = 'icon_p2p_kefu';
  }
  if (device.ios || device.hos) {
    extraPra.label = `<img width=18 height=18 src="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADYAAAA2CAYAAACMRWrdAAAACXBIWXMAACE4AAAhOAFFljFgAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAARHSURBVHgB7VpLbtswEB3bQdBdvc2q6q67yvmsq5yg8QnqnCDOCeKcoPYJ4pwgyqpLK7sA+cA5QdVVlnXX+bhvCgqgKUomJQqRUT9AkDWiZL4ZkvOhiNZYoxZoUAXwfb/NJxxeTrMYx2wKUAVwRozJNJvNo0ajEeAysHg0xhG9vLycgmNMjlCamESoj8s2lUMIgscuCLaoBEAqaLVaP0DqAJfvqDw+QUn9ra0tenx8vKISKGyxnZ2dI5yGeW3m8/kMp5nmVhvKWGbd8d3d3SEVRCFi29vbJ+jYION2BEKXm5ub4fX1dZz1Dh7CsHaAn2ztbxnNCpOzJgZLcUcuVDnIxBhGh7e3txFZAiQ9kByQhiAUOMQ7j8kSVsREByaUXsbPMen7mPQzKgGMhD6IfFflkO3bKsyKGKx1hlNPEZ9juPTIEUCuByJnijiG4jo2imuaNmRrkUKKhx9bihzi/v5+jNNIEXsY5j2ygDExXoZVGYZlt+zw0wHKGrDSZBms+JUsYExM8+Lo5uamknBIKEu1WtDpdD6QIYyIiWHoyTJo9JwqxOvr61iVQbldMoQRMQw5X/PHEVUIYbVIloHYZ8PHlxNjR6p54cxlwJoFKO8XpbrjG8WjG1k3RBx4gp8Bhp162/mCoQMUGisiH336DbczRZ9GYgXVQmsxDpmEIw6onvDZ14HgJMuCKWJL4sC6gUfVhe7GAjFe/VaIVIJgd3c3UIULxOCEA82DI0r7lLcCz61UQAxZKnhWh6KnXEeIA/sir6oDZlgwhlgtVR/qqQ2NI49Vw5rYqmFNbNXw3xLzqYaAv32/rI0aBMfKdRvx2E+N/E0Af+pxfEhKDAv5g9p2wWJwfCGlI3ePahIMI9zzSNMX9DtVuF0gxsmdLmSpM0BWu5mRmmOc4whyeWFURDUAk0K9caC7p000OR5DpB8iJeDK1BcSiwjHjHjZlHdEyAAiV+LUggtBnujM9Pn5+QpaDqkAuHqFd1ziCPOKqJVs/DFEBs6FTy+jCXcwtySO3HCINkeSiIPyfTJAJX5MysC9nGYetD/BKpe1IaEr3vwhQzgnxpsWlsnqeG9vL+Uvk2Esy6CIiAxRhcVSmwoinxvjCNUKLwPLdeoZOOEDTbuIDOGUGM8r0uzEoEMfeZ8LRxe/eY6oFeSA62qyAFY/ka9ZITYb8U6JqaWFZNNCru+zz4Gsm/csz1FKK+iUbPpCDsEhj3wNrT/oNi2EQ1W1/6+MxouJOkdZQXk1RB2qju6XBqsyxAo51tyyshbDKTF2voooEBsaCxAydU5lkRrZWovheo6lJjf7M3lhEI57onnc08g4yhlQATiPPHRphUAy10w/cmFS+0U3FjfIMdCZQ1huIlIMGTZf7Yy4nkkl4Hzx4BWPfZXOERsg4i8EypJiVBkEZ367ISPJGEQKEpEjVEYsQfIFjvBx8nCMIZ8+PT3FVWzQr7FGTfAX+OXMqLjYqFUAAAAASUVORK5CYII="/>`;
  }

  if (device.innerVersion > 1053399) {
    delete extraPra.imageName;
    delete extraPra.label;
    extraPra.imageUrl = onlineConsultIcon;
  }

  adaptAPI.updateNavigationBar({
    backHandler,
    navTitle: '借还记录',
    rightBarItem: {
      ...extraPra,
      callback: () => {
        track?.('page146_7_625');
        track?.('page135_4_700');
        ShuheAPI.openUrl(
          'huanbei://onlineConsult?enterPageId=Repay_Borrowing_and_repayment_record&enterId=1',
        );
      },
    },
  });
};

export const getLoadingStatus = (loading: any, keys: string[]) => {
  if (!keys || keys?.length === 0) return false;
  let isLoading = false;
  keys.forEach((key) => {
    isLoading = isLoading || loading?.effects?.[key];
  });
  return isLoading;
};

const TradeRecordPage = (props: ITradeRecordPageProps) => {
  const _track = useTrack(getTrackPageName('tradeRecordHome'));
  const track = (trackId: string, ...args: any[]) => {
    _track(formatEventData(trackData[trackId], ...args));
  };
  const { dispatch, tradeRecordHomeStore = {}, loading: modelLoading } = props;
  const {
    loanRecord,
    repayRecord,
    currentTabKey,
    loanRecordExpandState,
    loanRecordExpandData,
    enableFixedDcpRecord,
    lendTabIsError,
    repayTabIsError,
  } = tradeRecordHomeStore;
  const { modalConfig = {}, modalVisible } = tradeRecordHomeStore;
  const modalMountNode = useRef<any>(); // 弹窗挂载节点
  const timerRef = useRef<any>({ timer: null });

  const tabBarRef = useRef();
  const [fixedMonthItem, setFixedMonthItem] = useState<any>();

  useEffect(() => {
    updateNav(track);
    track('page146_6_624');
    track('page135_3_699');
    dispatch({
      type: 'tradeRecordHomeStore/getRecordsPageConfig',
    });
    if (device.ios) {
      // 禁止右滑返回
      ShuheAPI.setGestureBack(false);
    }
  }, []);

  useEffect(() => {
    Loading.hide();
    const currentPageLoading = getLoadingStatus(modelLoading, [
      'tradeRecordHomeStore/initLoanDetailData',
    ]);
    if (currentPageLoading) {
      Loading.show();
    } else {
      Loading.hide();
    }
  }, [modelLoading]);

  const [hasLoadLoan, setHasLoadLoan] = useState(false); // 是否进行过加载借款记录
  const [hasLoadRepay, setHasLoadRepay] = useState(false); // 是否进行过加载还款记录

  const fetchLoanData = useCallback(() => {
    setHasLoadLoan(true);
    dispatch({
      type: 'tradeRecordHomeStore/fetchLoanRecord',
      payload: {},
    });
  }, [dispatch]);

  useEffect(() => {
    fetchLoanData();
  }, [fetchLoanData]);

  const fetchRepayData = useCallback(() => {
    setHasLoadRepay(true);
    const { hasNext, lastId, currentPageIndex, extendInfo } = repayRecord || [];
    if (!hasNext && currentPageIndex) {
      return;
    }
    const fetchTimer = setTimeout(() => {
      dispatch({
        type: 'tradeRecordHomeStore/fetchRepayRecord',
        payload: {
          params: {
            lastId: lastId || '', // 第一次请求时无 lastId
            pageIndex: currentPageIndex ? Number(currentPageIndex) + 1 : 1, // 第一次请求时页码为1
            extendInfo: extendInfo || '', // 第一次请求时无 extendInfo
          },
        },
      });
      clearTimeout(fetchTimer);
    }, 0);
  }, [dispatch, repayRecord]);

  useEffect(() => {
    const { hasNext, currentPageIndex } = repayRecord || [];
    // 如果当前页码大于4，则不自动请求下一页数据, 避免请求过多。可以上拉加载更多
    if (hasNext && currentPageIndex > 4) {
      return;
    }
    fetchRepayData();
  }, [fetchRepayData, repayRecord]);

  const fetchEnjoypayList = (
    oldData: any,
    month: string,
    callback: Function,
  ) => {
    if (oldData && oldData?.hasNextPage === false) {
      // hasNextPage表示是否有下一页
      return;
    }
    const params = {
      billMonth: month, // 查询月
      pageIndex: oldData?.pageIndex ? Number(oldData?.pageIndex) + 1 : 1, // 页码
    };
    const fetchTimer = setTimeout(() => {
      dispatch({
        type: 'tradeRecordHomeStore/getEnjoyPayRecordData',
        payload: {
          params,
          callback,
        },
      });
      clearTimeout(fetchTimer);
    }, 0);
  };

  const setPayloadState = (payload: any) => {
    dispatch({
      type: 'tradeRecordHomeStore/applyReduce',
      payload,
    });
  };
  const handleTipClose = () => {
    setPayloadState({
      modalConfig: {},
      modalVisible: false,
    });
  };
  const handleTipClick = (config: any = {}, trackId: string | undefined) => {
    !!trackId && track(trackId);
    setPayloadState({
      modalConfig: {
        buttons: [
          {
            name: '我知道了',
            onClick: () => {
              handleTipClose();
            },
          },
        ],
        ...config,
      },
      modalVisible: true,
    });
  };
  const handleEnjoyPayDetailClick = (item: any) => {
    const { billMonth } = item;
    console.log('debug-thisbill', billMonth);
    const targetState = !loanRecordExpandState?.[billMonth];
    setPayloadState({
      loanRecordExpandState: {
        ...loanRecordExpandState,
        [billMonth]: targetState,
      },
    });
    if (billMonth === fixedMonthItem) {
      setFixedMonthItem(false);
    }
    if (!targetState) {
      return;
    }
    const oldExpandData = loanRecordExpandData?.[billMonth];
    const successCallback = (monthData: any) => {
      fetchEnjoypayList(monthData, billMonth, successCallback);
    };
    fetchEnjoypayList(oldExpandData, billMonth, successCallback);
  };

  const handleRefresh = (typeValue: string) => {
    console.log('debug-refresh', typeValue);
    const effectMap = {
      [TAB_ITEM_KEYS.LOAN_RECORD]: 'tradeRecordHomeStore/fetchLoanRecord',
      [TAB_ITEM_KEYS.REPAY_RECORD]: 'tradeRecordHomeStore/fetchRepayRecord',
    };
    const isLoading = getLoadingStatus(modelLoading, [effectMap[typeValue]]);
    if (isLoading) {
      // 如果要刷新的数据正在请求中，则不发起新的请求
      return;
    }
    if (typeValue === TAB_ITEM_KEYS.LOAN_RECORD) {
      fetchLoanData();
    }
    if (typeValue === TAB_ITEM_KEYS.REPAY_RECORD) {
      fetchRepayData();
    }
  };

  const checkLoanToDetail = (orderNo: string, callback: Function) => {
    dispatch({
      type: 'tradeRecordHomeStore/initLoanDetailData',
      payload: {
        params: {
          orderNo,
        },
        callback,
      },
    });
  };

  const actions = {
    track,
    handleTipClick,
    handleOpenPage: openUrlByEnv,
    handleTipClose,
    handleEnjoyPayDetailClick,
    handleRefresh,
    checkLoanToDetail,
  };

  const grtFixedTopData = () => {
    if (!enableFixedDcpRecord) {
      return;
    }
    const tabBarHeight = tabBarRef.current?.clientHeight;
    // 仅借还记录， 实现吸顶还享花账单
    const topElementInDiv = getTopmostElementInDiv(
      'CON_LOAN_RECORD',
      tabBarHeight,
    );
    const stickykey = topElementInDiv
      ? topElementInDiv?.getAttribute('stickykey')
      : '';
    const keyList = parseDateString(stickykey);
    // console.log('debug-xx', keyList);
    if (keyList?.length && keyList[1] === 'sub') {
      setFixedMonthItem(keyList[0]);
    } else {
      setFixedMonthItem(false);
    }
  };

  const handleScroll = (e: any, typeValue: string) => {
    e.persist();
    if (typeValue === TAB_ITEM_KEYS.LOAN_RECORD) {
      // 借款记录获取顶部dcp数据
      grtFixedTopData();
    }
    if (timerRef.current.timer) {
      clearInterval(timerRef.current.timer);
    }
    const newTimer = setTimeout(() => {
      const bottom =
        e.target.scrollHeight - e.target.scrollTop <= e.target.clientHeight + 2;
      if (bottom) {
        console.log('debug-scroll--已经滚动到底部！');
        // // 避免真实触底 ios会拉出空白区域
        // if (device?.ios) {
        //   e.target?.scrollTo({
        //     top: e.target.scrollTop - 3,
        //     behavior: 'smooth',
        //   });
        // }
        // 如果是还款记录，触发下一页数据请求
        if (typeValue === TAB_ITEM_KEYS.REPAY_RECORD) {
          handleRefresh(typeValue);
        }
      }
    }, 300);
    timerRef.current = { timer: newTimer };
  };

  const handleSetSwiperIndex = (value: string) => {
    currentTabKey === TAB_ITEM_KEYS.REPAY_RECORD &&
      value === TAB_ITEM_KEYS.LOAN_RECORD &&
      track('page146_8_626');
    currentTabKey === TAB_ITEM_KEYS.LOAN_RECORD &&
      value === TAB_ITEM_KEYS.REPAY_RECORD &&
      track('page135_1_697');
    setPayloadState({ currentTabKey: value });
  };

  const renderTabBar = () => {
    return (
      <>
        {TAB_ITEMS.map((itm, index) => (
          <div
            key={itm.value}
            onClick={() => handleSetSwiperIndex(itm.value)}
            className={`${styles.tabItem} ${
              currentTabKey === itm.value ? styles.tabItemActive : ''
            }`}
          >
            {itm.label}
            <div
              className={`${styles.tabBtmLine} ${
                currentTabKey === itm.value ? styles.tabBtmLineActive : ''
              }`}
            />
          </div>
        ))}
      </>
    );
  };
  const renderSwiper = () => {
    const handlePullRefresh = onThrottle(() => {
      dispatch({
        type: 'tradeRecordHomeStore/pullRefresh',
      });
    }, 3000);

    return (
      <PullToRefresh
        onRefresh={() => Promise.resolve(handlePullRefresh())}
        resistance={3}
        pullingContent=""
        refreshingContent={<PullDownRefreshLoading />}
      >
        <div className={styles.swiperBox}>
          {TAB_ITEMS.map((itm, idx) => {
            return (
              <div
                key={`CON_${itm.value}`}
                className={`${styles.swiperItemBox} ${
                  currentTabKey !== itm.value ? styles.swiperItemBoxHidden : ''
                }`}
                onScroll={(e) => {
                  handleScroll(e, itm.value);
                }}
                id={`CON_${itm.value}`}
              >
                <RecordList
                  typeValue={itm.value}
                  dataSource={{
                    [TAB_ITEM_KEYS.LOAN_RECORD]: loanRecord,
                    [TAB_ITEM_KEYS.REPAY_RECORD]: repayRecord,
                  }}
                  loanRecordExpandState={loanRecordExpandState}
                  loanRecordExpandData={loanRecordExpandData}
                  actions={actions}
                  modelLoading={modelLoading}
                  getLoadingStatus={getLoadingStatus}
                  fixedMonthItem={fixedMonthItem}
                  lendTabIsError={lendTabIsError}
                  repayTabIsError={repayTabIsError}
                  hasLoad={
                    itm.value === TAB_ITEM_KEYS.LOAN_RECORD
                      ? hasLoadLoan
                      : hasLoadRepay
                  }
                />
              </div>
            );
          })}
        </div>
      </PullToRefresh>
    );
  };
  return (
    <div ref={modalMountNode} className={styles.tradeRecordPage}>
      <div className={styles.tabBox} ref={tabBarRef}>
        {renderTabBar()}
      </div>
      <div className={styles.contentBox}>{renderSwiper()}</div>
      <ModalTip
        visible={modalVisible}
        {...modalConfig}
        mountNode={modalMountNode.current}
      />
    </div>
  );
};

export default connect((state: any) => {
  return {
    tradeRecordHomeStore: state.tradeRecordHomeStore,
    loading: state.loading,
  };
})(TradeRecordPage);
