/**
 * 提交机构还款页 - 埋点统一出口
 * REQ-34389 / REQ-34684
 *
 * 一代埋点（V1）
 *
 * 用法：
 *   const { trackSubmitClick, trackSendVcode, trackVerifyVcode, trackDeduct } = usePageTrack();
 */

import { useTrack } from '@/utils';

import type {
  DeductTrackData,
  SubmitTrackData,
  VcodeTrackData,
} from './trackPoint';
import { PAGE_NAME, TRACK_POINT } from './trackPoint';

export const usePageTrack = () => {
  const track = useTrack(PAGE_NAME);

  /** 确认还款按钮点击埋点 */
  const trackSubmitClick = (data: SubmitTrackData) => {
    const extraData = TRACK_POINT.SUBMIT_BUTTON_CLICK.extraData(data);
    track({
      eventKey: TRACK_POINT.SUBMIT_BUTTON_CLICK.key,
      eventType: TRACK_POINT.SUBMIT_BUTTON_CLICK.type,
      behaviorName: TRACK_POINT.SUBMIT_BUTTON_CLICK.value(),
      ...extraData,
    });
  };

  /** 发码请求埋点 */
  const trackSendVcode = (data: VcodeTrackData) => {
    const extraData = TRACK_POINT.SEND_VCODE.extraData(data);
    track({
      eventKey: TRACK_POINT.SEND_VCODE.key,
      eventType: TRACK_POINT.SEND_VCODE.type,
      behaviorName: TRACK_POINT.SEND_VCODE.value(),
      ...extraData,
    });
  };

  /** 验码请求埋点 */
  const trackVerifyVcode = (data: VcodeTrackData) => {
    const extraData = TRACK_POINT.VERIFY_VCODE.extraData(data);
    track({
      eventKey: TRACK_POINT.VERIFY_VCODE.key,
      eventType: TRACK_POINT.VERIFY_VCODE.type,
      behaviorName: TRACK_POINT.VERIFY_VCODE.value(),
      ...extraData,
    });
  };

  /** 扣款结果埋点 */
  const trackDeduct = (data: DeductTrackData) => {
    const extraData = TRACK_POINT.DEDUCT.extraData(data);
    track({
      eventKey: TRACK_POINT.DEDUCT.key,
      eventType: TRACK_POINT.DEDUCT.type,
      behaviorName: TRACK_POINT.DEDUCT.value(),
      ...extraData,
    });
  };

  return { trackSubmitClick, trackSendVcode, trackVerifyVcode, trackDeduct };
};
