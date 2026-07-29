/**
 * 逾期账单详情接口类型定义
 * @description hbloandeal/repay/order/overdue/info 接口相关类型
 * @author Claude Code
 * @date 2025-11-09
 */

// ==================== AMC 其他服务费拦截相关 ====================

/**
 * AMC 其他服务费弹窗内容
 */
export interface IAmcPopupContent {
  /** 费用标题，如"其他服务费第1/12期" */
  title: string;
  /** 费用描述，如"支付日09月23日" */
  description: string;
  /** 费用金额，如"¥59.00" */
  amount: string;
}

/**
 * AMC 还款订单项
 */
export interface IAmcRepaymentItem {
  /** 期数 */
  stageNo: number;
  /** 订单号 */
  orderNo: string;
  /** 待还款单号 */
  pendingNo: string;
}

/**
 * AMC 提交数据
 */
export interface IAmcSubmitData {
  /** 还款订单列表 */
  repaymentList: IAmcRepaymentItem[];
  /** 总金额（单位：分） */
  totalAmount: number;
}

/**
 * AMC 弹窗按钮配置
 */
export interface IAmcPositiveInfo {
  /** 按钮文字，如"我知道了" */
  text: string;
}

/**
 * AMC 其他服务费拦截弹窗信息
 */
export interface IAmcPopupInfo {
  /** 弹窗标题 */
  title: string;
  /** 弹窗副标题 */
  subTitle: string;
  /** 费用内容 */
  content: IAmcPopupContent;
  /** 提交数据（用于跳转支付） */
  submitData: IAmcSubmitData;
  /** 确认按钮配置 */
  positiveInfo: IAmcPositiveInfo;
}

// ==================== 还款计划明细相关 ====================

/**
 * 资产类型
 */
export type AssertType = 'HEAVY' | 'LIGHT' | 'NORMAL';

/**
 * 业务类型
 */
export type BusinessType = 'CASH' | 'INSTALLMENT' | 'OTHER';

/**
 * 计划状态
 */
export type PlanStatus =
  | 'LENDING' // 还款中
  | 'EXCEED' // 已逾期
  | 'SETTLED' // 已结清
  | 'PREPAY'; // 待还款

/**
 * 还款计划明细项（灵活还款订单）
 */
export interface IRepayPlanDetailFlexible {
  pendingNo?: string;
  /** 期次 */
  billCycle: string;
  /** 期次号 */
  stageNo: string;
  /** 当期账单还款信息，如"应还第1/12期" */
  currentBillRepayInfo: string;
  /** 还款金额（单位：分） */
  repayAmt: number;
  /** 还款金额字符串，如"200.43" */
  repayAmtStr: string;
  /** 是否协商还款 */
  negotiateRepay: boolean;
  /** 还款日字符串，如"10月5日" */
  repayDayStr: string;
  /** 计划状态 */
  planStatus: PlanStatus;
  /** 还款日期标签，如"已逾期1000天" */
  repayDateTag: string;
  /** 是否支持还款 */
  supportReapy: boolean;
  /** 还款按钮不可用说明 */
  reapyButtonUnsupportExplain: string;
  /** 返现描述 */
  rebateDesc: string;
  /** 已还金额字符串 */
  hadRepayAmtStr: string;
  /** 已还金额说明 */
  hadRepayAmtExplain: string;
  /** 是否逾期 */
  overdue: boolean;
}

/**
 * 还款计划明细项（非灵活还款订单）
 */
export interface IRepayPlanDetailNormal {
  /** 资产类型 */
  assertType: AssertType;
  /** 业务类型 */
  businessType: BusinessType;
  /** 当期账单还款信息，如"12月17日 应还第2/6期" */
  currentBillRepayInfo: string;
  /** 已逾期天数标签，如"已逾期87天" */
  exceedDaysTag: string;
  /** 已还金额说明 */
  hadRepayAmtExplain: string;
  /** 已还金额字符串 */
  hadRepayAmtStr: string;
  /** 是否协商还款 */
  negotiateRepay: boolean;
  /** 订单号 */
  orderNo: string;
  /** 待还款单号 */
  pendingNo: string;
  /** 计划状态 */
  planStatus: PlanStatus;
  /** 返现描述 */
  rebateDesc: string;
  /** 还款金额（单位：分） */
  repayAmt: number;
  /** 还款金额字符串，如"￥178.02" */
  repayAmtStr: string;
  /** 还款日期时间戳（毫秒） */
  repayDate: number;
  /** 期数 */
  stageNo: number;
}

/**
 * 还款计划明细项（联合类型）
 */
export type IRepayPlanDetail =
  | IRepayPlanDetailFlexible
  | IRepayPlanDetailNormal;

// ==================== 账单还款类型标签 ====================

/**
 * 账单还款类型标签
 */
export type BillRepayTypeTag =
  | 'FREE_REPAY' // 灵活还款
  | ''; // 非灵活还款

// ==================== 逾期账单详情响应接口（汇总） ====================

/**
 * 逾期账单详情响应接口
 *
 * @description hbloandeal/repay/order/overdue/info 接口响应类型
 *
 * 业务场景：
 * 1. amcPopupInfo存在 -> 显示AMC其他服务费拦截弹窗（需优先跳转支付）
 * 2. billRepayTypeTag='FREE_REPAY' -> 灵活还款订单，支持部分还款
 * 3. billRepayTypeTag='' -> 非灵活还款订单，按期还款
 * 4. allowMergeRepay=true -> 支持逾期合并还款
 * 5. negotiateRepay=true -> 支持协商还款
 */
export interface IOverdueBillInfoResponse {
  // ============ AMC 拦截弹窗相关 ============
  /** AMC 其他服务费拦截弹窗信息（优先级最高，需优先跳转支付） */
  amcPopupInfo?: IAmcPopupInfo;

  // ============ 逾期订单基本信息 ============
  /** 是否允许合并还款 */
  allowMergeRepay: boolean;
  /** 账单还款类型标签（FREE_REPAY=灵活还款，空=非灵活还款） */
  billRepayTypeTag: BillRepayTypeTag;
  /** 借款金额显示，如"借款¥5000"或"¥1,000.00" */
  lendAmt: string;
  /** 是否协商还款 */
  negotiateRepay: boolean;
  /** 逾期订单弹窗标题 */
  overDueOrderPopupTitle?: string;
  /** 还款说明 */
  repayExplain?: string;

  // ============ 还款计划明细 ============
  /** 还款计划明细列表 */
  repayPlanDetails: IRepayPlanDetail[];
}
