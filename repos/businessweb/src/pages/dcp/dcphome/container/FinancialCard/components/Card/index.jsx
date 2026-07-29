import { EVENT_TYPE } from '@/constant';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import Context from '@/pages/dcp/lib/Context';
import { copy } from '@/utils';
import { Loading as ApiLoading } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useContext, useState } from 'react';
import { CornerCard, Tips } from '../../components';
import './styles.less';

function Card({ dataSource = {} }) {
  const [eyeStatus, setEyeStatus] = useState(true);

  const { jumpAndTrack } = useContext(Context);

  const availableLimitClickEventKey = EVENT_KEY.FINANCIAL_CARD_LIMIT_CLICK;

  let touchTimer = null;

  const onTouchStart = () => {
    touchTimer = setTimeout(function () {
      // 长按：复制卡号到粘贴板
      copy(cardNo, '卡号已复制');
    }, 1000);
  };

  const onTouchEnd = () => {
    clearTimeout(touchTimer);
    touchTimer = null;
  };

  const toggleEyeStatus = () => {
    const trackName = eyeStatus ? '隐藏卡号' : '显示卡号';
    const eventKey = eyeStatus ? EVENT_KEY.FINANCIAL_CARD_HIDDEN_CARD_CLICK : EVENT_KEY.FINANCIAL_CARD_DISPLAY_CARD_CLICK;
    jumpAndTrack('', trackName, eventKey);
    setEyeStatus(!eyeStatus);
  };

  const {
    frozen,
    guideButtonName,
    guideButtonUrl,
    limitFrozenPicUrl,
    availableStr = '',
    limitDetailsJumpUrl = '',
    logPictureUrl,
    cardNo = '',
    bindDesc = '',
    overpayInfo = {},
    tempLimitDesc,
    theRedTag,
    expireDate,
    aliWeChatAvailableLimitDesc,
  } = dataSource;
  const availableArr = availableStr.split('.');
  const { overpaymentTips } = overpayInfo;
  const unencryptedCardNo = cardNo.replace(/(.{4})/g, '$1&nbsp;&nbsp;');
  const encryptedCardNo = cardNo.replace(/^(.{4})(?:\d+)(.{3})$/, '$1 **** **** $2');

  const guideJumpUrl = () => {
    if (!guideButtonUrl) return false;
    ApiLoading.show();
    ShuheAPI.track({ behaviorName: `${guideButtonName || aliWeChatAvailableLimitDesc}_点击`, eventKey: EVENT_KEY.CARD_BUTTON_CLICK, eventType: EVENT_TYPE.CLICK });
    jumpAndTrack(guideButtonUrl, guideButtonName);
    ApiLoading.hide();
  };

  return (
    <>
      <div className={`card-wrapper${!!tempLimitDesc ? ' has-corner' : ''}`}>
        <img className="logo" src={logPictureUrl} alt="#" />
        <div className="title" onClick={() => jumpAndTrack(limitDetailsJumpUrl, '可用额度', availableLimitClickEventKey)}>
          可用额度
        </div>
        <div className="quota-content">
          <div className="quota-value">
            {availableArr[0]}
            {availableArr.length > 1 && <span className="point">.{availableArr[1]}</span>}
          </div>
        </div>
        {guideButtonName && aliWeChatAvailableLimitDesc && <div className="quota-content_sub" dangerouslySetInnerHTML={{ __html: aliWeChatAvailableLimitDesc }} />}
        {cardNo && (
          <div className="card-number tips">
            <span onTouchStart={(e) => onTouchStart(e)} onTouchEnd={(e) => onTouchEnd(e)} dangerouslySetInnerHTML={{ __html: eyeStatus ? encryptedCardNo : unencryptedCardNo }} />
            <div className={`eye${eyeStatus ? ' close' : ''}`} onClick={toggleEyeStatus} />
          </div>
        )}
        {!cardNo && bindDesc && <div className="tips">{bindDesc}</div>}
        {tempLimitDesc && <CornerCard jumpUrl={limitDetailsJumpUrl} dataSource={tempLimitDesc} redTag={theRedTag} expireDate={expireDate} />}
        {(aliWeChatAvailableLimitDesc || guideButtonName) && (
          <div className="ali-wechat-available-limit" onClick={guideJumpUrl} dangerouslySetInnerHTML={{ __html: guideButtonName || aliWeChatAvailableLimitDesc }} />
        )}
        {limitFrozenPicUrl && <img src={limitFrozenPicUrl} className="limit-frozen-img" alt="" />}
      </div>
      {overpaymentTips && <Tips dataSource={overpayInfo} />}
    </>
  );
}

export default Card;
