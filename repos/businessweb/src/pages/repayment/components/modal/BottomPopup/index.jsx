import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

import { withModal } from '../../../hoc';
import close from './images/close.png';

const prefixCls = 'bottom-popup';

function BottomPopup({ title = '', content = [], onClick }) {
  return (
    <div className={`${prefixCls}`}>
      <div className={`${prefixCls}-header`}>
        <img
          alt=""
          src={close}
          className={`${prefixCls}-header_close`}
          onClick={onClick}
        />
        <span>{title}</span>
      </div>
      <div className={`${prefixCls}-content`}>
        {content.map((itm, index) => (
          <React.Fragment key={index}>
            {index === content.length - 1 && (
              <div className={`${prefixCls}-content_crossline`} />
            )}
            <div
              className={`${prefixCls}-content_itm ${
                index === content.length - 1 ? 'last-bottom' : ''
              }`}
            >
              <span className={`${prefixCls}-content_itm__label`}>
                {itm.key}
              </span>
              <span className={`${prefixCls}-content_itm__value`}>
                {itm.value}
              </span>
            </div>
          </React.Fragment>
        ))}
      </div>
    </div>
  );
}

BottomPopup.propTypes = {
  content: PropTypes.arrayOf(PropTypes.object),
  title: PropTypes.string,
  onClick: PropTypes.func,
};

export default withModal(BottomPopup);
