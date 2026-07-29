import ShuheAPI from '@shuhejs/shuheapi';

import { onDebugTrack } from '@/utils/track-normal';

export const onTrack = (content, bizData) => {
  const trackData = {
    eventName: content,
    ...bizData,
  };
  ShuheAPI.track(trackData);
};

export const onDevelopTrack = (developEventName, developData) => {
  const trackEvent = `用于排查问题-debug-${developEventName}`;
  onDebugTrack({
    eventName: trackEvent,
    eventParams: developData,
  });
};

// export const composeParams = () => {
//   const allParams = {
//     ...ShuheAPI.allParams()?.sh_bizParams,
//     ...ShuheAPI.allParams(),
//   };
//   return allParams;
// };

export default {
  onTrack,
  onDevelopTrack,
  // composeParams,
};
