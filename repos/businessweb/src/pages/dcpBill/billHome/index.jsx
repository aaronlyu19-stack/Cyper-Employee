/* eslint-disable import/extensions */
/* eslint-disable no-nested-ternary */
import './style.less';

import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl, setStyle } from '@shuhejs/utils';
import React, { useEffect, useMemo, useRef, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import confplus from '@/services/confplus';
import { composeParams } from '@/utils/composeParams';
import { debounce } from '@/utils/repaymentUtils';

import { ModalSettle } from '../../repayment/components';
import { submitRepayAudit } from '../../repayment/services';
import {
  BillCard,
  BillParticulars,
  BillRepay,
  BillYearList,
  TitleBar,
} from '../components';
import { onDevelopTrack, onTrack } from '../dcpBillUtils';
import MonthBill from '../dcpMonthBill';
import { useBill, useScroll } from '../hooks';
import { fastRepayCheckWithtype, getMyBillData, setMemory } from '../services';

const prefixCls = 'my-bill';
const pageName = '还享花_我的账单页';

const TABARR = ['当期账单', '下期账单', '账单列表'];
const BILL_TYPE_ENUM = ['REPAY', 'TO_REPAY', 'HISTORY'];

function DcpBillHome() {
  const [dataSource, setDataSource] = useState([]);
  const [dataSourceNew, setDataSourceNew] = useState({});
  const [prefixPoint, setPrefixPoint] = useState('');
  const [activeTabIdx, setActiveTabIdx] = useState(0);
  const [hasNextPage, setHasNextPage] = useState([true, true]);
  const [isShowReason, setShowReason] = useState(false);
  const [modalConfig, setModalConfig] = useState({});
  const [settleModalVisibal, setSettleModalVisible] = useState(false);
  const [settleModalInfo, setSettleModalInfo] = useState({});
  const jumpUrl = useRef('');
  const isLoading = useRef(false);

  const { scrollY, isPull } = useScroll();
  const { cardCollapsedArr, getParticularsData, getEmptyContent } = useBill({
    prefixCls,
  });
  const [isCardCollapsed, cardDispatch] = cardCollapsedArr;
  const {
    accountNo,
    pageNo = -1,
    billGeneralCard = {},
    monthBillInfoList = [],
    bottomBar = {},
    goodsInfoList = [],
    billTotalNumberDesc,
    maxYearNo,
    minYearNo,
    yearNo,
    billClearBottomBar = {},
    showEntrance = false,
    remainTotalAmount = '',
    needGrey = false,
    allRepaymentUrl = '',
  } = dataSource[activeTabIdx] || {};
  const { billCleared = true } = billGeneralCard;

  // 页面主动设置body颜色，避免写在全局less中影响dcp、repayment模块
  setStyle(document.body, { backgroundColor: '#f6f6f6' });

  const onTabIdxChange = (idx) => {
    setActiveTabIdx(idx);
    setPrefixPoint(`${pageName}_${TABARR[`${idx}`]}_`);
  };

  useEffect(() => {
    if (device.mpaas) {
      onDevelopTrack(
        `新DCP账单首页(mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    } else {
      onDevelopTrack(
        `新DCP账单首页(非mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
      document.title = '我的账单';
    }

    const getData = () => {
      isLoading.current = true;
      Loading.show('加载中');
      getMyBillData({ pageNo: pageNo + 1 })
        .then(({ data = {} }) => {
          const {
            hisBillDetail = {},
            repayBillDetail = {},
            toRepayBillDetail = {},
          } = data;
          const result = [repayBillDetail, toRepayBillDetail, hisBillDetail];
          let tabIdx = 0;
          const allParams = composeParams();
          const { billTypeEnum = '' } = allParams;
          if (billTypeEnum) {
            const tabIdx2 = BILL_TYPE_ENUM.findIndex(
              (itm) => itm === billTypeEnum,
            );
            tabIdx = tabIdx2 === -1 ? 0 : tabIdx2;
          } else if (result[2] && result[2].bottomBar) {
            tabIdx = 2;
          }

          onTabIdxChange(tabIdx);
          setDataSource(result);
          onTrack(
            `${pageName}_${TABARR[tabIdx]}_${result[tabIdx].billStatus}_曝光`,
          );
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

    const getBackData = () => {
      isLoading.current = true;
      getMyBillData({ pageNo: pageNo + 1 })
        .then(({ data = {} }) => {
          const {
            hisBillDetail = {},
            repayBillDetail = {},
            toRepayBillDetail = {},
          } = data;
          const result = [repayBillDetail, toRepayBillDetail, hisBillDetail];
          setDataSource(result);
          isLoading.current = false;
        })
        .catch((err) => {
          const { message } = err || {};
          Toast.info(message || '网络不给力，请稍后重试');
          isLoading.current = false;
        });
    };

    // 若在app dmlife环境下ios隐藏导航栏，android通过query参数titleBarHidden控制
    if (device.dmlife && device.ios) {
      adaptAPI.updateNavigationBar({
        navBarHidden: true,
        showWebFullScreen: true,
      });
    }

    getData();

    if (device.isInApp) adaptAPI.pageDidBecomeVisible(getBackData);
  }, []);

  useEffect(() => {
    if (!Object.keys(dataSourceNew).length) return;
    const { repayBillDetail = {}, toRepayBillDetail = {} } = dataSourceNew;
    const billDetail = activeTabIdx === 0 ? repayBillDetail : toRepayBillDetail;
    if (billDetail.goodsInfoList && billDetail.goodsInfoList.length) {
      const data = dataSource[activeTabIdx].goodsInfoList || [];
      const newGoodsInfoList = [...data, ...billDetail.goodsInfoList];
      dataSource[activeTabIdx] = {
        ...billDetail,
        goodsInfoList: newGoodsInfoList,
      };
      setDataSource(dataSource);
    } else {
      hasNextPage[activeTabIdx] = false;
      setHasNextPage(hasNextPage);
    }
  }, [dataSourceNew]);

  useEffect(() => {
    const getRefreshData = () => {
      const params = {
        pageNo: pageNo + 1,
        billTypeEnum: BILL_TYPE_ENUM[activeTabIdx] || '',
      };
      getMyBillData(params)
        .then(({ data = {} }) => {
          setDataSourceNew(data);
        })
        .catch((err) => {
          const { message } = err || {};
          Toast.info(message || '网络不给力，请稍后重试');
        })
        .finally(() => {
          isLoading.current = false;
        });
    };

    if (
      hasNextPage[activeTabIdx] &&
      isPull &&
      !isLoading.current &&
      scrollY > 0 &&
      activeTabIdx !== 2
    ) {
      const { scrollHeight, clientHeight } = document.body;
      if (scrollHeight - scrollY - clientHeight < 120) {
        isLoading.current = true;
        getRefreshData();
      }
    }
  }, [scrollY, isPull, hasNextPage, activeTabIdx]);

  const onTabClick = (idx) => {
    onTrack(`${pageName}_${TABARR[idx]}_点击`);
    onTrack(`${pageName}_${TABARR[idx]}_${dataSource[idx].billStatus}_曝光`);

    !isCardCollapsed && cardDispatch({});
    onTabIdxChange(idx);
  };

  const renderRepayAllBill = () => {
    const {
      visible = false,
      repayAmountDesc = 0,
      buttonInfo = {},
    } = billClearBottomBar;
    const { buttonDesc = '', url = '', disabled = false } = buttonInfo;

    // 除非 visible = true  否则都不显示
    if (visible !== true) return null;

    const handleOnClick = () => {
      if (disabled) return false;
      url && ShuheAPI.openUrl(url);
    };

    return (
      <div className="repay-all-bill">
        <div className="repay-all-bill-row">
          <div>
            <span className="repay-all-bill-amount">总计</span>
            <span
              className="repay-all-bill-number"
              dangerouslySetInnerHTML={{ __html: repayAmountDesc }}
            />
          </div>
          <div
            className="repay-all-bill-btn"
            onClick={debounce(handleOnClick, 1500)}
          >
            {buttonDesc}
          </div>
        </div>
      </div>
    );
  };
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
      onTrack(`${pageName}_确认还款_提前结清拦截弹窗_${title}_${name}_点击`);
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
    onTrack(`${pageName}_确认还款_提前结清拦截弹窗_${title}_曝光`);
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
          ShuheAPI.openUrl(jumpUrl.current);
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
            onDevelopTrack(`提前结清跳转Url-${urlToConfirm}`);
            Loading.hide();
            // 若有拦截弹窗提示，显示弹窗，保存跳转url参数
            if (confirmInfo) {
              jumpUrl.current = urlToConfirm;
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

  const onSettleClick = () => {
    if (needGrey || !allRepaymentUrl) return false;
    Loading.show('加载中');
    onTrack(`我的账单-全部结清按钮跳转链接-${allRepaymentUrl}`);

    urlToConfirmPage(allRepaymentUrl);
  };

  const renderMonthBillInfoList = () => {
    if (monthBillInfoList.length) {
      return (
        <div>
          <BillYearList
            pageName={`${pageName}_账单列表_`}
            dataSource={monthBillInfoList}
            maxYearNo={maxYearNo}
            minYearNo={minYearNo}
            yearNo={yearNo}
          />
          {showEntrance && (
            <div className="settle">
              <div className="settle-border" />
              <div className="settle-box">
                <span className="settle-box-left dcpBill-center-start">
                  <span>总计</span>
                  <span className="settle-box-left_num">{` ${remainTotalAmount}`}</span>
                </span>
                <button
                  type="button"
                  onClick={debounce(onSettleClick, 1500)}
                  className={`settle-box-btn ${needGrey ? 'gray' : ''}`}
                >
                  全部结清
                </button>
              </div>
            </div>
          )}
        </div>
      );
    } else {
      return getEmptyContent();
    }
  };

  const renderGoodsInfoList = () => {
    if (goodsInfoList.length) {
      return (
        <BillParticulars
          pageName={prefixPoint}
          billTotalDesc={billTotalNumberDesc}
          dataSource={getParticularsData(goodsInfoList)}
        />
      );
    } else {
      return getEmptyContent();
    }
  };

  return (
    <div
      className={prefixCls}
      style={{
        paddingBottom: `${Object.keys(bottomBar).length ? '120px' : '20px'}`,
      }}
    >
      {useMemo(
        () => (
          <TitleBar
            title="我的账单"
            pageName={prefixPoint}
            scrollYNow={scrollY}
          />
        ),
        [prefixPoint, scrollY],
      )}
      <div className={`${prefixCls}-tab dcpBill-center-around`}>
        {dataSource.map((itm, idx) => (
          <div
            key={`${itm.topTitle}-${idx}`}
            className={`${prefixCls}-tab-item dcpBill-center${
              activeTabIdx === idx ? ' active' : ''
            }`}
            onClick={() => onTabClick(idx)}
          >
            <span className="tab-item-title">{itm.topTitle || ''}</span>
            <span className="tab-item-line" />
          </div>
        ))}
      </div>

      <div className={`${prefixCls}-content`}>
        <BillCard
          dataSource={billGeneralCard}
          pageName={prefixPoint}
          cardDispatch={(name) => cardDispatch({ name, accountNo })}
          isCardCollapsed={isCardCollapsed}
        />

        <div
          className={`${prefixCls}-content-scroll ${
            billCleared ? 'dcpBill-margin-top-60' : 'dcpBill-margin-top-136'
          }${isCardCollapsed ? '' : ' dcpBill-filter-opacity'}`}
        >
          {activeTabIdx === 2
            ? renderMonthBillInfoList()
            : renderGoodsInfoList()}
          {renderRepayAllBill()}
        </div>
      </div>
      <BillRepay
        pageName={prefixPoint}
        dataSource={bottomBar}
        urlToConfirmPage={urlToConfirmPage}
      />
      <ModalSettle visible={isShowReason} {...modalConfig} />
      <ModalSettle visible={settleModalVisibal} {...settleModalInfo} />
    </div>
  );
}

const APP = () => {
  const [isGray, setIsGray] = useState(false);
  const [isLoadingPage, setIsLoadingPage] = useState(true);

  const getGrayConfig = () => {
    const getGrayConfigSuccess = (res) => {
      console.log('dcpBillModule_ui_version: ', res);
      const { data } = res;
      const { enableV2 = false } = data || {};
      setIsGray(enableV2);
    };

    const getGrayConfigFail = (err) => {
      console.log('dcpBillModule_ui_version: ', err);
    };

    const getGrayConfigFinal = () => {
      Loading.hide();
      setIsLoadingPage(false);
    };

    Loading.show();
    confplus
      .get('dcpBillModule_ui_version')
      .then(getGrayConfigSuccess, getGrayConfigFail)
      .finally(getGrayConfigFinal);
  };

  useEffect(() => {
    getGrayConfig();
  }, []);

  if (isLoadingPage) {
    console.log('isLoadingPage empty ele');
    return <div />;
  }

  // TODO: 替换上新dcpBill首页
  return isGray ? <MonthBill /> : <DcpBillHome />;
};

export default APP;
