import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

import { withModal } from '../../../hoc';
import { closePopup } from '../../../img';

const prefixCls = 'bottom-popup-V2';

function BottomPopupV2({ title = '', onClick, children }) {
  return (
    <div className={`${prefixCls}`}>
      <div className={`${prefixCls}-header`}>
        <div className={`${prefixCls}-header__closeBox`} onClick={onClick}>
          <img
            alt=""
            src={closePopup}
            className={`${prefixCls}-header__closeBox__closeImg`}
          />
        </div>
        <span>{title}</span>
      </div>
      <div className={`${prefixCls}-content`}>{children}</div>
    </div>
  );
}

BottomPopupV2.propTypes = {
  title: PropTypes.string,
  onClick: PropTypes.func,
};

export default withModal(BottomPopupV2);
