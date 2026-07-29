/**
 * @description 埋点key
 */
const EVENT_KEY = {
  PAGE_EXPLOSURE: 'ce793407-e4ed-4788-a8c2-9d5e278ea3a8', //{⻚⾯名称/pageName}_⻚⾯曝光
  BACK_CLICK: 'f35a3421-2ce8-4068-bcf7-c73247f1ad21', //还享花-引导⻚_退出_点击
  XY_SELECT_CLICK: 'ef7084e9-efe8-41ee-b6e4-2a7c1e33e88f', //还享花-引导⻚_协议勾选框_{勾选/取消勾选}_点击
  XY_URL_CLICK: '7a4387eb-490e-482c-91cb-25abf32808b1', //还享花-引导⻚_协议链接_点击
  BUTTON_CLICK: '8d725f4b-a5c8-43db-8324-194bc057016a', //还享花-引导⻚_{底部按钮文案}_点击

  XIEYI_UNSELECT_EXPLOSURE: '701ea328-2497-476f-a812-1bf719ab43ec', //还享花-引导⻚_协议未勾选提示弹框_曝光
  XIEYI_UNSELECT_CLICK: '74748f72-f4ed-46ef-9dbe-c5f1f05e0e54', //还享花-引导⻚_协议未勾选提示弹框_点击

  BACK_EXPLOSURE: 'a0382248-26c5-48c3-85ac-fa0b5b5828cb', //{⻚面名称}_退出拦截弹窗_曝光
  BACK_BTN_CLICK: '4d3e15ea-cec1-42e6-be36-c23d17e4c198', //{⻚面名称}_退出拦截弹窗_{按钮文案}_点击

  BAN_XIEYI_EXPLOSURE: '95e37ccf-695d-452f-b7b2-993a3cb7bedb', //还享花-引导⻚_协议弹窗_⻚面曝光
  BAN_XIEYI_CLOSE: '3ff89d48-d2e3-4a79-b590-ffc52c72aa22', //还享花-引导⻚_协议弹窗_退出点击
  BAN_BTN_CLICK: '565cfe85-3511-44dc-942f-772a613fdfe1', //还享花-引导⻚_协议弹窗_{底部按钮文案}_点击
};

export default EVENT_KEY;
