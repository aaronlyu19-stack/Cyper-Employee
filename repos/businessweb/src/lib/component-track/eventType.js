/**
 * @description: 埋点事件类型
 * http://wiki.caijj.net/pages/viewpage.action?pageId=74809386
 */
const EVENT_TYPE = {
  CLICK: {
    val: '$click',
    label: '点击',
  },
  INPUT_FOCUS: {
    val: '$focus',
    label: '聚焦',
  },
  INPUT_BLUR: {
    val: '$blur',
    label: '失焦',
  },
};
export default {
  EVENT_TYPE,
};
