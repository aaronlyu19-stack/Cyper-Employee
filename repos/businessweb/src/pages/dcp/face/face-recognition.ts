import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import shuffle from 'lodash/shuffle';

import { request } from '@/utils/request';

import Service from './services.js';

declare global {
  interface Window {
    currentRetryTimes: number | null;
    WeixinJSBridge: {
      on: (event: string, callback: (res: any) => void) => void;
    };
  }
}

/**
 * 调用客户端 人脸识别模块
 * @param params {Object}  请求参数
 * http://wiki.caijj.net/pages/viewpage.action?pageId=116987137#mPaaS-openModule%E7%BB%84%E4%BB%B6%E8%A7%84%E8%8C%83-%E4%BA%BA%E8%84%B8
 *
 * @return {*|AxiosPromise<any>|void}
 */
export const openDetectModule = (params: any) =>
  new Promise((resolve, reject) => {
    ShuheAPI.openModule({
      name: 'livenessDetectCommon',
      params,
      options: {},
      callback: (resp) => {
        const { code, data } = resp;
        if (code === 0) {
          resolve(data);
          return;
        }
        reject(resp);
      },
    });
  });

export const logSaveOrUpdate = (params: any) =>
  request('/userauth/face/log/saveOrUpdate', {
    method: 'POST',
    params,
  });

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
    SERVER_ERROR: 0, // 成功
    PERMISSION_FAIL: 1, // 授权失败
    DETECT_FAIL: 2, // 人脸识别失败
    USER_CANCEL: 3, // 用户取消
    UPLOAD_FAIL: 4, // upload时根据key取不到识别图片
    UPLOAD_RESULT_FAILE: 5, // 上传失败
    INIT_SUPPLIER_FAILE: 6, // 初始化供应商失败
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
  FACE_STEP: {
    // 人脸识别步骤
    VERIFY: 'Verify', // 识别
    UPLOAD: 'Upload', // 上传
  },
  // 创建动态配置构建函数，提高代码可维护性
  createUploadRequestConfig: () => {
    const { SUPPLIER } = FACE_RECOGNITION;
    return {
      [SUPPLIER.TC.key]: () => ({
        sign: '$face_tc_sign',
        isDetected: 1,
        orderNo: '$face_tc_user_order_no',
        livingType: '$face_tc_user_living_type',
        liveRate: '$face_tc_live_rate',
      }),
      [SUPPLIER.ST.key]: () => ({
        cameraMode: '$face_st_camera_mode',
        faceImages: '$face_st_query_images',
        faceData: '$face_st_liveness_data',
      }),
      [SUPPLIER.MEGVII.key]: () => ({}),
      [SUPPLIER.YUAN_LI.key]: () => ({}),
    };
  },

  createDetectUploadBaseParamConfig: () => {
    const { SUPPLIER } = FACE_RECOGNITION;
    return {
      [SUPPLIER.ST.key]: () => ({
        cameraMode: '$face_st_camera_mode',
        livenessData: '$face_st_liveness_data',
        queryImages: '$face_st_query_images',
      }),
      [SUPPLIER.TC.key]: () => ({
        liveRate: '$face_tc_live_rate',
        similarity: '$face_tc_similarity',
        userImageString: '$face_tc_user_image_string',
      }),
      [SUPPLIER.MEGVII.key]: () => ({
        livenessData: '$face_megvii_liveness_data',
        livenessFile: '$face_megvii_liveness_file',
        bizToken: '$face_megvii_liveness_token',
      }),
      [SUPPLIER.YUAN_LI.key]: () => ({
        livenessData: '$face_megvii_liveness_data',
        livenessFile: '$face_megvii_liveness_file',
        bizToken: '$face_megvii_liveness_token',
      }),
    };
  },
} as const;

export interface IFaceDetectDataProps {
  componentScene?: string; // 组件使用的场景值【区分组件业务逻辑】例如：借款lend，商城mall，还享花enjoypay等
  sceneName?: string; // 埋点前缀：{pageName}_{sceneName}{行为名称}
  detectionSequence: string[]; // 人脸识别动作顺序 ["YAW","NOD","MOUTH","BLINK"]
  permission: any; // {} 权限弹窗文案
  retryCount: number; // 每个供应商失败重试次数 3
  suppilerOrder: string[]; // 供应商 数组 ['ST', 'TC']
  faceAuthLogSerialNo: string; // 全流程埋点流水号
}

const getCurrentRetryTimes = () => {
  if (!window.currentRetryTimes) {
    window.currentRetryTimes = 0;
  }
  return window.currentRetryTimes;
};

