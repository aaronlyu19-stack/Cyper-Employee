import 'swiper/swiper.min.css';
import 'swiper/components/pagination/pagination.min.css';
import './styles.less';

import React, { useContext,useEffect, useState } from 'react';
import SwiperCore, {
  Autoplay,
  EffectCoverflow,
  EffectCube,
  Pagination,
} from 'swiper';
import { Swiper, SwiperSlide } from 'swiper/react';

import { ExposureHoc } from '@/components';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import Context from '@/pages/dcp/lib/Context';

import BannerItem from './bannerItem';

SwiperCore.use([Pagination, Autoplay, EffectCoverflow, EffectCube]);

const Banner = ({ dataSource = {}, jumpAndTrack }) => {
  const { LAYOUTS } = useContext(Context);
  const [adaptive, setAdaptive] = useState(false);

  const trackClickEventKey = EVENT_KEY.BANNER_TRACK_CLICK;
  const itemExposureEventKey = EVENT_KEY.BANNER_TRACK_EXPOSURE;

  const { combineData = [], componentOrder, label, componentType } = dataSource;

  const config = {
    autoplay: {
      delay: 5000,
      disableOnInteraction: false,
    },
    loop: true,
    pagination: {
      el: `.swiper-pagination-${componentOrder}`,
      clickable: true,
    },
  };

  useEffect(() => {
    const { componentAdaptive } = dataSource;
    const curAdaptive = componentAdaptive && componentAdaptive.adaptive;
    setAdaptive(curAdaptive);
  }, [dataSource]);

  const onBannerClick = (e, item, index) => {
    e.stopPropagation();
    jumpAndTrack(
      item.url,
      item.materialName || item.trackName,
      trackClickEventKey,
      { ...item, locCode: index, componentType },
    );
  };

  return combineData.length > 0 ? (
    <div
      id={`banner-component-${componentOrder}`}
      data-exposure-id={componentOrder}
      className={`banner-container${!adaptive ? ' normal' : ''}`}
    >
      {combineData.length === 1 && (
        <BannerItem
          domId={`banner-item-${componentOrder}-${0}`}
          exposureParams={{
            label,
            trackName:
              combineData[0]?.materialName || combineData[0]?.trackName,
            pageData: LAYOUTS,
            eventParams: { ...combineData[0], locCode: 0, componentType },
            eventKey: itemExposureEventKey,
          }}
          exposureId={`${componentOrder}-0`}
          itemIdx={0}
          dataSource={combineData[0]}
          parentDataSource={dataSource}
          handleClick={onBannerClick}
        />
      )}
      {combineData.length > 1 && (
        <>
          <Swiper {...config}>
            {combineData.map((item, index) => (
              <SwiperSlide className="swiper-container" key={index}>
                <BannerItem
                  domId={`banner-item-${componentOrder}-${index}`}
                  exposureParams={{
                    label,
                    trackName: item?.materialName || item?.trackName,
                    pageData: LAYOUTS,
                    eventParams: { ...item, locCode: index, componentType },
                    eventKey: itemExposureEventKey,
                  }}
                  exposureId={`${componentOrder}-${index}`}
                  itemIdx={index}
                  dataSource={item}
                  parentDataSource={dataSource}
                  handleClick={onBannerClick}
                />
              </SwiperSlide>
            ))}
          </Swiper>
          <div
            className={`swiper-pagination swiper-pagination-${componentOrder}`}
          />
        </>
      )}
    </div>
  ) : null;
};

export default ExposureHoc(Banner);
