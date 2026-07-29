import { PreLoading, SafePage } from '@/components';
import { getUrlQueries } from '@/utils/index';
import React, { useEffect, useState } from 'react';
import { jump } from '../../../utils/index';
import { getJumpUrl, getNextJumpUrl } from './services';

const Transfer = function () {
  const [hasError, setHasError] = useState(false);
  const params = getUrlQueries(location.href);

  const route = () => {
    getJumpUrl(params)
      .then((res) => {
        if (res && res.data && res.data.jumpUrl) {
          const url = res.data.jumpUrl;
          const query = getUrlQueries(url);

          // 地址中包含“enjoyPayHomeNew”的话，获取下个跳转地址来跳转，否则直接跳转
          if (url.indexOf('enjoyPayHomeNew') > -1) {
            nextRoute(query);
          } else {
            jump(url);
          }
        } else {
          setHasError(true);
        }
      })
      .catch(() => {
        setHasError(true);
      });
  };

  const nextRoute = (query) => {
    getNextJumpUrl(params)
      .then((res) => {
        if (res && res.data && res.data.jumpUrl) {
          jump(res.data.jumpUrl, query);
        } else {
          setHasError(true);
        }
      })
      .catch(() => {
        setHasError(true);
      });
  };

  const onReload = () => {
    setHasError(false);
    route();
  };

  useEffect(() => {
    // 流程中有子页面状态变更后跳转到首页的逻辑。由于跳转到首页需要layoutCode等参数，没法直接跳过去。
    // App中的处理逻辑是在跳到之前，先调用接口获取跳转URL，然后根据跳转URL跳转（其实并不是跳首页，而是根据返回地址跳转）
    // H5中的逻辑类似，只不过需要中转页来承载调用接口并跳转的逻辑
    // 由于初始进入中转页时会传递一些参数，为了后续跳转参数不丢失，此处把完整地址保存，后续直接跳转此地址
    window.sessionStorage.setItem('dcp_homepage', location.href);
  });

  useEffect(() => {
    const { p_d, openAcctChannel } = params;

    // p_d在浏览器环境中代表版本，可在配置微信菜单地址时配置上此参数，在此入口处保存下来，浏览器环境后续流程接口中需要用到
    // 之所以存在sessionStorage而非localStorage，是由于万一后续不再用到，配置的地方去掉就好了，用户下次进来即有效，不用考虑代码维护删除
    if (p_d) {
      window.sessionStorage.setItem('p_d', p_d);
    }

    // 接口需要根据openAcctChannel区分开户渠道，在浏览器环境中，后端要求在入口处如果获取到此值的话就一直带下去
    // 所以此处把它存下来，后续跳转的公共方法”jump“方法会读取到此值，有则作为参数附带到URL中跳转
    if (openAcctChannel) {
      window.sessionStorage.setItem('dcp_openAcctChannel', openAcctChannel);
    }
  }, []);

  useEffect(() => {
    route();
  }, []);

  return hasError ? <SafePage onReload={onReload} /> : <PreLoading />;
};

export default Transfer;
