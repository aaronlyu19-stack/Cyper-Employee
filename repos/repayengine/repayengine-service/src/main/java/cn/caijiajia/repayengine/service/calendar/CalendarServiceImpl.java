package cn.caijiajia.repayengine.service.calendar;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.repository.calendar.mapper.TBankDateMapper;
import cn.caijiajia.repayengine.service.configuration.Configs;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/03/04 18:11
 */
@Service
public class CalendarServiceImpl implements ICalendarService{


    @Autowired
    private Configs configs;

    @Autowired
    private TBankDateMapper bankDateMapper;


    /**
     * 校验是否是工作日
     *
     * @param bankName
     * @param dateStr:yyyy-MM-dd
     * @return 是工作日：true、false
     */
    @Override
    public boolean checkFundcoreWorkDayConf(BankEnum bankName,String dateStr) {
        Map<String, List<String>> fundcoreWorkDayConf = configs.getFundcoreWorkDayConf();
        if(MapUtils.isNotEmpty(fundcoreWorkDayConf) && CollectionUtils.isNotEmpty(fundcoreWorkDayConf.get(bankName.name()))
                && fundcoreWorkDayConf.get(bankName.name()).contains(dateStr)){
            return true;
        }
        String dayIsWorkDay = bankDateMapper.selectCurDayIsWorkDay(dateStr);
        return "1".equals(dayIsWorkDay);
    }
}
