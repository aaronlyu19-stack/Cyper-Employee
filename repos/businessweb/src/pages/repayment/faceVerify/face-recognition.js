/**
 * 从轻资产中抽出通用人脸模块
 * 接入e政通，逻辑通轻资产
 * */
import { Loading } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import shuffle from 'lodash/shuffle';

import { request } from '@/utils/repaymentRequest';

import { onDevelopTrack } from '../util';
import { CONFIG_BY_SCENE, FACE_RECOGNITION } from './constant';
import { fetchFaceToken } from './services';
import {
  accumulateCurrentRetryTimes,
  getCurrentRetryTimes,
  showToast,
} from './utils';

const logSaveOrUpdate = (body) => {
  return request('/userauth/face/log/saveOrUpdate', {
    method: 'POST',
    body,
  });
};

/**
 * 根据重试次数，选择对应的sdk
 * @return {string}
 */
const getSdkByRetryCount = (
  currRetryCount,
  totalRetryCount,
  supplierArr = [],
) => {
  const s = Math.floor(currRetryCount / totalRetryCount);
  const idx = s % supplierArr.length;
  return supplierArr[idx];
};

/**
 * 调用客户端 人脸识别模块
 * @param params {Object}  请求参数
 * http://wiki.caijj.net/pages/viewpage.action?pageId=116987137#mPaaS-openModule%E7%BB%84%E4%BB%B6%E8%A7%84%E8%8C%83-%E4%BA%BA%E8%84%B8%E7%BB%84%E4%BB%B6
 *
 * @return {*|AxiosPromise<any>|void}
 *
 * 【注意】：23.11.30-极速借款3.0改造后，在dmlife环境中也会进入该方法，由于android和ios在dmlife环境中调用原生sdk的参数结果不一致，因此需要做判断，并在Android-版本5.28.0(5.29.0会修复，可以保持和mpaas一致格式)的dmllfe环境中，解构参数
 *      1、正常参数格式 params： {componentScene, sceneName, extraInfo}
 *      2、安卓5.28.0的dmlife的参数格式 params： {...extraInfo}
 */
const openDetectModule = (params) =>
  new Promise((resolve, reject) => {
    try {
      console.log('人脸识别模块 传给客户端的参数', params);
    } catch (e) {
      throw new Error();
    }

    onDevelopTrack(`人脸识别模块 传给客户端的参数: ${JSON.stringify(params)}`);
    let realParams = params;
    // 如果是在android的dmlife环境调起的原生sdk，且版本号为5.28.0，则解构参数
    console.log('livenessDetectCommon-实际环境参数', device);

    // 特殊处理： 还享花  还享借 还呗 在以下版本时，需要解构参数
    const androidSpecifiHandle = ['1052800', '1052801', '1052802'];

    if (
      device?.isInApp &&
      device?.android &&
      device?.dmlife &&
      androidSpecifiHandle.includes(device?.innerVersion)
    ) {
      const { extraInfo } = params;
      realParams = extraInfo;
    }
    ShuheAPI.openModule({
      name: 'livenessDetectCommon',
      params: realParams,
      callback: (resp) => {
        try {
          console.log('人脸识别模块 客户端 response *', resp);
        } catch (e) {
          throw new Error();
        }
        onDevelopTrack(
          `人脸识别模块 客户端 response *: ${JSON.stringify(resp)}`,
        );
        const { code, data } = resp;
        if (code === 0) {
          resolve(data);
        } else {
          reject(resp);
        }
      },
    });
  });

const uploadDetectInfo = async (arg1, onSuccess, onError, scene) => {
  const {
    faceDetectData,
    submitParams,
    faceVerifyResultFileKey,
    faceVerifyInitParams,
  } = arg1;
  const { faceDetectStrategy } = faceDetectData;
  const { componentScene, sceneName, retryCount, supplierOrder, commitUrl } =
    faceDetectStrategy;

  const currentRetryTimes = getCurrentRetryTimes();
  const currentSdk = getSdkByRetryCount(
    currentRetryTimes,
    retryCount,
    supplierOrder,
  );
  const supplierKeyConfig = await getSupplierKeyConfig();
  const sdkRequestParams = getDetectUploadParamBySdk(
    currentSdk,
    faceVerifyInitParams,
    supplierKeyConfig,
  );

  const { p_u } = ShuheAPI.allParams();

  const {
    data: { faceAuthLogSerialNo },
  } = await logSaveOrUpdate({
    ...CONFIG_BY_SCENE[scene],
    status: 'INIT',
  });

  console.log('faceAuthLogSerialNo: ', faceAuthLogSerialNo);

  const params = {
    componentScene,
    sceneName,
    extraInfo: {
      faceVerifyStep: 'Upload',
      currentSupplier: currentSdk,
      faceVerifyResultFileKey,
      faceUploadRequestParams: {
        url: commitUrl,
        method: 'POST',
        options: {
          showLoading: true,
        },
        params: {
          ...submitParams,
          supplier: currentSdk,
          uid: p_u,
          extraData: { faceAuthLogSerialNo },
          deviceInfo: {},
          ...sdkRequestParams,
        },
      },
    },
  };

  openDetectModule(params)
    .then((resp) => {
      const newResp = addOtherParamsForFaceResult({
        originResp: resp,
        currentSupplier: currentSdk,
      });
      onSuccess?.(newResp);
    })
    .catch((err) => {
      handlerDetectErr(err.code, () => {
        // 单sdk 重试次数 增加
        accumulateCurrentRetryTimes();

        const newErr = addOtherParamsForFaceResult({
          originResp: err,
          currentSupplier: currentSdk,
        });
        onError?.(newErr, true);
      });
    });
};

