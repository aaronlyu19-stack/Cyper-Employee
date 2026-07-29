import ShuheAPI from '@shuhejs/shuheapi';
import { accessArms as accessArmsInner } from '@shuhejs/utils';

const accessArms = () => {
  if (UI_RUNTIME_ENV !== 'prod') {
    return;
  }

  const armsConfig = {
    pid: ARMS_PID,
    appType: 'web',
    imgUrl: 'https://arms-retcode.aliyuncs.com/r.png?',
    sendResource: true,
    enableLinkTrace: true,
    behavior: true,
    useFmp: true,
    urlHelper: [{ rule: /\/([/]+)?\d{1,20}/g, target: '/$1**' }, /\/$/],
    sample: UMI_ENV === 'offline' ? 10 : 1,
    pvSample: 10,
    disableHook: false, // 关闭api自动上报
    armsSwitch: true,
    release: '',
  };

  const ignoreErrors = [
    /c35|Network Error|dmlife.onWebMessage|window\.getImageSrcByCoordinate|window\.getSelectionForSearch|Request failed with status code 502|document\.querySelector\(['"]{1}video['"]{1}\)|^Script error\.?$/,
    'WebKit 遇到内部错误 ',

    // 过滤安卓客户端内部产生的错误，该错误暂时无法修复
    'Java object is gone',

    // 过滤同屏辅助包内部产生的js错误，该错误暂时无法修复
    'Unexpected token *',
    "Unexpected token '*'. Expected an opening '(' before a async function's parameter list.",
  ];

  const { p_u = '', r_c = '' } =
    ShuheAPI.allParams() || ShuheAPI.getUrlParams();

  return accessArmsInner(armsConfig, ignoreErrors, { p_u, r_c });
};

export { accessArms };
