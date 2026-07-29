package cn.caijiajia.repayengine.service.impl.datamanage;


import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.util.REExceptionUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-04-10
 */
public class TimeUtils {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static Date parseDate(String timeStr) {
        try {
            return asDate(LocalDate.parse(timeStr, TIME_FORMATTER));
        } catch (DateTimeParseException e) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.TIME_FORMAT_PARSE_ERROR, "timeStr:" + timeStr);
        }
    }

    private static Date asDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
    }

}
