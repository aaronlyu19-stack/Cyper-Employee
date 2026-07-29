/**
 * @title: RenderComponentByType
 * @date 20210325
 * @description: 根据类型 渲染对应的业务组件
 *
 */
import { COMPONENT_LABELS, EVENT_TYPE } from '@/constant';
import { SingletonPublish } from '@/designs';
import { trackWithPageName } from '@/lib';
import { COMPONENT_TYPE } from '@/pages/dcp/dcphomeV2/constants';
import PLAN_V2 from '@/pages/dcp/dcphomeV2/container/index';
import { getComponentURL } from '@/pages/dcp/dcphomeV2/services';
import Context from '@/pages/dcp/lib/Context';
import { jump } from '@/utils/index';
import { useContext, useEffect, useState } from 'react';

const RenderComponentByTypeV2 = ({
  dataSource = {},
  componentIdx,
  updateCacheData,
}) => {
  const { LAYOUTS } = useContext(Context);

  const [componentDataSource, setComponentDataSource] = useState(dataSource);
  const [renderTitleBar, setRenderTitleBar] = useState({});

  useEffect(() => {
    const { componentType, componentOrder } = dataSource;
    SingletonPublish.addListen(
      `refreshComponent-${componentType}${componentOrder}`,
      () => {
        getComponentData(true);
      },
    );
  }, [dataSource]);

  useEffect(() => {
    getComponentData();
  }, [dataSource]);

  useEffect(() => {
    const {
      componentType,
      componentRelation = {},
      relatedTitleBarComponentOrder,
    } = dataSource;
    const { rc } = componentRelation;
    switch (componentType) {
      case COMPONENT_TYPE.COMPONENT_TYPE_KEYS.TITLE_BAR:
        rc && initTitleBar();
        break;
      case COMPONENT_TYPE.COMPONENT_TYPE_KEYS.SPACE_LINE:
        relatedTitleBarComponentOrder && initSpaceLine();
        break;
      default:
        break;
    }
  }, [componentDataSource, dataSource]);

  const initTitleBar = () => {
    const { componentOrder } = dataSource;

    // 标题栏关联的图片组件，获取数据之后，触发
    SingletonPublish.addListen(
      `renderTitleBar${componentOrder}`,
      (eventKey, val, order) => {
        setRenderTitleBar((preVal) => {
          return {
            ...preVal,
            [`renderComponent${order}`]: val,
          };
        });
      },
    );
  };

  const initSpaceLine = () => {
    const { componentOrder, relatedTitleBarComponentOrder } = dataSource;
    // 和标题栏关联的图片组件，获取数据之后触发
    SingletonPublish.addListen(
      `renderSpaceLineByRelatedComponent${relatedTitleBarComponentOrder}`,
      (eventKey, val, order) => {
        setComponentDataSource((preVal) => {
          return {
            ...preVal,
            [`renderComponentByRelatedComponent${order}`]: val,
          };
        });
      },
    );

    // 标题栏组件获取数据后触发；如果接口异常，间隔线不展示
    SingletonPublish.addListen(
      `renderSpaceLineByTitleBar${componentOrder}`,
      (eventKey, val) => {
        setComponentDataSource((preVal) => {
          return {
            ...preVal,
            noRenderComponentByTitleBar: !val,
          };
        });
      },
    );
  };

  const getComponentData = (reload) => {
    const { componentData, componentDataUrl } = dataSource;
    if (!reload && componentData) {
      updateComponentData(componentData);
    } else if (componentDataUrl) {
      getComponentURL(`/${componentDataUrl}`)
        .then((resp) => {
          const { data } = resp;
          updateComponentData(data.data);
        })
        .catch((e) => {
          console.error(e);
        });
    } else {
      setComponentDataSource(dataSource);
    }
  };

  const updateComponentData = (newComponentData) => {
    const { componentType } = dataSource;
    setComponentDataSource({
      ...dataSource,
      label: COMPONENT_LABELS[componentType],
      combineData: newComponentData,
    });
    updateTitleBar(newComponentData);

    const isFixComponent =
      COMPONENT_TYPE.FIXED_COMPONENT_TYPE_KEYS[componentType];
    const updateCacheDataKey = isFixComponent ? componentType : componentIdx;
    if (
      !isFixComponent ||
      (isFixComponent &&
        isFixComponent !== COMPONENT_TYPE.FIXED_COMPONENT_TYPE_KEYS.POPUP_V2)
    ) {
      updateCacheData && updateCacheData(updateCacheDataKey, newComponentData);
    }
  };

  const updateTitleBar = (data) => {
    const {
      relatedTitleBarComponentOrder,
      relatedSpaceLineComponentOrder,
      componentOrder,
    } = dataSource;

    const val = !!data;
    if (relatedSpaceLineComponentOrder) {
      const triggerKey = 'renderSpaceLineByTitleBar';
      SingletonPublish.trigger(
        `${triggerKey}${relatedSpaceLineComponentOrder}`,
        val,
      );
    }
    if (relatedTitleBarComponentOrder) {
      const triggerForTitleBar = 'renderTitleBar';
      const triggerForSpaceLine = 'renderSpaceLineByRelatedComponent';
      SingletonPublish.trigger(
        `${triggerForTitleBar}${relatedTitleBarComponentOrder}`,
        val,
        componentOrder,
      );
      SingletonPublish.trigger(
        `${triggerForSpaceLine}${relatedTitleBarComponentOrder}`,
        val,
        componentOrder,
      );
    }
  };

  const jumpAndTrack = (
    jumpUrl,
    trackName = null,
    eventKey,
    eventParams,
    noEventType,
    openUrlParams = {},
  ) => {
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
      pageData: LAYOUTS,
      eventParams: newEventParams,
      eventType,
      eventKey,
    });
    jumpUrl && jump(jumpUrl, openUrlParams);
  };

  const { componentType } = dataSource;
  return PLAN_V2[componentType]
    ? PLAN_V2[componentType].callback(
        componentDataSource,
        jumpAndTrack,
        LAYOUTS,
        renderTitleBar,
      )
    : null;
};

export default RenderComponentByTypeV2;
