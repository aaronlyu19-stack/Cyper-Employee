import React from 'react';

import type { IAmcPopupInfo } from '@/pages/tradeRecord/services/type/repayCheckSubmitTypes';

/**
 * AMC 弹窗信息数据结构
 */
export type AmcPopupInfo = IAmcPopupInfo;

/**
 * AMC 还款弹窗组件 Props
 */
export interface AmcRepayModalProps {
  /** 弹窗显示状态 */
  visible: boolean;
  /** AMC 弹窗配置数据 (必传,但允许为 null) */
  amcPopupInfo: AmcPopupInfo | null;
  /** 取消回调 */
  onCancel?: () => void;
  /** 确认回调 */
  onConfirm?: () => void;
  /** 是否自动确认 */
  autoConfirm?: boolean;
}

/**
 * AMC 还款弹窗组件
 *
 * 用于显示 AMC (资产管理公司) 其他服务费拦截弹窗
 * 当用户有未还的 AMC 费用时,优先显示此弹窗引导用户支付
 */
declare const AmcRepayModal: React.FC<AmcRepayModalProps>;

export default AmcRepayModal;
