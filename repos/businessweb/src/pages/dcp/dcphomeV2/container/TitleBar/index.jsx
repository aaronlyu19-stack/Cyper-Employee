import React, { useContext } from 'react';

import { EVENT_KEY } from '@/pages/dcp/dcphome/constants';
import Context from '@/pages/dcp/lib/Context';

import TitleBarDetails from './components/TitleBarDetails';

const TitleBar = ({ dataSource = {}, jumpAndTrack, renderTitleBar = {} }) => {
  const { LAYOUTS } = useContext(Context);

  const titleBarExposureEventKey = EVENT_KEY.TITLE_BAR_TRACK_EXPOSURE;
  const {
    label,
    componentType,
    componentStyle,
    combineData,
    componentOrder,
    componentRelation = {},
  } = dataSource;
  const { rc = [] } = componentRelation;

  let renderComponent = rc.length === 0;
  rc.forEach((item) => {
    renderComponent =
      renderTitleBar[`renderComponent${item}`] || renderComponent;
  });

  return (
    <div className="title-bar">
      {renderComponent && combineData && (
        <TitleBarDetails
          domId={`title-bar-component-${componentOrder}`}
          exposureParams={{
            label,
            trackName:
              componentStyle === 'CUSTOMIZE'
                ? combineData?.title
                : combineData?.materialName || combineData?.trackName,
            pageData: LAYOUTS,
            eventParams: {
              ...combineData,
              componentType,
              componentStyle,
              contCode: componentOrder,
            },
            eventKey: titleBarExposureEventKey,
          }}
          dataSource={dataSource}
          jumpAndTrack={jumpAndTrack}
        />
      )}
    </div>
  );
};

export default TitleBar;
