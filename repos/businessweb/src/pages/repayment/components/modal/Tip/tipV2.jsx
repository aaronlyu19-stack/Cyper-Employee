import './tipV2.less';

import PropTypes from 'prop-types';
import React from 'react';

import { withModal } from '../../../hoc';

const prefixCls = 'tip2-modal';

function TipV2({ content = '', buttons = [] }) {
  return (
    <div className={`${prefixCls}`}>
      <div className={`${prefixCls}-content`}>
        <div dangerouslySetInnerHTML={{ __html: content }} />
      </div>
      <div className={`${prefixCls}-button`}>
        {buttons.map((item) => (
          <div
            className={`button ${item.type || 'default'}-button button_${
              buttons.length
            }`}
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

TipV2.propTypes = {
  content: PropTypes.string,
  buttons: PropTypes.arrayOf(PropTypes.object),
};

export default withModal(TipV2);
