package cn.caijiajia.fundcore.job.base;

import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;

import java.util.Date;
import java.util.List;

/**
 * 根据外部参数，（可能是日期，可能是订单号等）批量处理任务
 */
@Slf4j
public abstract class BatchHandleTaskExecutor extends FundcoreJobExecutor {

    @Override
    public void executeInternal(String externalData) {
        if (StringUtils.isNotBlank(externalData)) {
            if (externalData.contains(",")) {
                externalDataIsOther(externalData);
            } else if (externalData.contains("-")) {
               externalDataIsDate(externalData);
            } else {
                handleTaskByDate(DateTime.now().withTimeAtStartOfDay().toDate());
            }
        } else {
            handleTaskByDate(DateTime.now().withTimeAtStartOfDay().toDate());
        }
    }

    /**
     * 外部参数是其他类的（比如订单号）
     * @param externalData
     */
    private void externalDataIsOther(String externalData) {
        String[] array = externalData.split(",");
        List<String> list = Lists.newArrayList(array);
        list.stream().forEach(str -> {
            if (StringUtils.isNotBlank(str)) {
                handleTaskByOther(str);
            }
        });
    }


    /**
     * 外部参数是日期类的（yyyyMMdd）
     * @param externalData
     */
    public void externalDataIsDate(String externalData) {
        String[] splitDate = externalData.split("-");
        if (splitDate.length == 1) {
            Date date = DateUtils.stringToDate(splitDate[0].trim(), DateStyle.YYYYMMDD);
            if (date != null) {
                handleTaskByDate(date);
            }
        }
        if (splitDate.length == 2) {
            Date beginDate = DateUtils.stringToDate(splitDate[0].trim(), DateStyle.YYYYMMDD);
            Date endDate = DateUtils.stringToDate(splitDate[1].trim(), DateStyle.YYYYMMDD);
            if (beginDate != null && endDate != null && DateTimeComparator.getInstance().compare(beginDate, endDate) <= 0) {
                DateTime begin = new DateTime(beginDate);
                DateTime end = new DateTime(endDate);
                log.info("开始同步日期从{}到{}", beginDate, endDate);
                if (begin.plusDays(30).isAfter(end)) {
                    while(end.isAfter(begin)) {
                        handleTaskByDate(begin.withTimeAtStartOfDay().toDate());
                        begin = begin.plusDays(1);
                    }
                } else {
                    log.warn("外部参数相差天数超过30天");
                }
            }
        }
    }

    protected void handleTaskByDate(Date date) {

    }

    protected void handleTaskByOther(String str) {

    }
}
