import { EVENT_TYPE } from '@/constant';

/* eventType映射 */
const eventTypeMap = {
  elementShow: EVENT_TYPE.EXPLOSURE.val,
  elementClick: EVENT_TYPE.CLICK.val,
};

/* 生成随机位id */
export const uniqueRandomId = (len = 8) => {
  const characters =
    'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
  let id = '';
  const generatedIds = new Set();
  do {
    for (let i = 0; i < len; i++) {
      id += characters.charAt(Math.floor(Math.random() * characters.length));
    }
  } while (generatedIds.has(id));
  generatedIds.add(id);
  return id;
};

/* 将埋点平台的接口返回的“pages”作为参数传入，可得到格式化后的埋点数据，再按需进行修改 */
export const formatTrackData = (list) => {
  console.log('debug-埋点平台数据', list);
  const len = list?.length;
  const allTrackMap = {};
  const pageTrackMap = {};
  for (let i = 0; i < len; i++) {
    const trackData = list[i];
    const { events = [], pageId, pageName, pageKey } = trackData || {};
    const trackMap = {};
    events.forEach((item, index) => {
      const { eventKey, eventName, eventType, eventId } = item;
      // const key = `page${pageId}_${index + 1}_${eventId}${uniqueRandomId(5)}`;
      const key = `page${pageId}_${index + 1}_${eventId}`;
      trackMap[key] = {
        eventName,
        eventKey,
        eventType: eventTypeMap?.[eventType],
      };
    });
    const newData = {
      pageId,
      pageName,
      pageKey,
      events: trackMap,
    };
    allTrackMap[pageId] = newData;
    pageTrackMap[pageId] = trackMap;
  }
  console.log('debug-trackddata', [allTrackMap, pageTrackMap]);
  return [allTrackMap, pageTrackMap];
};
