/**
 * 还款至合作机构页面 - 常量定义
 */

/**
 * 还款场景标识
 */
export const SOLD_REPAY_SCENE = 'SOLD_REPAY' as const;

/**
 * 页面类型
 */
export const PAGE_TYPE = 'cooperationRepay' as const;

/**
 * 发码场景值（与 confirm 页保持一致）
 */
export const VCODE_SCENE = 'REPAY' as const;

/**
 * 发码子场景（区分合作机构还款）
 */
export const VCODE_SUB_SCENE = 'SOLD_REPAY_SUBMIT' as const;

/**
 * 金额限制（单位：分）
 */
export const AmountLimit = {
  /** 最小金额：1元（100分） */
  MIN: 100,
} as const;

/**
 * 错误提示文案
 */
export const ErrorMessages = {
  /** 参数错误 */
  PARAMS_MISSING: '参数错误，请重新进入',
  /** 初始化失败 */
  INIT_FAILED: '页面加载失败，请稍后重试',
  /** 未输入金额 */
  AMOUNT_EMPTY: '请输入还款金额',
  /** 金额格式无效 */
  AMOUNT_INVALID: '请输入正确的还款金额',
  /** 金额过低 */
  AMOUNT_TOO_LOW: '本次最低还款1元',
  /** 金额过高 */
  AMOUNT_TOO_HIGH: '本次最高可还{maxAmount}元',
  /** 无可用银行卡 */
  NO_CARD: '暂无可用银行卡，请添加',
  /** 所有银行卡均超限 */
  ALL_CARD_EXCEED: '暂无可用银行卡，请降低还款金额',
  /** 当前银行卡限额不足 */
  CARD_LIMIT_EXCEED: '当前银行卡限额不足，请选择其他卡或降低还款金额',
  /** 弹窗内点击不可用卡 */
  CARD_UNAVAILABLE: '该银行卡限额不足，请选择其他卡或降低还款金额',
  /** 自动切卡提示 */
  CARD_AUTO_SWITCHED: '当前银行卡限额不足，已自动切换',
  /** 提交失败 */
  SUBMIT_FAILED: '提交失败，请重试',
  /** 验证码发送失败 */
  VCODE_SEND_FAILED: '验证码发送失败，请重试',
  /** 验证码过短 */
  VCODE_TOO_SHORT: '验证码不能少于4个字符',
  /** 验码校验失败 */
  VCODE_VERIFY_FAILED: '验证码校验失败，请重新输入',
} as const;
