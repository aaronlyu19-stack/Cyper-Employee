import './style.less';

import PropTypes from 'prop-types';
import React from 'react';

function Single({ name, value, cls = '', dashedLine, solidLine }) {
  return (
    <div
      className={`list-item-single dcpBill-center-between ${cls}${
        solidLine ? ' dcpBill-solid-line' : ''
      }${dashedLine ? ' custom-dashed-line' : ''}`}
    >
      <div
        className="list-item name"
        dangerouslySetInnerHTML={{ __html: name }}
      />
      <div
        className="list-item value number"
        dangerouslySetInnerHTML={{ __html: value }}
      />
    </div>
  );
}

Single.propTypes = {
  name: PropTypes.string,
  value: PropTypes.string,
  cls: PropTypes.string,
  dashedLine: PropTypes.bool,
  solidLine: PropTypes.bool,
};

Single.defaultTypes = {
  name: '',
  value: '',
  cls: '',
  dashedLine: false,
  solidLine: false,
};

export default Single;
