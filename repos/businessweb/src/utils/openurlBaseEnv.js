import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { parseUrl } from '@shuhejs/utils';

export const openUrlByEnv = ({ params, mpaasUrl, webUrl, options = {} }) => {
  if (device.mpaas && mpaasUrl) {
    // 无mpaas环境传入空值，会进入在线环境
    const mpaasUrlObj = parseUrl(mpaasUrl, params);
    console.log('debug-newurl-mpaas', mpaasUrlObj?.url);
    ShuheAPI.openUrl(`${mpaasUrlObj?.url}`, null, options);
    return;
  }
  // 非离线包环境
  // 本地跳转
  if (UI_RUNTIME_ENV === 'local') {
    const localUrlObj = parseUrl(
      `${window?.location?.origin}/${webUrl}`,
      params,
    );
    console.log('debug-newurl-local', localUrlObj?.url);
    ShuheAPI.openUrl(localUrlObj?.url, null, options);
    return;
  }
  const thisUrlObj = parseUrl(
    `${window?.location?.origin}${window?.head?.CONTEXT_PATH}${webUrl}`,
    params,
  );
  console.log('debug-newurl-h5', thisUrlObj?.url);
  ShuheAPI.openUrl(thisUrlObj?.url, null, options);
};
