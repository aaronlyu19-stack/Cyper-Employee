import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';

import { showToast } from '@/pages/repayment/faceVerify/utils';

import { FACE_SCENE_LIST } from './constant';
import FaceComponent from './faceCom';

const recursiveDecode = (encodedString) => {
  // 尝试对字符串进行解码
  const decodedString = decodeURIComponent(encodedString);

  // 如果解码后的字符串与原始编码字符串相同，则说明已经是最原始的字符串，直接返回
  if (decodedString === encodedString) {
    return decodedString;
  } else {
    // 否则继续递归解码
    return recursiveDecode(decodedString);
  }
};

/**
 * 借款协议查看
 * http://192.168.114.91:8000/loan-contract-face?currentSceneCode=PROTOCOL_LOOK&p_u=8beb630c-7437-48ad-a23b-f591083abea0&successUrl=https://www.baidu.com
 */

const FaceCheckPage = (props) => {
  // console.log('denbug-props', props, sceneCode, successUrl);

  const {
    sh_bizParams,
    sceneCode: alternativeSceneCode,
    successUrl: alternativeSuccessUrl,
  } = ShuheAPI.allParams() || {};
  const { sceneCode: mainSceneCode, successUrl: mainSuccessUrl } =
    sh_bizParams || {};
  const sceneCode = mainSceneCode || alternativeSceneCode;
  const successUrl = mainSuccessUrl || alternativeSuccessUrl;

  /**
   * 场景code为PROTOCOL_LOOK（协议查看）时，需要额外执行的回调onSuccessForProtocolLook, onErrorForProtocolLook
   */
  const onSuccessForProtocolLook = () => {
    if (successUrl) {
      const decodeUrl = recursiveDecode(successUrl);
      // 修复协议列表页在非App环境无法打开问题，和协议系统约定增加一个参数读取不同模板解决
      let fromApp = 'mini_program'; // 微信环境玉建与瑞海约定，百度、支付宝改为r_c
      if (['swan', 'h5'].includes(process.env.TARO_ENV)) {
        fromApp = ShuheAPI.allParams()?.r_c;
      }
      const fixedParam = device.isInApp
        ? ''
        : `${
            decodeUrl.indexOf('?') > -1 ? '&' : '?'
          }isH5Web=weapp&fromApp=${fromApp}`;
      // 小程序中 使用 replace 或者 dismissSelf 替换旧页面 打开新页面
      const newUrl = `${decodeUrl}${fixedParam}`;
      console.log('debug-newUrl', newUrl);
      ShuheAPI.openUrl(newUrl, {}, { dismissSelf: true, replace: true });
      // if (device.isInApp) {
      //   ShuheAPI.popWindow();
      // }
      // if (!device.weWebview && device.wechat) {
      //   console.log('wechat face success');
      //   history.back();
      // }
    } else {
      showToast('系统忙不过来了，请重试');
    }
  };
  const onErrorForProtocolLook = () => {
    //
  };

  /**
   * 默认场景code为REPAYMENT，需要额外执行的回调onSuccessForRepayment
   */
  const onSuccessForRepayment = () => {
    ShuheAPI.popWindow();
    if (!device.weWebview && device.wechat) {
      console.log('wechat face success');
      history.back();
    }
  };

  return (
    <>
      {sceneCode === FACE_SCENE_LIST.PROTOCOL_LOOK && (
        <FaceComponent
          targetSceneCode={FACE_SCENE_LIST.PROTOCOL_LOOK}
          onSuccessExtra={onSuccessForProtocolLook}
          onErrorExtra={onErrorForProtocolLook}
        />
      )}
      {(sceneCode === FACE_SCENE_LIST.REPAYMENT || !sceneCode) && (
        <FaceComponent
          targetSceneCode={FACE_SCENE_LIST.REPAYMENT}
          onSuccessExtra={onSuccessForRepayment}
        />
      )}
    </>
  );
};

export default FaceCheckPage;
