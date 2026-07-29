package cn.caijiajia.hbloandeal.function;

import cn.caijiajia.hbloandeal.util.DateUtil;
import com.googlecode.aviator.runtime.function.AbstractFunction;
import com.googlecode.aviator.runtime.function.FunctionUtils;
import com.googlecode.aviator.runtime.type.AviatorLong;
import com.googlecode.aviator.runtime.type.AviatorObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.util.Date;
import java.util.Map;

/**
 * @ClassName NumberOfDaysSinceFunction
 * @Author wangzhenbin
 * @Date 2019/6/13 2:46 PM
 * @Version 1.0
 **/
@Slf4j
@Component
public class NumberOfDaysSinceFunction extends AbstractFunction {

    @Override
    public String getName() {
        return "numberOfDaysSince";
    }

    @Override
    public AviatorObject call(Map<String, Object> env, AviatorObject arg1) {
        String beginDate = FunctionUtils.getStringValue(arg1, env);
        int days = 0;
        try {
            days = DateUtil.differentDaysByMillisecond(DateUtils.parseDate(beginDate, "yyyy-MM-dd"), new Date());
        } catch (ParseException e) {
            log.warn("日期转换错误", e);
        }
        return AviatorLong.valueOf(days);
    }
}