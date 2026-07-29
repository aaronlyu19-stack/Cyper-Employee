import { openIDModule } from '@/pages/dcp/lib/index';

import { ID_RECOGNITION } from '../constant/idInfo';

export const startIDRecognition = ({
  currentSupplier,
  idCardSide,
  permission,
  onSuccess,
  onError,
}: any) => {
  const isYuanLi = currentSupplier === ID_RECOGNITION.SUPPLIER.YUAN_LI.key;
  const params = {
    currentSupplier,
    idCardSide,
    permission,
    tcSdkParamsUrl: ID_RECOGNITION.tcSdkParamsUrl,
    megviiSdkParamsUrl: isYuanLi
      ? ID_RECOGNITION.yuanLiSdkParamsUrl
      : ID_RECOGNITION.megviiSdkParamsUrl,
    process: ID_RECOGNITION.PROCESS,
  };

  openIDModule(params).then(onSuccess).catch(onError);
};

/**
 * 分割 供应商 及识别方式
 * @param supplierMode {String} ST_SDK
 * @return {object} { supplier: ST, mode: SDK }
 */
export const splitSupplierMode = (supplierMode: string) => {
  const supplierModeArr = supplierMode.split('_');

  return {
    supplier: supplierModeArr[0] || '',
    mode: supplierModeArr[1] || '',
  };
};

/**
 * 根据重试次数，选择对应的sdk
 * @return {string}
 */
export const getIDCurrentSdk = (
  currRetryCount: number,
  retryCount: number,
  arr: string[],
) => {
  const s = Math.floor(currRetryCount / retryCount);
  const idx = s % arr.length;
  return arr[idx];
};

/**
 * 根据 mode 设置 初始化 重试次数
 * @param modeOptions { Array } 识别方式列表 [{ mode: 'SDK', text: '' }, { mode: 'ALBUM', text: '' }]
 * @param filed {String} 'mode'
 * @return { Object }  { SDK: 0, ALBUM: 0 }
 */
export const setRetryTimeByModes = (modeOptions: any, filed: string) =>
  modeOptions.reduce(
    (acc: any, cur: any) =>
      Object.assign(acc, {
        [cur[filed]]: 0,
      }),
    {},
  );

/**
 * 识别方式、供应商组合成的 身份证识别 key
 * @param modeOptions {Array} 识别方式列表 [{ mode: 'SDK', text: '' }, { mode: 'ALBUM', text: '' }]
 * @param suppliers {Array} 供应商 ['ST', 'TC']
 * @return { Object }
 * {
 *   ALBUM: ['ST_ALBUM', 'TC_ALBUM'],
 *   SDK: ['ST_SDK', 'TC_SDK'],
 * }
 */
export const setSupplierWithMode = (modeOptions: any, suppliers: string[]) =>
  modeOptions.reduce((acc: any, { mode }: any) => {
    const curModeSupplierList = suppliers.map(
      (supplier: string) => `${supplier}_${mode}`,
    );
    return Object.assign(acc, {
      [mode]: curModeSupplierList,
    });
  }, {});

export const isObject = (value: any) => {
  if (!value) {
    return false;
  }
  return (
    Object.prototype.toString.call({}).toLocaleLowerCase() === '[object object]'
  );
};

/**
 * 删除多余的key值
 */
export const removeReduantProperty = (data: any, keysList: string[]) => {
  if (!isObject(data)) {
    return data;
  }

  const result = Object.assign({}, data);

  keysList.forEach((aKey) => {
    if (Object.prototype.hasOwnProperty.call(result, aKey)) {
      delete result[aKey];
    }
  });
  return result;
};

/**
 * 取需要的key值，并转为string
 */
export const formatCardInfoJson = (data: any) => {
  const {
    address,
    issueGroupOrigin,
    backImageType,
    frontImageType,
    birthdayDay,
    birthdayMonth,
    birthdayYear,
    sex,
    nameOrigin,
    nation,
    identificationNo,
    cardValidDate,
    supplier,
  } = data;

  const result = {};

  const strategy = {
    [ID_RECOGNITION.SUPPLIER.ST.key]: {
      nameRect: data.nameRect,
      numberRect: data.numberRect,
      photoRect: data.photoRect,
    },
    [ID_RECOGNITION.SUPPLIER.TC.key]: {
      tcFrontOcrAlarmCode: data.tcFrontOcrAlarmCode,
      tcBackOcrAlarmCode: data.tcBackOcrAlarmCode,
    },
  } as const;
  const specialObjBySupplier =
    strategy[supplier as keyof typeof strategy] || {};
  Object.assign(result, specialObjBySupplier);

  Object.assign(result, {
    address,
    backImageType,
    frontImageType,
    birthdayDay,
    birthdayMonth,
    birthdayYear,
    nation,
    authority: issueGroupOrigin,
    gender: sex,
    name: nameOrigin,
    number: identificationNo,
    timeLimit: cardValidDate,
  });

  return JSON.stringify(result);
};

/**
 * 信息确认弹窗内容 格式化
 */
export const formatConfirmContentList = (data: any) => {
  const { name, identificationNo } = data;
  return [
    {
      label: '姓名',
      value: name,
    },
    {
      label: '身份证号',
      value: identificationNo,
    },
  ];
};
