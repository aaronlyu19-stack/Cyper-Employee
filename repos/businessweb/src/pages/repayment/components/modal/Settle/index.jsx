import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

import { withModal } from '../../../hoc';

const prefixCls = 'settle-modal';

function Settle({ title, content = '', desc, buttons = [], bgUrl }) {
  return (
    <div className={`${prefixCls}`}>
      {bgUrl && (
        <div className={`${prefixCls}-header`}>
          <img src={bgUrl} alt="" />
        </div>
      )}
      {title && (
        <div className={`${prefixCls}-title`}>
          <div dangerouslySetInnerHTML={{ __html: title }} />
        </div>
      )}
      {content && (
        <div className={`${prefixCls}-content`}>
          <div dangerouslySetInnerHTML={{ __html: content }} />
        </div>
      )}
      {desc && (
        <div className={`${prefixCls}-desc`}>
          <div dangerouslySetInnerHTML={{ __html: desc }} />
        </div>
      )}
      <div className={`${prefixCls}-button`}>
        {buttons.map((item, idx) => (
          <div
            className={`button ${
              idx === buttons.length - 1 ? 'primary' : 'default'
            }-button button_${buttons.length}`}
            key={item.name}
            onClick={item.onClick}
          >
            {item.name}
          </div>
        ))}
      </div>
    </div>
  );
}

Settle.propTypes = {
  title: PropTypes.string,
  content: PropTypes.string,
  desc: PropTypes.string,
  bgUrl: PropTypes.string,
  buttons: PropTypes.arrayOf(PropTypes.object),
};

export default withModal(Settle);
