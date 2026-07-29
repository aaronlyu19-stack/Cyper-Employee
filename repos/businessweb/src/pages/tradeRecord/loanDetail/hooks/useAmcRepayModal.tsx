import { useCallback, useState } from 'react';

import type { AmcPopupInfo } from '@/pages/repayment/components/repay/amcRepayModal';
import type { IAmcSubmitData } from '@/pages/tradeRecord/services/type/repayCheckSubmitTypes';

/**
 * AMC 还款弹窗处理 Hook
 *
 * 用途: 处理还款试算返回的 amcPopupInfo,显示 AMC 其他服务费拦截弹窗
 *
 * @returns {Object} Hook 返回对象
 * @returns {boolean} amcModalVisible - AMC 弹窗显示状态
 * @returns {AmcPopupInfo} amcModalConfig - AMC 弹窗配置数据
 * @returns {Function} handleAmcModalShow - 显示 AMC 弹窗
 * @returns {Function} handleAmcModalClose - 关闭 AMC 弹窗
 * @returns {Function} getAmcSubmitData - 获取 AMC submitData 数据
 */
export const useAmcRepayModal = () => {
  const [amcModalVisible, setAmcModalVisible] = useState(false);
  const [amcModalConfig, setAmcModalConfig] = useState<AmcPopupInfo | null>(
    null,
  );

  /**
   * 显示 AMC 弹窗
   * @param {AmcPopupInfo} amcPopupInfo - AMC 弹窗配置数据
   */
  const handleAmcModalShow = useCallback((amcPopupInfo: AmcPopupInfo) => {
    if (!amcPopupInfo) {
      return;
    }
    setAmcModalConfig(amcPopupInfo);
    setAmcModalVisible(true);
  }, []);

  /**
   * 关闭 AMC 弹窗
   */
  const handleAmcModalClose = useCallback(() => {
    setAmcModalVisible(false);
    setAmcModalConfig(null);
  }, []);

  /**
   * 获取 AMC submitData
   * @returns {IAmcSubmitData | undefined} submitData 数据
   */
  const getAmcSubmitData = useCallback((): IAmcSubmitData | undefined => {
    return amcModalConfig?.submitData;
  }, [amcModalConfig]);

  return {
    amcModalVisible,
    amcModalConfig,
    handleAmcModalShow,
    handleAmcModalClose,
    getAmcSubmitData,
  };
};
