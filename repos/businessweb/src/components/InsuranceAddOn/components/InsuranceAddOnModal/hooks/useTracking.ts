import { useEffect } from 'react';

import { ButtonLayoutType } from '../constants';
import { elementTypes, ITrackCallback, trackTypes } from '../track';
import { IInsuranceModalData } from '../types';

interface IUseTrackingParams {
  visible: boolean;
  dataSource: IInsuranceModalData;
  buttonLayout: string;
  trackFn?: ITrackCallback;
}

/**
 * 保险搭售弹窗埋点 Hook
 * 负责弹窗的曝光和按钮的曝光
 */
export const useTracking = ({
  visible,
  dataSource,
  trackFn,
  buttonLayout,
}: IUseTrackingParams) => {
  useEffect(() => {
    if (visible) {
      trackFn?.({
        element: elementTypes.MODAL,
        trackType: trackTypes.EXPOSURE,
        modalData: dataSource,
      });

      trackFn?.({
        element: elementTypes.MAIN_BUTTON,
        trackType: trackTypes.EXPOSURE,
        modalData: dataSource,
      });

      const isCloseButton = buttonLayout === ButtonLayoutType.YSGB;

      trackFn?.({
        element: isCloseButton
          ? elementTypes.CLOSE_BUTTON
          : elementTypes.SUB_BUTTON,
        trackType: trackTypes.EXPOSURE,
        modalData: dataSource,
      });
    }
  }, [visible]);
};
