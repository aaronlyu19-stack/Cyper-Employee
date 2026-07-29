import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { initBackFunc } from '@/utils/repaymentUtils';

export const useResultNavigationBar = () => {
  useEffect(() => {
    if (device.isInApp) {
      const onBack = () => {
        adaptAPI.callbackToInvokeModule();
      };

      adaptAPI.updateNavigationBar({
        backHandler: onBack,
        navTitle: '还款结果',
        rightBarItem: {
          label: '在线客服',
          callback: () => {
            ShuheAPI.openUrl(
              'huanbei://onlineConsult?enterPageId=repayment_result&enterId=1',
            );
          },
        },
      });

      initBackFunc(onBack);
    } else {
      document.title = '还款结果';
    }
  }, []);
};
