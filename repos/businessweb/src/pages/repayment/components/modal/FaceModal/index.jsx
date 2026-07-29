import './index.less';

import PropTypes from 'prop-types';

import { withModal } from '../../../hoc';
import { closePopup, faceDetect } from '../../../img';

const prefixCls = 'face-modal';

const FaceModal = ({
  title,
  content,
  desc,
  prompt,
  btnConfig = {},
  onClose,
}) => {
  const { btnText, btnClick } = btnConfig || {};
  return (
    <div className={prefixCls}>
      <img
        className={`${prefixCls}-closeImg`}
        src={closePopup}
        onClick={() => onClose && onClose()}
      />
      <div className={`${prefixCls}-wrapper`}>
        {title && <div className={`${prefixCls}-wrapper-title`}>{title}</div>}
        {content && (
          <div className={`${prefixCls}-wrapper-content`}>{content}</div>
        )}
        <div className={`${prefixCls}-wrapper-imgBox`}>
          <img
            className={`${prefixCls}-wrapper-imgBox__img`}
            src={faceDetect}
          />
        </div>
        {desc && <div className={`${prefixCls}-wrapper-desc`}>{desc}</div>}
        {prompt && (
          <div className={`${prefixCls}-wrapper-prompt`}>{prompt}</div>
        )}
        {btnText && (
          <div className={`${prefixCls}-wrapper-btnBox`}>
            <div
              onClick={() => {
                btnClick && btnClick();
              }}
              className={`${prefixCls}-wrapper-btnBox__btn`}
            >
              {btnText}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

FaceModal.propTypes = {
  title: PropTypes.string,
  content: PropTypes.string,
  desc: PropTypes.string,
  prompt: PropTypes.string,
  btnConfig: PropTypes.object,
  onClose: PropTypes.func,
};

export default withModal(FaceModal);