/**
 * 处理人脸识别失败结果
 * @param currentSupplier {String} 当前识别供应商
 * @param errCode {Number} 错误码
 * @param onErrorCallback {function} 识别失败回调
 */
const handlerDetectErr = (errCode, onErrorCallback) => {
  if (
    errCode === FACE_RECOGNITION.FAIL_CODE.USER_CANCEL ||
    errCode === FACE_RECOGNITION.FAIL_CODE.AUTHORIZATION_FAIL
  ) {
    return;
  }
  onErrorCallback && onErrorCallback();
};

const loadInitParams = (url) => {
  return new Promise((resolve, reject) => {
    request(url, { method: 'GET' })
      .then((resp) => {
        resolve(resp);
      })
      .catch((err) => {
        reject(err);
      });
  });
};

const faceLogUpload = (err, scene, sdk, faceAuthLogSerialNo) => {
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
  return logSaveOrUpdate(faceLogParamsOfCancel);
};

/**
 * 根据 供应商 获取对应的 sdk 需要的 活体识别参数
 * http://wiki.caijj.net/pages/viewpage.action?pageId=116987137
 * @param sdk {String} fieldDesc
 * @param detectionSequence {Array}  人脸识别步骤数组，只有商汤需要此字段
 * @return {Object}
 */
const getDetectVerifyParamBySdk = async (
  sdk,
  detectionSequence,
  scene,
  faceAuthLogSerialNo,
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
  return detectParamPlan[sdk]
    ? await detectParamPlan[sdk]()
    : { currentSupplier: sdk };
};

const getDetectUploadParamBySdk = (
  sdk,
  faceVerifyInitParams,
  supplierKeyConfig,
) => {
  const { SUPPLIER } = FACE_RECOGNITION;
  const { orderNo, sign, livingType, bizToken } = faceVerifyInitParams;
  const stepDataPlan = {
    [SUPPLIER.ST.key]: () => ({
      ...supplierKeyConfig[SUPPLIER.ST.key],
    }),
    [SUPPLIER.TC.key]: () => ({
      orderNo,
      sign,
      livingType,
      ...supplierKeyConfig[SUPPLIER.TC.key],
    }),
    [SUPPLIER.MEGVII.key]: () => ({
      bizToken,
      ...supplierKeyConfig[SUPPLIER.MEGVII.key],
    }),
    [SUPPLIER.YUAN_LI.key]: () => ({
      bizToken,
      ...supplierKeyConfig[SUPPLIER.YUAN_LI.key],
    }),
  };
  return stepDataPlan[sdk] ? stepDataPlan[sdk]() : {};
};

const getSupplierKeyConfig = async () => {
  try {
    const resp = await ShuheAPI.getClientConfig({
      configKey: 'livenessDetectCommonSupplierKey',
      dataType: 'Map',
    });
    return resp && Object.keys(resp).length > 0
      ? resp
      : FACE_RECOGNITION.SUPPLIER_KEY_CONFIG;
  } catch (e) {
    return FACE_RECOGNITION.SUPPLIER_KEY_CONFIG;
  }
};

