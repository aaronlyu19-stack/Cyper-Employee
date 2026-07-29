import React, { useEffect } from 'react';
import Exposure from '@ether/exposure';
import { onExposure } from '@/lib/track';

const exp = new Exposure(onExposure);

const ExposureHoc = (WrappedComponent) => (props) => {
  const { parentDataSource, domId, exposureParams, dataSource, itemIdx } = props;

  useEffect(() => {
    if (!domId) return;

    const { componentType, combineData = [] } = parentDataSource || {};
    let ele;
    /**
     * 轮播图组件引用了swiper，slides前后各复制了一个slide，导致素材曝光时，最后一个素材被复制了一份放在了最前方，导致其无法曝光
     */
    if (componentType === 'BANNER') {
      const isLastSlideEle = combineData.length > 1 && itemIdx === combineData.length - 1;
      const index = isLastSlideEle ? 1 : 0;
      ele = document.getElementsByClassName(domId)[index];
    } else {
      ele = document.getElementById(domId);
    }
    ele && exp.add(ele, { content: exposureParams });
  }, [dataSource, parentDataSource]);

  return (
    <>
      <WrappedComponent {...props} />
    </>
  );
};

export default ExposureHoc;
