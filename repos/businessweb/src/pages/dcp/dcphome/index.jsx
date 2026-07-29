import '../../../static/css/base.less';
import './styles.less';

import { Loading } from '@shuhecomp/polyfill-js';
import React, { Component, useEffect, useState } from 'react';

import confplus from '@/services/confplus';

import DcpHomeV2 from '../dcphomeV2';
import App from './App';

class DcpHome extends Component {
  render() {
    return <App />;
  }
}

const RenderDcpHome = () => {
  const [isGray, setIsGray] = useState(false);
  const [isLoadingPage, setIsLoadingPage] = useState(true);

  const getGrayConfig = () => {
    const getGrayConfigSuccess = (res) => {
      console.log('dcpHome_ui_version: ', res);
      const { data } = res;
      const { enableV2 = false } = data || {};
      setIsGray(enableV2);
    };

    const getGrayConfigFail = (err) => {
      console.log('dcpHome_ui_version fail: ', err);
    };

    const getGrayConfigFinal = () => {
      Loading.hide();
      setIsLoadingPage(false);
    };

    Loading.show();
    confplus
      .get('dcpHome_ui_version')
      .then(getGrayConfigSuccess, getGrayConfigFail)
      .finally(getGrayConfigFinal);
  };

  useEffect(() => {
    getGrayConfig();
  }, []);

  if (isLoadingPage) {
    console.log('isLoadingPage empty ele');
    return <div />;
  }

  return isGray ? <DcpHomeV2 /> : <DcpHome />;
};

export default RenderDcpHome;
