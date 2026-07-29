// eslint-disable-next-line import/extensions
// /* global inHb */
import './style.less';

import ShuheAPI from '@shuhejs/shuheapi';
import { device } from '@shuhejs/device';
import React, { useEffect } from 'react';

import adaptAPI from '@/lib/adaptAPI';

import { fastRepayCheck, setMemory } from '../services';
import { onDevelopTrack } from '../util';

const { p_u: pu } = ShuheAPI.allParams() || ShuheAPI.getUrlParams();

const App = () => {
  const goToRepayConfirmPage = () => {
    fastRepayCheck()
      .then(({ data }) => {
        const newData = JSON.stringify(data);
        onDevelopTrack(`极速还款获取数据为：${pu}-${newData}`);
        setMemory({ key: newData }).then(({ data: res }) => {
          const { key } = res;
          onDevelopTrack(`极速还款存储的key及对应值为：${pu}-${key}`);
          let url = `${window?.location?.origin}${window?.head?.CONTEXT_PATH}repayment-confirm?surveyPageId=repayment_confirm&confirmKey=${key}`;

          if (device.mpaas) {
            url = `huanbei://mPaaS/repaymentConfirm?surveyPageId=repayment_confirm&confirmKey=${key}`;
          }

          ShuheAPI.openUrl(url, null, {
            beginFlow: true,
            dismissSelf: true,
          });
        });
      })
      .catch(({ message, code, data }) => {
        console.log('err code: ', code, data);
        // 错误码300001,说明要去人脸识别
        if (code === 300001 || data?.code === 300001) {
          const repaymentFaceUrl = device.mpaas
            ? 'huanbei://mPaaS/repaymentFace'
            : `${window.location.origin}/businessweb/repayment-face`;
          ShuheAPI.openUrl(repaymentFaceUrl);
          return;
        }

        // 跳转至待还页
        // 安卓用titleBarHidden=1参数关闭dmlife导航栏
        let url = `${window?.location?.origin}${window?.head?.CONTEXT_PATH}repayment?titleBarHidden=1`;
        if (device.mpaas) {
          url = 'huanbei://mPaaS/repaymentHome';
        }
        ShuheAPI.openUrl(url, null, {
          beginFlow: true,
          dismissSelf: true,
        });
      });
  };

  useEffect(() => {
    if (device.mpaas) {
      onDevelopTrack(
        `新还款中转页(mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    } else {
      onDevelopTrack(
        `新还款中转页(非mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    }
    if (device.isInApp) {
      adaptAPI.updateNavigationBar({
        backHandler: () => ShuheAPI.popWindow(),
        navTitle: '极速还款',
      });
    }
    goToRepayConfirmPage();

    localStorage.removeItem('back_from_repayment_face');
    // 当页面从人脸页直接返回时，关闭页面。否则继续请求
    if (device.isInApp) {
      adaptAPI.pageDidBecomeVisible(() => {
        const backFromFacePage = localStorage.getItem(
          'back_from_repayment_face',
        );
        if (backFromFacePage) {
          localStorage.removeItem('back_from_repayment_face');
          ShuheAPI.popWindow();
        } else {
          goToRepayConfirmPage();
        }
      });
    } else {
      ShuheAPI.pageDidBecomeVisible(() => {
        const backFromFacePage = localStorage.getItem(
          'back_from_repayment_face',
        );
        if (backFromFacePage) {
          localStorage.removeItem('back_from_repayment_face');
          ShuheAPI.popWindow();
        } else {
          goToRepayConfirmPage();
        }
      });
    }
  });

  return <div id="pre-loading" />;
};

export default App;
