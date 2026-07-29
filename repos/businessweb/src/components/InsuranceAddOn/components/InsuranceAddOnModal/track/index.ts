import { GetMembershipEntryInfoResponse } from '@/components/Member/services';

export const elementTypes = {
  MODAL: 'MODAL',
  MAIN_BUTTON: 'MAIN_BUTTON',
  CLOSE_BUTTON: 'CLOSE_BUTTON',
  SUB_BUTTON: 'SUB_BUTTON',
} as const;

export type IElementType = typeof elementTypes[keyof typeof elementTypes];

export const trackTypes = {
  CLICK: '$click',
  EXPOSURE: '$show',
} as const;

export type ITrackType = typeof trackTypes[keyof typeof trackTypes];

export interface ITrackParams {
  element: IElementType;
  trackType: ITrackType;
  modalData?: GetMembershipEntryInfoResponse['data']['bottomWindowContent'];
  extraData?: {
    auto?: boolean;
  };
}

export type ITrackCallback = (params: ITrackParams) => void;
