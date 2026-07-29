import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

import { ListItemSingle } from '../../components';
import { withModal } from '../../hoc';
import cancelIcon from '../img/cancel.png';

const prefixCls = 'detail-picker';

function DetailPicker({ dataSource, onCancel }) {
  const {
    titleRichText,
    statusRichText,
    repayAmountStr,
    isShowRebatedAmtDesc,
    upperPartInfo = [],
    lowerPartInfo = [],
  } = dataSource;
  return (
    <div className={prefixCls}>
      <div className={`${prefixCls}-title dcpBill-center-vertically`}>
        <div className="close dcpBill-center-vertically" onClick={onCancel}>
          <img src={cancelIcon} alt="" />
        </div>
        <span
          className="title"
          dangerouslySetInnerHTML={{ __html: titleRichText }}
        />
      </div>
      {isShowRebatedAmtDesc && (
        <div className="banner-box">
          <div className="hidden-text-left" />
          <div className="scorll-banner">{isShowRebatedAmtDesc}</div>
          <div className="hidden-text-right" />
        </div>
      )}
      <div className={`${prefixCls}-content dcpBill-center`}>
        <div className="info dcpBill-center">
          <div
            className="name"
            dangerouslySetInnerHTML={{ __html: statusRichText }}
          />
          <div className="value">{repayAmountStr}</div>
        </div>
        <div className={`${prefixCls}-content-list`}>
          {upperPartInfo.map((itm, idx) => (
            <ListItemSingle
              key={`${itm.itemCaption}-${idx}`}
              cls={`${prefixCls}-content-list-itm`}
              name={itm.itemCaption}
              value={itm.itemContent}
            />
          ))}
          {upperPartInfo.length ? <div className="dcpBill-solid-line" /> : null}
          {lowerPartInfo.map((itm, idx) => (
            <ListItemSingle
              key={`${itm.itemCaption}-${idx}`}
              cls={`${prefixCls}-content-list-itm`}
              name={itm.itemCaption}
              value={itm.itemContent}
            />
          ))}
        </div>
      </div>
    </div>
  );
}

DetailPicker.propTypes = {
  dataSource: PropTypes.shape(),
  onCancel: PropTypes.func,
};

DetailPicker.defaultTypes = {
  dataSource: {},
  onCancel: () => {},
};

export default withModal(DetailPicker);
