import { Loading } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';
import React, { useEffect, useMemo, useRef, useState } from 'react';

import { startDetect } from '@/pages/repayment/faceVerify/face-recognition';
import { fetchFaceResult } from '@/pages/repayment/faceVerify/services';

import { getDomainByRuntime } from '../../lib/miniDomain';
import { onDevelopTrack } from '../../pages/repayment/util';
import { openDealPasswordVerify } from '../../utils/native-lib';
import { checkQuickLend, FUSING_TIME } from './checkQuickLend';
import { getIframeSrc } from './initIframeDevice';
import style from './style.less';

const { origin, link } = getDomainByRuntime(UI_RUNTIME_ENV) || {}; // 使用在线H5的极速借款弹窗页面链接

const QuickLendPopup = (props) => {
  const { surveyBizParams } = props || {};
  const [status, setStatus] = useState('loading');
  const statusRef = useRef(status);
  const timerId = useRef(null);

  const [iframeSrc, setIframeSrc] = useState('');

  statusRef.current = status;

  useEffect(() => {
    const joinIframeSrc = ({ quickLendKey }) => {
      const showLink = getIframeSrc({
        link,
        quickLendKey,
        surveyBizParams,
      });
      setIframeSrc(showLink);
      console.log('showLink', showLink);
      onDevelopTrack(`iframe_${link}`);
    };

    const fetchData = async () => {
      try {
        const res = await checkQuickLend(surveyBizParams);
        console.log('fetchData success');
        joinIframeSrc({
          quickLendKey: res.cacheKey,
        });
      } catch (err) {
        setStatus('close');
        console.log('fetchData fail', err);
        onDevelopTrack(`显示极速弹窗失败_${err?.message}`, {
          content: err,
        });
      }
    };
    fetchData();
  }, [surveyBizParams]);

  useEffect(() => {
    if (status === 'loading') {
      Loading.show();
      timerId.current = setTimeout(() => {
        if (statusRef.current === 'loading') {
          onDevelopTrack(`显示极速弹窗失败_loading状态下接收消息超时`);
          Loading.hide(); // 防止接收不到iframe消息，导致一直显示loading
        }
      }, FUSING_TIME);
    } else {
      Loading.hide();
      timerId.current && clearTimeout(timerId.current);
      timerId.current = null;
    }
  }, [status]);

  useEffect(() => {
    const handleMessage = (e) => {
      if (e.origin !== origin) return;

      const {
        iframeOnlineMethod,
        config = {},
        quickLendModalStatus,
      } = e?.data?.data || {};
      console.log('接受消息，子容器调用businessweb 的sdk ', e);
      onDevelopTrack(
        `还款接收到的消息参数_${iframeOnlineMethod}_${quickLendModalStatus}`,
      );

      if (!iframeOnlineMethod && !quickLendModalStatus) {
        // 避免处理其他消息
        return;
      }

      switch (iframeOnlineMethod) {
        case 'openModule':
          handleOpenModule(config);
          break;
        case 'openUrl':
          ShuheAPI.openUrl(
            config.url,
            config.params,
            config.options,
            config.callback,
          );
          break;
        case 'quick_lend_faceVerify': // 父级页面做人脸验证
          startFaceVerify(config);
          break;
        default:
          handleModalStrategy(quickLendModalStatus);
          break;
      }
    };

    window.addEventListener('message', handleMessage, false);

    // Clean up function to remove the event listener when the component unmounts
    return () => {
      window.removeEventListener('message', handleMessage, false);
    };
  }, [origin]);

  const handleOpenModule = (config) => {
    const { name, params } = config;
    switch (name) {
      case 'dealPasswordVerify':
        handleDealPassword(params);
        break;
      // case 'test':
      //   handleTest(params);
      // break;
      default:
        break;
    }
  };

  const startFaceVerify = (thisConfig) => {
    const { params } = thisConfig;
    // 验证成功函数，发送‘成功消息’到iframe
    const onSuccess = (res) => {
      console.log('quick-lend-face3.0-success');
      sendMsgToChildrenIframe({
        iframeOnlineRespFrom: 'quick-lend-face3.0-success',
        resp: {
          res,
        },
      });
    };
    // 验证失败函数，发送‘失败消息’到iframe
    const onError = (err) => {
      console.log('quick-lend-face3.0-faild');
      sendMsgToChildrenIframe({
        iframeOnlineRespFrom: 'quick-lend-face3.0-faild',
        resp: {
          err,
        },
      });
    };
    const getFaceResultInH5 = (faceResultParams) => {
      console.log('getFaceResultInH5: ', faceResultParams);
      return fetchFaceResult(faceResultParams);
    };
    const { scene, faceDetectData: faceData, wantLocal } = params; // wantLocal 表示是否优先使用原生sdk
    startDetect(
      faceData,
      { scene },
      onSuccess,
      onError,
      getFaceResultInH5,
      wantLocal,
    );
  };

  /**
   * @description: 调用客户端交易密码组件
   * @param {*} params
   * @return {*}
   */
  const handleDealPassword = async (params) => {
    console.log('handleDealPassword params', params);
    const resp = await openDealPasswordVerify(params);
    console.log('handleDealPassword resp', resp);

    sendMsgToChildrenIframe({
      iframeOnlineRespFrom: 'dealPasswordVerify',
      resp,
    });
  };

  /**
   * @description: 向子iframe抛消息
   * @param {*} iframeOnlineRespFrom
   * @param {*} resp
   * @return {*}
   */
  const sendMsgToChildrenIframe = ({ iframeOnlineRespFrom, resp }) => {
    const iframe = document.getElementById('quickLendPopup');
    iframe.contentWindow.postMessage(
      {
        data: {
          iframeOnlineRespFrom,
          resp,
        },
      },
      origin,
    );
  };

  /**
   * @description: 处理当前弹窗 状态
   * @param {*} status
   * @return {*}
   */
  const handleModalStrategy = (curStatus) => {
    const strategy = {
      close: () => setStatus('close'),
      show: () => setStatus('show'),
    };

    const executeStrategy = strategy[curStatus];
    if (executeStrategy) {
      executeStrategy();
    }
  };

  const popupCls = useMemo(() => {
    const arr = [style.quickLendPopup];
    const strategy = {
      loading: () => {
        arr.push(style.loading);
      },
      show: () => {
        arr.push(style.show);
      },
      close: () => {
        arr.push(style.hidden);
      },
    };
    strategy[status] && strategy[status]();

    return arr.join(' ');
  }, [status]);

  return (
    <>
      <div className={popupCls}>
        {iframeSrc && (
          <iframe
            id="quickLendPopup"
            src={iframeSrc}
            style={{ border: 'none', height: '100%', width: '100%' }}
          />
        )}
      </div>
    </>
  );
};

export default QuickLendPopup;
