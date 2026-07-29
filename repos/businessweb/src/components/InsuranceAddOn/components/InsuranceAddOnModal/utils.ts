import {
  ButtonLayoutType,
  COUNTDOWN_SUPPORTED_LAYOUTS,
  CountdownDisplayType,
} from './constants';

/**
 * 判断是否启用倒计时
 * @param countdownEnabled 倒计时开关
 * @param buttonLayout 按钮类型
 * @param isModalVisible 弹窗是否显示
 * @returns 是否启用倒计时功能
 */
export const shouldEnableCountdown = (
  countdownEnabled?: boolean,
  buttonLayout?: string,
  isModalVisible?: boolean,
): boolean => {
  // 如果服务端未返回倒计时开关，则不启用倒计时
  if (!countdownEnabled) {
    return false;
  }

  // 将按钮类型转为小写，默认值为右上关闭按钮
  const layout = buttonLayout?.toLowerCase() || ButtonLayoutType.YSGB;

  // 检查按钮类型是否支持倒计时
  const isCountdownSupported = COUNTDOWN_SUPPORTED_LAYOUTS.includes(layout);

  if (!isCountdownSupported) {
    return false;
  }

  // 核心逻辑：只有当弹窗显示时才启用倒计时
  return Boolean(isModalVisible);
};

/**
 * 获取按钮内部倒计时文案
 * @param displayType 倒计时类型
 * @param isCountingDown 是否正在倒计时
 * @param remainingSeconds 剩余秒数
 * @returns 按钮内部倒计时文案
 */
export const getCountdownSuffixText = (
  displayType?: string,
  isCountingDown?: boolean,
  remainingSeconds?: number,
): string => {
  // 不是合并到按钮内部的倒计时类型，则不显示
  if (displayType !== CountdownDisplayType.MERGE_WITH_BUTTON) {
    return '';
  }

  // 未在倒计时或倒计时已结束
  if (!isCountingDown || !remainingSeconds || remainingSeconds <= 0) {
    return '';
  }

  return `（${remainingSeconds}s）`;
};

/**
 * 获取角标倒计时文案
 * @param displayType 倒计时类型
 * @param isCountingDown 是否正在倒计时
 * @param remainingSeconds 剩余秒数
 * @param badgeText 角标文案
 * @returns 角标倒计时文案
 */
export const getCountdownBadgeText = (
  displayType?: string,
  isCountingDown?: boolean,
  remainingSeconds?: number,
  badgeText?: string,
): string => {
  // 不是角标显示类型，则不显示角标
  if (displayType !== CountdownDisplayType.BADGE) {
    return '';
  }

  // 倒计时结束，不显示角标
  if (!isCountingDown || !remainingSeconds || remainingSeconds <= 0) {
    return '';
  }

  return `${remainingSeconds}s ${badgeText || ''}`;
};

/**
 * 获取按钮布局类型
 * @param buttonLayout 原始按钮布局字符串
 * @returns 规范化的按钮布局类型
 */
export const getButtonLayoutType = (buttonLayout?: string) => {
  const layout = buttonLayout?.toLowerCase() || ButtonLayoutType.YSGB;
  return layout;
};