const accumulateCurrentRetryTimes = () => {
  if (!window.currentRetryTimes) {
    window.currentRetryTimes = 0;
  }
  window.currentRetryTimes++;
  return window.currentRetryTimes;
};

export const detectDestroy = () => {
  window.currentRetryTimes = null;
};

/**
 * 人脸识别
 * @param faceDetectData {Object} 人脸识别策略数据
 * @param onSuccess {function} 识别成功回调
 * @param onError {function} 识别失败回调
 */
export const startDetect = async ({
  // currentSdk,
  componentScene,
  detectionSequence,
  retryCount,
  suppilerOrder,
  faceUploadUrl,
  faceAuthLogSerialNo,
  permission,
  scene,
  onSuccess,
  onError,
}: any) => {
  //  人脸识别兼容微信小程序
  if (device?.weWebview) {
    startFaceDetect_weapp({
      componentScene,
      detectionSequence,
      retryCount,
      suppilerOrder,
      faceUploadUrl,
      scene,
      onSuccess,
      onError,
    });
    return;
  }

  const currentRetryTimes = getCurrentRetryTimes();
  const currentSdk = getSdkByRetryCount(
    currentRetryTimes,
    retryCount,
    suppilerOrder,
  );
  const currentDetectParam = await getDetectParamBySdk(
    currentSdk,
    detectionSequence,
    scene,
    faceAuthLogSerialNo,
  );

  if (!currentDetectParam?.currentSupplier) {
    handlerDetectErr(currentSdk, currentDetectParam?.code, () => {
      // 单sdk 重试次数 增加
      const curErrCount = accumulateCurrentRetryTimes();
      onError && onError(currentDetectParam, curErrCount);
    });
    return;
  }

  const params = {
    componentScene,
    extraInfo: {
      faceVerifyStep: 'Verify',
      // currentSupplier: currentSdk,
      faceAuthLogSerialNo,
      permission,
      scene,
      process: FACE_RECOGNITION.PROCESS,
      ...currentDetectParam,
    },
  };

  openDetectModule(params)
    .then((resp: any) => {
      uploadDetectInfo({
        faceVerifyResultFileKey: resp?.faceVerifyResultFileKey,
        onSuccess,
        onError,
        faceUploadUrl,
        componentScene,
        retryCount,
        suppilerOrder,
        scene,
        // currentSdk,
      });
    })
    .catch((err) => {
      handlerDetectErr(params.extraInfo.currentSupplier, err.code, () => {
        // 单sdk 重试次数 增加
        const curErrCount = accumulateCurrentRetryTimes();
        onError && onError(err, curErrCount);
      });
    });
};

const supplierMap = {
  QCLOUD_YZT: {
    getEidToken: (data: any) => data.bizToken.split('&')[1],
    getSubmitBizToken: (data: any) => data.bizToken,
    onStartDetect: (eidToken: string) =>
      ShuheAPI.openUrl('weapp://pages/face-verify/index', { eidToken }),
  },
  MEGVII_API: {
    getEidToken: (data: any) => data.bizToken,
    getSubmitBizToken: (data: any) => data.bizId,
    onStartDetect: (token: string) =>
      ShuheAPI.openUrl('weapp://pages/webview/index', {
        url: `${window.origin}/cmscommon/face-agreement.html?token=${token}`,
      }),
  },
} as const;

export const startFaceDetect_weapp = async (params: any) => {
  const { retryCount, suppilerOrder, scene, onSuccess, onError } = params;
  const { p_u: uid = '', sh_bizParams = {} } = ShuheAPI.allParams();
  const { bank, openAcctChannel, openAccountId, payChannel } = sh_bizParams;

  const retryTimes = getCurrentRetryTimes();
  const supplier = getSdkByRetryCount(retryTimes, retryCount, suppilerOrder);
  const supplierConfig = supplierMap[supplier as keyof typeof supplierMap];

  const faceTokenParams = {
    supplier,
    actionHttpMethod: 'GET',
    returnFrontendUrl: `${window.origin}/cmscommon/face-result.html`,
  };

  let isFacingProcess = true;
  let submitParams = {};

  try {
    const { data = {} } = await Service.getFaceToken(faceTokenParams);
    const { creditName } = data;
    const faceToken = supplierConfig?.getEidToken(data);
    const bizToken = supplierConfig?.getSubmitBizToken(data);
    submitParams = {
      uid,
      bank,
      scene,
      supplier,
      bizToken,
      payChannel,
      creditName,
      openAccountId,
      openAcctChannel,
    };
    supplierConfig?.onStartDetect(faceToken);
  } catch (error) {
    accumulateCurrentRetryTimes();
    onError && onError(error);
  }

  window?.WeixinJSBridge &&
    window?.WeixinJSBridge.on('onPageStateChange', (res: any) => {
      console.log('face finished, res is ', res);
      if ((res.active === 'true' || res.active === true) && isFacingProcess) {
        isFacingProcess = false;
        console.log('submitting face, submitParams is ', submitParams);
        Service.submitFace(submitParams)
          .then((resp: any) => {
            console.log('submitFaceSuccess', resp);
            onSuccess && onSuccess(resp?.data);
          })
          .catch((err: any) => {
            console.log('submitFaceErr', err);
            onError && onError(err);
          });
      } else {
        console.log('人脸返回，状态异常', res);
      }
    });
};

