import './style.less';

import ShuheAPI from '@shuhejs/shuheapi';
import PropTypes from 'prop-types';
import React from 'react';

import { debounce } from '@/utils/repaymentUtils';

import rightArrowIcon from '../../img/rightArrow.png';

const prefixCls = 'list-item-pro';
function Pro({
  name,
  tag,
  value,
  desc,
  url,
  isDisplay,
  onListClick,
  percent,
  cls = '',
}) {
  const transformDataOne = {
    transform: `rotate(${percent * 3.6}deg)`,
  };

  const transformDataTwo = {
    transform: 'rotate(0)',
    backgroundColor: '#269DFF',
    clipPath: `inset(0 0 0 ${6 / 3.75}vw)`,
  };

  const rightCircle = percent <= 50 ? transformDataOne : transformDataTwo;

  const onListItmClick = () => {
    url ? ShuheAPI.openUrl(url) : onListClick();
  };

  return (
    <div
      className={`${prefixCls} number ${cls}`}
      onClick={debounce(onListItmClick, 1500)}
    >
      <div className={`${prefixCls}-left dcpBill-center-start`}>
        <div
          className={`${prefixCls}-left__circle${
            isDisplay ? '' : ' dcpBill-display-none'
          }`}
        >
          <div
            className="circle-left"
            style={{
              transform: `${
                percent > 50 ? `rotate(${(percent - 50) * 3.6}deg)` : ''
              }`,
            }}
          />
          <div className="circle-right" style={rightCircle} />
        </div>
        <div
          className={`${prefixCls}-left__name`}
          dangerouslySetInnerHTML={{ __html: name }}
        />
        {tag && (
          <div
            className={`${prefixCls}-left__tag`}
            dangerouslySetInnerHTML={{ __html: tag }}
          />
        )}
      </div>
      <div className={`${prefixCls}-right`}>
        <div className={`${prefixCls}-right__detail`}>
          <span className="value" dangerouslySetInnerHTML={{ __html: value }} />
          <div
            className={`desc${desc ? '' : ' dcpBill-display-none'}`}
            dangerouslySetInnerHTML={{ __html: desc }}
          />
        </div>
        <img src={rightArrowIcon} alt="" />
      </div>
    </div>
  );
}

Pro.propTypes = {
  name: PropTypes.string,
  tag: PropTypes.string,
  value: PropTypes.string,
  desc: PropTypes.string,
  url: PropTypes.string,
  percent: PropTypes.number,
  isDisplay: PropTypes.bool,
  onListClick: PropTypes.func,
  cls: PropTypes.string,
};

Pro.defaultProps = {
  name: '',
  tag: '',
  value: '',
  desc: '',
  url: '',
  percent: 0,
  isShowIcon: false,
  cls: '',
  onListClick: () => {},
};

export default Pro;
