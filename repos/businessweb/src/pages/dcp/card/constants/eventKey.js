/**
 * @description 埋点key
 */
const EVENT_KEY = {
  PAGE_EXPLOSURE: '007a629c-62f5-4951-8423-cea740b66a8d', // {⻚⾯名称/pageName}_⻚⾯曝光
  PAGE_EXIT_CLICK: '0d0749a1-eed0-46ab-83a9-d739db6c3563', // 还享花-开户-激活信息确认_退出_点击
  BANK_LIST_CLICK: '32c021bc-2edc-4bc0-81a5-09ab4f1cabd4', // 还享花-开户-激活信息确认_⽀持储蓄卡说明_点击
  BANK_INFO_CLICK: '2a7457b6-9d27-4330-8d67-41eed1fe108c', // 还享花-开户-激活信息确认_储蓄卡栏位_点击
  BANK_POPOUT_EXPLOSURE: 'e1fe5c1f-6426-4019-9e66-1d39d5d29f4a', // 还享花-开户-激活信息确认_储蓄卡选择半屏弹层_曝光
  BANK_POPOUT_CLOSE_CLICK: '3bf703b5-ef2c-424d-bb87-b12b38b1c3f9', // 还享花-开户-激活信息确认_储蓄卡选择半屏弹层_关闭_点击
  BANK_POPOUT_SELECT_CLICK: '0ea50b1f-e4e8-48f1-adf6-fdcef9974a73', // 还享花-开户-激活信息确认_储蓄卡选择半屏弹层_储蓄卡选择_点击
  BANK_POPOUT_ADD_CLICK: '33e043e2-91f6-4fb5-8795-acea8c339527', // 还享花-开户-激活信息确认_储蓄卡选择半屏弹层_添加储蓄卡_点击

  MOBILE_CLICK_FOR_EDIT: '3baad1b3-cb8a-4ae6-8d2f-1d5b09a97a04', // 还享花-开户-激活信息确认_预留手机号_文本框编辑
  MOBILE_CODE_CLICK: '46ae9fbc-c70a-4961-a714-05855bbb5281', // 还享花-开户-激活信息确认_获取验证码_点击
  MOBILE_CODE_RESULT: '437602f5-9be6-406b-be0d-7e9764dad36c', // 还享花-开户-激活信息确认_获取验证码_返回结果_{成功/失败}
  MOBILE_CODE_CLICK_FOR_EDIT: 'a416e346-966f-4bb7-8a15-3d6362dd6224', // 还享花-开户-激活信息确认_输入验证码_文本框编辑

  STAGE_CLICK: '33b29a6a-bed9-47be-8688-0032016a1e10', // 还享花-开户-激活信息确认_分期选择_点击
  STAGE_POPOUT_EXPLOSURE: '2fd981b5-d419-40d0-881a-61cc5b72e70a', // 还享花-开户-激活信息确认_分期选择半屏弹层_曝光
  STAGE_POPOUT_CLOSE_CLICK: '2713e1e5-b74a-4834-8311-2ecb48c0e478', // 还享花-开户-激活信息确认_分期选择半屏弹层_关闭_点击
  STAGE_POPOUT_SELECT_CLICK: '341875e2-a9ad-4117-9585-5b86db222a69', // 还享花-开户-激活信息确认_分期选择半屏弹层_选择期数_点击
  STAGE_POPOUT_TRY_CLICK: '183a47ff-b222-4cdf-bc60-92622f2b087a', // 还享花-开户-激活信息确认_分期选择半屏弹层_试一试_点击
  STAGE_POPOUT_SUBMIT_CLICK: 'b7622082-7a8f-47c9-bc9f-b1767ce938b9', // 还享花-开户-激活信息确认_分期选择半屏弹层_确定_点击

  OCC_CLICK: 'fba98b56-dec2-4ee6-8e33-be19660aed3b', // 还享花-开户-激活信息确认_职业_点击
  OCC_POPOUT_EXPLOSURE: '2e6646f8-fb71-4ff2-9fd7-ad1347661c77', // 还享花-开户-激活信息确认_职业选择半屏弹层_曝光
  OCC_POPOUT_CLOSE_CLICK: 'c18846b1-a2f2-40a4-a1ea-40e10d811457', // 还享花-开户-激活信息确认_职业选择半屏弹层_关闭_点击
  OCC_POPOUT_SELECT_CLICK: 'ae032d2e-632a-458e-aae0-76427587fe4d', // 还享花-开户-激活信息确认_职业类型选择半屏弹层_选择职业_点击

  PAGE_CHECKED_CLICK: 'eb92a718-cd0a-4b46-9236-d8b9d2662ba3', // 还享花-开户-银行卡实名认证⻚_信息确认勾选框_{勾选/取消勾选}_点击
  PAGE_EXPLAIN_CLICK: '64315896-67f8-4c2e-ae26-7c505c19398a', // {⻚⾯名称/pageName}_信息确认说明_点击
  PAGE_BUTTON_CLICK: '0ea99f41-044c-4f77-9831-a8a810b34c8f', // 还享花-开户-激活信息确认_{底部按钮文案}_点击
  PAGE_BUTTON_RESULT: '71107a57-7439-494c-b612-33081ba82d93', // 还享花-开户-激活信息确认_{底部按钮文案}_返回结果_{成功/失败}
  PAGE_EXIT_POPOUT_EXPLOSURE: '03ce9193-ec66-4c3e-91d3-8f3240b1a66a', // 还享花-开户-激活信息确认_退出拦截弹窗_曝光
  PAGE_EXIT_POPOUT_BUTTON_CLICK: '2ba5100b-4aca-4ccd-8855-e8cee17a63d3', // 还享花-开户-激活信息确认_退出拦截弹窗_{按钮文案}_点击

  // -------旧埋点-------
  STAGE_CONFIRM_EXPLOSURE: 'a3849401-8ad9-442a-96f0-bbee035a2be0', // 还享花-开户-激活信息确认_分期选择半屏弹层温馨提示_曝光
  STAGE_CONFIRM_CANCEL_CLICK: 'd19a679b-bc5f-47f1-8084-d84c60d9087d', // 还享花-开户-激活信息确认_分期选择半屏弹层温馨提示_我再想想
  STAGE_CONFIRM_OK_CLICK: '5d7f8839-16bf-4671-a0ed-af0c0d1e07ab', // 还享花-开户-激活信息确认_分期选择半屏弹层温馨提示_确认修改
  // -------END
};

export default EVENT_KEY;
