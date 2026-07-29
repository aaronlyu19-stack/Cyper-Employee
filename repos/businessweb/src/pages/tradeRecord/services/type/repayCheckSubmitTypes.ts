/**
 * 还款试算接口类型定义
 * @description hbloandeal/repay/pending/repayCheckSubmit 接口相关类型
 * @author Claude Code
 * @date 2025-11-09
 */

// ==================== 审核拦截弹窗相关 ====================

/**
 * 审核拦截弹窗操作类型
 */
export type PopInfoActionType = 'CLOSE' | 'SUBMIT_AUDIT';

/**
 * 审核拦截弹窗按钮配置
 */
export interface IPopInfoButton {
  /** 操作类型 */
  action: PopInfoActionType;
  /** 按钮文字 */
  text: string;
}

/**
 * 审核拦截弹窗信息
 */
export interface IPopInfo {
  /** 背景图片URL */
  backgroundImageUrl: string;
  /** 弹窗标题 */
  title: string;
  /** 提示信息 */
  message: string;
  /** 涉及订单描述 */
  orderDesc: string;
  /** 确认按钮配置 */
  positiveInfo: IPopInfoButton;
  /** 取消按钮配置（可选，双按钮场景） */
  negativeInfo?: IPopInfoButton;
}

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

// ==================== 还款试算 / 预校验入参 ====================

/**
 * 还款试算订单项
 */
export interface IRepayCheckSubmitRepaymentItem {
  /** 期数 */
  stageNo: number | string;
  /** 订单号 */
  orderNo: string;
  /** 待还款单号 */
  pendingNo: string;
}

/**
 * POST hbloandeal/repay/pending/repayCheckSubmit
 * POST hbloandeal/repay/pending/repayPreCheck
 */
export interface IRepayCheckSubmitParams {
  /** 是否展示预约入口 */
  displayReserve: boolean;
  /** 还款入口渠道 */
  repayEntrance?: string;
  /** 还款订单列表 */
  repaymentList: IRepayCheckSubmitRepaymentItem[];
  /** 还款类型 */
  repaymentType: string;
  /** 扩展字段，如 flowId 等链路追踪参数 */
  [key: string]: unknown;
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
  /** 自动确认延迟时间(毫秒) */
  autoConfirmDelayTime?: number;
}

// ==================== 提前结清挽留弹窗相关 ====================

/**
 * 提前结清挽留弹窗配置
 */
export interface IRepayCheckCouponPopUp {
  /** 弹窗标题 */
  title: string;
  /** 还款计划标题 */
  repayPlanTitle: string;
  /** 还款计划提示 */
  repayPlanTips: string;
  /** 累计信用标题（支持HTML） */
  raiseCreditTitle: string;
  /** 累计信用内容 */
  raiseCreditContent: string;
  /** 提升额度标题（支持HTML） */
  raiseLimitTitle: string;
  /** 提升额度内容 */
  raiseLimitContent: string;
  /** 福利标题（支持HTML） */
  welfareTitle: string;
  /** 福利内容 */
  welfareContent: string;
}

/**
 * 优惠券已使用挽留弹窗配置
 */
export interface IRepayCheckCouponUsedPopUp {
  /** 弹窗标题 */
  title: string;
  /** 优惠券使用描述 */
  couponUsedDesc: string;
  /** 优惠券名称 */
  couponName: string;
  /** 优惠券金额描述（支持HTML） */
  couponAmountDesc: string;
  /** 优惠券提示 */
  couponTips: string;
}

/**
 * 确认信息 V2（提前结清挽留、优惠券挽留等）
 */
export interface IConfirmInfoV2 {
  /** 提前结清挽留弹窗（按期还款引导） */
  repayCheckCouponPopUp?: IRepayCheckCouponPopUp;
  /** 优惠券已使用挽留弹窗 */
  repayCheckCouponUsedPopUp?: IRepayCheckCouponUsedPopUp;
}

// ==================== 银行卡相关 ====================

/**
 * 银行卡类型
 */
export type CardType = 'DEBIT' | 'CREDIT';

/**
 * 银行卡信息
 */
export interface ICardInfo {
  /** 卡片ID */
  cardId: string;
  /** 银行名称 */
  bankName: string;
  /** 银行Logo */
  bankLogo: string;
  /** 卡号后四位 */
  shortCardNo: string;
  /** 卡类型 */
  cardType: CardType;
  /** 是否默认卡 */
  isDefault: number;
  /** 是否置灰 */
  isGrey: number;
  /** 是否可用 */
  available: boolean;
  /** 手机号 */
  mobile: string;
  /** 单笔限额提示 */
  maxLimitMsg: string;
  /** 限额说明 */
  maxLimitExplain: string;
  /** 渐变起始颜色 */
  startColor: string;
  /** 渐变结束颜色 */
  endColor: string;
}

// ==================== 还款方式相关 ====================

/**
 * 还款方式类型
 */
export type RepayToolType =
  | 'debit' // 银行卡支付
  | 'overpayment' // 溢缴款
  | 'ALIPAY' // 支付宝
  | 'WECHAT' // 微信
  | 'reverseRepay'; // 反向还款

/**
 * 还款方式分组标识
 */
export type RepayToolGroupFlag = 'Recommend_Set' | 'Other_Set' | '';

/**
 * 还款方式协议信息
 */
export interface IRepayTypeContractInfo {
  /** 协议描述 */
  contractDesc?: string;
  /** 协议场景码 */
  contractSceneCode?: string;
  /** 协议子场景码 */
  contractSubSceneCode?: string;
  /** 协议URL */
  contractUrl?: string;
}

