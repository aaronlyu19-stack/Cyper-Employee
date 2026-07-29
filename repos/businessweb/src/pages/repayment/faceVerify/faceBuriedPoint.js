import { FACE_SCENE_LIST } from './constant';

// 字符替换函数
export function replacePlaceholder(str, ...args) {
  let i = 0;
  return str.replace(/\{.*?\}/g, () => args[i++]);
}

/**
 * http://moka.dmz.prod.caijj.net/trackingui/#/demand-center?_shMenuId=EN7M95D3C629444B4252B03192CC38774850
 * @description 埋点key
 */
export const EVENT_TYPE = {
  EXPLOSURE: '$show',
  CLICK: '$click',
};

export const FACE_POINT_EVENT_CONFIG = {
  [FACE_SCENE_LIST.REPAYMENT]: {
    PAGE_EXPLOSURE: [
      '3a237466-8a36-46b7-875e-4cfda388f655',
      'API客户人脸识别_人脸识别_页面曝光',
    ],
    CUSTORMER_CLICK: [
      'd9440b89-e3d6-4a2f-ac1c-5f4d36bf2dd9',
      'API客户人脸识别_在线客服_元素点击',
    ],
    FACE_PROTOCOL_CLICK: [
      '999c5b77-faaf-41fb-ab05-832721c67f4f',
      'API客户人脸识别_用户人脸信息使用授权书_元素点击',
    ],
    MODAL_EXPLOSURE: [
      '39aa6821-0594-4595-9723-eff149b4fde6',
      'API客户人脸识别_失败_{话术}_元素曝光',
    ],
    MODAL_BUTTON_CLICK: [
      '20bc2659-7c1c-4a24-a34c-55915c9ad355',
      'API客户人脸识别_失败点击_{按钮}_元素点击',
    ],
  },
  [FACE_SCENE_LIST.PROTOCOL_LOOK]: {
    PAGE_EXPLOSURE: [
      '3b8d0587-9a6a-44ce-a996-4c1af647c267',
      '查看协议人脸识别_页面曝光',
    ],
    CUSTORMER_CLICK: [
      '8b1a7570-b05b-4ef9-a847-e2b353c17282',
      '查看协议人脸识别_在线客服_元素点击',
    ],
    FACE_PROTOCOL_CLICK: [
      'f5c67385-1d90-4b28-927d-b1bba0439199',
      '查看协议人脸识别_用户人脸信息使用授权书_元素点击',
    ],
    MODAL_EXPLOSURE: [
      'ee24aeee-f55c-4a1b-a6dd-a37886825434',
      '查看协议人脸识别_失败_{话术}_元素曝光',
    ],
    MODAL_BUTTON_CLICK: [
      '06c020bd-f337-4e51-b80e-8a9d618c24ab',
      '查看协议人脸识别__失败点击_{按钮}_元素点击',
    ],
  },
};

export const FACE_PAGE_NAME_CONFIG = {
  [FACE_SCENE_LIST.REPAYMENT]: 'API客户人脸识别',
  [FACE_SCENE_LIST.PROTOCOL_LOOK]: '查看协议人脸识别',
};
