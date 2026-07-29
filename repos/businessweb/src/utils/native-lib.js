import device from '@shuhejs/device';
import ShuheApi from '@shuhejs/shuheapi';

import { onJsApiTrack } from './track-normal';

/**
 * 调用客户端 交易密码
 * @param params {Object}  请求参数
 *
 * @return {*|AxiosPromise<any>|void}
 */
export const openDealPasswordVerify = (params) => {
  onJsApiTrack({
    eventName: '交易密码组件开始',
  });

  return new Promise((resolve, reject) => {
    // resolve({
    //   otp: 'otp',
    //   extraData: {
    //     dealPasswordOperateLogSerialNo: '1234567'
    //   }
    // })

    ShuheApi.openModule({
      name: 'dealPasswordVerify',
      params,
      options: {},
      callback: (resp) => {
        onJsApiTrack({
          eventName: '交易密码组件结束',
        });
        resolve(resp);
      },
    });
  });
};

/**
 * 获取当前微信或支付宝的安装状态
 * @returns { code: -1/0/1 } -1识别异常 0未安装 1已安装
 * * module name: checkAppInstall
 * * params: { appName: 'alipay / weixin' }
 * * return: { code: 0/1 } 1: 已安装，0：未安装
 */
export const getAppInstallStatus = (params, options = {}) => {
  return new Promise((resolve) => {
    const status = { code: -1 };

    // 非app内 直接返回
    if (!device.isInApp) {
      resolve(status);
      return;
    }

    // 老版本不支持下面的api 直接返回
    if (device.innerVersion < 1053600) {
      resolve(status);
      return;
    }

    try {
      ShuheApi.openModule({
        name: 'checkAppInstall',
        params,
        callback: (res) => {
          status.code = res?.code === 1 ? 1 : 0;
          resolve(status);
        },
        options: options || {},
      });
    } catch (error) {
      resolve(status);
    }
  });
};
