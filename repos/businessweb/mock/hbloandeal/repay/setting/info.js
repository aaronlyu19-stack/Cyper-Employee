export default {
  '/apimock/hbloandeal/repay/setting/info': (_, res) => {
    // res.json({
    //   events: [
    //     {
    //       repaySettingTitle: '还款提醒1',
    //       startTime: '08:00:00',
    //       endTime: '09:00:00',
    //       settingRemark:
    //         '明天是您的还款日，系统将于上午 7 ：00 和下午 18:00 左右自动扣款，请确保还款卡内余额充足（已还请忽略），可进入还呗App查账还款，立即查看http://lb0.cc/39GcFP',
    //       repetitionRemind: true,
    //       remindStartTime: '20230202',
    //       remindEndTime: '20230902',
    //     },
    //   ],
    // });
    res.json([
      {
        repaySettingTitle: '还款提醒1',
        startTime: '08:00:00',
        endTime: '09:00:00',
        settingRemark:
          '明天是您的还款日，系统将于上午 7 ：00 和下午 18:00 左右自动扣款，请确保还款卡内余额充足（已还请忽略），可进入还呗App查账还款，立即查看http://lb0.cc/39GcFP',
        repetitionRemind: true,
        remindStartTime: '20230202',
        remindEndTime: '20230902',
        allRepayDates: [
          1702224000000, 1704902400000, 1707580800000, 1710086400000,
          1712764800000, 1715356800000,
        ],
      },
    ]);
  },
};
