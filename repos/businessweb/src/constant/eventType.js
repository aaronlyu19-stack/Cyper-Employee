/**
 * @description: 埋点事件类型
 */
const EVENT_TYPE = {
  EXPLOSURE: {
    val: '$show',
    label: '曝光',
  },
  CLICK: {
    val: '$click',
    label: '点击',
  },
  ITEM_CLICK: {
    val: '$click',
    label: '选项点击',
  },
  CLICK_FOR_EDIT: {
    val: '$click',
    label: '编辑',
  },
  CHOOSE: {
    val: '$click',
    label: '选择',
  },
  DETECT: {
    val: '$click',
    label: '识别',
  },
  EDIT: {
    val: '$edit',
    label: '编辑',
  },
  INPUT_EDIT: {
    val: '$edit',
    label: '文本框编辑',
  },
  FILL: {
    val: '$edit',
    label: '填写',
  },
  RESULT: {
    val: '$result_return',
    label: '结果',
  },
  DEFAULT_RETUREN: {
    // 默认事件上传
    val: '$default_return',
    label: '',
  },
};

export { EVENT_TYPE };
