import ShuheAPI from '@shuhejs/shuheapi';

// 排查问题埋点
export const onDebugTrack = ({ eventName, eventParams }) => {
  ShuheAPI.debugTrack({
    eventName,
    eventParams,
  });
};

// JSBridge交互埋点
export const onJsApiTrack = ({ eventName, eventParams }) => {
  ShuheAPI.jsApiTrack({
    eventName,
    eventParams,
  });
};

// 监控告警用埋点
export const onMonitorTrack = ({ eventName, eventParams }) => {
  ShuheAPI.monitorTrack({
    eventName,
    eventParams,
  });
};

// 采集技术数据埋点
export const onGatherDataTrack = ({ eventName, eventParams }) => {
  ShuheAPI.gatherDataTrack({
    eventName,
    eventParams,
  });
};
