import React from 'react';
import ShuheAPI from '@shuhejs/shuheapi';
import { trackWithPageName } from '@/lib';
import { EVENT_TYPE, COMPONENT_LABELS } from '@/constant';
import { jump } from '@/utils/index';
import './styles.less';

const FixedBottomButton = ({ dataSource = [] }) => {
  const onClick = (itemData) => {
    jumpAndTrack(itemData.url, itemData.text);
  };

  const jumpAndTrack = (jumpUrl, trackName = null, eventKey, eventParams, noEventType, openUrlParams = {}) => {
    const { componentType } = dataSource;
    let content = COMPONENT_LABELS[componentType];
    if (trackName) {
      // 组件点击埋点
      content = `${COMPONENT_LABELS[componentType]}_${trackName}`;
    }
    // 部分组件，埋点取得不是trackName
    if (eventParams) {
      eventParams.trackName = trackName;
    }
    const newEventParams = {
      ...eventParams,
      componentType,
    };
    const eventType = noEventType ? {} : EVENT_TYPE.CLICK;
    trackWithPageName({
      content,
      pageData: {},
      eventParams: newEventParams,
      eventType,
      eventKey,
    });
    jumpUrl && jump(jumpUrl, openUrlParams);
  };

  return (
    <div className={`bottom-buttons${dataSource.length === 1 ? ' only-button' : ''}`}>
      {dataSource.map((item, index) => (
        <div className="button-item" key={index} style={{ backgroundColor: item.backGroundColor }} onClick={() => onClick(item)}>
          <img src={item.iconUrl} align="#" />
          {item.text}
        </div>
      ))}
    </div>
  );
};

export default FixedBottomButton;