/**
 * 还款方式配置
 */
export interface IRepayTool {
  /** 还款方式类型 */
  type: RepayToolType;
  /** 是否默认选中 */
  defaultChosen: boolean;
  /** 是否折叠 */
  fold: boolean;
  /** 分组标识 */
  groupFlag: RepayToolGroupFlag;
  /** 排序 */
  order: number;
  /** 协议信息 */
  repayTypeContractInfo: IRepayTypeContractInfo;
}

/**
 * 还款方式样式配置
 */
export interface IRepayToolStyle {
  /** 推荐方式是否折叠 */
  recommendSetFold: boolean;
  /** 其他方式是否折叠 */
  otherSetFold: boolean;
}

/**
 * 银行卡支付配置
 */
export interface IDebitConfig {
  /** 显示名称 */
  displayName: string;
  /** 卡片列表 */
  cards: ICardInfo[];
  /** 卡片描述 */
  cardDescription: string;
  /** 资产支持描述 */
  assetSupportDesc: string;
  /** 展开卡片数量 */
  unfoldCardNum: number;
}

// ==================== 还款金额相关 ====================

/**
 * 费用明细项
 */
export interface IFeeItem {
  /** 费用描述 */
  feeDescription: string;
  /** 费用金额展示 */
  feeAmountDisplay: string;
  /** 是否折叠 */
  feeFold: boolean;
}

/**
 * 还款金额明细
 */
export interface IRepayAmtDetails {
  /** 本金金额 */
  capitalAmt: string;
  /** 利息及其他费用金额 */
  interestFeeAmt: string;
  /** 提前结清手续费金额 */
  earlySettleFeeAmt?: string;
  /** 费用明细列表 */
  feeItemList: IFeeItem[];
}

/**
 * 提前结清提示配置
 */
export interface IEarlySettleTip {
  /** 背景颜色 */
  backgroundColor: string;
  /** 提示文本（支持Markdown） */
  tipMarkDown: string;
}

// ==================== 还款订单类型 ====================

/**
 * 还款订单类型
 */
export type RepayOrderType = 'COMMON' | 'SPECIAL';

// ==================== 还款试算响应接口（汇总） ====================

/**
 * 还款试算响应接口
 *
 * @description hbloandeal/repay/pending/repayCheckSubmit 接口响应类型
 *
 * 业务场景：
 * 1. showDialog=true && popInfo存在 -> 显示审核拦截弹窗
 * 2. amcPopupInfo存在 -> 显示AMC其他服务费拦截弹窗（优先级最高）
 * 3. confirmInfoV2存在 -> 显示提前结清挽留或优惠券挽留弹窗
 * 4. 以上都不存在 -> 直接跳转还款确认页
 */
export interface IRepayCheckSubmitResponse {
  // ============ 拦截弹窗相关 ============
  /** 是否显示审核拦截弹窗 */
  showDialog?: boolean;
  /** 审核拦截弹窗信息（当 showDialog=true 时存在） */
  popInfo?: IPopInfo;
  /** AMC 其他服务费拦截弹窗信息（优先级最高） */
  amcPopupInfo?: IAmcPopupInfo;
  /** 确认信息V2（提前结清挽留、优惠券挽留等） */
  confirmInfoV2?: IConfirmInfoV2;

  // ============ 提前结清相关 ============
  /** 是否提前结清 */
  earlySettle?: boolean;
  /** 提前结清手续费 */
  earlySettleFee?: number;
  /** 是否显示提前结清手续费 */
  showEarlySettleFee?: boolean;
  /** 提前结清提示信息 */
  earlySettleTip?: IEarlySettleTip;
  /** 提前结清涉及的订单号列表 */
  earlySettleOrderNoList?: string[];

  // ============ AMC 费用相关 ============
  /** 实际还款金额（含AMC费用，单位：分） */
  actualRepayAmount?: number;
  /** 还款金额（不含AMC费用，单位：分） */
  repayAmount?: number;
  /** AMC 费用金额（单位：分） */
  amcPayAmount?: number;
  /** AMC 费用描述 */
  amcPayDesc?: string;

  // ============ 还款金额相关 ============
  /** 最小还款金额 */
  minRepayAmount?: number;
  /** 最大还款金额 */
  maxRepayAmount?: number;
  /** 优惠金额 */
  rebateAmount?: number;
  /** 还款金额明细 */
  repayAmtDetails?: IRepayAmtDetails;

  // ============ 还款方式相关 ============
  /** 还款方式列表 */
  repayTool?: IRepayTool[];
  /** 还款方式样式配置 */
  repayToolStyle?: IRepayToolStyle;
  /** 银行卡支付配置 */
  debit?: IDebitConfig;
  /** 银行卡列表 */
  cards?: ICardInfo[];
  /** 第三方支付列表 */
  thirdPayList?: any[];
  /** 第三方支付类型列表 */
  thirdPayTypeList?: any[];

  // ============ 其他配置 ============
  /** 还款订单类型 */
  repayOrderType?: RepayOrderType;
  /** 还款令牌 */
  repayToken?: string;
  /** 行为ID */
  behaviorId?: string;
  /** 注册手机号 */
  registerMobile?: string;
  /** 是否启用新流程获取优惠券 */
  newProcessGetCoupons?: boolean;
  /** 还款底部提示 */
  repayBottomTips?: string;
}