export const uploadDetectInfo = ({
  faceVerifyResultFileKey,
  onSuccess,
  onError,
  faceUploadUrl,
  componentScene,
  retryCount,
  suppilerOrder,
  scene,
}: any) => {
  const currentRetryTimes = getCurrentRetryTimes();
  const currentSdk = getSdkByRetryCount(
    currentRetryTimes,
    retryCount,
    suppilerOrder,
  );
  const curSdkBaseParams = getDetectUploadBaseParamBySdk(currentSdk);
  const sdkRequest = getUploadRequestBySdk(currentSdk);
  const { p_u, sh_bizParams } = ShuheAPI.allParams();
  const { bank, openAcctChannel, openAccountId, payChannel } =
    sh_bizParams || {};

  const params = {
    componentScene,
    extraInfo: {
      faceVerifyStep: 'Upload',
      currentSupplier: currentSdk,
      faceVerifyResultFileKey,
      faceUploadRequestParams: {
        url: faceUploadUrl,
        method: 'POST',
        options: {
          showLoading: true,
        },
        params: {
          // 上传需要的参数
          scene,
          uid: p_u,
          supplier: currentSdk,
          bank,
          openAccountId,
          payChannel,
          openAcctChannel,
          faceImageData: {
            ...curSdkBaseParams, // sdk 基本参数 公用
            ...sdkRequest, // 不同业务需要修改
          },
        },
      },
    },
  };
  openDetectModule(params)
    .then((resp) => {
      onSuccess(resp);
    })
    .catch((err) => {
      handlerDetectErr(params.extraInfo.currentSupplier, err.code, () => {
        // 单sdk 重试次数 增加
        accumulateCurrentRetryTimes();
        onError && onError(err);
      });
    });
};

/**
 * 处理人脸识别失败结果
 * @param currentSupplier {String} 当前识别供应商
 * @param errCode {Number} 错误码
 * @param onError {function} 识别失败回调
 */
const handlerDetectErr = (
  currentSupplier: string,
  errCode: number,
  onError: (err?: any) => void,
) => {
  console.log('handlerDetectErr currentSupplier: ', currentSupplier);
  const handlerErr = {
    // 识别且上传成功，但服务端判定数据状态异常
    [FACE_RECOGNITION.FAIL_CODE.SERVER_ERROR]: () => {
      // 提交失败埋点
      // trackWithPageName({ content: `提交_${FACE_RECOGNITION.FAIL_DIALOG.FAIL_CONTENT}`, eventKey: EVENT_KEY.PAGE_COMMIT_EXPOSURE, eventType: EVENT_TYPE.EXPLOSURE });
      onError && onError();
    },
    // 识别失败
    [FACE_RECOGNITION.FAIL_CODE.DETECT_FAIL]: () => {
      // 识别失败埋点
      // onTrack(currentSupplier, COMMON_TRACK_LABEL.PROCESS_STATUS_FAIL);
      onError && onError();
    },
    // 用户取消
    [FACE_RECOGNITION.FAIL_CODE.USER_CANCEL]: () => {
      // 取消识别埋点
      // onTrack(currentSupplier, COMMON_TRACK_LABEL.PROCESS_STATUS_CANCEL);
    },
    // 人脸上传失败
    [FACE_RECOGNITION.FAIL_CODE.UPLOAD_FAIL]: () => {
      // 提交失败埋点
      // trackWithPageName({ content: `提交_${FACE_RECOGNITION.FAIL_DIALOG.FAIL_CONTENT}`, eventKey: EVENT_KEY.PAGE_COMMIT_EXPOSURE, eventType: EVENT_TYPE.EXPLOSURE });
      onError && onError();
    },
    [FACE_RECOGNITION.FAIL_CODE.PERMISSION_FAIL]: () => {
      // onTrack(currentSupplier, '授权失败');
    },
  };
  if (handlerErr[errCode as keyof typeof handlerErr]) {
    handlerErr[errCode as keyof typeof handlerErr]();
    return;
  }
  onError && onError();
};

