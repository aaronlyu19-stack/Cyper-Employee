import { EVENT_TYPE } from '@/constant';

const confirmPageName = '还款确认页';
const amountPageName = '还款流程_输入还款金额页';
const reaultPageName = '还款结果页';
const publicPageName = '线下还款页';

export const REPAY_CONFIRM_POINT = {
  POINT_1: `${confirmPageName}_在线客服`,
  POINT_2_1: `${confirmPageName}_金额明细_明细`,
  POINT_2_2: `${confirmPageName}_金额明细_无明细`,
  POINT_3_1: `${confirmPageName}_还款提示_提示`,
  POINT_3_2: `${confirmPageName}_还款提示_无提示`,
  POINT_4_1: `${confirmPageName}_查看明细`,
  POINT_4_2: `${confirmPageName}_收起明细`,
  POINT_5: `${confirmPageName}_储蓄卡支付`,
  POINT_6_1: `${confirmPageName}_储蓄卡支付_展开银行卡列表`,
  POINT_6_2: `${confirmPageName}_储蓄卡支付_收起银行卡列表`,
  POINT_7: `${confirmPageName}_储蓄卡支付_更改还款储蓄卡`,
  POINT_8: `${confirmPageName}_储蓄卡支付_还款储蓄卡置灰`,
  POINT_9: `${confirmPageName}_储蓄卡支付_添加还款储蓄卡`,
  POINT_10_1: `${confirmPageName}_微信支付_露出`,
  POINT_10_2: `${confirmPageName}_微信支付_不露出`,
  POINT_11: `${confirmPageName}_微信支付`,
  POINT_12: `${confirmPageName}_提前结清微信支付弹窗`,
  POINT_13: `${confirmPageName}_提前结清微信支付弹窗_去微信还款`,
  POINT_14: `${confirmPageName}_输入验证码`,
  POINT_15: `${confirmPageName}_输入验证码完成`,
  POINT_16_1: `${confirmPageName}_获取验证码`,
  POINT_16_2: `${confirmPageName}_重新获取`,
  POINT_17: `${confirmPageName}_提交`,
  POINT_18_1: `${confirmPageName}_支付宝支付_露出`,
  POINT_18_2: `${confirmPageName}_支付宝支付_不露出`,

  REPAY_SUCCESS: `${confirmPageName}_储蓄卡还款_还款结果_成功`,
  REPAY_FAILED: `${confirmPageName}_储蓄卡还款_还款结果_失败`,
  REPAY_PAYING: `${confirmPageName}_储蓄卡还款_还款结果_处理中`,
  ALIPAY_SUCCESS: `${confirmPageName}_支付宝还款_还款结果_成功`,
  ALIPAY_FAILED: `${confirmPageName}_支付宝_还款结果_失败`,
  ALIPAY_CANCEL: `${confirmPageName}_支付宝_还款结果_取消`,
  POINT_19: `${confirmPageName}_验证码为空提示`,
  POINT_20: `${confirmPageName}_拦截弹窗_我知道了`,
  POINT_21_1: `${confirmPageName}_溢缴款抵扣_勾选`,
  POINT_21_2: `${confirmPageName}_溢缴款抵扣_取消勾选`,
  POINT_22: `${confirmPageName}_还款优惠券`,
  POINT_23: `${confirmPageName}_支付宝支付`,
  POINT_24_1: `${confirmPageName}_支付宝还款_勾选`,
  POINT_24_2: `${confirmPageName}_支付宝还款_取消勾选`,
  POINT_25_1: `${confirmPageName}_支付宝还款_提交`,
  POINT_25_2: `${confirmPageName}_微信还款_提交`,

  // 对应埋点id:213 页面id:605 606
  POINT_605_0: `${confirmPageName}_线下还款_曝光`,
  POINT_605_1: `${confirmPageName}_线下还款_勾选`,
  POINT_605_2: `${confirmPageName}_线下还款_去线下还款_点击`,

  CHANGE_AMOUNT: `${confirmPageName}_灵活还款_修改金额按钮_点击`,

  POINT_606_0: `${publicPageName}_页面曝光`,
  POINT_606_1: `${publicPageName}_返回`,
  POINT_606_2: `${publicPageName}_返回确认弹窗_曝光`,
  POINT_606_4: `${publicPageName}_重复还款提示弹窗_曝光`,
  POINT_606_6: `${publicPageName}_我已完成汇款_点击`,
  POINT_606_7: `${publicPageName}_我已完成汇款确认弹窗_曝光`,
  POINT_606_8: `${publicPageName}_我已完成汇款确认弹窗_我已完成汇款`,
  POINT_606_9: `${publicPageName}_汇款遇到问题_点击`,

  // 修改金额页面埋点
  AMOUNT_EXPOSE: `${amountPageName}_灵活还款_页面曝光`,
  AMOUNT_ALL_CLICK: `${amountPageName}_灵活还款_全部归还_点击`,
  AMOUNT_FOCUS: `${amountPageName}_灵活还款_输入框_编辑`,
  AMOUNT_EDITED: `${amountPageName}_灵活还款_输入框_编辑完成`,
  AMOUNT_PLAN_EXPOSE: `${amountPageName}_灵活还款_还款计划_曝光`,
  AMOUNT_PLAN_CLICK: `${amountPageName}_灵活还款_还款计划_点击`,
  AMOUNT_PLAN_DETAIL_EXPLOSE: `${amountPageName}_灵活还款_还款计划详情_曝光`,
  AMOUNT_PLAN_DETAIL_CLOSE: `${amountPageName}_灵活还款_还款计划详情_关闭`,
  AMOUNT_CONFIRM_CLICK: `${amountPageName}_灵活还款_确认_点击`,
  AMOUNT_CONFIRM_SUCCESS: `${amountPageName}_灵活还款_确认_成功`,
  AMOUNT_CONFIRM_FAIL: `${amountPageName}_灵活还款_确认_`, // 拼接失败原因
  AMOUNT_BACK: `${amountPageName}_灵活还款_返回按钮_点击`,

  // 修改手机号埋点 对应埋点id：781 对应页面id：192
  CHANGE_MOBILE: `${confirmPageName}_修改手机号_修改_点击`,
  DISABLE_ADD_CREDITCARD_EXPOSE: `${confirmPageName}_不支持新增卡_曝光`,
  DISABLE_ADD_CREDITCARD_CLICK: `${confirmPageName}_不支持新增卡_点击`,
  DISABLE_MODALE_EXPOSE: `${confirmPageName}_不支持新增卡_弹窗说明_曝光`,
};