async function startFaceDetect_weapp(
  faceDetectData,
  submitParams,
  onSuccess,
  onError,
  submitPageInfo,
) {
  const { faceDetectStrategy } = faceDetectData;
  const { retryCount, supplierOrder } = faceDetectStrategy;
  const currentRetryTimes = getCurrentRetryTimes();
  const currentSdk = getSdkByRetryCount(
    currentRetryTimes,
    retryCount,
    supplierOrder,
  );

  // openId、aid 是抖音渠道 追加参数
  const { openId, douyin_aid } = ShuheAPI.allParams();

  const supplierConfig = {
    QCLOUD_YZT: {
      supplier: 'QCLOUD_YZT',
      returnFrontendUrl: `${window.location.origin}/loanweb/eleredirect`,
      onStartDetect: (data) => {
        ShuheAPI.openUrl('weapp://pages/face-verify/index', {
          eidToken: data?.eidToken,
        });
      },
    },
    MEGVII: {
      supplier: 'MEGVII',
      actionHttpMethod: 'GET',
      // dmlife环境下使用face++人脸方案跳转到face-dmlifeResult页面
      returnFrontendUrl: device.dmlife
        ? `${window.location.origin}/cmscommon/face-dmlifeResult.html`
        : `${window.location.origin}/cmscommon/face-result.html`,
      onStartDetect: (data) => {
        const url = `${window.location.origin}/cmscommon/face-agreement.html?token=${data?.token}`;
        if (device.dmlife || (!device.weWebview && device.wechat)) {
          ShuheAPI.openUrl(url, { faceToken: data?.token });
          return;
        }
        ShuheAPI.openUrl('weapp://pages/webview/index', { url });
      },
    },
    // 抖音
    TIK_TOK: {
      supplier: 'TIK_TOK',
      aid: douyin_aid,
      openId,
      returnFrontendUrl: 'returnFrontendUrl', // 抖音渠道 无需 returnFrontendUrl 但也要有值
      onStartDetect: (data) => {
        ShuheAPI.openUrl('weapp://pages/face-verify-tt/index', {
          ticket: data?.ticket,
        });
      },
    },
    // 原力（逻辑同旷视MEGVII）
    YUAN_LI: {
      supplier: 'YUAN_LI',
      actionHttpMethod: 'GET',
      returnFrontendUrl: device.dmlife
        ? `${window.location.origin}/cmscommon/face-recognition/dmlife-result.html`
        : `${window.location.origin}/cmscommon/face-recognition/result.html`,
      onStartDetect: (data) => {
        const url = `${window.location.origin}/cmscommon/face-recognition/agreement.html?token=${data?.token}`;
        if (device.dmlife || (!device.weWebview && device.wechat)) {
          ShuheAPI.openUrl(url, { faceToken: data?.token });
          return;
        }
        ShuheAPI.openUrl('weapp://pages/webview/index', { url });
      },
    },
  };

  // taroIframe环境（H5全流程环境），由于GET重新刷新当前iframe导致回退异常，改为采用POST方案
  if (device?.taroIframe || (!device.weWebview && device.wechat)) {
    supplierConfig.MEGVII.actionHttpMethod = 'POST';
    supplierConfig.MEGVII.returnFrontendUrl = `${window.location.origin}/loanweb/redirect/cmscommon/face-result.html`;
    supplierConfig.YUAN_LI.actionHttpMethod = 'POST';
    supplierConfig.YUAN_LI.returnFrontendUrl = `${window.location.origin}/loanweb/redirect/cmscommon/face-recognition/result.html`;
  }

  const config = supplierConfig[currentSdk];

  let tokenData = {};
  Loading.show();
  try {
    const { data } = await fetchFaceToken({
      ...config,
      ...CONFIG_BY_SCENE[submitParams.scene],
    });
    tokenData = data;
    Loading.hide();
  } catch (error) {
    console.log('error: ', error);
    showToast(error?.message);
    Loading.hide();
    return;
  }

  config?.onStartDetect(tokenData);
  const { faceAuthLogSerialNo } = tokenData;
  const params = {
    ...config,
    ...tokenData,
    scene: submitParams.scene,
    extraData: {
      faceAuthLogSerialNo,
    },
  };

  if (!device.weWebview && device.wechat) {
    localStorage.setItem('face_result_params', JSON.stringify(params));
  }

  const h5GetFaceResult = () => {
    if (device.dmlife) {
      // dmlife环境中手动取消该回调
      console.log('dmlife pageDidBecomeVisible cancel');
      ShuheAPI.pageDidBecomeVisible(() => {});
    }
    Loading.show();
    submitPageInfo(params) // TODO
      .then((res) => {
        Loading.hide();

        const newResp = addOtherParamsForFaceResult({
          originResp: res?.data,
          currentSupplier: currentSdk,
        });
        onSuccess?.(newResp);
      })
      .catch((err) => {
        console.log('face submit error ', err);
        Loading.hide();
        if (err?.code === 522) {
          console.log('人脸识别未完成');
          return;
        }

        const newErr = addOtherParamsForFaceResult({
          originResp: err,
          currentSupplier: currentSdk,
        });
        onError?.(newErr, true);
      });
  };

  ShuheAPI.pageDidBecomeVisible(h5GetFaceResult, { once: true });
}

