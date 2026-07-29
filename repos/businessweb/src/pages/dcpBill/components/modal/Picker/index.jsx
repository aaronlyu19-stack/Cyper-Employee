import 'rmc-date-picker/assets/index.css';
import 'rmc-picker/assets/index.css';
import './style.less';

import PropTypes from 'prop-types';
import React, { useEffect, useState } from 'react';
import DatePicker from 'rmc-date-picker/lib/DatePicker';

import { withModal } from '../../../hoc';

const prefixCls = 'picker-modal';
function Picker({ visible, minDate, maxDate, initDate, onOk, onCancel }) {
  const [activeKey, setActiveKey] = useState(initDate);

  useEffect(() => setActiveKey(initDate), [initDate]);

  const onPickChange = (date) => setActiveKey(new Date(date).getFullYear());

  return (
    <div className={`${prefixCls}`}>
      <div className={`${prefixCls}-title dcpBill-center-between`}>
        <span onClick={onCancel}>取消</span>
        <span className="ok" onClick={() => onOk(activeKey)}>
          完成
        </span>
      </div>
      <div className="dcpBill-solid-line" />
      {visible && (
        <div className={`${prefixCls}-content`}>
          <DatePicker
            maxDate={new Date(maxDate)}
            minDate={new Date(minDate)}
            defaultDate={new Date(activeKey)}
            onDateChange={onPickChange}
            mode="year"
          />
        </div>
      )}
    </div>
  );
}

Picker.propTypes = {
  visible: PropTypes.bool,
  maxDate: PropTypes.string,
  minDate: PropTypes.string,
  initDate: PropTypes.string,
  onOk: PropTypes.func,
  onCancel: PropTypes.func,
};

export default withModal(Picker);