export const REPAY_RESULT_POINT = {
  REPAY_SUCCESS: `${reaultPageName}_还款反馈_还款成功`,
  REPAY_PAYING: `${reaultPageName}_还款反馈_还款处理中`,
  POINT_1: `${reaultPageName}_提前结清提示_返现`,
  POINT_2: `${reaultPageName}_提前结清提示_减免`,
  POINT_3: `${reaultPageName}_引导栏位_去下载`,
  POINT_4: `${reaultPageName}_引导栏位_去领取`,
  POINT_5: `${reaultPageName}_还款处理中_loading`,
};

// http://moka.dmz.prod.caijj.net/trackingui/#/demand-center?_shMenuId=EN7M95D3C629444B4252B03192CC38774850
export const REPAY_CONFIRM_SIX_POINT = {
  POINT_1: {
    eventName: `${confirmPageName}_顶部跑马灯_页面曝光`,
    eventKey: 'ca6f2e3f-b865-42a1-8b02-a5052ffb86ca',
    eventType: EVENT_TYPE.EXPLOSURE.val,
  },
  POINT_2: {
    eventName: `${confirmPageName}_提前结清违约金_元素曝光`,
    eventKey: '733f8be6-7c68-4feb-a8bd-dd92e199c216',
    eventType: EVENT_TYPE.EXPLOSURE.val,
  },
  POINT_3: {
    eventName: `${confirmPageName}_还款返现_元素曝光`,
    eventKey: '38bdc408-c719-4f07-9e37-6104bab60eff',
    eventType: EVENT_TYPE.EXPLOSURE.val,
  },
};

export const NEW_CONFIRM_EVENT = {
  POINT_1: {
    eventName: `${confirmPageName}_短信验证码弹窗_元素曝光`,
    eventKey: '68b19122-987a-446f-9963-228a4e9f37b5',
    eventType: EVENT_TYPE.EXPLOSURE.val,
  },
  POINT_2: {
    eventName: `${confirmPageName}_查看还款明细_元素点击`,
    eventKey: '596c084b-fc8f-408f-9585-2c02ade949d0',
    eventType: EVENT_TYPE.CLICK.val,
  },
  POINT_3: {
    eventName: `${confirmPageName}_短信弹窗更换手机号_元素点击`,
    eventKey: 'fc963c50-c5f1-4151-aad8-54ffaa224106',
    eventType: EVENT_TYPE.CLICK.val,
  },
  POINT_4: {
    eventName: `${confirmPageName}_短信弹窗提交动码成功_元素点击`,
    eventKey: '7d4ef2ce-5a05-4fcd-97bb-4e7618960155',
    eventType: EVENT_TYPE.CLICK.val,
  },
  POINT_5: {
    eventName: `${confirmPageName}_短信弹窗提交动码失败_元素点击`,
    eventKey: 'ac069c25-6d67-4e79-a1a7-64362db63810',
    eventType: EVENT_TYPE.CLICK.val,
  },
  POINT_6: {
    eventName: `${confirmPageName}_短信验证码弹窗重新发送动码_元素点击`,
    eventKey: 'ba674380-5893-4db8-b228-5f8977345bf1',
    eventType: EVENT_TYPE.CLICK.val,
  },
  POINT_7: {
    eventName: `${confirmPageName}_短信验证码弹窗关闭_元素点击`,
    eventKey: 'c1b11a28-6380-4fdb-a7d1-50898ebea56e',
    eventType: EVENT_TYPE.CLICK.val,
  },
  POINT_8: {
    eventName: `${confirmPageName}_因还款失败返回该页面_页面曝光`,
    eventKey: '1adbab38-c282-45cc-b532-43d10fc815cf',
    eventType: EVENT_TYPE.EXPLOSURE.val,
  },
};
