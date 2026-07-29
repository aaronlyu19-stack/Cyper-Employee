import './index.less';

import ShuheAPI from '@shuhejs/shuheapi';
import { device } from '@shuhejs/device';
import { useEffect } from 'react';

import adaptAPI from '@/lib/adaptAPI';

import { DetailView } from './views';

const App = () => {
  const prefixCls = 'negotiateRepayDetailPage';

  const dynamicRenderView = () => <DetailView />;

  useEffect(() => {
    const setNav = () => {
      const backHandler = () => {
        ShuheAPI.popWindow();
      };
      const navParams = {
        navTitle: '协商还款详情',
        backHandler,
      };
      adaptAPI.updateNavigationBar(navParams);

      if (!device.isInApp) {
        document.title = '协商还款详情';
      }
    };

    setNav();
  }, []);

  return <div className={prefixCls}>{dynamicRenderView()}</div>;
};

export default App;
