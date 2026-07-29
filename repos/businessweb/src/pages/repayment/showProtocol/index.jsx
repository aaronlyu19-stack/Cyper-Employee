import './index.less';

import { Toast } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useRef, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { composeParams } from '@/utils/composeParams';

import { getNegotiateProtocolContent } from '../services';

const App = () => {
  const prefixCls = 'iframeContainer';
  const [content, setContent] = useState('');
  const iframeDom = useRef(null);

  const getContentData = () => {
    const getContentSuccess = (resp) => {
      const { data = {} } = resp || {};
      const { contractContent = '' } = data;
      setContent(contractContent);
    };

    const getContentFail = (err) => {
      console.log(err);
      Toast.info(err?.message || '系统异常，请稍后再试', '', 1500);
    };

    const { negotiateNo, contractCode } = composeParams();
    getNegotiateProtocolContent({
      negotiateNo,
      contractCode,
    }).then(getContentSuccess, getContentFail);
  };

  useEffect(() => {
    const setNav = () => {
      const backHandler = () => {
        ShuheAPI.popWindow();
      };
      const navParams = {
        backHandler,
      };
      adaptAPI.updateNavigationBar(navParams);
    };

    setNav();

    getContentData();
  }, []);

  useEffect(() => {
    // ios的webview对iframe的srcdoc属性支持情况不明确，采用js方式写入html内容提升兼容性
    // https://developer.mozilla.org/en-US/docs/Web/HTML/Element/iframe#browser_compatibility

    const iframeWindowObj = iframeDom.current?.contentWindow || {};
    iframeWindowObj?.document?.write?.(content);
  }, [content]);

  return <iframe className={prefixCls} ref={iframeDom} />;
};

export default App;
