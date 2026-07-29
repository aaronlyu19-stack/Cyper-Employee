import ShuheAPI from '@shuhejs/shuheapi';

/**
 * 给埋点eventName属性增加页面名称前缀（按约定埋点名称需要拼接页面名称和事件名称）
 * 在App mPaaS环境中，ShuheAPI.track会给behaviorName参数自动加上页面名称前缀作为eventName，如显示传递eventName参数则不做处理
 * 此处统一App和H5环境，如只传递了behaviorName参数，则拼接页面名称前缀并赋值给eventName
 * 为方便调用，减少页面每个埋点处都传递相同的页面名称参数，此处封装一个高阶函数，每个页面一次性调用传递页面名称参数，后续使用此高阶函数的返回函数埋点
 * @param {String} pageName 页面名称
 * @returns {Function} 真实埋点函数（闭包内封装了页面名称拼接逻辑）
 */
export function useTrack(pageName = '') {
  const { isWeChat } = ShuheAPI.detectEnv();
  const fullPageName = pageName + (pageName ? (isWeChat ? '_公众号_' : '_') : '');

  return ({ eventName, behaviorName, ...restArgs }) => {
    if (!eventName && behaviorName && pageName) {
      eventName = `${fullPageName}${behaviorName}`;
    }

    ShuheAPI.track({ eventName, behaviorName, ...restArgs });
  };
}
