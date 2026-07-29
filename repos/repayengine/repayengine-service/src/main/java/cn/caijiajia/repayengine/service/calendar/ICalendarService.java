package cn.caijiajia.repayengine.service.calendar;

import cn.caijiajia.loanutil.enums.BankEnum;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/03/04 18:10
 */
public interface ICalendarService {

    boolean checkFundcoreWorkDayConf(BankEnum bankName,String dateStr);
}
