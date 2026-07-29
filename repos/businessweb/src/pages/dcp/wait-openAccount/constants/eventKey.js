/**
 * @description 埋点key
 */
const EVENT_KEY = {
  PAGE_EXPLOSURE: '47d4db36-d9fa-46b2-9c3d-7ff743348e61', //{⻚⾯名称/pageName}_⻚⾯曝光
  PAGE_WATI_EXPLOSURE: 'fbb350c6-0559-4976-b0c0-706a02abb2fb', //{⻚⾯名称/pageName}_{开户未出结果}_⻚⾯曝光
  BACK_CLICK: 'bf9458d7-da56-4f94-9a85-9e899e6a5411', // 还享花-开户-结果⻚_{开户成功/开户中}_退出_点击
  BACK_INTERCEPT_EXPLOSURE: '3e45939c-3c62-4473-b74b-52fa13159164', // {⻚⾯名称/pageName}_开户中_退出拦截弹窗_曝光
  BACK_INTERCEPT_BTN_CLICK: '62c83c11-1e59-4712-819f-4e31b28a9d43', // 还享花-开户-结果⻚_开户中_退出拦截弹窗_{按钮文案}_点击

  COURSE_EXPLOSURE: '565193bd-5832-45c4-ae89-f5293e168b65', // 还享花-开户-结果⻚_{开户成功/开户中}_{微信教程/支付宝教程}_曝光
};

export default EVENT_KEY;
