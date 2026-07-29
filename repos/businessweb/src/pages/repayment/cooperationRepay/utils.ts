/**
 * 还款至合作机构页面 - 工具函数
 */
import { Toast } from '@shuhecomp/polyfill-js';

import type { ISoldCardItem } from '@/pages/repayment/types';

import {
  checkedBlueIconV2,
  uncheckedAllBlueIconV2,
  uncheckedIconV2,
} from '../img';

/**
 * 格式化金额（分 -> 元）
 * @param amount 金额（分）
 * @param decimal 保留小数位数，默认2位
 * @returns 格式化后的金额字符串
 */
export const formatAmount = (amount: number, decimal = 2): string => {
  if (!amount && amount !== 0) return '0.00';
  return (amount / 100).toFixed(decimal);
};

/**
 * 手机号脱敏，展示为 138****1234
 * @param mobile 明文手机号
 */
export const maskMobile = (mobile?: string | number): string => {
  if (!mobile) return '';

  const rawMobile = String(mobile).trim();
  if (!rawMobile) return '';

  const normalizedMobile = rawMobile.replace(/[\s-]/g, '');
  const plainMobile = normalizedMobile.replace(/^\+?86/, '');

  if (/^\d{11}$/.test(plainMobile)) {
    return plainMobile.replace(/^(\d{3})\d{4}(\d{4})$/, '$1****$2');
  }

  const maskedMobile = normalizedMobile.match(/^(\d{3})\*+(\d{4})$/);
  if (maskedMobile) {
    return `${maskedMobile[1]}****${maskedMobile[2]}`;
  }

  return '';
};

/**
 * 统一错误处理
 * @param error 错误对象
 * @param defaultMsg 默认错误提示
 */
export const handleError = (
  error: any,
  defaultMsg = '操作失败，请稍后重试',
): void => {
  const message = error?.message || error?.msg || defaultMsg;
  Toast.info(message);
  console.error('Error:', error);
};

/**
 * 获取服务端推荐的默认选中卡，若无则取第一张可用卡
 * @param cards 银行卡列表
 * @returns 默认选中的银行卡
 */
export const getDefaultCard = (
  cards: ISoldCardItem[],
): ISoldCardItem | null => {
  if (!cards || !cards.length) return null;
  return (
    cards.find((card) => card.defaultSelected) || getFirstAvailableCard(cards)
  );
};

/**
 * 获取第一张可用银行卡
 * @param cards 银行卡列表
 * @returns 第一张可用银行卡，无可用卡时返回 null
 */
export const getFirstAvailableCard = (
  cards: ISoldCardItem[],
): ISoldCardItem | null => {
  if (!cards || !cards.length) return null;
  return cards.find((card) => card.available === true) || null;
};

/**
 * 获取银行卡选中状态图标
 * @param card 银行卡数据
 * @param isSelected 是否选中
 * @returns 对应状态的图标
 */
export const getCardCheckIcon = (card: ISoldCardItem, isSelected: boolean) => {
  if (card.available !== true) {
    return uncheckedIconV2;
  }
  if (isSelected) {
    return checkedBlueIconV2;
  }
  return uncheckedAllBlueIconV2;
};
