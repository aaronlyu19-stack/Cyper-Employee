import { request } from '@/utils/repaymentRequest';

const vipshipPrefix = UI_RUNTIME_ENV === 'local' ? '/apimock/' : '/';

interface GetMembershipEntryInfoParams {
  pageType: string;
  scene: string;
}

/**
 * 倒计时类型:  角标, 按钮内部
 */
type ICountdownType = 'BADGE' | 'MERGE_WITH_BUTTON';

/**
 * 获取按钮配置 有四种布局
 * YSGB: 右上关闭
 * SKXG: 上开下关
 * ZKYG: 左开右关
 * ZGYK: 左关右开
 */
type IWinCloseButtonType = 'YSGB' | 'SKXG' | 'ZKYG' | 'ZGYK';

export interface IBottomWindowContent {
  /** 弹框标题 */
  winTitleText: string;
  /** 弹框内容渲染图 */
  winMarketingImageUrl: string;
  /** 弹框内协议 */
  winProtocolDesc?: string;
  /** 双按钮场景下的取消按钮类型 */
  winCloseButtonType: IWinCloseButtonType;
  /** 提交按钮文案 */
  winButtonText: string;
  /** 提交按钮跳转地址 */
  winButtonJumpUrl: string;
  /** 提交按钮背景图 */
  winButtonImageUrl: string;
  /** 双按钮场景下的取消按钮文案 */
  winCloseButtonText: string;
  /** 双按钮场景下的取消按钮背景图 */
  winCloseButtonImageUrl: string;
  /** 倒计时类型:  角标, 按钮内部 */
  countdownType?: ICountdownType;
  /** 角标文案 */
  countdownText?: string;
  /** 倒计时时长（秒） */
  countdownSeconds?: number;
  /** 倒计时开关 */
  countdownEnabled?: boolean;
}

export interface GetMembershipEntryInfoResponse {
  code: string;
  data: {
    // 方案ID
    elementId: string;
    // 是否可搭售
    entry: boolean;
    // 缓存ID，用于标识浮窗弹窗展示内容
    token: string;
    // 营销内容 & 账单页
    repayShowContentVo: {
      // 按钮文案
      buttonText: string;
      // 文案1
      bannerDeputyText: string;
      // 文案2
      bannerText: string;
      // 营销内容页面类型 BILL_PAGE:账单页
      type: string;
      // 背景图
      backgroundImageUrl: string;
      // 按钮跳转url
      buttonUrl: string;
      // 协议文案（支持富文本，可选）
      protocolDesc?: string;
    };
    // 保险搭售弹窗内容
    bottomWindowContent?: IBottomWindowContent;
  };
  message: string;
  success: boolean;
}

export const getMembershipEntryInfo = (
  params: GetMembershipEntryInfoParams,
): Promise<GetMembershipEntryInfoResponse> => {
  return request<GetMembershipEntryInfoResponse>(
    `${vipshipPrefix}vipship/tying/popup/entry`,
    { params },
  );
};
