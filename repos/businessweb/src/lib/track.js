import ShuheAPI from '@shuhejs/shuheapi';
import { EVENT_TYPE, COMPONENT_TYPE } from '../constant';

/**
 * 曝光回调函数，预埋点
 * @param dotArr {Array}
 * @return {*|void}
 */
export const onExposure = (dotArr) => {
  const formatArr = dotArr.map(({ content }) => {
    const { label, trackName = '', pageData, eventKey } = content;
    let eventParams = content.eventParams;
    let contentDetail = label;
    if (trackName) {
      eventParams = eventParams && {
        ...eventParams,
        trackName,
      };
      contentDetail = `${label}_${trackName}`;
    }
    return {
      content: contentDetail,
      pageData,
      eventParams,
      eventType: EVENT_TYPE.EXPLOSURE,
      eventKey,
    };
  });
  trackWithPageName(formatArr);
};

/**
 * 发起埋点,支持数组格式，批量发起埋点，减少与客户端的通信
 * @param trackData {Object | Array}
 * @return {* | void}
 */
export const trackWithPageName = (trackData) => {
  if (trackData instanceof Array) {
    const formatTrackList = trackData.map((itm) => formatTrackData(itm));
    ShuheAPI.batchTrack(formatTrackList);
  } else {
    const formatTrackObj = formatTrackData(trackData);
    ShuheAPI.track(formatTrackObj);
  }
};

/**
 * 格式化埋点数据
 * 埋点前缀：页面名称_
 * 如：
 * 【发现】_曝光
 * 【发现】_公告栏_【埋点名】_点击
 * 【发现】_公告栏_【埋点名】_曝光
 * @param pageTitle | String
 * @param content | String: {component.label}_{trackName}
 * @param behaviorName | String
 * @param eventParams | Object
 * @param eventKey | String
 * @param pageData | Object
 * @param eventType | Object, EVENT_TYPE
 * @return {Object}
 */
export const formatTrackData = ({ pageTitle = null, content = null, pageData = null, behaviorName = null, eventParams = null, eventKey = null, eventType = {}, noEventTypeText }) => {
  const curPageTitle = pageTitle || document.title;
  let eventNameArr = curPageTitle && curPageTitle.length > 0 ? [curPageTitle] : [];
  content && eventNameArr.push(content);
  !noEventTypeText && eventType.label && eventNameArr.push(eventType.label);

  const { title = '', version = '', pageId = '', layoutCode = '' } = pageData || {};
  const { userGroupCode = '', userGroupName = '', grayScaleCode = '', grayScaleName = '', materialCode = '', materialName = '' } = eventParams || {};
  let newEventParams = {
    pge_nam: title || curPageTitle, // 页面名称
    event_key: eventKey || '', // 事件ID
    layout_id: layoutCode, // 布局ID
    layout_vsn: version, // 布局版本
    pge_id: pageId, // 页面ID
    matri_code: materialCode, // 素材code
    matri_nam: materialName, // 素材名称
    gray_scale_code: grayScaleCode, // 灰度code
    gray_scale: grayScaleName, // 灰度名称
    sub_user_group_code: userGroupCode, // 子客群code
    sub_user_group: userGroupName, // 子客群名称
  };
  newEventParams = eventParams && eventParams.componentType ? specialComponent(eventParams, newEventParams) : newEventParams;
  // pageData和eventParams都不存在的情况下, eventParams传空，否则传newEventParams
  newEventParams = pageData || eventParams ? newEventParams : {};

  return {
    eventName: eventNameArr.join('_'),
    behaviorName: behaviorName,
    eventParams: newEventParams,
    eventKey: eventKey,
    eventType: eventType.val,
  };
};

/**
 * 处理组件eventParams, 个别组件的特殊值
 * 任务中心：task_name
 * 贷款超市：loc_code、prod_name
 * 快捷入口：loc_code
 * 轮播图：loc_code
 * 图片：loc_code
 * popup: coup_name
 * 标题：matri_nam（纯图片：素材名称，非纯图片：主标题文本）
 */
export const specialComponent = (eventParams, newEventParams) => {
  const { componentType, trackName = '', componentStyle, title, contCode, locCode, name, couponName } = eventParams;
  switch (componentType) {
    case COMPONENT_TYPE.TASK_CENTER:
      return {
        ...newEventParams,
        task_name: trackName,
      };
    case COMPONENT_TYPE.LOAN_MARKET:
      return {
        ...newEventParams,
        loc_code: locCode,
        prod_name: name,
      };
    case COMPONENT_TYPE.SHORTCUT_ENTRY:
    case COMPONENT_TYPE.BANNER:
    case COMPONENT_TYPE.IMAGE:
      return contCode
        ? {
            ...newEventParams,
            cont_code: contCode,
          }
        : {
            ...newEventParams,
            loc_code: locCode,
          };
    case COMPONENT_TYPE.POPUP_V2:
      if (couponName) {
        newEventParams.coup_name = couponName;
      }
      return newEventParams;
    case COMPONENT_TYPE.TITLE_BAR:
      // 标题 matri_nam 纯图片：素材名称，非纯图片：主标题文本
      if (componentStyle === 'CUSTOMIZE') {
        newEventParams.matri_nam = title;
      }
      return {
        ...newEventParams,
        cont_code: contCode,
      };
    default:
      return newEventParams;
  }
};
