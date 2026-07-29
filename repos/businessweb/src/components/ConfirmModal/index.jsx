import React, { useEffect } from 'react';
import { trackWithPageName } from '@/lib';
import { EVENT_TYPE } from '@/constant';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import ModalWrapper from '../ModalWrapper';
import './styles.less';

const ConfirmModal = ({ title = '', content = '', btnList = '', modalName }) => {
  useEffect(() => {
    modalName &&
      trackWithPageName({
        pageTitle: modalName,
        eventType: EVENT_TYPE.EXPLOSURE,
        eventKey: EVENT_KEY.STAGE_MODAL_TIPS_EXPOSURE,
      });
  }, []);

  return (
    <div className="confirm-modal-container">
      <div className="confirm-modal-container__title">{title}</div>
      <div className="confirm-modal-container__content">{content}</div>
      <div className="confirm-modal-container__btn-area">
        {btnList.map((item, index) => (
          <button className={btnList.length == 1 ? `btn ${item.type} one-center` : `btn ${item.type}`} key={index} onClick={item.onClick}>
            {item.text}
          </button>
        ))}
      </div>
    </div>
  );
};

export default ModalWrapper(ConfirmModal);
