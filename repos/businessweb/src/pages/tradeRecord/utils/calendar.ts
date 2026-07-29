import ShuheAPI from '@shuhejs/shuheapi';

function getPreviousDay(date: string) {
  const inputDate = new Date(date);

  inputDate.setDate(inputDate.getDate() - 1);

  return `${inputDate.getFullYear()}${`0${inputDate.getMonth() + 1}`.slice(
    -2,
  )}${`0${inputDate.getDate()}`.slice(-2)}`;
}

const createDateList = (events) => {
  const newList: any = [];
  events?.forEach((event: any) => {
    const { allRepayDates = [] } = event || {};
    if (allRepayDates?.length === 0) {
      newList.push(event);
    } else {
      allRepayDates?.forEach((date: any) => {
        /* 获取还款日减一天 */
        const remindDate = getPreviousDay(date);
        const newEvent = {
          ...event,
          remindStartTime: remindDate,
          remindEndTime: remindDate,
        };
        newList.push(newEvent);
      });
    }
  });
  return newList;
};

const formatParams = (data) => {
  const { action, calendarData } = data;
  const dataIsArray = Array.isArray(calendarData);
  const events = dataIsArray ? calendarData : calendarData?.events;
  const newEvents = createDateList(events) || events;
  console.log('debug-newEvents', newEvents);
  const praData = {
    action, // 行为，目前支持 add 和 remove，默认为 add
    events: newEvents?.map((item) => {
      const {
        repaySettingTitle,
        startTime,
        endTime,
        settingRemark,
        remindStartTime,
      } = item;
      return {
        title: repaySettingTitle || '【还呗】账单还款提醒', // 标题
        startDate: `${remindStartTime} ${startTime}`, // 开始时间，需要满足 "yyyyMMdd HH:mm" 格式
        endDate: `${remindStartTime} ${endTime}`, // 结束时间，需要满足 "yyyyMMdd HH:mm" 格式
        // recurrence: repetitionRemind ? 'monthly' : '', // 目前只支持按月重复，如果传空就不重复
        // daysOfTheMonth: null, // 一个月中哪天重复, 格式[10,11]，当 recurrence 为 monthly 才有效。如果 recurrence 为 monthly 这个字段没有值，使用开始时间中的日重复
        // recurrenceEndDate: remindEndTime, // 重复的结束日期，需要满足 "yyyyMMdd" 格式。当 recurrence 为 monthly 必须传这个字段，否则不重复
        alarmOffset: 0, // 日程开始前多长时间提醒时间，单位为分钟。如果没有这个字段或者为负数不提醒。如果传0表示日程开始时提醒
        notes: settingRemark,
      };
    }),
    permission: {
      trackName: '还款日历',
      isDetain: true,
      guideToSettingMessage:
        '还呗需获取您的日历权限，以确保还款日历提醒顺利完成。请在设置-应用-还呗-权限中开启日历权限',
      dialogStyle: 'blue',
    },
  };
  console.log('debug-calendar', praData);
  return praData;
};

export const addNoticeToCalendar = (params, onSuccess, onFaild) => {
  const callback = (res) => {
    console.log('debug-addcalendar-res', res);
    const { code } = res || {};
    if (code === 0) {
      onSuccess && onSuccess(res);
    } else {
      onFaild && onFaild();
    }
  };
  console.log('debug-add-添加还款提示到日历', params);
  ShuheAPI.openModule({
    name: 'calendar',
    params: formatParams(params),
    callback,
    options: {},
  });
};
