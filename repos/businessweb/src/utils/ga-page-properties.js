import ShuheAPI from '@shuhejs/shuheapi';

import pageInfoJson from '../../config/mpaas/pageInfo.json';
import h5PageConfig from '../../config/page-properties';
import packageJson from '../../package.json';

/**
 * @description: 返回链接对应的pageId
 * @param {string} ruleNames
 * @param {any} appData
 * @param {string} inputString
 * @return {*}
 */
function findMatchedPageId(ruleNames, appData, inputString) {
  let matchedKey = null;
  ruleNames.some((ruleName) => {
    const rules = appData[ruleName];
    if (!rules) return false;
    return Object.keys(rules).some((key) => {
      if (key.includes(inputString)) {
        if (typeof rules[key] !== 'string') {
          // 如果是对象类型，则不考虑
          return false;
        }
        matchedKey = rules[key];
        return true;
      }
      return false;
    });
  });
  return matchedKey;
}

/**
 * @description: 兼容离线包现有配置，从中取pageID、pageName
 * @param {string} inputString
 * @param {string} appName
 * @return {*}
 */
function findPagePropertiesFromMpaas(inputString, appName) {
  const jsonString = JSON.stringify(pageInfoJson).replace(
    /{{appName}}/g,
    appName,
  );
  const newPageInfoJson = JSON.parse(jsonString);

  const pageInfoData = newPageInfoJson['{{appId}}'];

  const ruleNames = ['rules']; // pathname对应的规则匹配区
  const matchedKey = findMatchedPageId(ruleNames, pageInfoData, inputString);

  if (typeof matchedKey === 'string' && pageInfoData.pages[matchedKey]) {
    // 不考虑需要等待接口response的拼接逻辑
    return {
      pageId: matchedKey,
      pageName: pageInfoData.pages[matchedKey].name,
    };
  }

  return null;
}

function getH5PageInfo(url, appName) {
  const ruleKey = url.split(appName);
  const path = ruleKey[1] || '';
  const rule = h5PageConfig.rules[path];
  if (rule) {
    const page = h5PageConfig.pages[rule.pageId];
    return {
      pageId: rule.pageId,
      pageName: page?.pageName,
    };
  }
  return null;
}

/**
 * 非离线包 环境需要设置全局的 pageId、pageName ，供h5a 底层库使用
 */
export const setGaPageProperties = () => {
  const projectName = packageJson.name;

  console.log('从离线包配置中读到的页面属性', projectName);
  let { pathname } = window.location;
  if (UI_RUNTIME_ENV === 'local') {
    pathname = `/${projectName}${pathname}`;
  }
  // 小程序环境无index.html， 离线包环境会有 index.html, 统一格式然后去离线包路由表中找数据
  const path = pathname.includes('index.html')
    ? pathname
    : `${pathname}/index.html`; // 避免离线包页面路由在小程序环境时，无法匹配到pageId

  const pageProperties = findPagePropertiesFromMpaas(path, projectName); // 小程序环境也优先使用离线包中的配置

  console.log('从离线包配置中读到的页面属性', path, pageProperties);
  if (pageProperties) {
    ShuheAPI.setGlobalTrackParams({
      pageId: pageProperties.pageId,
      pageName: pageProperties.pageName,
    });
    return;
  }

  const h5PageProperties = getH5PageInfo(pathname, projectName);
  console.log('从H5配置中读到的页面属性', pathname, h5PageProperties);

  if (h5PageProperties) {
    ShuheAPI.setGlobalTrackParams({
      pageId: h5PageProperties.pageId,
      pageName: h5PageProperties.pageName,
    });
    return;
  }
  console.log('注意：页面未设置pageId、pageName');
};
