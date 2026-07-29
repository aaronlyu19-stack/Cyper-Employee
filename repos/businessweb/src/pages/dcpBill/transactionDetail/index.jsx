/* eslint-disable no-confusing-arrow */
// /* global pageName, dataSource */
import './style.less';

import ShuheAPI from '@shuhejs/shuheapi';
import { device } from '@shuhejs/device';
import { setStyle } from '@shuhejs/utils';
import React, { useEffect } from 'react';

import adaptAPI from '@/lib/adaptAPI';

import { ListItemPro, ListItemSingle } from '../components';
import { onDevelopTrack, onTrack } from '../dcpBillUtils';

const prefixCls = 'transaction-detail';
const pageName = '还享花-交易详情页';

function DcpTransactionDetail() {
  const dataSourceStr = localStorage.getItem(
    'dcpBill_transactionDetail_dataSource',
  );
  const dataSource = dataSourceStr && JSON.parse(dataSourceStr);
  const {
    payTypeDesc = '',
    transAmountDesc = '',
    goodsOrderDescribeItemList = [],
  } = dataSource || {};

  // 页面主动设置body颜色，避免写在全局less中影响dcp、repayment模块
  setStyle(document.body, { backgroundColor: '#f6f6f6' });

  if (device.mpaas) {
    onDevelopTrack(
      `新DCP账单交易详情页(mpaas)-useEffect执行-用户系统：${
        device.ios ? 'ios' : 'android'
      }-device: ${JSON.stringify(device)}`,
    );
  } else {
    onDevelopTrack(
      `新DCP账单交易详情页(非mpaas)-useEffect执行-用户系统：${
        device.ios ? 'ios' : 'android'
      }-device: ${JSON.stringify(device)}`,
    );
    document.title = '交易详情';
  }

  useEffect(() => {
    onTrack(`${pageName}_曝光`);

    adaptAPI.updateNavigationBar({
      navTitle: '交易详情',
      backHandler: () => {
        onTrack(`${pageName}_退回_点击`);
        ShuheAPI.popWindow();
      },
    });
  }, []);

  const getGoodsRender = (itemData) => {
    switch (itemData.itemCaption) {
      case '商品订单':
        if (device.weWebview || device.taroIframe) {
          // 嵌入到小程序中时，隐藏”商品订单“
          return null;
        }
        return (
          <ListItemPro
            key={itemData.itemCaption}
            name={itemData.itemCaption}
            value='<span style="color: #FF673F">查看订单详情</span>'
            cls={`${prefixCls}-list-pro-itm`}
            onListClick={() => {
              onTrack(`${pageName}_订单详情_点击`);
              itemData.itemContent && ShuheAPI.openUrl(itemData.itemContent);
            }}
          />
        );
      case '立减金额':
        return (
          <ListItemSingle
            dashedLine
            key={itemData.itemCaption}
            name={itemData.itemCaption}
            value={`<span style="color: #FF673F">${itemData.itemContent}</span>`}
            cls={`${prefixCls}-list-itm`}
          />
        );
      default:
        return (
          <ListItemSingle
            dashedLine
            key={itemData.itemCaption}
            name={itemData.itemCaption}
            value={itemData.itemContent}
            cls={`${prefixCls}-list-itm`}
          />
        );
    }
  };

  return (
    <div className={prefixCls}>
      <div className={`${prefixCls}-info dcpBill-center`}>
        <div className={`${prefixCls}-info__supplier`}>{payTypeDesc}</div>
        <div className={`${prefixCls}-info__mount number`}>
          {transAmountDesc}
        </div>
      </div>
      <div className={`${prefixCls}-list`}>
        {goodsOrderDescribeItemList.map((itm) => getGoodsRender(itm))}
      </div>
    </div>
  );
}

export default DcpTransactionDetail;
