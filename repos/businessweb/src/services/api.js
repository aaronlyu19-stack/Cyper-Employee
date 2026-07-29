// 公共

import { request } from '@/utils/request';

export async function getWxSign(params) {
  return request('/wxgateway/jsSDKConfig', {
    params: {
      internalAppId: params.appId,
      url: params.url,
    },
  });
}
