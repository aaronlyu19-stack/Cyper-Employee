import React from 'react';
import ExposureHoc from '@/components/ExposureHoc';
import './styles.less';

const ImgItem = ({ dataSource, imgClassName, imgStyle, aspectRatio, imgWrapperStyle, exposureId, order, handleClick }) => {
  return (
    <div id={`img-adaptive-item-${exposureId}`} className="img-adaptive-item" style={imgWrapperStyle} data-exposure-id={exposureId} onClick={() => handleClick(dataSource, order)}>
      <img className={`img-adaptive-item__img ${imgClassName}`} style={imgStyle} src={dataSource.imgSrc} />
    </div>
  );
};

export default ExposureHoc(ImgItem);
