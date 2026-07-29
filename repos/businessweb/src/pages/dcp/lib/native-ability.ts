import { INavigationBarProps } from '@/components/NavigationBar';
import { jump } from '@/utils/index';
import ShuheAPI from '@shuhejs/shuheapi';
import device from '@shuhejs/device';
import { PERMISSION, PERMISSION_STATUS_RESP_CODE } from '../constant';

/**
 * 下拉控制,YES/NO，页面是否支持下拉（显示出黑色背景或者域名)
 * http://wiki.caijj.net/pages/viewpage.action?pageId=117010792
 * @param canPullDown {Boolean}
 */
export const setPullDown = (canPullDown) => {
  ShuheAPI.setPullDown(canPullDown);
};

/**
 * @description 权限弹窗样式
 */
export const DIALOG_STYLE = {
  BLUE: 'blue', // 蓝色样式
};

/**
 * ios 侧滑返回
 * 关闭ios左滑功能: 此方法需在 ShuheAPI.updateNavigationBar 之后调用, disableGoBack=false 会重置此方法结果
 * http://wiki.caijj.net/pages/viewpage.action?pageId=117010792
 * @param gestureBack {Boolean}
 */
export const setGestureBack = (gestureBack) => {
  ShuheAPI.setGestureBack(gestureBack);
};

export const setNavigationBar = (dataSource: INavigationBarProps) => {
  const { menus, showBackIcon, title, onBackClick } = dataSource;
  let nav = {
    navBarHidden: false,
    title: `<font size=18 color='#333E45'>${title}</font>`,
    disableGoBack: !showBackIcon,
    disableNativeTitleFont: true,
  };

  if (menus && menus.length > 0) {
    const rightBarItemList = menus?.map((itm) => ({
      label: `<font size=12 color='#232A2E'>${itm.label}</font>`,
      callback: itm.onClick,
    }));

    Object.assign(nav, {
      rightBarItemList,
    });
  }

  ShuheAPI.updateNavigationBar(nav);

  if (showBackIcon) {
    // 拦截Android物理返回
    ShuheAPI.onWindowBack(onBackClick);
  }

  setGestureBack(!showBackIcon);
};

/**
 * 设置权限弹窗样式
 */
const setPermissionDialogStyle = (params) => {
  const { permission } = params;
  if (permission && !permission.dialogStyle) {
    params.permission.dialogStyle = DIALOG_STYLE.BLUE;
  }
};

export interface IDModuleParams {
  currentSupplier: string;
  idCardSide: 1 | 2;
  tcSdkParamsUrl?: string;
  megviiSdkParamsUrl?: string;
  permission?: object;
  scene?: string;
  process?: string;
  idApiUploadUrl?: string;
}

export interface NativeResponse {
  code: number;
  data?: object;
}

/**
 * 调用客户端 身份证
 * http://wiki.caijj.net/pages/viewpage.action?pageId=116987137
 */
export const openIDModule = (params: IDModuleParams): Promise<NativeResponse> =>
  new Promise((resolve, reject) => {
    // if (params.idCardSide === 1) {
    //   resolve({
    //     code: 1,
    //     data: IDModuleFrontData,
    //   });
    // } else {
    //   resolve({
    //     code: 1,
    //     data: IDModuleBackData,
    //   });
    // }
    setPermissionDialogStyle(params);
    ShuheAPI.openModule({
      name: 'idCardIdentification',
      params,
      callback: (resp: NativeResponse) => {
        const { code } = resp;

        if (code === 0 || code === 3) {
          resolve(resp);
        } else {
          reject(resp);
        }
      },
      options: {},
    });
  });

/**
 * 调用客户端 通讯录权限
 * @param params {Object}  请求参数
 * http://wiki.caijj.net/pages/viewpage.action?pageId=116987137#mPaaS-openModule%E7%BB%84%E4%BB%B6%E8%A7%84%E8%8C%83-%E9%80%9A%E8%AE%AF%E5%BD%95
 *
 * @return {*|AxiosPromise<any>|void}
 */
export const openContactModule = (params) =>
  new Promise((resolve, reject) => {
    setPermissionDialogStyle(params);
    ShuheAPI.openModule({
      name: 'getContact',
      params,
      callback: (resp) => {
        const { code, data } = resp;
        if (code === 0) {
          resolve(data);
        } else {
          reject(resp);
        }
      },
      options: {},
    });
  });

/**
 * @description: 获取当前通讯录权限状态: code: 0:关闭 1:开启 2:不存在此权限
 * @param {*}
 * @return {*}
 */
export const getCallLogPermission = () => {
  return new Promise((resolve) => {
    ShuheAPI.getPermissionStatus(PERMISSION.CALL_LOG, (resp) => {
      const permissionStatus = {
        [PERMISSION_STATUS_RESP_CODE.CLOSE]: () => {
          resolve(false);
        },
        [PERMISSION_STATUS_RESP_CODE.OPEN]: () => {
          resolve(true);
        },
        [PERMISSION_STATUS_RESP_CODE.NONE]: () => {
          resolve(true);
        },
      };
      permissionStatus[resp.code] && permissionStatus[resp.code]();
    });
  });
};

