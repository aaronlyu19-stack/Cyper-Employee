/**
 * @title: PopUp
 * @description: CMS配置弹窗，支持发券功能
 */
import React from 'react';
import { ModalWrapper, ExposureHoc } from '@/components';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import './style.less';

const preCls = 'popup-container';

const Popup = ({ dataSource = {}, onClose, jumpAndTrack, exposureId, componentType }) => {
  const { common, coupon = {}, materialName, trackName, backgroundImgUrl } = dataSource;
  const { topImgSrc, backgroundImgSrc } = coupon;
  const { couponData = [] } = coupon;

  const trackClickEventKey = EVENT_KEY.POPUP_TRACK_CLICK;
  const trackCloseEventKey = EVENT_KEY.POPUP_TRACK_CLOSE;
  const trackCouponClickEventKey = EVENT_KEY.POPUP_TRACK_COUPON_CLICK;

  const handleClose = () => {
    const url = common ? common.closeJumpUrl : coupon ? coupon.closeJumpUrl : '';
    onClose();
    jumpAndTrack(url, `${materialName || trackName}_关闭图片`, trackCloseEventKey, dataSource, true);
  };

  const handleClick = (url, trackName, eventKey, params) => {
    url && onClose();
    jumpAndTrack(url, trackName, eventKey, params);
  };

  return (
    <div id={`popup-component-${exposureId}`} className={preCls} data-exposure-id={exposureId} style={{ backgroundImage: backgroundImgUrl }}>
      <div className={`${preCls}-close${!common ? ' coupon-type' : ''}`} onClick={handleClose} />
      <div className={`${preCls}-main`}>
        {common && <img src={common.imgSrc} onClick={() => handleClick(common.url, materialName || trackName, trackClickEventKey, dataSource)} />}
        {!common && (
          <div
            className={`${preCls}-main-coupon ${couponData.length === 1 ? 'only-one' : couponData.length === 2 ? 'two-coupon' : 'multiple-coupon'}`}
            style={{ backgroundImage: `url(${backgroundImgSrc})` }}
          >
            <div className={`${preCls}-main-coupon_top`} style={{ backgroundImage: `url(${topImgSrc})` }} />
            <div className="coupon-list">
              {couponData.map((itm, index) => (
                <div className="coupon-list-item" key={index} style={{ backgroundImage: `url(${itm.backgroundImgUrl})` }}>
                  <div className={`coupon-list-item_left${itm.vauleType === 2 ? ' number' : ''}`}>{itm.valueStr}</div>
                  <div className="coupon-list-item_right">
                    <div className="coupon-list-item_right_text">
                      <span className="coupon-list-item_right_text_title">{itm.name}</span>
                      <div className="coupon-list-item_right_text_desc" dangerouslySetInnerHTML={{ __html: itm.desc }} />
                    </div>
                    <button
                      className="coupon-list-item_right_button"
                      onClick={() => handleClick(itm.jumpUrl, `${materialName || trackName}_${itm.name}`, trackCouponClickEventKey, { ...dataSource, couponName: itm.name, componentType })}
                    >
                      去使用
                    </button>
                  </div>
                </div>
              ))}
            </div>
            <div
              className={`${preCls}-main-coupon_bottom`}
              style={{ backgroundImage: `url(${coupon.bottomImgSrc})` }}
              onClick={() => handleClick(coupon.url, materialName || trackName, trackClickEventKey, dataSource)}
            />
          </div>
        )}
      </div>
    </div>
  );
};

export default ExposureHoc(ModalWrapper(Popup));
