/**
 * @description 埋点key
 */
const EVENT_KEY = {
  BANNER_EXPOSURE: '1da334f0-85d1-4efb-8166-ac3c1c70075a', // {页面名称}_轮播图_曝光
  BANNER_TRACK_CLICK: 'fcb8e193-1231-4010-a933-a461bac425d9', // {页面名称}_轮播图_{素材名称}_点击图片
  BANNER_TRACK_EXPOSURE: '9a86bb2b-158f-4d4b-a170-f5d12b7c40dc', // {页面名称}_轮播图_{素材名称}_曝光
  FINANCIAL_CARD_STAGE_CLICK: '5859a81c-5d47-40ca-a925-08e71d48732a', // 还享花_主页_分期设置_点击
  FINANCIAL_CARD_MY_BILL_CLICK: 'c4f8d983-484b-46e4-95c0-bba9fc3cd261', // 还享花_主页_我的账单_点击
  FINANCIAL_CARD_FAST_REPAY_CLICK: '78df5e48-19ca-4997-9aac-635f932fb067', // 还享花_主页_快速还款_点击
  FINANCIAL_CARD_COUPON_CLICK: 'ba57e2ff-4103-449a-8ab6-de03fe46741a', // 还享花_主页_优惠券_点击
  FINANCIAL_CARD_OVERPAYMENT_CLICK: '9d2836a5-7044-49c2-bb83-6b9518cd40b0', // 还享花_主页_溢缴款提现_点击
  FINANCIAL_CARD_TEMP_LIMIT_CLICK: '5d5593a9-3afa-45cf-a65f-acbe74954c97', // 还享花_主页_临时额度_点击
  FINANCIAL_CARD_LIMIT_CLICK: '2fca097a-b661-4758-b875-1fd8bd6a284f', // 还享花_主页_可用额度_点击
  FINANCIAL_CARD_HIDDEN_CARD_CLICK: '081f8229-abad-4009-a423-dbd023985a67', // 还享花_主页_隐藏卡号_点击
  FINANCIAL_CARD_DISPLAY_CARD_CLICK: '0a2d34d8-e68b-4a8f-81b8-91cc14216b86', // 还享花_主页_显示卡号_点击
  FINANCIAL_CARD_WECHAT_CLICK: 'ff5a72a0-fb66-48b0-a896-416d6ccd965c', // 还享花_主页_去微信绑定_点击
  FINANCIAL_CARD_ALIPAY_CLICK: '57f8e2e2-fbeb-45f7-bb31-9f1b1f4ab9bc', // 还享花_主页_去支付宝绑定_点击
  IMAGE_EXPOSURE: 'aca4465b-8fd8-4158-9cf2-8e4ba1d517f0', // {页面名称}_图片_曝光
  IMAGE_TRACK_CLICK: '8a6dcd2c-f25c-46e3-ba7e-b85a0f67399e', // {页面名称}_图片_{素材名称}_点击图片
  IMAGE_TRACK_EXPOSURE: '852c3263-c0c6-4367-9b63-1cad4721e22c', // {页面名称}_图片_{素材名称}_曝光
  POPUP_TRACK_CLICK: '3f121dab-5b7f-4c05-9d9c-929c5aba8714', // {页面名称}_popup_{素材名称}_点击图片
  POPUP_TRACK_EXPOSURE: '4ad5442e-6acf-4ebb-8dfe-517e9cc8790f', // {页面名称}_popup_{素材名称}_曝光
  POPUP_TRACK_CLOSE: 'dd5373c2-2b83-4b57-8652-c2ebdbb59103', // {页面名称}_popup_{素材名称}_关闭图片
  POPUP_TRACK_COUPON_CLICK: '775391eb-91b1-4577-aa10-1aa4a2128f6a', // {页面名称}_popup_{素材名称}_{券名称}_点击
  SHORTCUT_ENTRY_EXPOSURE: '5cb4337c-ecea-4ea4-9933-6f46a01e8cf8', // {页面名称}_快捷入口_曝光
  SHORTCUT_ENTRY_TRACK_CLICK: '98b35a2a-e321-4ac3-ac6b-e1aee81b2f2d', // {页面名称}_快捷入口_{素材名称}_点击
  SHORTCUT_ENTRY_TRACK_EXPOSURE: '06d7f6be-45ef-4a66-8d03-f305e79c9436', // {页面名称}_快捷入口_{素材名称}_曝光
  TITLE_BAR_TRACK_CLICK: 'dbeab83f-c1d1-47b4-93d5-7652e8d594df', // {页面名称}_标题_{素材名称/主标题}_曝光
  TITLE_BAR_TRACK_EXPOSURE: 'a86a2dc1-c89d-4b22-9ec5-ca51eb014aec', // {页面名称}_标题_{素材名称/主标题}_点击
  BULLETIN_BOARD_TRACK_CLICK: '1a396c44-9405-49aa-a13e-007286f3c173', // {页面名称}_公告_{ 公告内容名称}_点击
  BULLETIN_BOARD_TRACK_EXPOSURE: 'a9117bf0-c10f-48a4-8ac2-673a064c0088', // {页面名称}_公告_{公告内容名称}_曝光
  PAGE_EXIT_CLICK: '1af8dd04-9bdf-444c-b784-851a0f92779d', // 还享花_主页_退出_点击
  PAGE_EXPOSURE: 'cddd0bd4-9176-466b-a029-dfa7b6834a96', // {页面名称}_页面曝光
  SAGE_PAGE_HTTP_ERROR_EXPOSURE: 'aa2d494d-aace-48d1-8e65-3e69892036e7', // {页面名称}_安全页_加载失败_曝光
  SAGE_PAGE_HTTP_ERROR_BTN_CLICK: '04cbd2ec-5ebf-482a-9881-3ca00a12e04a', // {页面名称}_安全页_重新加载_点击
  SAGE_PAGE_NO_DATA_EXPOSURE: '05de6467-5a6d-4a63-aba3-e3b82880efae', // {页面名称}_安全页_页面丢失_曝光
  STAGE_MODAL_EXPOSURE: '8d52037c-04da-4b64-bf6d-a1ad3470526b', // 还享花_主页_分期设置半屏弹层_曝光
  STAGE_MODAL_STAGE_CLICK: '5b018172-4494-4ffd-8194-8bea62ee9122', // 还享花_主页_分期设置半屏弹层_选择期数_点击 botton_nam: 选择的按钮的期数
  STAGE_MODAL_CONFIRM_BTN_CLICK: '243ca7e1-e691-48eb-9ed2-2aedea1d4384', // 还享花_主页_分期设置半屏弹层_确定_点击
  STAGE_MODAL_TRY_CLICK: '0950d184-cd02-4b8c-9b9f-4957996178e4', // 还享花_主页_分期设置半屏弹层_试一试_点击
  STAGE_MODAL_CLOSE_CLICK: 'fc4dc4d9-8cf4-422c-a36e-f1f5da25567f', // 还享花_主页_分期设置半屏弹层_关闭_点击
  STAGE_MODAL_TIPS_EXPOSURE: '1acda298-20b2-443a-bc56-b65bb1c05b55', // 还享花_主页_分期设置半屏弹层温馨提示_曝光
  STAGE_MODAL_CONSIDER_CLICK: 'bb1d26c8-3edb-4b5c-9f10-10e20ea66b28', // 还享花_主页_分期设置半屏弹层温馨提示_我再想想_点击
  STAGE_MODAL_CONFIRM_EDIT_CLICK: 'afe22e7e-dccf-4790-8d75-8eed4d65345b', // 还享花_主页_分期设置半屏弹层温馨提示_确认修改_点击
  NAVIGATION_BACK_EXPOSURE: '35486695-0abd-49ee-8d5b-2cd787ef6315', // {页面名称}_导航栏_返回_{埋点名}_曝光
  NAVIGATION_BACK_CLICK: '793585cc-2953-469e-8ddd-8e920c114590', // {页面名称}_导航栏_返回_{埋点名}_点击
  NAVIGATION_MENU_EXPOSURE: 'b03e7501-9e8c-4d4c-9a42-6de7e2dad970', // {页面名称}_导航栏_{按钮名称}_{埋点名}_曝光
  NAVIGATION_MENU_CLICK: '4bd3728f-1541-4ca9-8e48-f97461fec1f7', // {页面名称}_导航栏_{按钮名称}_{埋点名}_点击

  CARD_BUTTON_CLICK: 'c3c7459a-f5a7-458f-be92-f2d5f1dcdbf9', // {⻚⾯名称/pageName}_{按钮名称}_点击
};

