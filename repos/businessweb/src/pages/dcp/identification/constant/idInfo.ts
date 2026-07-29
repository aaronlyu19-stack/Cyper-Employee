/**
 * @description 身份证识别相关常量
 */
export const ID_RECOGNITION = {
  SCENE: 'APPLY',
  PROCESS: 'IDENTIFICATION_CARD',
  SUPPLIER: {
    ST: {
      key: 'ST',
      value: '商汤',
    },
    TC: {
      key: 'TC',
      value: '腾讯云',
    },
    YUAN_LI: {
      key: 'YUAN_LI',
      value: '原力',
    },
  },
  tcSdkParamsUrl: '/commonbff/supplier/idcard/sdk/params/tc',
  megviiSdkParamsUrl: '/commonbff/supplier/idcard/sdk/params/megvii',
  yuanLiSdkParamsUrl: '/commonbff/supplier/idcard/sdk/params/yuan_li', // https://wiki.caijj.net/pages/viewpage.action?pageId=376709891
  ID_SIDE: {
    front: 1,
    back: 2,
  },
  MODE: {
    ALBUM: 'ALBUM',
    SDK: 'SDK',
  },
  SCAN_ERROR_MESSAGE: '身份证照片识别失败，请重新拍摄',
  SCAN_ERROR_CANCEL_BUTTON_TEXT: '取消',
  SCAN_ERROR_CONFIRM_BUTTON_TEXT: '重新识别',
  NON_EDITABLE_TOAST_TEXT: '该信息不可修改，如有误可重新识别',
  ID_CARD_FRONT_REQUIRED: '请识别身份证人像面',
  ID_CARD_BACK_REQUIRED: '请识别身份证国徽面',
  ID_CARD_REQUIRED: '请识别身份证，并完善信息',
} as const;
