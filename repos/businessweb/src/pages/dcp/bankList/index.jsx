import './styles.less';

import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useState } from 'react';

import { NavigationBar } from '@/components';

import Api from './services';

const BankList = () => {
  const [bankList, setBankList] = useState([]);

  useEffect(() => {
    if (device.weWebview || device.taroIframe) {
      // 在小程序webview环境下设置导航栏title
      // 小程序会读取document.title作为导航栏标题
      document.title = '储蓄卡支持银行';
    }

    const getData = () => {
      const params = ShuheAPI.allParams();
      Api.getCardList(params).then((res) => {
        const _r = res.data;
        setBankList(_r.banks || []);
      });
    };

    getData();
  }, []);

  return (
    <>
      {!device.weWebview && !device.taroIframe && (
        <NavigationBar showBackIcon title={'储蓄卡支持银行'} />
      )}
      <div className="bank-list f-14">
        <ul>
          {bankList.map((o, i) => (
            <li key={i}>
              <i
                className="bank-tag"
                style={{ backgroundImage: `url(${o.logoUrl})` }}
              />
              {o.bankName}
            </li>
          ))}
        </ul>
      </div>
    </>
  );
};

export default BankList;
