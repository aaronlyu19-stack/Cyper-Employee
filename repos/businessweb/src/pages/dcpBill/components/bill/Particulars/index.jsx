import './style.less';

import ShuheAPI from '@shuhejs/shuheapi';
import { device } from '@shuhejs/device';
import PropTypes from 'prop-types';
import React from 'react';

import { onTrack } from '../../../dcpBillUtils';
import ListItemPro from '../../listitem/Pro';

function Particulars({ pageName, billTotalDesc, dataSource }) {
  const prefixCls = 'bill-particulars';

  const getParticularsItem = (itm = {}, idx) => {
    const {
      billId = '',
      billNo = '',
      reFund = '',
      billType = '',
      goodsDesc,
      goodsAmountDesc,
      display,
      stage = 0,
      totalStage = 1,
    } = itm;
    const data = {
      name: goodsDesc,
      tag: reFund,
      value: goodsAmountDesc,
      isDisplay: display,
      percent: (stage / totalStage) * 100,
      onListClick: () => {
        onTrack(`${pageName}查看账单记录_点击`, { account_no: billNo });
        let url = `${window?.location?.origin}${window?.head?.CONTEXT_PATH}dcpBill-detail?billId=${billId}&billNo=${billNo}&billType=${billType}`;
        if (device.mpaas) {
          url = `huanbei://mPaaS/dcpBillDetail?billId=${billId}&billNo=${billNo}&billType=${billType}`;
        }
        ShuheAPI.openUrl(url);
      },
    };

    return <ListItemPro key={`${billId}-${idx}`} {...data} />;
  };

  return (
    <div className={`${prefixCls}`}>
      <div className={`${prefixCls}-title`}>{billTotalDesc}</div>
      {Object.keys(dataSource).map((itm, index) => (
        <div className={`${prefixCls}-list`} key={`${itm}-${index}`}>
          <div className={`${prefixCls}-list-title`}>{itm}</div>
          <div>
            {dataSource[itm].map((itm2, idx) => getParticularsItem(itm2, idx))}
          </div>
        </div>
      ))}
    </div>
  );
}

Particulars.propTypes = {
  pageName: PropTypes.string,
  billTotalDesc: PropTypes.string,
  dataSource: PropTypes.shape(),
};

export default Particulars;