/**
 * 检查当前应用版本是否支持调用原生人脸sdk
 * 规则：(23.11.30)
 * 1、在app中，无论mpaas还是dmlife先使用原生sdk人脸
 *  1-1、在app中，如果是ios，支持mpaas(各版本)、dmlife都使用原生sdk，【注意：dmlife时渠道需要为TC，因为face++有bug在某些机型会卡死】
 *  1-2、在app中，如果是Android，支持mpaas(各版本)、dmlife(app版本需要>5.28.0)都使用原生sdk,【渠道facce++和TC都支持】，若版本低于5.28.0，走h5流程仅支持face++
 * 2、在非app中，正常走h5流程即可
 * 【注意】：当前ios和android在dmlife环境调用原生sdk时参数格式不同，后续安卓版本5.29.0会统一格式
 */
const checkAppVersion = () => {
  if (device?.isInApp && device?.mpaas) {
    if (device?.ios) {
      // 23.11.30当前ios通过dmlife调用face++的原生sdk有部分机型会卡死，因此只能使用TC渠道，需要在上游byscene通过confplus配置处理好
      return true;
    }
    // android 查询版本 高于5.28.0才支持dmlife调原生sdk,对应内部版本号1052800
    onDevelopTrack('人脸验证方式判断-app版本号', device?.innerVersion);
    if (device?.innerVersion && Number(device?.innerVersion) >= 1052800) {
      return true;
    }
    return false;
  }
  return false;
};

/**
 * 人脸识别
 * @param faceDetectData {Object} 人脸识别策略数据
 * @param submitParams {Object} 页面提交数据
 * @param onSuccess {function} 识别成功回调
 * @param onError {function} 识别失败回调
 */
export const startDetect = async (
  faceDetectData,
  submitParams,
  onSuccess,
  onError,
  submitPageInfo,
  wantLocal, // 表示是否要求优先使用原生sdk, 默认不优先使用（按照环境使用对应的人脸方法）
) => {
  if (!faceDetectData || !faceDetectData.faceDetectStrategy || !submitParams) {
    return;
  }

  // 是否可以优先使用原生sdk， 设置了要求wantLocal为true并且在app中并且app版本支持
  let firstDetectModule = false;
  if (wantLocal && checkAppVersion()) {
    firstDetectModule = true;
  }

  // 在微信小程序可以走e证通、face++等人脸方案
  // 在百度or支付宝小程序、app的dmlife、公众号环境中只能走face++的人脸方案
  if (!firstDetectModule) {
    if (
      device?.weWebview ||
      device?.taroIframe ||
      device.dmlife ||
      device.wechat
    ) {
      startFaceDetect_weapp(
        faceDetectData,
        submitParams,
        onSuccess,
        onError,
        submitPageInfo,
      );
      return;
    }
  }

  const { scene } = submitParams;
  const { faceDetectStrategy, faceAuthLogSerialNo } = faceDetectData;
  const {
    componentScene,
    sceneName,
    detectionSequence,
    permission,
    retryCount,
    supplierOrder,
  } = faceDetectStrategy;

  const currentRetryTimes = getCurrentRetryTimes();
  const currentSdk = getSdkByRetryCount(
    currentRetryTimes,
    retryCount,
    supplierOrder,
  );
  const currentDetectParam = await getDetectVerifyParamBySdk(
    currentSdk,
    detectionSequence,
    scene,
    faceAuthLogSerialNo,
  );

  if (!currentDetectParam?.currentSupplier) {
    console.log('currentDetectParam?.code: ', currentDetectParam);
    handlerDetectErr(currentDetectParam?.code, () => {
      // 单sdk 重试次数 增加
      accumulateCurrentRetryTimes();

      const newErr = addOtherParamsForFaceResult({
        originResp: currentDetectParam,
        currentSupplier: currentSdk,
      });
      onError?.(newErr);
    });
    return;
  }

  const params = {
    componentScene,
    sceneName,
    extraInfo: {
      ...currentDetectParam,
      faceVerifyStep: 'Verify',
      scene,
      permission,
      faceAuthLogSerialNo,
      process: FACE_RECOGNITION.PROCESS,
    },
  };

  openDetectModule(params)
    .then((resp) => {
      const arg1 = {
        ...currentDetectParam,
        faceVerifyResultFileKey: resp?.faceVerifyResultFileKey,
        faceDetectData,
        submitParams,
      };
      console.log('arg1: ', arg1);
      uploadDetectInfo(arg1, onSuccess, onError, scene);
    })
    .catch((err) => {
      handlerDetectErr(err.code, () => {
        // 单sdk 重试次数 增加
        accumulateCurrentRetryTimes();

        const newErr = addOtherParamsForFaceResult({
          originResp: err,
          currentSupplier: currentSdk,
        });
        onError?.(newErr);
      });
    });
};

const isObject = (value) => value !== null && typeof value === 'object';

/**
 * @description: 给人脸的识别结果增加额外参数
 */
const addOtherParamsForFaceResult = ({ originResp, currentSupplier }) => {
  if (!isObject(originResp)) {
    return originResp;
  }

  return {
    ...originResp,
    currentSupplier,
  };
};
