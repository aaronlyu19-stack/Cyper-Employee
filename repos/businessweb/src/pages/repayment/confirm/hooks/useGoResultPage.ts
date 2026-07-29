import { Loading } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';
import { useCallback } from 'react';

import { getCommonParams } from '@/components/QuickLendPopup/initIframeDevice';

import { LOCAL_STORAGE_KEYS } from '../../contant';
import { setMemory } from '../../services';
import { onDevelopTrack } from '../../util';
import type { RepaySubmitResult } from './types';

/**
 * 还款结果页跳转 Hook
 * 将还款结果数据存储到 localStorage 和远程缓存后，跳转到结果页
 */
export const useGoResultPage = () => {
  const goResultPage = useCallback((data: RepaySubmitResult) => {
    const dataStr = JSON.stringify(data);
    window.localStorage.setItem(LOCAL_STORAGE_KEYS.result, dataStr);

    Loading.show();
    setMemory({ key: dataStr })
      .then(({ data: res }) => {
        Loading.hide();
        const { key } = res;
        const repaymentResultPagePath = '/businessweb/repayment-result';
        let url = `${window?.location?.origin}${repaymentResultPagePath}?pageId=repayment_result&surveyPageId=repayment_result&resultKey=${key}`;

        if (device.mpaas) {
          const extraParams = getCommonParams();
          const link = `${repaymentResultPagePath}`;
          const linkParams = parseUrl(link, {
            pageId: 'repayment_result',
            surveyPageId: 'repayment_result',
            resultKey: `${key}`,
            ...extraParams,
          });
          const endUrl = `huanbei://lc/wm?relativeUrl=${encodeURIComponent(
            linkParams?.url,
          )}`;
          url = endUrl;
          onDevelopTrack('resultPage-confirm jumpUrl-real', linkParams?.url);
        }

        onDevelopTrack('resultPage-confirm jumpUrl-huanbei', url);

        device.isInApp
          ? ShuheAPI.openUrl(url, null, {
              dismissSelf: true,
            })
          : ShuheAPI.openUrl(url, null, {
              replace: true,
            });
      })
      .catch(() => {
        Loading.hide();
      });
  }, []);

  return goResultPage;
};
