/**
 * 提交机构还款页 - 一代埋点事件定义
 * REQ-34389 / REQ-34684
 *
 * key 为占位值，上线前需替换为埋点平台分配的真实 UUID
 */

const TYPE = {
  CLICK: '$click',
  EXPOSURE: '$show',
};

export interface SubmitTrackData {
  uid: string;
  time: number;
  orderNo: string;
  bizCode: string;
  repayAmount: number;
}

export interface VcodeTrackData {
  uid: string;
  time: number;
  orderNo: string;
  result?: string;
  needVerifyCode?: boolean;
}

export interface DeductTrackData {
  uid: string;
  time: number;
  orderNo: string;
  amount?: number;
  result?: string;
}

export const PAGE_NAME = '提交机构还款页';

export const TRACK_POINT = {
  /** 确认还款按钮点击 */
  SUBMIT_BUTTON_CLICK: {
    key: 'sold_repay_submit_click',
    value: () => '确认还款按钮_元素点击',
    type: TYPE.CLICK,
    extraData: (data: SubmitTrackData) => data,
  },
  /** 发码请求返回 */
  SEND_VCODE: {
    key: 'sold_repay_sendcode',
    value: () => '合作机构还款_发码结果',
    type: TYPE.CLICK,
    extraData: (data: VcodeTrackData) => data,
  },
  /** 验码请求返回 */
  VERIFY_VCODE: {
    key: 'sold_repay_verifycode',
    value: () => '合作机构还款_验码结果',
    type: TYPE.CLICK,
    extraData: (data: VcodeTrackData) => data,
  },
  /** 扣款结果返回 */
  DEDUCT: {
    key: 'sold_repay_deduct',
    value: () => '合作机构还款_扣款结果',
    type: TYPE.CLICK,
    extraData: (data: DeductTrackData) => data,
  },
};
