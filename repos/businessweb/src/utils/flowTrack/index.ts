export { generateFlowId } from './flowIdGenetator';
export {
  getFlowId,
  getFlowIdFromUrl,
  getFlowIdSmart,
  removeFlowId,
  saveFlowId,
} from './flowIdStorage';
export type { TrackParams } from './trackUtils';
export { flowTrack } from './trackUtils';

// 导出常量
export type { EventType, FlowTrackEvent, RetentionBranch } from './constants';
export {
  EVENT_TYPE,
  FLOW_TRACK_EVENTS,
  RETENTION_BRANCH,
  TRACK_FIELD,
} from './constants';