// dcp改版后以下为V2版本埋点
export const EVENT_KEY_V2 = {
  PAGE_EXPOSURE: '2e7b0060-5f1b-4f19-926f-bc6dee2c7384', // {页面名称}_还享花主页_页面曝光
  CARD_BUTTON_CLICK: 'e3296e23-566f-42d7-8150-5f93f0c4c6c4', // {⻚⾯名称}_主卡片按钮_元素点击
  CARD_FUNDER_CLICK: 'db00d99e-963e-47ed-8453-2f24a05615bf', // {⻚⾯名称}_资方说明_元素点击
  CARD_QUOTA_CLICK: 'd2b5bb8b-7f66-4ae1-9a9d-66c0aee75bad', // {⻚⾯名称}_额度说明_元素点击
  CARD_DEBIT_CLICK: '3ff56590-106d-4505-9e4e-670df44a2bfc', // {⻚⾯名称}_查看卡号_元素点击
  NAVIGATION_BACK_CLICK: '4c08d82c-170d-43a4-98da-94b6a1618e0f', // {⻚⾯名称}_后退_元素点击
  NAVIGATION_ONLINE_CONSULT_CLICK: 'e4c59a0f-4137-47ac-9356-d7704a82452f', // {⻚⾯名称}_在线客服_元素点击
  TYPE_LIST_STAGE_CLICK: 'aa1229c1-ab81-4c6b-9289-fa415428662b', // {⻚⾯名称}_分期设置_元素点击
  TYPE_LIST_RECODE_CLICK: '509e9350-3fab-4951-b89a-f9f7698e1f48', // {⻚⾯名称}_查看交易记录_元素点击
  TYPE_LIST_BILL_CLICK: '1a110713-c00b-4ed0-a07e-c525d0957a1a', // {⻚⾯名称}_查看账单_元素点击
  TYPE_LIST_COUPON_CLICK: '5d883bb8-87d4-4e10-9c04-3c0a4d6ea44b', // {⻚⾯名称}_优惠券_元素点击
  FAST_REPAY_CLICK: '8075e588-50ad-4ab3-b030-517a04405c38', // {⻚⾯名称}_快速还款_元素点击
  OVERPAYMENT_CLICK: '3f89c2e3-491e-4680-abe1-116045c552ba', // {⻚⾯名称}_溢缴款提现_元素点击
};

export default EVENT_KEY;
