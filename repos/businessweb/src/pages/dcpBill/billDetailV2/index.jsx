import './index.less';

import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useRef, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { setPageDidVisibleCallback, useTrack } from '@/utils';
import { composeParams } from '@/utils/composeParams';

import EarlySettleDialog from '../components/reapyDialog';
import { rightArrowIcon } from '../imgs';
import { getBillDetail, setMemory, submitRepayBill } from '../services';
import { TRACK_POINT } from '../trackPoint';
import { openUrlByEnv } from '../utils/openurlBaseEnv';
import { PopModal } from './components';

const BILL_STATUS_MAP = {
  CLEAR: 'CLEAR', // 结清
  UN_CLEAR: 'UN_CLEAR', // 未结清
  OVERDUE: 'OVERDUE', // 逾期
  PAYING: 'PAYING', // 还款中
};

const PAGE_NAME = '还享花订单详情页';

const DcpDetailV2 = () => {
  const prefixCls = 'dcpBillDetailV2';
  const track = useTrack(PAGE_NAME);

  const [billDetailData, setBillDetailData] = useState({});
  const [popModalVisible, setPopModalVisible] = useState(false);
  const [popModalData, setPopModalData] = useState([]);
  const popModalTitle = useRef('');
  const [earlyRepayData, setEarlyRepayData] = useState();

  const getBillDetailPageData = () => {
    const getBillDetailSuccess = (resp) => {
      const { data = {} } = resp || {};
      setBillDetailData(data);
    };

    const getBillDetailFail = (err) => {
      console.log(err);
    };

    const { billId = '', billNo = '', billType = '' } = composeParams();
    const params = {
      billId,
      billNo,
      billType,
    };

    Loading.show('加载中');
    getBillDetail(params)
      .then(getBillDetailSuccess, getBillDetailFail)
      .finally(Loading.hide);
  };

  const setNav = (title) => {
    document.title = title || '账单详情';
    adaptAPI.updateNavigationBar({
      navTitle: title || '账单详情',
      backHandler: () => {
        track({
          eventKey: TRACK_POINT.DCP_BILL_ORDER_DETAIL_NAV_BACK_CLICK.key,
          eventType: TRACK_POINT.DCP_BILL_ORDER_DETAIL_NAV_BACK_CLICK.type,
          behaviorName: TRACK_POINT.DCP_BILL_ORDER_DETAIL_NAV_BACK_CLICK.value,
        });

        ShuheAPI.popWindow();
      },
    });
  };

  const renderTopRepayInfoCard = () => {
    const topCardPrefixCls = `${prefixCls}-topCard`;

    const { topCardInfo = {}, tradeDetailInfo = {} } = billDetailData || {};
    const {
      billClearDesc = '',
      cardTitle = '',
      repayAmountDesc = '',
      repayTip = '',
      discountDesc = '',
    } = topCardInfo;

    const { tradeDetail = {} } = tradeDetailInfo || {};

    const {
      payTypeDesc: tradeName = '',
      transTime: tradeTime = '',
      transAmount = 0,
    } = tradeDetail || {};

    const handleDetailClick = () => {
      const { billId = '', billNo = '' } = composeParams();

      const jumpParams = {
        billId,
        billNo,
        title: tradeName,
        amt: transAmount,
        statusDesc: '支付成功',
        status: 'SUCCESS',
      };

      openUrlByEnv({
        params: jumpParams,
        mpaasUrl: 'huanbei://mPaaS/dcpBillRecordDetail',
        webUrl: 'dcp-bill-record-detail',
      });
    };

    return (
      <div className={topCardPrefixCls}>
        {cardTitle && (
          <div className={`${topCardPrefixCls}-title`}>{cardTitle}</div>
        )}
        {repayAmountDesc && (
          <div className={`${topCardPrefixCls}-value`}>{repayAmountDesc}</div>
        )}
        <div className={`${topCardPrefixCls}-descArea`}>
          {repayTip && (
            <div className={`${topCardPrefixCls}-descArea__repayTip`}>
              {repayTip}
            </div>
          )}
          {discountDesc && (
            <div className={`${topCardPrefixCls}-descArea__discountDesc`}>
              {discountDesc}
            </div>
          )}
          {billClearDesc && (
            <div className={`${topCardPrefixCls}-descArea__billClearDesc`}>
              {billClearDesc}
            </div>
          )}
        </div>
        {Boolean(tradeName) && (
          <div className={`${topCardPrefixCls}-topupInfo`}>
            <div className={`${topCardPrefixCls}-topupInfo__title`}>
              {tradeName}
            </div>
            {Boolean(tradeTime) && (
              <div className={`${topCardPrefixCls}-topupInfo__desc`}>
                {tradeTime}
              </div>
            )}
            <div
              className={`${topCardPrefixCls}-topupInfo__btn`}
              onClick={handleDetailClick}
            >
              订单详情
            </div>
          </div>
        )}
      </div>
    );
  };

  const renderContentListItm = (itm, idx, origin) => {
    const contentListItmCls = `${prefixCls}-contentList-itm`;
    const isLast = idx === origin.length - 1;
    const {
      currentStageDesc = '',
      repayStatus = '',
      repayAmountStr = '',
      overdue = false,
      overdueTag = '',
    } = itm || {};

    const stageStatus = overdue ? overdueTag : repayStatus;

    const overdueStatusStyl = overdue
      ? {
          color: '#E02020',
        }
      : {};

    const handleClickCellRight = (i) => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_ORDER_DETAIL_CHECK_STAGE_CLICK.key,
        eventType: TRACK_POINT.DCP_BILL_ORDER_DETAIL_CHECK_STAGE_CLICK.type,
        behaviorName: TRACK_POINT.DCP_BILL_ORDER_DETAIL_CHECK_STAGE_CLICK.value,
      });

      const { termDetailInfo = [], currentStageDesc: modalTitl = '' } = i || {};
      setPopModalData(termDetailInfo);
      setPopModalVisible(true);
      popModalTitle.current = modalTitl;
    };

    return (
      <div key={idx} className={contentListItmCls}>
        <div
          className={`${contentListItmCls}-cell`}
          style={isLast ? { borderBottom: 'none' } : {}}
        >
          <div className={`${contentListItmCls}-cell__left`}>
            <div className={`${contentListItmCls}-cell__left-desc`}>
              {currentStageDesc}
            </div>
          </div>
          <div
            className={`${contentListItmCls}-cell__right`}
            onClick={() => handleClickCellRight(itm)}
          >
            <div className={`${contentListItmCls}-cell__right-amountContainer`}>
              <div
                className={`${contentListItmCls}-cell__right-amountContainer__value`}
              >
                {repayAmountStr}
              </div>
              <div
                className={`${contentListItmCls}-cell__right-amountContainer__status`}
                style={overdueStatusStyl}
                dangerouslySetInnerHTML={{ __html: stageStatus }}
              />
            </div>
            <div className={`${contentListItmCls}-cell__right-arrowContainer`}>
              <img
                className={`${contentListItmCls}-cell__right-arrowImg`}
                src={rightArrowIcon}
              />
            </div>
          </div>
        </div>
      </div>
    );
  };

  const renderContentList = () => {
    const contentListCls = `${prefixCls}-contentList`;

    const { termList = [] } = billDetailData || {};

    return (
      <div className={contentListCls}>{termList.map(renderContentListItm)}</div>
    );
  };

  const renderBottomArea = () => {
    const bottomAreaCls = `${prefixCls}-bottomArea`;

    const { termList: list = [] } = billDetailData || {};

    const hasOverdueBill = list.some(
      (item) => item.repayStatusCode === BILL_STATUS_MAP.OVERDUE,
    );

    const isCleared = list.every(
      (item) => item.repayStatusCode === BILL_STATUS_MAP.CLEAR,
    );

    const isRepaying = list.some(
      (item) => item.repayStatusCode === BILL_STATUS_MAP.PAYING,
    );

    const handleSubmitClick = () => {
      track({
        eventKey: TRACK_POINT.DCP_BILL_ORDER_DETAIL_REPAYMENT_BUTTON_CLICK.key,
        eventType:
          TRACK_POINT.DCP_BILL_ORDER_DETAIL_REPAYMENT_BUTTON_CLICK.type,
        behaviorName:
          TRACK_POINT.DCP_BILL_ORDER_DETAIL_REPAYMENT_BUTTON_CLICK.value,
      });

      if (isRepaying) {
        Toast.info('您的订单还款处理中，请勿重复发起还款', '', 1000);
        return;
      }

      const earlyRepaySubmitSuccess = (resp) => {
        const { data = {} } = resp || {};
        if (data?.showDialog) {
          setEarlyRepayData({
            data,
            productType: billParams?.productType,
          });
          return false;
        }
        const setMemoSuccess = (res) => {
          const { data: memoData = {} } = res || {};
          const { key = '' } = memoData || {};

          let jumpUrlToConfirmPage = `${window.origin}/businessweb/repayment-confirm?confirmKey=${key}`;

          if (device.mpaas) {
            jumpUrlToConfirmPage = `huanbei://mPaaS/repaymentConfirm?confirmKey=${key}`;
          }

          // 还享花类型的账单by订单还款入口目前仅此一个
          // 当还享花是by订单还款时，还款确认页调用hbloandeal/repay/repayTrial
          // 传订单号给服务端标识该次是还享花by订单还款进行试算
          const jumpParams = {
            isDCPBillByOrderRepay: true,
            billNo: composeParams().billNo,
          };

          // console.log(
          //   'jumpUrlToConfirmPage 2: ',
          //   jumpUrlToConfirmPage,
          //   jumpParams,
          // );

          if (device.isInApp) {
            ShuheAPI.openUrl(jumpUrlToConfirmPage, jumpParams, {
              beginFlow: true,
            });
          } else {
            const jumpUrlInMiniProgramWebview = `${jumpUrlToConfirmPage}&isDCPBillByOrderRepay=true&billNo=${jumpParams.billNo}`;

            // console.log(
            //   'jumpUrlInMiniProgramWebview: ',
            //   jumpUrlInMiniProgramWebview,
            // );

            ShuheAPI.openUrl(
              jumpUrlInMiniProgramWebview,
              {},
              {
                beginFlow: true,
              },
            );
          }
        };

        const setMemoFail = (err) => {
          Toast.info(err?.message || '系统异常，请稍后再试', '', 1000);
        };

        const _data = {
          ...data,
        };
        // console.log('_data: ', _data, data);
        const saveData = JSON.stringify(_data);
        setMemory({
          key: saveData,
        }).then(setMemoSuccess, setMemoFail);
      };

      const earlyRepaySubmitFail = (err) => {
        Toast.info(err?.message || '系统繁忙，请重试', '', 1000);
      };

      const { billNo = '' } = composeParams();

      // 账单详情页面中提交还款只需要传账单号
      const billParams = {
        productType: 'ENJOY_PAY',
        displayReserve: false,
        repaymentType: 'RECENT_DAY',
        billByOrderBoList: [
          {
            orderNo: billNo,
          },
        ],
      };

      // console.log('billParams: ', billParams);

      Loading.show();
      submitRepayBill(billParams)
        .then(earlyRepaySubmitSuccess, earlyRepaySubmitFail)
        .finally(Loading.hide);
    };

    // 还款中或者已全部结清则不展示底部还款按钮
    if (isCleared) {
      return null;
    }

    if (hasOverdueBill) {
      return (
        <div className={bottomAreaCls}>
          <div className={`${bottomAreaCls}-btnBox`}>
            <div
              className={`${bottomAreaCls}-btnBox__btn`}
              onClick={handleSubmitClick}
            >
              立即还款
            </div>
          </div>
        </div>
      );
    } else {
      return (
        <div className={bottomAreaCls}>
          <div className={`${bottomAreaCls}-btnBox`}>
            <div
              className={`${bottomAreaCls}-btnBox__btn`}
              onClick={handleSubmitClick}
            >
              提前还款
            </div>
          </div>
        </div>
      );
    }
  };

  useEffect(() => {
    track({
      eventKey: TRACK_POINT.DCP_BILL_ORDER_DETAIL_PAGE_EXPLOSURE.key,
      eventType: TRACK_POINT.DCP_BILL_ORDER_DETAIL_PAGE_EXPLOSURE.type,
      behaviorName: TRACK_POINT.DCP_BILL_ORDER_DETAIL_PAGE_EXPLOSURE.value,
    });

    setNav();

    setPageDidVisibleCallback(getBillDetailPageData);

    getBillDetailPageData();
  }, []);

  return (
    <div className={prefixCls}>
      {renderTopRepayInfoCard()}
      {renderContentList()}
      {renderBottomArea()}
      <div className={`${prefixCls}-safeArea`} />
      <PopModal
        visible={popModalVisible}
        popup
        dataSource={popModalData}
        title={popModalTitle.current}
        onCancel={() => {
          setPopModalVisible(false);
          setPopModalData([]);
        }}
      />
      <EarlySettleDialog
        earlyRepayData={earlyRepayData}
        setEarlyRepayData={setEarlyRepayData}
      />
    </div>
  );
};

export default DcpDetailV2;
