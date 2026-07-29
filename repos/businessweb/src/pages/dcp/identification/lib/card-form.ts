import ShuheAPI from '@shuhejs/shuheapi';
import { getIDCurrentSdk } from './id-recognition';
import { IModeItem } from '@/pages/identification/components/CardForm';

/**
 * @description: 根据 mode,手机类型 更新挽留话术
 * @param {*} mode
 * @param {*} permissionObj
 * @return {*}
 */
export const getPermissionByMode = (mode, permissionObj) => {
  const { detainMessage, guideToSettingMessage } = permissionObj || {};

  if (mode.toLowerCase().indexOf('adk') > -1) {
    return {
      detainMessage,
      guideToSettingMessage,
    };
  }

  const { isIos } = ShuheAPI.detectEnv();
  if (isIos) {
    return {
      detainMessage,
      guideToSettingMessage: '为身份核验，同时方便您识别个人信息、使用上传头像功能等功能，请开启您的照片权限',
    };
  }

  return {
    detainMessage: '为身份核验，同时方便您识别身份证、银行卡等信息，使用上传头像功能，请开启您的手机存储权限',
    guideToSettingMessage: '为身份核验，同时方便您识别身份证、银行卡等信息，使用上传头像功能，请前往手机【设置】开启您的手机存储权限',
  };
};

/**
 * 身份证正反面是否识别校验,返回未校验的
 */
export const onIdDetectValidate = (submitVal, sideObj): Promise<number[]> => {
  return new Promise((resolve) => {
    const { identificationNo, cardValidDate } = submitVal;

    if (identificationNo && cardValidDate) {
      resolve([]);
      return;
    }
    if (!identificationNo && !cardValidDate) {
      resolve([sideObj.front, sideObj.back]);
      return;
    }
    if (!identificationNo) {
      resolve([sideObj.front]);
      return;
    }
    if (!cardValidDate) {
      resolve([sideObj.back]);
      return;
    }
  });
};

/**
 * 必填项校验，返回未校验成功的field
 */
export const onRequireValidate = (requiredFieldList, data): Promise<string[]> => {
  return new Promise((resolve, reject) => {
    const illegalFields = requiredFieldList.filter((field) => !data[field]);
    if (illegalFields.length === 0) {
      resolve([]);
      return;
    }
    resolve(illegalFields);
  });
};

/**
 * 根据 supplierMapping 匹配给客户端识别参数的 supplier
 * 例如ST_SDK, 那给到客户端的应该是 ST，如果 ST_ALBUM, 给客户端应该是 ST_ALBUM, 具体匹配规则由 supplierMapping确定
 */
export const getSupplier = (mode, retryCount, supplierMapping, supperWithMode, retryTimesWithMode) => {
  console.log(supplierMapping, mode, 898989);
  const supplierMode = getIDCurrentSdk(retryTimesWithMode[mode], retryCount, supperWithMode[mode]);
  const currentSupplier = supplierMapping[supplierMode];
  return currentSupplier;
};

/**
 * 识别失败，重试次数自增1
 */
export const increaseCountByMode = (retryCountMap, mode) => {
  const count = retryCountMap[mode] + 1;
  return Object.assign(
    {},
    {
      ...retryCountMap,
      [mode]: count,
    },
  );
};

export const getModeTxtByKey = (modeKey: string | undefined, arr: Array<IModeItem>): string => {
  const eleObj = arr.find(({ mode, text }) => mode === modeKey);
  return eleObj ? eleObj.text : '';
};
