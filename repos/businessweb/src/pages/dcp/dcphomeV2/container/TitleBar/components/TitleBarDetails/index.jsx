import './styles.less';

import React from 'react';

import { ExposureHoc } from '@/components';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';

const TitleBarDetail = ({ dataSource = {}, jumpAndTrack }) => {
  const { componentStyle, componentType, combineData, componentOrder } =
    dataSource;
  const {
    imgSrc,
    url,
    trackName,
    materialName,
    iconSrc,
    title,
    titleColor,
    subTitle,
    subTitleColor,
  } = combineData || {};

  const clsPrefix = 'title-bar-container';
  const trackClickEventKey = EVENT_KEY.TITLE_BAR_TRACK_CLICK;

  return (
    <div
      id={`title-bar-component-${componentOrder}`}
      data-exposure-id={componentOrder}
    >
      {componentStyle === 'IMAGE' && (
        <img
          className={`${clsPrefix}__img`}
          onClick={() =>
            jumpAndTrack(url, materialName || trackName, trackClickEventKey, {
              ...combineData,
              componentStyle,
              componentType,
              contCode: componentOrder,
            })
          }
          src={imgSrc}
          alt="#"
        />
      )}
      {componentStyle === 'CUSTOMIZE' && (
        <div className={clsPrefix}>
          <div className={`${clsPrefix}__info`}>
            {iconSrc && (
              <img
                className={`${clsPrefix}__info-icon`}
                src={iconSrc}
                alt="#"
              />
            )}
            <div
              className={`${clsPrefix}__info-title`}
              style={{ color: titleColor || '#333e45' }}
            >
              {title}
            </div>
          </div>
          {subTitle && (
            <div className={`${clsPrefix}__more`}>
              <div
                className={`${clsPrefix}__more-sub-title${
                  url ? ' icon-more' : ''
                }`}
                style={{ color: subTitleColor || '#333e45' }}
                onClick={() =>
                  jumpAndTrack(url, title, trackClickEventKey, {
                    ...combineData,
                    componentStyle,
                    componentType,
                    contCode: componentOrder,
                  })
                }
              >
                {subTitle}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default ExposureHoc(TitleBarDetail);
