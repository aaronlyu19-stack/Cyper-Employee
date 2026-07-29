import ShuheAPI from '@shuhejs/shuheapi';
import { device } from '@shuhejs/device';
import { parseUrl } from '@shuhejs/utils';

// APP环境 中getUrlParams无数据；allParams中有 sh_bizParams， sh_commonParams，但是 sh_bizParams，仅有业务参数， sh_commonParams 有所有公参
// 小程序 getUrlParams 有公参和业务参数
export const getCommonParams = () => {
  if (device.mpaas) {
    const { sh_commonParams } = ShuheAPI.allParams() || {};
    return sh_commonParams || {};
  }
  return ShuheAPI.getUrlParams() || {};
};

/**
 * @description: 设置环境，__iframeOnline 用于更改嵌入的iframe 的 device值
 * @param {*} link
 * @param {*} quickLendKey
 * @param {*} surveyBizParams
 * @return {*}
 */
export const getIframeSrc = ({ link, quickLendKey, surveyBizParams }) => {
  const params = parseUrl(link, {
    __iframeOnline: '1',
    key: quickLendKey,
    ...surveyBizParams,
    ...getCommonParams(),
  });
  return params?.url || '';
};
