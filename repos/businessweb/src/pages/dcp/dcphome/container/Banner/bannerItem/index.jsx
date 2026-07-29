import React, { useEffect, useRef, useState } from 'react';
import { ExposureHoc } from '@/components';
import { COMPONENT_TYPE } from '@/pages/dcp/dcphome/constants/index';

const BannerItem = ({ dataSource = {}, parentDataSource, handleClick, exposureId, itemIdx }) => {
  const imgWrapEle = useRef(null);

  const [imgStyle, setImgStyle] = useState({});

  useEffect(() => {
    const { componentAdaptive } = parentDataSource;
    const curAdaptive = componentAdaptive && componentAdaptive.adaptive;

    let aspectRatio = undefined;
    // 计算图片宽高比
    if (curAdaptive) {
      const { heightRatio, widthRatio } = componentAdaptive;
      aspectRatio = widthRatio / heightRatio;
    }

    const itemWidth = imgWrapEle && imgWrapEle.current ? (imgWrapEle.current.clientWidth / document.body.clientWidth) * 100 : 100;
    // 设置图片样式
    const itmHeight = aspectRatio ? `${itemWidth / aspectRatio}vw` : '100%';
    setImgStyle({ width: '100%', height: itmHeight });
  }, [parentDataSource]);

  return (
    <div className={`banner-item-${exposureId} img-wrap`} data-exposure-id={exposureId} ref={imgWrapEle} onClick={(e) => handleClick(e, dataSource, itemIdx)}>
      <img src={dataSource.imgSrc} alt="" style={imgStyle} />
    </div>
  );
};

export default ExposureHoc(BannerItem);
