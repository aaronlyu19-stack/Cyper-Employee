import './style.less';

import PropTypes from 'prop-types';
import React, { useEffect, useState } from 'react';

import downArrowIcon from '../../img/downArrow.png';
import loveImg from '../../img/love.png';
import ListItemSingle from '../../listitem/Single';

const prefixCls = 'bill-card';

function Card({ pageName, dataSource, cardDispatch, isCardCollapsed }) {
  const [iconStatus, setIconStatus] = useState('collapsed');
  const {
    cardTitle,
    haveBill = true,
    billClearTitle,
    billCleared = true,
    billClearDesc,
    repayDateDesc,
    repayAmountDesc,
    billAmountExtItemRichText,
    billAmountDetailInfo = {},
    payingTag = '',
  } = dataSource;
  const { brightInfo = [], darkInfo = [] } = billAmountDetailInfo;

  useEffect(() => {
    setIconStatus(isCardCollapsed ? 'collapsed' : 'expanded');
  }, [isCardCollapsed]);

  const getEmptyBillInfo = () => (
    <div
      className={`${prefixCls}-${
        billClearTitle ? 'clear' : 'empty'
      } dcpBill-center-between`}
    >
      <div>
        <div className="main">{billClearTitle}</div>
        <div
          className="desc"
          dangerouslySetInnerHTML={{ __html: billClearDesc }}
        />
      </div>
      <img
        className={`${haveBill ? '' : 'dcpBill-display-none'}`}
        src={loveImg}
        alt=""
      />
    </div>
  );

  const getBillInfo = () => (
    <div>
      <div className={`${prefixCls}-desc dcpBill-center-between`}>
        <div className="left" dangerouslySetInnerHTML={{ __html: cardTitle }} />
        <div
          className="right"
          dangerouslySetInnerHTML={{
            __html: repayDateDesc || billAmountExtItemRichText,
          }}
        />
      </div>
      <div className={`${prefixCls}-main`}>
        <div
          className={`${prefixCls}-main-amount number`}
          dangerouslySetInnerHTML={{ __html: repayAmountDesc }}
        />
        {payingTag && (
          <div
            className={`${prefixCls}-main-tag number`}
            dangerouslySetInnerHTML={{ __html: payingTag }}
          />
        )}
      </div>
    </div>
  );

  const getBillCollapsed = () => (
    <div
      className={`${prefixCls}-info${haveBill ? '' : ' dcpBill-display-none'}${
        isCardCollapsed ? '' : ' expanded-list'
      }`}
    >
      {
        <div className={`${prefixCls}-info-list ${iconStatus}`}>
          {darkInfo.map((itm, idx) => (
            <ListItemSingle
              name={itm.itemCaption}
              value={itm.itemContent}
              key={`${itm.itemCaption}-${idx}`}
            />
          ))}
          <div className="dashed-line" />
          {brightInfo.map((itm, idx) => (
            <ListItemSingle
              name={itm.itemCaption}
              value={itm.itemContent}
              key={`${itm.itemCaption}-${idx}`}
            />
          ))}
        </div>
      }
      <div
        className={`${prefixCls}-info-collapsed`}
        onClick={() => cardDispatch(pageName)}
      >
        <img
          src={downArrowIcon}
          alt=""
          className={`${prefixCls}-icon ${iconStatus}`}
        />
      </div>
    </div>
  );

  if (!Object.keys(dataSource).length) return null;

  return (
    <div className={`${prefixCls}${billCleared ? ' padding-72' : ''}`}>
      {billCleared ? getEmptyBillInfo() : getBillInfo()}
      {getBillCollapsed()}
    </div>
  );
}

Card.propTypes = {
  pageName: PropTypes.string,
  dataSource: PropTypes.shape(),
  cardDispatch: PropTypes.func,
  isCardCollapsed: PropTypes.bool,
};

Card.defaultProps = {
  pageName: '',
  dataSource: {},
  cardDispatch: () => {},
  isCardCollapsed: true,
};

export default Card;
