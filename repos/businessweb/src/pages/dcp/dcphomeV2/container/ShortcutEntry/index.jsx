import React, { useContext,useEffect, useState } from 'react';

import { ShortcutEntryContainer } from '@/components';
import { EVENT_KEY , SHORTCUT_ENTRY_STYLE } from '@/pages/dcp/dcphome/constants';
import Context from '@/pages/dcp/lib/Context';

const ShortcutEntry = ({ dataSource = {}, jumpAndTrack }) => {
  const [row, setRow] = useState(1);
  const [itemWidth, setItemWidth] = useState();
  const { LAYOUTS } = useContext(Context);

  const exposureEventKey = EVENT_KEY.SHORTCUT_ENTRY_EXPOSURE;
  const trackClickEventKey = EVENT_KEY.SHORTCUT_ENTRY_TRACK_CLICK;

  const { componentOrder, label, componentType } = dataSource || {};

  useEffect(() => {
    const { componentStyle } = dataSource || {};
    const mixCount = SHORTCUT_ENTRY_STYLE[componentStyle];
    const widthRatio = mixCount > 5 ? 2 / mixCount : 1 / mixCount;
    const curRow = mixCount > 5 ? 2 : 1;

    setRow(curRow);
    setItemWidth(widthRatio * 100);
  }, [dataSource]);

  const onClick = (data, index) => {
    const { url, materialName, trackName } = data;
    jumpAndTrack(url, materialName || trackName, trackClickEventKey, {
      ...data,
      locCode: index,
      componentType,
    });
  };

  return (
    <ShortcutEntryContainer
      domId={`shortcut-entry-component-${componentOrder}`}
      exposureParams={{
        label,
        pageData: LAYOUTS,
        eventParams: { contCode: componentOrder, componentType },
        eventKey: exposureEventKey,
      }}
      exposureId={componentOrder}
      row={row}
      dataSource={dataSource}
      itemWidth={itemWidth}
      onItemClick={onClick}
    />
  );
};

export default ShortcutEntry;
