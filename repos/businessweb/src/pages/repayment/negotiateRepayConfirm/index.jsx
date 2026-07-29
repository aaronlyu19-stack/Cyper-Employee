import './index.less';

import { Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useCallback, useEffect, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { composeParams } from '@/utils/composeParams';

import { authErrorBg, docErrorBg, docSuccessBg } from '../img/index';
import { getNegotiateSignContractStatus } from '../services';
import { VIEW_MAP } from './constant';
import {
  ConfirmView,
  LoginView,
  NotarizationView,
  SignContractView,
  TimeoutView,
} from './views';

const App = () => {
  const prefixCls = 'negotiateRepayDetailPage';

  const [view, setView] = useState('');
  const [viewData, setViewData] = useState({});

  const getNegotiateInfoData = () => {
    const getNegotiateDataSuccess = (resp) => {
      const { data = {} } = resp || {};
      const { jumpStep = '' } = data || {};
      setView(VIEW_MAP[jumpStep]);
      setViewData(data || {});
    };

    const getNegotiateDataFail = (err) => {
      console.log('getNegotiateDataFail err: ', err);
      Toast.info(err?.message || '系统异常，请稍后再试', '', 1500);
    };

    const { negotiateNo } = composeParams();

    getNegotiateSignContractStatus({ negotiateNo }).then(
      getNegotiateDataSuccess,
      getNegotiateDataFail,
    );
  };

  const generatePicProps = useCallback(
    ({ src = '', title = '', desc = '', prompt = '', btnConfig = {} }) => {
      return {
        src,
        title,
        desc,
        prompt,
        btnConfig,
      };
    },
    [],
  );

  const generateBtnConfig = useCallback(
    ({ btnText = '', btnType = '', btnClick = () => {} }) => {
      return {
        btnText,
        btnType,
        btnClick,
      };
    },
    [],
  );

  const handleSwitchView = (viewName) => {
    setView(viewName);
  };

  const handleChildrenChangeView = (childrenData) => {
    const { jumpStep } = childrenData || {};
    handleSwitchView(VIEW_MAP[jumpStep]);
    setViewData(childrenData);
  };

  const dynamicRenderView = () => {
    let renderView = null;
    let props = {};
    switch (view) {
      case VIEW_MAP.LINK_TIMEOUT:
        props = generatePicProps({
          src: docErrorBg,
          ...viewData?.notaryPageBo,
        });
        renderView = <TimeoutView picProps={props} />;
        break;
      case VIEW_MAP.NOT_NEGOTIATE_LOGIN:
        props = generatePicProps({
          src: authErrorBg,
          ...viewData?.notaryPageBo,
          btnConfig: generateBtnConfig({
            btnText: '重新登录',
            btnClick: () => {
              adaptAPI.login();
            },
          }),
        });
        renderView = <LoginView picProps={props} />;
        break;
      case VIEW_MAP.NEGOTIATE_INFO:
        renderView = (
          <ConfirmView
            dataSource={viewData}
            onChangeView={handleChildrenChangeView}
          />
        );
        break;
      // 已签署,赋强公证通过
      case VIEW_MAP.SIGNED_NOTARY:
        props = generatePicProps({
          src: docSuccessBg,
          ...viewData?.notaryPageBo,
        });
        renderView = <NotarizationView picProps={props} />;
        break;
      // 未签署,未赋强公证
      case VIEW_MAP.NOT_SIGN_NOTARY:
        props = generatePicProps({
          src: docSuccessBg,
          ...viewData?.notaryPageBo,
        });
        renderView = <SignContractView picProps={props} />;
        break;
      // 未签署协议,赋强公证失败
      case VIEW_MAP.SIGN_NOTARY_FAILED:
        props = generatePicProps({
          src: docSuccessBg,
          ...viewData?.notaryPageBo,
        });
        renderView = <SignContractView picProps={props} />;
        break;
      default:
        renderView = <div />;
        break;
    }
    return renderView;
  };

  useEffect(() => {
    const setNav = () => {
      const backHandler = () => {
        ShuheAPI.popWindow();
      };
      const navParams = {
        navTitle: '协商还款确认',
        backHandler,
      };
      adaptAPI.updateNavigationBar(navParams);

      if (!device.isInApp) {
        document.title = '协商还款确认';
      }
    };

    setNav();

    getNegotiateInfoData();

    ShuheAPI.pageDidBecomeVisible(() => getNegotiateInfoData());
  }, []);

  return <div className={prefixCls}>{dynamicRenderView()}</div>;
};

export default App;
