import EventType from './eventType';

const { EVENT_TYPE } = EventType;

const e2e = {
  e2e_1: (trackData) => ({
    eventName: '还款卡片_跳转还款记录点击',
    eventParams: {
      componentName: 'REPAY_CARD',
      // url: "xxx", // 跳转链接地址
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_2: (trackData) => ({
    eventName: '还款卡片_修改还款银行卡点击',
    eventParams: {
      componentName: 'REPAY_CARD',
      ...trackData,
      // url: "xxx", // 跳转链接地址
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_3: (trackData) => ({
    eventName: '待还账单列表_勾选点击',
    eventParams: {
      componentName: 'REPAY_BILL_LIST',
      ...trackData,
      // "status": "SELECT|UNSELECT", // 当前是勾选还是取消勾选
      // "value": "xxx", // 当前勾选值
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_4: (trackData) => ({
    eventName: '待还账单列表_全选点击',
    eventParams: {
      componentName: 'REPAY_BILL_LIST',
      ...trackData,
      // "status": "SELECT|UNSELECT", // 当前是勾选还是取消勾选
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_5: (trackData) => ({
    eventName: '待还账单列表_分期详细展开点击',
    eventParams: {
      componentName: 'REPAY_BILL_LIST',
      ...trackData,
      // "status": "EXPAND|PACKUP", // 当前是展开还是收起
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_6: (trackData) => ({
    eventName: '修改还款金额_修改金额点击',
    eventParams: {
      componentName: 'ModifyRepayAccount',
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_7: (trackData) => ({
    eventName: '修改还款金额_全部归还点击',
    eventParams: {
      componentName: 'ModifyRepayAccount',
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_8: (trackData) => ({
    eventName: '修改还款金额_输入金额聚焦',
    eventParams: {
      componentName: 'ModifyRepayAccount',
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.INPUT_FOCUS,
  }),
  e2e_9: (trackData) => ({
    eventName: '修改还款金额_输入金额失焦',
    eventParams: {
      componentName: 'ModifyRepayAccount',
      ...trackData,
      // "timecost": 1000 // 处理耗时，单位毫秒
    },
    eventTypeObj: EVENT_TYPE.INPUT_BLUR,
  }),
  e2e_10: (trackData) => ({
    eventName: '选择还款方式_选择项点击',
    eventParams: {
      componentName: 'REPAY_MOTHOD',
      ...trackData,
      // "value": "", // 当前选中的还款方式
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_11: (trackData) => ({
    eventName: '选择还款方式_储蓄卡列表展开收起点击',
    eventParams: {
      componentName: 'REPAY_MOTHOD',
      ...trackData,
      // "status": "EXPAND|PACKUP", // 当前是展开还是收起
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_12: (trackData) => ({
    eventName: '选择还款方式_储蓄卡列表选择项点击',
    eventParams: {
      componentName: 'REPAY_MOTHOD',
      ...trackData,
      // "value": "", // 当前选中的还款储蓄卡的值
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_13: (trackData) => ({
    eventName: '选择还款方式_新增还款储蓄卡点击',
    eventParams: {
      componentName: 'REPAY_MOTHOD',
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_14: (trackData) => ({
    eventName: `还款结果_${trackData.btnText}点击`,
    eventParams: {
      componentName: 'REPAY_RESULT',
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  // 通用UI埋点
  e2e_15: () => ({
    eventName: '导航栏_返回点击',
    eventParams: {
      componentName: 'NAVIGATION_BAR',
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_16: (trackData) => ({
    eventName: '导航栏_功能按钮点击',
    eventParams: {
      componentName: 'NAVIGATION_BAR',
      // "buttonText": "在线客服" // 被点击按钮的文字
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_17: (trackData) => ({
    eventName: '通告栏_跳转链接点击',
    eventParams: {
      componentName: 'NOTICE_BAR',
      // "url": "xxx", // 跳转链接地址
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_18: (trackData) => ({
    eventName: '标签页_切换Tab标签',
    eventParams: {
      componentName: 'TABS',
      // "contentText": "七日待还", // 对应的文本值
      // "index": 0, // 对应索引
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_19: (trackData) => ({
    eventName: '手机验证码_获取手机验证码点击',
    eventParams: {
      componentName: 'MOBILE_VERIFY_CODE',
      // "times": 0, // 获取验证码次数
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_20: (trackData) => ({
    eventName: '手机验证码_手机验证码输入框聚焦',
    eventParams: {
      componentName: 'MOBILE_VERIFY_CODE',
      // "bizKey": "", // 什么业务获取手机验证码
      // "timecost": 1000 // 处理耗时，单位毫秒
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.INPUT_FOCUS,
  }),
  e2e_21: (trackData) => ({
    eventName: '手机验证码_手机验证码输入框失焦',
    eventParams: {
      componentName: 'MOBILE_VERIFY_CODE',
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.INPUT_BLUR,
  }),
  e2e_22: (trackData) => ({
    eventName: '模态弹窗_右上角关闭按钮点击',
    eventParams: {
      componentName: 'MODAL',
      // "bizKey": "xxx 业务", // 什么业务的模态弹窗
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_23: (trackData) => ({
    eventName: '模态弹窗_遮罩背景点击',
    eventParams: {
      componentName: 'MODAL',
      // "bizKey": "xxx 业务", // 什么业务的模态弹窗
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_24: (trackData) => ({
    eventName: '模态弹窗_主按钮点击',
    eventParams: {
      componentName: 'MODAL',
      // "bizKey": "xxx 业务", // 什么业务的模态弹窗
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
  e2e_25: (trackData) => ({
    eventName: '模态弹窗_副按钮点击',
    eventParams: {
      componentName: 'MODAL',
      // "bizKey": "xxx 业务", // 什么业务的模态弹窗
      ...trackData,
    },
    eventTypeObj: EVENT_TYPE.CLICK,
  }),
};

export default {
  e2e,
};
