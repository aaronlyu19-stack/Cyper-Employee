import './index.less';

import { Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { composeParams } from '@/utils/composeParams';

import { getNegotiateRepayContractInfo } from '../services';
import { jumpIcon } from './imgs';

const App = () => {
  const prefixCls = 'generateProtocolList';
  const [protocolData, setProtocolData] = useState([]);

  const getProtocolData = () => {
    const getProtocolDataSuccess = (resp) => {
      const { data = {} } = resp || {};
      console.log(resp);
      const { negotiateContractList = [] } = data;
      setProtocolData(negotiateContractList);
    };

    const getProtocolDataFail = (err) => {
      console.log(err);
      Toast.info(err?.message || '系统异常，请稍后再试', '', 1500);
    };

    const { negotiateNo } = composeParams();

    getNegotiateRepayContractInfo({
      negotiateNo,
    }).then(getProtocolDataSuccess, getProtocolDataFail);
  };

  const renderProtocolItem = (itm, idx, origin) => {
    const { contractName: protocolName = '', contractCode = '' } = itm || {};

    const handleProtocolClick = () => {
      const { negotiateNo } = composeParams();
      const protocolUrl = `${window.origin}/businessweb/repayment-showProtocol?negotiateNo=${negotiateNo}&contractCode=${contractCode}`;
      ShuheAPI.openUrl(protocolUrl);
    };

    const isLast = idx === origin.length - 1;

    return protocolName ? (
      <div
        className={`${prefixCls}Item`}
        key={idx}
        onClick={handleProtocolClick}
      >
        <div
          className={`${prefixCls}Wrapper`}
          style={isLast ? { borderBottom: 'none' } : {}}
        >
          <div className={`${prefixCls}ItemLeft`}>{protocolName}</div>
          <div className={`${prefixCls}ItemRight`}>
            <img className={`${prefixCls}ItemIcon`} src={jumpIcon} alt="" />
          </div>
        </div>
      </div>
    ) : null;
  };

  useEffect(() => {
    const { pageTitle = '' } = composeParams();
    const navBackHandler = () => {
      ShuheAPI.popWindow();
    };
    const title = decodeURIComponent(pageTitle);
    const NavbarParams = {
      navTitle: title || '协议列表',
      backHandler: navBackHandler,
    };
    adaptAPI.updateNavigationBar(NavbarParams);

    if (!device.isInApp) {
      document.title = title || '协议列表';
    }

    getProtocolData();
  }, []);

  return protocolData.length ? (
    <div className={prefixCls}>
      <div className={`${prefixCls}Container`}>
        {protocolData.map(renderProtocolItem)}
      </div>
    </div>
  ) : (
    <div />
  );
};

export default App;
