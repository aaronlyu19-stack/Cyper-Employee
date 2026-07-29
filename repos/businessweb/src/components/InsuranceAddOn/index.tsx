import { useMemoizedFn } from '@shuhecomp/hooks';
import { useEffect, useRef, useState } from 'react';

import { getMembershipEntryInfo } from '@/components/Member/services';

import { InsuranceAddOnModal } from './components/InsuranceAddOnModal';
import { ITrackCallback } from './components/InsuranceAddOnModal/track';
import { useInsuranceData } from './hooks/useInsuranceData';

interface InsuranceAddOnProps {
  /** 会员搭售入口接口参数 */
  membershipEntryParams: {
    /** 页面类型 */
    pageType: string;
    /** 场景类型 */
    scene: string;
  };
  /** 埋点回调 */
  trackFn?: ITrackCallback;
}

/**
 * 保险搭售容器组件
 * 负责数据获取和弹窗显示控制
 */
export const InsuranceAddOn = ({
  membershipEntryParams,
  trackFn,
}: InsuranceAddOnProps) => {
  const { pageType, scene } = membershipEntryParams || {};

  // 获取保险搭售数据
  const { data: insuranceData, setData } = useInsuranceData({
    pageType,
    scene,
  });

  // 控制弹窗显示状态,默认为 false
  const [visible, setVisible] = useState(false);
  const closeTimerRef = useRef<ReturnType<typeof setTimeout> | null>(null);

  // 当数据加载完成且有弹窗内容时,显示弹窗
  useEffect(() => {
    if (insuranceData?.bottomWindowContent) {
      setVisible(true);
    }
  }, [insuranceData]);

  const handleClose = useMemoizedFn(() => {
    setVisible(false);

    closeTimerRef.current = setTimeout(() => {
      // 1秒后清空数据。卸载弹窗
      setData(null);
      closeTimerRef.current = null;
    }, 1000);
  });

  const handlePageVisible = useMemoizedFn(() => {
    // 取消可能还未执行的 setData(null)，防止覆盖刷新后的新数据
    if (closeTimerRef.current) {
      clearTimeout(closeTimerRef.current);
      closeTimerRef.current = null;
    }
    getMembershipEntryInfo({ pageType, scene })
      .then((res) => {
        if (res.data) {
          setData(res.data);
        }
      })
      .catch((err) => {
        console.log('err', err);
      });
  });

  // 如果没有数据或没有弹窗内容,不渲染
  if (!insuranceData?.bottomWindowContent) {
    return null;
  }

  return (
    <InsuranceAddOnModal
      visible={visible}
      onClose={handleClose}
      dataSource={insuranceData.bottomWindowContent}
      trackFn={trackFn}
      onPageVisible={handlePageVisible}
    />
  );
};
