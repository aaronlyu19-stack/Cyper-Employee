/**
 * 银行卡信息
 */
export interface CardInfo {
  /** 是否可用 */
  available: boolean;
  /** 银行Logo地址 */
  bankLogo: string;
  /** 银行名称 */
  bankName: string;
  /** 卡ID */
  cardId: string;
  /** 卡类型 */
  cardType: 'DEBIT' | 'CREDIT';
  /** 渐变结束颜色 */
  endColor?: string;
  /** 是否默认卡 1-是 0-否 */
  isDefault: 0 | 1;
  /** 是否灰化 0-否 1-是 */
  isGrey: 0 | 1;
  /** 限额说明 */
  maxLimitExplain?: string;
  /** 限额提示信息 */
  maxLimitMsg?: string;
  /** 绑定手机号 */
  mobile: string;
  /** 卡号后四位 */
  shortCardNo: string;
  /** 渐变起始颜色 */
  startColor?: string;
  /** 不可用时的提示信息 */
  msg?: string;
}

/**
 * 储蓄卡支付信息
 */
export interface DebitInfo {
  /** 资方支持描述 */
  assetSupportDesc?: string;
  /** 卡描述信息 */
  cardDescription?: string;
  /** 银行卡列表 */
  cards: CardInfo[];
  /** 显示名称 */
  displayName: string;
  /** 展开显示的卡片数量 */
  unfoldCardNum: number;
}

/**
 * 提前结清提示信息
 */
export interface EarlySettleTip {
  /** 背景颜色 */
  backgroundColor: string;
  /** 提示内容(支持HTML) */
  tipMarkDown: string;
}

/**
 * 费用明细项
 */
export interface FeeItem {
  /** 费用金额展示 */
  feeAmountDisplay: string;
  /** 费用描述 */
  feeDescription: string;
  /** 是否折叠 */
  feeFold: boolean;
}

/**
 * 还款金额详情
 */
export interface RepayAmtDetails {
  /** 本金金额 */
  capitalAmt: string;
  /** 提前结清手续费金额 */
  earlySettleFeeAmt?: string;
  /** 费用明细列表 */
  feeItemList: FeeItem[];
  /** 利息费用金额 */
  interestFeeAmt: string;
}

/**
 * 支付方式协议信息
 */
