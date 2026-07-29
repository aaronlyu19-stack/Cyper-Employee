import './style.less';

import PropTypes from 'prop-types';
import React, { useReducer } from 'react';

import { onTrack } from '../../dcpBillUtils';
import emptyIcon from '../img/empty.png';

const emptyDesc = '最近还没有用还享花买过东西哦～';

function cardCollapsedReducer(state, { name, accountNo }) {
  name &&
    onTrack(`${name}${state ? '展开' : '收起'}_点击`, {
      account_no: accountNo,
    });
  return !state;
}

function useBill({ prefixCls }) {
  const cardCollapsedArr = useReducer(cardCollapsedReducer, true);

  const getParticularsData = (listData) => {
    const result = listData.reduce((accumulator, currentValue = {}) => {
      const { occurDate = '' } = currentValue;
      if (occurDate in accumulator) {
        accumulator[occurDate].push(currentValue);
      } else {
        accumulator[occurDate] = [currentValue];
      }
      return accumulator;
    }, {});
    return result;
  };

  const getEmptyContent = () => (
    <div
      className={`bill-content-empty ${prefixCls}-content__empty dcpBill-center-vertically-column`}
    >
      <img src={emptyIcon} alt="" />
      <span>{emptyDesc}</span>
    </div>
  );

  return {
    cardCollapsedArr,
    getParticularsData,
    getEmptyContent,
  };
}

useBill.propTypes = {
  prefixCls: PropTypes.string,
};

export default useBill;
