import './style.less';

import { EVENT_TYPE } from '../../faceBuriedPoint';
import { onRichTextClick, onTrack } from '../../utils';

const prefixCls = 'repayment-bottom-button-container';

const Button = ({ children, type, size, style, onClick, disabled }) => {
  const preCls = `repayFace-button repayFace-button-${
    type || 'default'
  } repayFace-button-${size || 'small'} ${
    disabled ? 'repayFace-button-disabled' : ''
  }`;

  const onFun = () => {
    if (disabled) return false;
    onClick();
  };

  return (
    <div className={preCls} style={style} onClick={onFun}>
      {children}
    </div>
  );
};

const BottomButton = (props = {}) => {
  const {
    btnClick = '',
    btnText = '',
    protocolText = '',
    trackInfo = {},
  } = props;
  const handleBtnClick = (evt) => {
    btnClick && btnClick(evt);
  };

  const handleRichTextClick = (evt) => {
    console.log('onRichTextClick: ', evt);
    onTrack(trackInfo.eventName, {
      eventKey: trackInfo.eventKey,
      eventType: EVENT_TYPE.CLICK,
      pageName: trackInfo.pageName,
    });
    onRichTextClick(evt);
  };

  const defaultProtocolText =
    '点击刷脸认证即代表本人同意<a href="https://clientproxy.api.lattebank.com/contract/contract/staticContract?type=hxjyhrlxxsysqs">用户人脸信息使用授权书</a>，授权平台依据《反洗钱法》等规定，基于反欺诈、反洗钱等目的，收集、使用、共享、储存本人的人脸信息';

  return (
    <div className={prefixCls}>
      {/* 显示协议信息 */}
      <div
        className={`${prefixCls}_protocol`}
        onClick={handleRichTextClick}
        dangerouslySetInnerHTML={{
          __html: protocolText || defaultProtocolText,
        }}
      />
      {/* 显示按钮 */}
      <div className={`${prefixCls}_btn`}>
        <Button size="large" type="gradient" onClick={handleBtnClick}>
          {btnText || '刷脸认证'}
        </Button>
      </div>
    </div>
  );
};

export default BottomButton;
