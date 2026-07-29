import React, { useEffect, useState, useContext } from 'react';
import { SingletonPublish } from '@/designs';
import { useComponent } from '@/hooks';
import { reportFrequency } from '@/pages/dcp/dcphome/services';
import Context from '@/pages/dcp/lib/Context';
import { EVENT_KEY } from '@/pages/dcp/dcphome/constants/index';
import PopupDetail from '../PopupDetail';

/**
 * POPUP_V2: 可展示进入页面与退出拦截弹窗
 */
let enterTimes = 0;
let exitTimes = 0;

export default function PopupV2({ dataSource, jumpAndTrack }) {
  const { label, combineData = {}, componentOrder, componentType } = dataSource || {};
  const [popupData, setPopupData] = useState({});
  const [popName, setPopName] = useState(false);

  const { LAYOUTS, popList = {}, updatePopList } = useContext(Context);
  const exposureEventKey = EVENT_KEY.POPUP_TRACK_EXPOSURE;

  useEffect(() => {
    const { enter } = combineData;
    if (!enter || enterTimes > 0) return;
    enterTimes += 1;

    const { componentCode, materialCode } = enter || {};
    setPopupData(enter);
    setPopName('enterPop');
    updatePopList(popList, { enterPop: true });
    onFrequency({ type: 'ENTER', componentCode, materialCode, pageId: 'DCP' });
  }, [combineData]);

  useEffect(() => {
    const { exit } = combineData;
    if (!exit || exitTimes > 0) return;
    exitTimes += 1;

    const hasExitAndVisible = () => {
      const { componentCode, materialCode } = exit || {};
      setPopupData(exit);
      setPopName('exitPop');
      updatePopList(popList, { exitPop: true });
      SingletonPublish.remove('back', hasExitAndVisible);
      onFrequency({ type: 'EXIT', componentCode, materialCode, pageId: 'DCP' });
    };

    SingletonPublish.addListen('back', hasExitAndVisible);
  }, [combineData]);

  const onFrequency = (params) => {
    reportFrequency(params);
  };

  const onClose = () => {
    updatePopList(popList, { [popName]: false });
  };

  if (!popupData || !popList[popName]) return null;
  return (
    popList[popName] && (
      <PopupDetail
        domId={`popup-component-${componentOrder}-${popName}`}
        exposureParams={{
          label,
          trackName: popupData.materialName || popupData.trackName,
          pageData: LAYOUTS,
          eventParams: { ...popupData, componentType },
          eventKey: exposureEventKey,
        }}
        exposureId={`${componentOrder}-${popName}`}
        visible={popList[popName]}
        dataSource={popupData}
        onClose={onClose}
        componentType={componentType}
        jumpAndTrack={jumpAndTrack}
      />
    )
  );
}
