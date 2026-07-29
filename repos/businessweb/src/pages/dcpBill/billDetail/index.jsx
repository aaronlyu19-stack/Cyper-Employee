import './style.less';

import { Loading } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { setStyle } from '@shuhejs/utils';
import React, { useEffect, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import confplus from '@/services/confplus';
import { composeParams } from '@/utils/composeParams';

import DcpDetailV2 from '../billDetailV2';
import { ListItemPro, ModalTip } from '../components';
import { onDevelopTrack, onTrack } from '../dcpBillUtils';
import { getBillDetail } from '../services';
import DetailPicker from './DetailPicker';
import cashbackBg from './img/cashbackBg.png';
import mark from './img/mark.png';
import topBg from './img/topBg.png';

const prefixCls = 'bill-detail';
const pageName = '还享花-账单详情页';

function DcpDetail() {
  const [dataSource, setDataSource] = useState({});
  const [pickerDataSource, setPickerDataSource] = useState({});
  const [pickerVisible, setPickerVisible] = useState(false);
  const [tipVisible, setTipVisible] = useState(false);
  const [repayStatus, setRepayStatus] = useState('已还清');

  const {
    title,
    refundTips,
    topCardInfo = {},
    termList = [],
    tradeDetailInfo = {},
    repayDiscountInfo = {},
  } = dataSource;
  const {
    subTitle,
    amount,
    backgroundImageUrl = cashbackBg,
    tipsTitle,
    text,
  } = repayDiscountInfo;
  const {
    tradeTitle,
    payTypeDesc,
    payDate,
    tradeDetail = {},
    tradeFullMinus,
  } = tradeDetailInfo;

  const tipConfig = {
    bg: topBg,
    header: tipsTitle,
    content: text,
    buttons: [
      {
        name: '我知道了',
        type: 'primary',
        onClick: () => setTipVisible(false),
      },
    ],
  };

  // 页面主动设置body颜色，避免写在全局less中影响dcp、repayment模块
  setStyle(document.body, { backgroundColor: '#f6f6f6' });

  useEffect(() => {
    if (device.mpaas) {
      onDevelopTrack(
        `新DCP账单详情页(mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    } else {
      onDevelopTrack(
        `新DCP账单详情页(非mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
      document.title = '账单详情';
    }

    const allParams = composeParams();
    const { billId = '', billNo = '', billType = '' } = allParams;

    onTrack(`${pageName}_曝光`, { account_no: billNo });
    Loading.show('加载中');
    getBillDetail({ billId, billNo, billType })
      .then(({ data = {} }) => {
        setDataSource(data);
      })
      .finally(() => {
        Loading.hide();
      });
  }, []);

  useEffect(() => {
    // billClearResultCode 表示 当前这笔账单是否已还清
    // BILL_UNCLEAR 未还清
    // BILL_CLEAR 已还清
    const { billClearResultCode = '' } = topCardInfo;
    const rightBarItem = {
      label: '去还款',
      callback: () => {
        let url = `${window.location?.origin}${window.head?.CONTEXT_PATH}dcpBill?titleBarHidden=1&billTypeEnum=HISTORY`;
        if (device.mpaas) {
          url = 'huanbei://mPaaS/dcpBill?titleBarHidden=1&billTypeEnum=HISTORY';
        }
        ShuheAPI.openUrl(url);
      },
    };

    adaptAPI.updateNavigationBar({
      navTitle: title || '账单详情',
      backHandler: () => {
        onTrack(`${pageName}_退回_点击`);
        ShuheAPI.popWindow();
      },
      ...(billClearResultCode === 'BILL_UNCLEAR' ? { rightBarItem } : {}),
    });
  }, [topCardInfo]);

  const getCardInfo = () => {
    const {
      cardTitle,
      repayAmountDesc,
      repayTip,
      status = '',
      billClearDesc = '',
      discountDesc = '',
    } = topCardInfo;

    return (
      <div className={`${prefixCls}-card__info`}>
        {billClearDesc ? (
          <div className="clear">{billClearDesc}</div>
        ) : (
          <div>
            <span className="top">{cardTitle}</span>
            <div className="cent dcpBill-center-start">
              <span className="number">{repayAmountDesc}</span>
              <span
                className={`tag${status ? '' : ' dcpBill-display-none'}`}
                dangerouslySetInnerHTML={{ __html: status }}
              />
            </div>
          </div>
        )}
        <span className="btm">
          {repayTip}
          <span>{discountDesc}</span>
        </span>
      </div>
    );
  };

  const onTradeClick = () => {
    onTrack(`${pageName}_交易详情_点击`);
    let url = `${window.location?.origin}${window.head?.CONTEXT_PATH}dcpBill-transactionDetail`;
    if (device.mpaas) {
      url = 'huanbei://mPaaS/dcpBillTransactionDetail';
    }
    // 透传数据给transactionDetail页面
    localStorage.setItem(
      'dcpBill_transactionDetail_dataSource',
      JSON.stringify(tradeDetail || {}),
    );

    ShuheAPI.openUrl(url);
  };

  return (
    <div
      className={`${prefixCls} ${
        Object.keys(dataSource).length ? '' : ' dcpBill-display-none'
      }`}
    >
      <div className={`${prefixCls}-card`}>
        {getCardInfo()}
        <div className={`${prefixCls}-card__explain`}>
          <ListItemPro
            name={`<span style="font-size: 15px;font-weight: normal">${tradeTitle}</span>`}
            value={`<span style="font-size: 15px;font-weight: normal">${
              tradeFullMinus
                ? '<span class="trade-full-minus">满减优惠</span>'
                : ''
            }${payTypeDesc}${payDate}</span>`}
            onListClick={onTradeClick}
          />
        </div>
      </div>

      {refundTips && (
        <div className={`${prefixCls}-tip dcpBill-center-start`}>
          {refundTips}
        </div>
      )}
      <div className={`${prefixCls}-list`}>
        {termList.map((itm, idx) => (
          <ListItemPro
            key={`${itm.termId}-${idx}`}
            name={`${itm.currentStageDesc}<span style="color: #9A9DA0; font-weight: normal">${itm.totalStageDesc}</span>`}
            value={itm.repayAmountStr}
            desc={itm.repayStatus}
            onListClick={() => {
              onTrack(`${pageName}_分期明细_点击`, { account_no: itm.termId });
              setRepayStatus(itm.repayStatus);
              setPickerDataSource({
                ...itm.termDetailInfo,
                isShowRebatedAmtDesc: itm.isShowRebatedAmtDesc,
              });
              setPickerVisible(true);
            }}
          />
        ))}
      </div>

      {Object.keys(repayDiscountInfo).length ? (
        <div
          className={`${prefixCls}-cashback`}
          style={{
            background: `url(${backgroundImageUrl}) center/100% no-repeat`,
          }}
        >
          <div className="top dcpBill-center-between">
            <div className="top-left dcpBill-center-vertically">
              <span className="name">{repayDiscountInfo.title}</span>
              <img src={mark} alt="" onClick={() => setTipVisible(true)} />
            </div>
            <span className="top-right">{amount}</span>
          </div>
          <div className="btm">{subTitle}</div>
        </div>
      ) : null}

      <DetailPicker
        visible={pickerVisible}
        dataSource={pickerDataSource}
        repayStatus={repayStatus}
        popup
        onCancel={() => {
          setPickerDataSource({});
          setPickerVisible(false);
        }}
      />
      <ModalTip visible={tipVisible} {...tipConfig} />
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
  return isGray ? <DcpDetailV2 /> : <DcpDetail />;
};

export default APP;
