import React, { useContext } from 'react';
import { ExposureHoc } from '@/components';
import Context from '@/pages/dcp/lib/Context';
import { COMPONENT_TYPE, EVENT_KEY } from '@/pages/dcp/dcphome/constants/index';
import ShortcutEntryItem from './components/ShortcutEntryItem/index';
import './styles.less';

const ShortcutEntryContainer = ({ dataSource, itemWidth, row = 1, exposureId, onItemClick }) => {
  const clsPrefix = 'shortcut-entry';
  const { LAYOUTS } = useContext(Context);

  const itemExposureEventKey = EVENT_KEY.SHORTCUT_ENTRY_TRACK_EXPOSURE;

  const { combineData = [], label, componentType } = dataSource;
  return (
    <>
      {combineData.length > 0 && (
        <div id={`shortcut-entry-component-${exposureId}`} className={clsPrefix} data-exposure-id={exposureId}>
          {combineData.map((item, index) => (
            <ShortcutEntryItem
              key={index}
              domId={`shortcut-entry-item-${exposureId}-${index}`}
              exposureParams={{
                label,
                trackName: item?.materialName || item?.trackName,
                pageData: LAYOUTS,
                eventParams: { ...item, locCode: index, componentType },
                eventKey: itemExposureEventKey,
              }}
              exposureId={`${exposureId}-${index}`}
              itemIdx={index}
              itemData={item}
              itemWidth={itemWidth}
              onItemClick={onItemClick}
            />
          ))}
        </div>
      )}
    </>
  );
};

export default ExposureHoc(ShortcutEntryContainer);
