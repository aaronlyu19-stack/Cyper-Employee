import { request } from '@/utils/repaymentRequest';

/**
 * @description: 获取人脸识别页面信息，和人脸失败四次后的弹窗内容
 */
export function fetchFaceModalContent(params) {
  const url = '/userauth/authenticate/face/start';
  return request(url, {
    method: 'POST',
    body: params,
  });
}

/**
 * @description: 获取人脸识别策略数据
 */
export function fetchFaceDetectInfo({ uid, scene, extraData }) {
  const url = `/userauth/authenticate/face/precheckv2/${uid}`;

  return request(url, {
    method: 'GET',
    params: { uid, scene, extraData },
  });
}

/**
 * @description: 获取人脸Token
 */
export function fetchFaceToken({
  supplier,
  returnFrontendUrl,
  scene,
  action,
  stage,
  subStage,
  actionHttpMethod,
  aid, // 抖音渠道追加
  openId, // 抖音渠道追加
}) {
  const url = `/userauth/face/token`;

  return request(url, {
    method: 'POST',
    body: {
      supplier,
      returnFrontendUrl,
      scene,
      action,
      stage,
      subStage,
      actionHttpMethod,
      aid,
      openId,
    },
    // options: {
    //   showLoading: true,
    // },
  });
}

/**
 * @description: 获取人脸识别结果
 */
export function fetchFaceResult({
  supplier,
  eidToken,
  scene,
  authType,
  extraData,
  bizId,
  aid, // 抖音渠道追加
  ticket, // 抖音渠道追加
}) {
  const url = `/userauth/face/result`;

  return request(url, {
    method: 'POST',
    body: {
      supplier,
      eidToken,
      scene,
      authType,
      extraData,
      bizId,
      aid,
      ticket,
    },
  });
}

// 查询比对失败次数
export const getFaceCompareFailTimes = () => {
  return request('/userauth/faceCheck/getFaceAuthFailTimes');
};
