import './style.less';

import { device } from '@shuhejs/device';
import { setStyle } from '@shuhejs/utils';
import React, { useEffect, useMemo, useRef, useState } from 'react';

import adaptAPI from '@/lib/adaptAPI';
import { composeParams } from '@/utils/composeParams';

import { BillCard, BillParticulars, TitleBar } from '../components';
import { onDevelopTrack, onTrack } from '../dcpBillUtils';
import { useBill, useScroll } from '../hooks';
import { getMyBillMouthlData } from '../services';

const prefixCls = 'month-bill-detail';
const pageName = '还享花_我的账单页';
const prefixPoint = `${pageName}_月账单_`;

function DcpMonthDetail() {
  const allParams = composeParams();
  const { year = 0, monthStr = '' } = allParams;

  const { cardCollapsedArr, getParticularsData, getEmptyContent } = useBill({
    prefixCls,
  });
  const { scrollY, isPull } = useScroll();

  const [dataSource, setDataSource] = useState({});
  const [dataSourceNew, setDataSourceNew] = useState({});
  const [hasNextPage, setHasNextPage] = useState(true);
  const isLoading = useRef(false);

  const [isCardCollapsed, cardDispatch] = cardCollapsedArr;
  const {
    accountNo,
    pageNo = -1,
    topTitle,
    billGeneralCard = {},
    goodsInfoList = [],
    billTotalNumberDesc,
  } = dataSource;
  const { billCleared = true } = billGeneralCard;

  // 页面主动设置body颜色，避免写在全局less中影响dcp、repayment模块
  setStyle(document.body, { backgroundColor: '#f6f6f6' });

  useEffect(() => {
    const updateData = () => {
      dataSourceNew.goodsInfoList = goodsInfoList.concat(
        dataSourceNew.goodsInfoList || [],
      );
      setDataSource(dataSourceNew);
    };
    if (Object.keys(dataSourceNew || {}).length) {
      updateData();
    }
  }, [dataSourceNew]);

  const getData = () => {
    getMyBillMouthlData({ year, monthStr, pageNo: pageNo + 1 })
      .then(({ data = {} }) => {
        const { billStatus, hasNextPage: hasNext = true } =
          data.repayBillDetail || {};
        pageNo === -1 && onTrack(`${prefixPoint}${billStatus}_曝光`);
        setDataSourceNew(data.repayBillDetail);
        setHasNextPage(hasNext);
      })
      .finally(() => {
        isLoading.current = false;
      });
  };

  useEffect(() => {
    if (device.mpaas) {
      onDevelopTrack(
        `新DCP账单月账单详情页(mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
    } else {
      onDevelopTrack(
        `新DCP账单月账单详情页(非mpaas)-useEffect执行-用户系统：${
          device.ios ? 'ios' : 'android'
        }-device: ${JSON.stringify(device)}`,
      );
      document.title = '我的账单';
    }

    getData();
    // 若在app dmlife环境下ios隐藏导航栏，android通过query参数titleBarHidden控制
    if (device.dmlife && device.ios) {
      adaptAPI.updateNavigationBar({
        navBarHidden: true,
        showWebFullScreen: true,
      });
    }
  }, []);

  useEffect(() => {
    if (hasNextPage && isPull && !isLoading.current && scrollY > 0) {
      const { scrollHeight, clientHeight } = document.body;
      if (scrollHeight - scrollY - clientHeight < 120) {
        isLoading.current = true;
        getData();
      }
    }
  }, [scrollY, isPull, hasNextPage]);

  const titleMemo = useMemo(
    () => (
      <TitleBar title={topTitle} pageName={prefixPoint} scrollYNow={scrollY} />
    ),
    [topTitle, prefixPoint, scrollY],
  );

  if (!Object.keys(dataSource).length) return null;

  const renderGoodsInfoList = () => {
    if (goodsInfoList.length) {
      return (
        <div
          className={`${
            billCleared ? 'dcpBill-margin-top-60' : 'dcpBill-margin-top-136'
          }${isCardCollapsed ? '' : ' dcpBill-filter-opacity'}`}
        >
          <BillParticulars
            pageName={prefixPoint}
            billTotalDesc={billTotalNumberDesc}
            dataSource={getParticularsData(goodsInfoList)}
          />
        </div>
      );
    } else {
      return getEmptyContent();
    }
  };

  return (
    <div className={`${prefixCls}`}>
      {titleMemo}
      <div className={`${prefixCls}-content`}>
        <BillCard
          pageName={prefixPoint}
          dataSource={billGeneralCard}
          cardDispatch={(name) => cardDispatch({ name, accountNo })}
          isCardCollapsed={isCardCollapsed}
        />
        {renderGoodsInfoList()}
      </div>
    </div>
  );
}

export default DcpMonthDetail;
