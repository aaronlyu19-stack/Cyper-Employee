import './style.less';

import PropTypes from 'prop-types';
import React, { useEffect } from 'react';

import { NEW_CONFIRM_EVENT } from '@/pages/repayment/buriedPoint';
import { bizTrack } from '@/pages/repayment/util';

import HalfPopup from '../index';

function MobileVcodePopup(props) {
  const { popup, visible, onCancel, content, mobileVcodeRef } = props;

  useEffect(() => {
    if (visible && content) {
      bizTrack(NEW_CONFIRM_EVENT.POINT_1.eventName, NEW_CONFIRM_EVENT.POINT_1);
    }
    if (visible) {
      const focusTimer = setTimeout(() => {
        mobileVcodeRef.current?.onFocusInput?.();
        clearTimeout(focusTimer);
      }, 100);
    }
  }, [visible]);

  return (
    <HalfPopup
      popup={popup}
      visible={visible}
      title={'短信验证'}
      onCancel={onCancel}
      content={content}
      unDestroy
    />
  );
}

MobileVcodePopup.propTypes = {
  popup: PropTypes.any,
  visible: PropTypes.bool,
  onCancel: PropTypes.func,
  content: PropTypes.any,
};

export default MobileVcodePopup;