export interface RepayTypeContractInfo {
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
 * 支付工具/支付方式
 */
export interface RepayTool {
  /** 是否默认选中 */
  defaultChosen: boolean;
  /** 是否折叠 */
  fold: boolean;
  /** 分组标识 'Recommend_Set'-推荐方式 'Other_Set'-其他方式 */
  groupFlag: 'Recommend_Set' | 'Other_Set' | '';
  /** 排序顺序 */
  order: number;
  /** 支付方式协议信息 */
  repayTypeContractInfo: RepayTypeContractInfo;
  /** 支付方式类型 */
  type: 'debit' | 'ALIPAY' | 'WECHAT' | 'reverseRepay' | 'overpayment';
}

/**
 * 支付方式样式配置
 */
export interface RepayToolStyle {
  /** 其他方式是否折叠 */
  otherSetFold: boolean;
  /** 推荐方式是否折叠 */
  recommendSetFold: boolean;
}

/**
 * 第三方支付信息
 */
export interface ThirdPayInfo {
  /** 支付方式 */
  repayWay: 'ALIPAY' | 'WECHAT';
  /** 支付方式名称 */
  repayWayName: string;
  /** 标签 */
  tag?: string;
  /** 描述信息 */
  description?: string;
}

/**
 * 溢缴款信息
 */
export interface OverpaymentInfo {
  /** 是否默认选中 */
  defaultSelected?: boolean;
  /** 溢缴款金额(分) */
  overpaymentAmount?: number;
  /** 溢缴款图标URL */
  overpaymentIconUrl?: string;
}

/**
 * 对公还款信息
 */
export interface ReverseRepayInfo {
  /** 是否可用 */
  available: boolean;
  /** 是否默认选中 */
  defaultSelected?: boolean;
  /** 显示名称 */
  displayName?: string;
  /** 描述信息 */
  description?: string;
  /** 还款允许时间 */
  repayAllowTime?: string;
}

/**
 * 还款订单信息
 */
export interface RepaymentInfo {
  /** 期数 */
  stageNo?: number;
  /** 订单号 */
  orderNo?: string;
  /** 待还编号 */
  pendingNo?: string;
}

/**
 * AMC弹窗提交数据
 */
export interface AmcPopupSubmitData {
  /** 还款列表 */
  repaymentList: RepaymentInfo[];
  /** 总金额 */
  totalAmount: number;
}

/**
 * AMC弹窗内容
 */
export interface AmcPopupContent {
  /** 标题 */
  title: string;
  /** 描述 */
  description: string;
  /** 金额 */
  amount: string;
}

/**
 * AMC弹窗按钮信息
 */
export interface AmcPopupPositiveInfo {
  /** 按钮文案 */
  text: string;
}

/**
 * AMC弹窗信息
 */
export interface AmcPopupInfo {
  /** 主标题 */
  title: string;
  /** 副标题 */
  subTitle: string;
  /** 内容信息 */
  content: AmcPopupContent;
  /** 提交数据 */
  submitData: AmcPopupSubmitData;
  /** 按钮信息 */
  positiveInfo: AmcPopupPositiveInfo;
}

/**
 * 还款确认优惠券弹窗
 */
export interface RepayCheckCouponPopUp {
  /** 提升信用内容 */
  raiseCreditContent: string;
  /** 提升信用标题 */
  raiseCreditTitle: string;
  /** 提升额度内容 */
  raiseLimitContent: string;
  /** 提升额度标题 */
  raiseLimitTitle: string;
  /** 还款计划提示 */
  repayPlanTips: string;
  /** 还款计划标题 */
  repayPlanTitle: string;
  /** 标题 */
  title: string;
  /** 福利内容 */
  welfareContent: string;
  /** 福利标题 */
  welfareTitle: string;
}

/**
 * 确认信息V2
 */
export interface ConfirmInfoV2 {
  /** 还款确认优惠券弹窗 */
  repayCheckCouponPopUp?: RepayCheckCouponPopUp;
}

/**
 * 账单周期信息
 */
export interface BillCycleInfo {
  /** 账单周期 */
  billCycle?: string;
  /** 其他字段... */
  [key: string]: any;
}

/**
 * 优惠券信息
 */
export interface CouponInfo {
  /** 优惠券ID */
  couponId: string;
  /** 优惠券类型 */
  type: string;
  /** 优惠券面值 */
  value: number;
  /** 是否选中 */
  selected: boolean;
  /** 是否有效 */
  effective: boolean;
  /** 其他字段... */
  [key: string]: any;
}

/**
 * 还款确认页数据源类型定义
 */
export interface RepayConfirmDataSource {
  /** 实际还款金额(分) - 扣除优惠券、溢缴款后的金额 */
  actualRepayAmount: number;
  /** 还款金额(分) - 原始还款金额 */
  repayAmount: number;
  /** AMC支付金额(分) */
  amcPayAmount?: number;
  /** 主支付金额(分) */
  normalRepayAmount?: number;
  /** AMC支付描述 */
  amcPayDesc?: string;
  /** AMC弹窗信息 */
  amcPopupInfo?: AmcPopupInfo;
  /** 确认信息V2 */
  confirmInfoV2?: ConfirmInfoV2;
  /** 行为ID */
  behaviorId?: string;
  /** 银行卡列表 */
  cards: CardInfo[];
  /** 储蓄卡支付信息 */
  debit?: DebitInfo;
  /** 是否提前结清 */
  earlySettle?: boolean;
  /** 提前结清手续费(分) */
  earlySettleFee?: number;
  /** 提前结清提示信息 */
  earlySettleTip?: EarlySettleTip;
  /** 最大还款金额(分) */
  maxRepayAmount?: number;
  /** 最小还款金额(分) */
  minRepayAmount?: number;
  /** 是否使用新流程获取优惠券 */
  newProcessGetCoupons?: boolean;
  /** 返现金额(分) */
  rebateAmount?: number;
  /** 注册手机号 */
  registerMobile?: string;
  /** 还款金额详情 */
  repayAmtDetails?: RepayAmtDetails;
  /** 底部提示文案 */
  repayBottomTips?: string;
  /** 还款订单类型 */
  repayOrderType?:
    | 'COMMON'
    | 'FREE_REPAY_DATE_AFTER_TODAY'
    | 'PART_REPAY_DATE_EXCEED';
  /** 还款令牌 */
  repayToken?: string;
  /** 支付方式列表 */
  repayTool: RepayTool[];
  /** 支付方式样式配置 */
  repayToolStyle?: RepayToolStyle;
  /** 是否显示弹窗 */
  showDialog?: boolean;
  /** 是否显示提前结清手续费 */
  showEarlySettleFee?: boolean;
  /** 第三方支付列表 */
  thirdPayList: ThirdPayInfo[];
  /** 第三方支付类型列表 */
  thirdPayTypeList?: any[];
  /** 溢缴款信息 */
  overpayment?: OverpaymentInfo;
  /** 对公还款信息 */
  reverseRepay?: ReverseRepayInfo;
  /** 账单周期列表 */
  billCycleList?: BillCycleInfo[];
  /** 产品类型 */
  productType?: string;
  /** 还款类型 */
  repaymentType?: string;
  /** 还款列表 */
  repaymentList?: RepaymentInfo[];
  /** 资方银行 */
  assetBank?: string;
  /** 资方产品ID */
  assetProductId?: string;
  /** 业务类型 */
  bizType?: string;
  /** 优惠券列表 */
  couponBoList?: CouponInfo[];
  /** 是否隐藏绑卡入口 */
  concealBindEntry?: boolean;
  /** 隐藏绑卡入口提示 */
  concealEntryTips?: string;
  /** 不存在还款卡提示 */
  notExistRepayCardTips?: string;
  /** 手动输入金额标识 */
  manualAmountFlag?: boolean;
  /** 输入框默认值 */
  inputDefaultValue?: number;
  /** 还款金额组件配置 */
  repayAmountComponent?: any;
  /** 资产ID */
  assetId?: string;
  /** 银行 */
  bank?: string;
  /** 是否动码后置 */
  vcodePostVerify?: boolean;
}

/**
 * 还款结果页按钮信息
 */
export interface RepayResultButtonInfo {
  /** 是否高亮 */
  light: boolean;
  /** 按钮文案 */
  text: string;
  /** 跳转地址(支持 scheme) */
  url: string;
}

/**
 * 还款结果展示项(HTML 富文本)
 */
export interface RepayResultItem {
  /** 展示内容(HTML) */
  itemContent: string;
  /** 标签名称(HTML) */
  itemKey: string;
}

/**
 * 还款方式展示项，在 RepayResultItem 基础上增加图标和描述
 */
export interface RepayWayInfoItem extends RepayResultItem {
  /** 补充描述(HTML) */
  description?: string;
  /** 图标地址 */
  imageIcon?: string;
}

/**
 * 还款结果详情
 */
export interface RepayResultInfo {
  /** 还款金额明细列表 */
  repayAmountDetailItemList?: RepayResultItem[];
  /** 还款金额汇总列表 */
  repayAmountItemList?: RepayResultItem[];
  /** 还款订单信息列表 */
  repayOrderInfoList?: RepayResultItem[];
  /** 还款方式信息列表 */
  repayWayInfoList?: RepayWayInfoItem[];
}

/**
 * 还款结果等待状态配置
 */
export interface RepayResultWaitingTimeInfo {
  /** 等待状态描述，如"还款处理中..." */
  waitingStatusDesc: string;
  /** 等待倒计时(秒) */
  waitingTime: number;
  /** 等待提示文案 */
  waitingTimeDesc: string;
}

/**
 * 还款提交接口返回结果
 */
export interface RepaySubmitResult {
  /** 是否需要动码后置验码。true=资方要求增验，前端弹出验码弹窗 */
  needVerifyVcode?: boolean;
  /** 后置验码超时时间(秒) */
  postVcodeTimeout?: number;
  /** 脱敏手机号，用于前端展示验码发送到哪个手机 */
  maskedMobile?: string;
  /** 结果页按钮列表 */
  buttonInfo?: RepayResultButtonInfo[];
  /** 结果页描述文案 */
  describe?: string;
  /** 是否提前结清 */
  earlySettle?: boolean;
  /** 第三方支付参数(如支付宝/微信) */
  payParam?: Record<string, any>;
  /** 还款申请编号。后置验码/关单接口需要此参数 */
  repayApplyNo?: string;
  /** 还款日志ID */
  repayLogId?: string;
  /** 还款结果详情 */
  repayResultInfo?: RepayResultInfo;
  /** 结果页等待状态配置 */
  repayResultWaitingTimeInfo?: RepayResultWaitingTimeInfo;
  /** 还款令牌 */
  repayToken?: string;
  /** 是否展示保险搭售 */
  showInsuranceTying?: boolean;
  /** 是否展示会员搭售 */
  showVipTying?: boolean;
  /** 还款状态 */
  status?: string;
  /** 搭售流水号 */
  tyingSerial?: string;
  /** 是否展示微信支付提示 */
  weChatShowTip?: boolean;
}
