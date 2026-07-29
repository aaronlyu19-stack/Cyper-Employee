/**
 * 还款模块 - 共享接口类型定义
 */

// ===== 通用 =====

/**
 * ShuheAPI 统一响应包装
 */
export interface IApiResponse<T = any> {
  /** 响应码，0 表示成功 */
  code: number;
  /** 响应消息 */
  message: string;
  /** 响应数据 */
  data?: T;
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
  /** 补充说明，如"最终扣款卡以合作机构操作为准" */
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
  /** 还款总额明细 */
  repayAmountDetailItemList?: IItemPair[];
  /** 还款金额项 */
  repayAmountItemList?: IItemPair[];
  /** 还款订单信息 */
  repayOrderInfoList?: IItemPair[];
  /** 还款方式信息 */
  repayWayInfoList?: IRepayWayItem[];
}

/** 倒计时等待信息 */
export interface IRepayResultWaitingTimeInfo {
  /** 倒计时秒数 */
  waitingTime: number;
  /** 等待状态描述，如"还款处理中..." */
  waitingStatusDesc: string;
  /** 等待时间描述，如"为保证还款成功，请耐心等待" */
  waitingTimeDesc: string;
}

// ===== 动码验证 =====

/**
 * 发码请求参数
 * POST /hbloandeal/card/vcode/send
 */
export interface ISendVcodeParams {
  /** 验证码发送场景（必填） */
  scene: string;
  /** 银行卡ID（cardNo/cardId 二选一） */
  cardId: string;
  /** 子场景（统计分析用） */
  subScene?: string;
  /** 是否设为默认卡 */
  defaultCard?: boolean;
  /** 操作金额（分） */
  amount?: number;
}

/**
 * 发码响应数据
 */
export interface ISendVcodeData {
  /** 是否需要验证码校验 */
  needVerifyCode: boolean;
  /** 明文手机号，如 "13812341234" */
  mobile?: string;
  /** 流水号，验码时需回传 */
  seqNo?: string;
}

/**
 * 验码请求参数
 * POST /hbloandeal/card/debit/vcode/verify
 */
export interface IVerifyVcodeParams {
  /** 发码返回的流水号 */
  seqNo: string;
  /** 验证码 */
  vcode: string;
}

// ===== 出让订单还款 =====

/**
 * 支付页请求参数
 * POST /repay/pending/sold/paypage
 */
export interface ISoldPaypageParams {
  /** 分期订单号 */
  stageOrderNo: string;
  /** 还款金额（分），不传则用 maxRepayAmount */
  repayAmount?: number;
  /** 银行卡ID，传入时后端据此判断默认选中卡 */
  cardId?: string;
}

/**
 * 支付页银行卡信息（设计文档 CardBriefResp）
 */
export interface ISoldCardItem {
  /** 银行卡ID */
  cardId: string;
  /** 银行名称 */
  bankName: string;
  /** 银行图标URL */
  bankIcon: string;
  /** 卡号后四位 */
  cardNoTail: string;
  /** 限额提醒文案，如"单笔最高50000.00元" */
  maxLimitMsg?: string;
  /** 限额说明详情，点击"i"图标展示 */
  limitDesc?: string;
  /** 是否可用（基于限额与还款金额对比） */
  available: boolean;
  /** 是否为服务端推荐的默认选中卡 */
  defaultSelected?: boolean;
}

/**
 * 支付页返回数据
 * POST /repay/pending/sold/paypage
 */
export interface ISoldPaypageData {
  /** 受让方机构名称 */
  soldTo: string;
  /** 受让方机构 Code */
  soldToCode: string;
  /** 最低还款金额（分）= 100（即1元） */
  minRepayAmount: number;
  /** 页面底部提示文案 */
  repayAmountTip: string;
  /** 输入框是否默认激活态 */
  inputActivated: boolean;
  /** 银行卡列表（含限额信息、可用标记） */
  cardList: ISoldCardItem[];
}

/**
 * 还款提交请求参数
 * POST /repay/pending/sold/submit
 */
export interface ISoldSubmitParams {
  /** 分期订单号 */
  stageOrderNo: string;
  /** 还款金额（分），最小100 */
  repayAmount: number;
  /** 银行卡ID */
  cardId: string;
  /** 资处公司Code，为空时后端补查 */
  soldToCode?: string;
  /** 最大可还金额（分），后端用于超额校验 */
  maxRepayAmount: number;
}

/**
 * 还款状态
 */
export type ISoldRepayStatus =
  | 'REPAY_PAYING'
  | 'REPAY_SUCCESS'
  | 'REPAY_FAILED';

/**
 * 还款提交/轮询 返回数据
 * POST /repay/pending/sold/submit
 * GET  /repay/pending/sold/result
 */
export interface ISoldRepayResultData {
  /** 还款状态 */
  status: ISoldRepayStatus;
  /** 还款日志ID，用于轮询 */
  repayLogId: string;
  /** 结果页底部按钮列表 */
  buttonInfo?: IButtonInfo[];
  /** 还款结果详情 */
  repayResultInfo?: IRepayResultSuccessInfo;
  /** 倒计时等待信息（提交返回时携带，供结果页倒计时） */
  repayResultWaitingTimeInfo?: IRepayResultWaitingTimeInfo;
  /** 结果描述 */
  describe?: string;
  /** 失败原因（REPAY_FAILED 时） */
  failCause?: string;
}

// ===== 缓存（setMemo / getMemo） =====

/**
 * 缓存数据类型（存储到 getMemo）
 */
export type IMemoryData = ISoldRepayResultData;

/**
 * getMemo 返回的数据类型
 */
export interface IMemoryResponse {
  /** 缓存的key */
  key: string;
  /** 额外参数（可能存在） */
  submitParams?: string;
}

/**
 * setMemo 参数类型
 */
export interface ISetMemoryParams {
  /** 要存储的数据（JSON字符串） */
  key: string;
}

/**
 * setMemo 返回的数据类型
 */
export interface ISetMemoryResponse {
  /** 存储后的key */
  key: string;
}
