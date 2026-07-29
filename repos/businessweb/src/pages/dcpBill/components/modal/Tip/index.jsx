import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

import { withModal } from '../../../hoc';

const prefixCls = 'dcpBill-tip-modal';
/*
 * 头部提示, 描述， 底部按钮
 */
function Tip({ bg = '', header = '', content = '', buttons = [] }) {
  return (
    <div className={`${prefixCls}`}>
      <div
        className={`${prefixCls}-main dcpBill-center`}
        style={{ backgroundImage: `url(${bg})` }}
      >
        <div className={`${prefixCls}-main_header`}>{header}</div>
        <div className={`${prefixCls}-main_content dcpBill-center`}>
          <div dangerouslySetInnerHTML={{ __html: content }} />
        </div>
        <div className={`${prefixCls}-main_button`}>
          {buttons.map((item, idx) => (
            <div
              className={`button dcpBill-flex-center ${item.type}-button button_${buttons.length}`}
              style={item.style || {}}
              key={`${item.name}-${idx}`}
              onClick={item.onClick}
            >
              {item.name}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

Tip.propTypes = {
  bg: PropTypes.string,
  header: PropTypes.string,
  content: PropTypes.string,
  buttons: PropTypes.arrayOf(PropTypes.object),
};

export default withModal(Tip);
