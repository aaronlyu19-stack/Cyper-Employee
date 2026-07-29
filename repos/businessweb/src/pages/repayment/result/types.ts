/**
 * 还款结果页 - 类型定义
 */

import type { IRepayStatus } from './constants';

/** 还款结果轮询请求参数 */
export interface ISoldResultParams {
  /** 还款日志ID */
  repayLogId: string;
}

/** 通用键值对（HTML样式渲染） */
export interface IItemPair {
  /** 标签名（HTML格式） */
  itemKey: string;
  /** 标签值（HTML格式） */
  itemContent: string;
}

/** 还款方式项（扩展 IItemPair） */
export interface IRepayWayItem extends IItemPair {
  /** 银行图标URL */
  imageIcon?: string;
  /** 补充说明 */
  description?: string;
}

/** 按钮信息 */
export interface IButtonInfo {
  /** 按钮文案 */
  text: string;
  /** 按钮跳转链接 */
  url: string;
  /** 是否高亮按钮 */
  light: boolean;
}

/** 还款成功结果详情 */
export interface IRepayResultSuccessInfo {
  repayAmountDetailItemList?: IItemPair[];
  repayAmountItemList?: IItemPair[];
  repayOrderInfoList?: IItemPair[];
  repayWayInfoList?: IRepayWayItem[];
}

/** 倒计时等待信息 */
export interface IRepayResultWaitingTimeInfo {
  waitingTime: number;
  waitingStatusDesc: string;
  waitingTimeDesc: string;
}

/** 还款状态枚举 */
export type ISoldRepayStatus = IRepayStatus;

/**
 * 出让订单还款结果轮询返回数据
 * POST /repay/pending/sold/result
 *
 * 结构与 /repay/pending/sold/submit 返回一致，
 * 轮询到终态时更新 status 和 repayResultInfo
 */
export interface ISoldRepayResultData {
  /** 还款状态 */
  status: ISoldRepayStatus;
  /** 还款日志ID */
  repayLogId: string;
  /** 结果页底部按钮列表 */
  buttonInfo?: IButtonInfo[];
  /** 还款结果详情 */
  repayResultInfo?: IRepayResultSuccessInfo;
  /** 倒计时等待信息 */
  repayResultWaitingTimeInfo?: IRepayResultWaitingTimeInfo;
  /** 结果描述 */
  describe?: string;
}