/**
 * 调用客户端 人脸识别模块
 * @param params {Object}  请求参数
 * http://wiki.caijj.net/pages/viewpage.action?pageId=116987137#mPaaS-openModule%E7%BB%84%E4%BB%B6%E8%A7%84%E8%8C%83-%E4%BA%BA%E8%84%B8%E7%BB%84%E4%BB%B6
 *
 * @return {*|AxiosPromise<any>|void}
 */
export const openDetectModule = (params) =>
  new Promise((resolve, reject) => {
    try {
      console.log(
        '人脸识别模块 传给客户端的参数',
        JSON.parse(JSON.stringify(params)),
      );
    } catch (e) {
      throw new Error();
    }

    setPermissionDialogStyle(params);
    ShuheAPI.openModule({
      name: 'livenessDetectCommon',
      params,
      callback: (resp) => {
        try {
          console.log(
            '人脸识别模块 客户端 response *',
            JSON.parse(JSON.stringify(resp)),
          );
        } catch (e) {
          throw new Error();
        }
        const { code, data } = resp;
        if (code === 0) {
          resolve(data);
        } else {
          reject(resp);
        }
      },
    });
  });

/**
 * @param params {Object}  请求参数
 * http://wiki.caijj.net/pages/viewpage.action?pageId=116987137#mPaaS-openModule%E7%BB%84%E4%BB%B6%E8%A7%84%E8%8C%83-%E9%93%B6%E8%A1%8C%E5%8D%A1%E8%AF%86%E5%88%AB
 *
 * @return {*|AxiosPromise<any>|void}
 */
export const openBankModule = (params) =>
  new Promise((resolve, reject) => {
    setPermissionDialogStyle(params);
    ShuheAPI.openModule({
      name: 'bankCardDetect',
      params,
      callback: (resp) => {
        const { code, data } = resp;
        if (code === 0 || code === 3) {
          resolve(resp);
        } else {
          reject(resp);
        }
      },
    });
  });

/**
 * 数据采集
 * http://wiki.caijj.net:8090/pages/viewpage.action?pageId=112714034
 */
export const openDataCollect = (params) => {
  return new Promise((resolve, reject) => {
    if (!params.event) {
      reject({});
    }
    ShuheAPI.appNotify(
      {
        name: 'DATA_COLLECT',
        params,
      },
      (e) => {
        resolve(e);
      },
    );
  });
};

/**
 * @description:
 * @param {*}
 * @return {*}
 */
export enum CACHE_KEY {
  supplement_ID_result = 'supplement_ID_result',
}

const formatKey = (key: CACHE_KEY) => {
  const { p_u }: any = ShuheAPI.allParams();
  return `${key}_${p_u}`;
};

export const saveCacheToLocal = (
  key: CACHE_KEY,
  value: any,
  expireTime?: number,
) =>
  new Promise((resolve, reject) => {
    ShuheAPI.setStorage(
      formatKey(key),
      value,
      () => {
        resolve('success');
      },
      expireTime,
    );
  });

/**
 *
 * 从 本地 取出对应的key 数据
 *
 */
export const getCacheFromLocal = (key: CACHE_KEY) => {
  return new Promise((resolve, reject) => {
    ShuheAPI.getStorage(formatKey(key), (resp) => {
      console.log('取缓存数据', formatKey(key), resp);
      removeCacheFromLocal(key);
      resolve(resp);
    });
  });
};

/**
 *
 * 从 本地 删除对应的key 数据
 *
 */
export const removeCacheFromLocal = (key: CACHE_KEY) =>
  new Promise((resolve, reject) => {
    ShuheAPI.removeStorage(formatKey(key), () => {
      resolve('success');
    });
  });

/**
 * @description: AB页面通信
 * 跳转原生 无需处理
 * 跳转H5 页面，监听 resume 及 cacheKey
 * https://help.aliyun.com/document_detail/84994.html
 */
export const openUrlWithCallback = ({
  url,
  params = {},
  options = {},
  callback,
  cacheKey,
}) => {
  if (url.indexOf('huanbei://mPaaS') < 0) {
    jump(url, params, options, callback);
    return;
  }
  console.log('进入resume事件URL:', url);
  const resumeEvent = async () => {
    console.log('resume 回调 开始获取缓存数据', cacheKey);

    const result = await getCacheFromLocal(cacheKey);
    console.log('resume 回调_获取缓存数据_成功', result);
    callback(result);
    document.removeEventListener('resume', resumeEvent);
  };
  document.addEventListener('resume', resumeEvent);

  // 非mpaas环境下，在微信小程序中监听页面显示
  if (device.weWebview) {
    // 若是H5页面，则进入采用visibilitychange监听页面是否在前台显示
    const pageVisibleEvent = async () => {
      // 页面在前台显示
      if (!document.hidden) {
        console.log('visibilitychange 回调 开始获取缓存数据', cacheKey);
        const result = await getCacheFromLocal(cacheKey);
        console.log('visibilitychange 回调_获取缓存数据_成功', result);
        callback(result);
        document.removeEventListener('visibilitychange', pageVisibleEvent);
      } else {
        console.log('页面被隐藏，不在前台显示');
      }
    };
    document.addEventListener('visibilitychange', pageVisibleEvent);
  }

  jump(url, params, options);
};
