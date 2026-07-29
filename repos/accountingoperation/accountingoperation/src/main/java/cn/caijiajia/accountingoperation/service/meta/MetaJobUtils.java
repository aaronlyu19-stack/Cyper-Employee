package cn.caijiajia.accountingoperation.service.meta;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.time.FastDateFormat;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;

/**
 * Name: MetaJobUtils<br>
 * Date: 2018/6/7<br>
 * Time: 上午10:02<br>
 *
 * @author yaocheng
 */
@Slf4j
public final class MetaJobUtils {
    private MetaJobUtils() {
    }

    public static Date atStartOfDay(Date date) {
        return DateUtils.truncate(date, Calendar.DATE);
    }

    public static JobResult execute(String dateStr, AbstractJobService jobService) {
        Date date;
        if (StringUtils.isNotBlank(dateStr)) {
            try {
                date = FastDateFormat.getInstance("yyyyMMdd").parse(dateStr);
            } catch (ParseException e) {
                log.error("日期传参错误", e);
                throw new CjjServerException(e);
            }
        } else {
            date = atStartOfDay(new Date());
        }
        jobService.execute(date);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public interface AbstractJobService {
        void execute(Date date);
    }
}
