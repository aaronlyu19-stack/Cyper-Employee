import { Loading, Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { useEffect, useState } from 'react';

import NavBarCustom from '@/components/CustomNavBar';
import { queryLoanDetail } from '@/pages/tradeRecord/services/hbloandeal';
import { composeParams } from '@/utils/composeParams';
import { openUrlByEnv } from '@/utils/openurlBaseEnv';

import AmcDetailList from './components/amcDetailList';
import CardDetail from './components/cardDetail';
import styles from './index.less';

const navConfig = {
  title: '其他服务费',
  className: styles.backgroundImageCover,
};

const AmcDetail = () => {
  const [dataSource, setDataSource] = useState({});
  const [loadingEnd, setLoadingEnd] = useState(false);

  useEffect(() => {
    const allParams = composeParams();
    const { orderNo } = allParams || {};
    Loading.show();
    queryLoanDetail(orderNo, {
      repayType: 'AMC', // 表示获取AMC费用的详情
    })
      .then((res: any) => {
        setDataSource(res?.data || res);
        Loading.hide();
      })
      .catch((err: any) => {
        Loading.hide();
        Toast.info(err?.message || '系统忙不过来了');
      })
      .finally(() => {
        Loading.hide();
        setLoadingEnd(true);
      });
  }, []);

  useEffect(() => {
    document.title = '其他服务费'; // 小程序中导航栏名称可生效
    // android dmlife容器链接参数上加上 titleBarHidden=1 隐藏导航栏
    ShuheAPI.updateNavigationBar({
      navBarHidden: true,
      showWebFullScreen: true,
    });
  }, []);

  return (
    <>
      <div className={styles.loanDetailPage}>
        {device.isInApp && (device.ios || device.mpaas) && (
          <div className={styles.spaceTag} />
        )}
        {device.isInApp && <NavBarCustom {...navConfig} />}
        <div className={styles.dataContentBox}>
          <div className={styles.dataContentInnerBox}>
            <div className={styles.dataContent}>
              <CardDetail dataSource={dataSource} openPage={openUrlByEnv} />
              <AmcDetailList dataSource={dataSource} loadingEnd={loadingEnd} />
            </div>
          </div>
        </div>
      </div>
    </>
  );
};

export default AmcDetail;
