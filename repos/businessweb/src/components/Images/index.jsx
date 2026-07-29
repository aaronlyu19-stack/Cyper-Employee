import React, { useEffect, useContext, useState } from 'react';
import { IMAGES_COMPONENT_STYLE } from '@/constant/index';
import Context from '@/pages/dcp/lib/Context';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import ExposureHoc from '../ExposureHoc';
import ImgItem from './components/ImgItem';
import './styles.less';

const Images = ({ dataSource, jumpAndTrack }) => {
  const [imgClassName, setImgClassName] = useState('');
  const [imgStyle, setImgStyle] = useState({});
  const [aspectRatio, setAspectRatio] = useState(undefined);
  const [isScroll, setIsScroll] = useState(undefined);
  const [imgWrapperStyle, setImgWrapperStyle] = useState({});

  const { LAYOUTS } = useContext(Context);

  const clsPrefix = 'img-adaptive-component-container';
  const itemExposureEventKey = EVENT_KEY.IMAGE_TRACK_EXPOSURE;
  const trackClickEventKey = EVENT_KEY.IMAGE_TRACK_CLICK;

  const { label, combineData = [], componentStyle, componentType, componentOrder } = dataSource || {};

  useEffect(() => {
    const getWidthHeightRatio = () => {
      const { componentAdaptive } = dataSource || {};
      if (componentAdaptive && componentAdaptive.adaptive) {
        const { heightRatio, widthRatio } = componentAdaptive;
        return widthRatio / heightRatio;
      } else {
        return undefined; // undefined 按原始图片宽高自适应
      }
    };

    const getImgWrapperStyle = () => {
      const width = document.body.clientWidth || 375;
      const widthRatio = width / 100;

      const customAspectRatio = getWidthHeightRatio();
      const { columns = 1, defaultRatio } = IMAGES_COMPONENT_STYLE[componentStyle] || {};

      const curIsScroll = columns === 2.5;
      const columnsNew = columns || (curIsScroll ? 2.5 : 1);
      const itmWidth = (100 / columnsNew).toFixed(2);
      const specificWidth = Number(itmWidth) / 100;

      const curAspectRatio = customAspectRatio ? customAspectRatio : defaultRatio;
      const itmHeight = `${(((width - 20) / widthRatio) * specificWidth - 10 / widthRatio) / curAspectRatio}vw`;
      const curImgStyle = curAspectRatio ? { height: itmHeight } : {};
      setAspectRatio(customAspectRatio);
      setImgStyle(curImgStyle);
      setImgWrapperStyle({ width: `${itmWidth}%` });
    };

    const { className = '', columns = 1 } = IMAGES_COMPONENT_STYLE[componentStyle] || {};
    setIsScroll(columns === 2.5);
    setImgClassName(className);

    getImgWrapperStyle();
  }, [dataSource]);

  const handleClick = (itm, idx) => {
    const { materialName, trackName, url } = itm || {};
    jumpAndTrack(url, materialName || trackName, trackClickEventKey, { ...itm, locCode: idx, componentType });
  };

  return combineData.length > 0 ? (
    <div id={`img-adaptive-component-${componentOrder}`} data-exposure-id={componentOrder} className={`${clsPrefix} ${isScroll ? 'scroll-imgs' : 'wrap-imgs'}`}>
      {combineData.map((itm, idx) => (
        <ImgItem
          key={idx}
          order={idx}
          domId={`img-adaptive-item-${componentOrder}-${idx}`}
          exposureParams={{
            label,
            trackName: itm?.materialName || itm?.trackName,
            pageData: LAYOUTS,
            eventParams: { ...itm, locCode: idx, componentType },
            eventKey: itemExposureEventKey,
          }}
          exposureId={`${componentOrder}-${idx}`}
          dataSource={itm}
          imgStyle={imgStyle}
          imgClassName={imgClassName}
          aspectRatio={aspectRatio}
          imgWrapperStyle={imgWrapperStyle}
          handleClick={handleClick}
        />
      ))}
    </div>
  ) : null;
};

export default ExposureHoc(Images);