/**
 * 根据重试次数，选择对应的sdk
 * @return {string}
 */
export const getSdkByRetryCount = (
  currRetryCount: number,
  totalRetryCount: number,
  supplierArr: string[] = [],
) => {
  const s = Math.floor(currRetryCount / totalRetryCount);
  const idx = s % supplierArr.length;
  return supplierArr[idx];
};

/**
 * 根据 供应商 获取对应的 sdk 需要的 活体识别参数
 * http://wiki.caijj.net/pages/viewpage.action?pageId=116987137
 * @param sdk {String} fieldDesc
 * @param detectionSequence {Array}  人脸识别步骤数组，只有商汤需要此字段
 * @return {Object}
 */
const getDetectParamBySdk = async (
  sdk: string,
  detectionSequence: string[],
  scene: string,
  faceAuthLogSerialNo: string,
) => {
  const { SUPPLIER } = FACE_RECOGNITION;
  const randomDetectSequence = shuffle(detectionSequence);
  const detectParamPlan = {
    [SUPPLIER.ST.key]: () => ({
      currentSupplier: sdk,
      faceVerifyInitParams: {
        detectionSequence: randomDetectSequence,
      },
    }),
    [SUPPLIER.TC.key]: async () => {
      try {
        const resp = await loadInitParams(FACE_RECOGNITION.TC_SDK_PARAMS_URL);

        return {
          currentSupplier: sdk,
          faceVerifyInitParams: resp?.data,
        };
      } catch (err) {
        faceLogUpload(err, scene, sdk, faceAuthLogSerialNo);
        return {
          code: FACE_RECOGNITION.FAIL_CODE,
        };
      }
    },
    [SUPPLIER.MEGVII.key]: async () => {
      try {
        const resp = await loadInitParams(
          FACE_RECOGNITION.MEGVII_SDK_PARAMS_URL,
        );

        return {
          currentSupplier: sdk,
          faceVerifyInitParams: resp?.data,
        };
      } catch (err) {
        faceLogUpload(err, scene, sdk, faceAuthLogSerialNo);
        return {
          code: FACE_RECOGNITION.FAIL_CODE,
        };
      }
    },
    [SUPPLIER.YUAN_LI.key]: async () => {
      try {
        const resp = await loadInitParams(
          FACE_RECOGNITION.YUAN_LI_SDK_PARAMS_URL,
        );

        return {
          currentSupplier: sdk,
          faceVerifyInitParams: resp?.data,
        };
      } catch (err) {
        faceLogUpload(err, scene, sdk, faceAuthLogSerialNo);
        return {
          code: FACE_RECOGNITION.FAIL_CODE,
        };
      }
    },
  };
  return detectParamPlan[sdk as keyof typeof detectParamPlan]
    ? await detectParamPlan[sdk as keyof typeof detectParamPlan]()
    : { currentSupplier: sdk };
};

const getUploadRequestBySdk = (sdk: string) => {
  const { createUploadRequestConfig } = FACE_RECOGNITION;
  const stepDataPlan = createUploadRequestConfig();
  return stepDataPlan[sdk as keyof typeof stepDataPlan]
    ? stepDataPlan[sdk as keyof typeof stepDataPlan]()
    : {};
};

const getDetectUploadBaseParamBySdk = (sdk: string) => {
  const { createDetectUploadBaseParamConfig } = FACE_RECOGNITION;
  const stepDataPlan = createDetectUploadBaseParamConfig();
  return stepDataPlan[sdk as keyof typeof stepDataPlan]
    ? stepDataPlan[sdk as keyof typeof stepDataPlan]()
    : {};
};

export const loadInitParams = (url: string) => {
  return new Promise((resolve, reject) => {
    request(url, { method: 'GET' })
      .then((resp: any) => {
        resolve(resp);
      })
      .catch((err: any) => {
        reject(err);
      });
  });
};

export const faceLogUpload = (
  err: any,
  scene: string,
  sdk: string,
  faceAuthLogSerialNo: string,
) => {
  const { code, message } = err || {};
  const faceLogParamsOfCancel = {
    scene,
    action: scene,
    stage: scene,
    supplier: sdk,
    faceAuthLogSerialNo,
    description: FACE_RECOGNITION.FACE_LOG_STATUS.INIT_FAIL.desc,
    behaviorResult: FACE_RECOGNITION.FACE_LOG_STATUS.INIT_FAIL.result,
    reasonCode: code,
    reasonDescription: message,
  };
  logSaveOrUpdate(faceLogParamsOfCancel);
};
