/**
 * 还款至合作机构页面 - 页面级类型定义
 *
 * 接口相关类型统一定义在 @/pages/repayment/types.ts
 */

/**
 * URL参数类型
 */
export interface IUrlParams {
  /** 分期订单号 */
  stageOrderNo: string;
  /** 受让方编码 */
  soldToCode: string;
  /** 缓存数据key（从上一个页面传递过来） */
  confirmKey?: string;
}

/**
 * 初始化数据类型
 */
export interface IInitData {
  /** 受让方名称 */
  soldTo: string;
  /** 受让方编码 */
  soldToCode: string;
  /** 最大可还金额（分），从URL参数获取 */
  maxRepayAmount: number;
  /** 最低还款金额（分） */
  minRepayAmount: number;
  /** 底部提示文案 */
  repayAmountTip: string;
  /** 输入框是否默认激活 */
  inputActivated: boolean;
}
