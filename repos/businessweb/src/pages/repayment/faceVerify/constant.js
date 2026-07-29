/**
 * @description 人脸识别相关常量
 */
export const FACE_RECOGNITION = {
  PROCESS: 'FACE_RECOGNIZE',
  SUPPLIER: {
    ST: {
      key: 'ST',
      value: '商汤',
    },
    TC: {
      key: 'TC',
      value: '腾讯云',
    },
    YT: {
      key: 'YT',
      value: '依图',
    },
    MEGVII: {
      key: 'MEGVII',
      value: 'face++',
    },
    YUAN_LI: {
      key: 'YUAN_LI',
      value: '原力',
    },
  },
  TC_SDK_PARAMS_URL: '/commonbff/supplier/liveness/sdk/params/tc',
  MEGVII_SDK_PARAMS_URL: '/commonbff/supplier/liveness/sdk/params/megvii',
  YUAN_LI_SDK_PARAMS_URL: '/commonbff/supplier/liveness/sdk/params/yuan_li', // https://wiki.caijj.net/pages/viewpage.action?pageId=376709891
  FAIL_DIALOG: {
    FAIL_CONTENT: '人脸识别失败，别紧张，多试几次吧', // 识别失败提示
    CONFIRM_TEXT: '重新识别',
    CANCEL_TEXT: '放弃申请',
  },
  FAIL_CODE: {
    // VERIFY_SUCCESS: 0, // 识别成功
    // UPLOAD_SUCCESS: 0, // 上传成功
    AUTHORIZATION_FAIL: 1, // 授权失败
    VERIFY_FAIL: 2, // 人脸识别失败
    USER_CANCEL: 3, // 用户取消
    LOSE_IMAGE_FAIL: 4, // upload时，根据key找不到识别资源
    UPLOAD_FAIL: 5, // 上传失败
    SDK_INIT_FAIL: 6, // 初始化供应商失败
  },
  SUBMIT_CODE: {
    SIGN_OUT: 1041958, // 注销用户
  },
  FACE_LOG_STATUS: {
    INIT_FAIL: {
      result: 'INIT',
      desc: '轻资产提额人脸初始化失败',
    },
  },
  SUPPLIER_KEY_CONFIG: {
    ST: {
      cameraMode: '$face_st_camera_mode',
      livenessData: '$face_st_liveness_data',
      queryImages: '$face_st_query_images',

      faceImages: '$face_st_query_images',
      faceData: '$face_st_liveness_data',
    },
    TC: {
      liveRate: '$face_tc_live_rate',
      similarity: '$face_tc_similarity',
      userImageString: '$face_tc_user_image_string',

      sign: '$face_tc_sign',
      isDetected: 1,
      orderNo: '$face_tc_user_order_no',
      livingType: '$face_tc_user_living_type',
    },
    MEGVII: {
      livenessData: '$face_megvii_liveness_data',
      livenessFile: '$face_megvii_liveness_file',
      bizToken: '$face_megvii_liveness_token',
    },
    YUAN_LI: {
      livenessData: '$face_megvii_liveness_data',
      livenessFile: '$face_megvii_liveness_file',
      bizToken: '$face_megvii_liveness_token',
    },
  },
};

/**
 * REPAYMENT 还款
 * PROTOCOL_LOOK 借款协议查看
 * REPAYMENT_H5 dmlife环境的还款人脸场景值
 * LOAN_ADD_CHECK_FACE 极速借款人脸
 */
export const FACE_SCENE_LIST = {
  PROTOCOL_LOOK: 'PROTOCOL_LOOK',
  REPAYMENT: 'REPAYMENT',
  REPAYMENT_H5: 'REPAYMENT_H5',
  LOAN_ADD_CHECK_FACE: 'LOAN_ADD_CHECK_FACE',
  NEGOTIATE_REPAYMENT_H5: 'NEGOTIATE_REPAYMENT_H5',
};

export const CONFIG_BY_SCENE = {
  [FACE_SCENE_LIST.REPAYMENT]: {
    scene: 'REPAYMENT',
    action: 'REPAYMENT_FACE_CHECK',
    stage: 'REPAYMENT',
    subStage: 'REPAYMENT',
  },
  [FACE_SCENE_LIST.REPAYMENT_H5]: {
    scene: 'REPAYMENT',
    action: 'REPAYMENT_FACE_CHECK',
    stage: 'REPAYMENT',
    subStage: 'REPAYMENT',
  },
  [FACE_SCENE_LIST.PROTOCOL_LOOK]: {
    scene: 'PROTOCOL_LOOK',
    action: 'PROTOCOL_LOOK',
    stage: 'ABOUT_PAGE',
    subStage: 'PROTOCOL_LOOK',
  },
  [FACE_SCENE_LIST.LOAN_ADD_CHECK_FACE]: {
    scene: 'LOAN_ADD_CHECK_FACE',
    action: 'LOAN',
    stage: 'LOAN',
    subStage: 'LOAN',
  },
  [FACE_SCENE_LIST.NEGOTIATE_REPAYMENT_H5]: {
    scene: 'NEGOTIATE_REPAYMENT_H5',
    action: 'NEGOTIATE_REPAYMENT',
    stage: 'NEGOTIATE_REPAYMENT',
    subStage: 'NEGOTIATE_REPAYMENT',
  },
};
// stage 环节；subStage 子环节；action：业务行为
