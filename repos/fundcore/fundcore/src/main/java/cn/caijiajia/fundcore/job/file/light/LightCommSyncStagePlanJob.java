package cn.caijiajia.fundcore.job.file.light;

import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 轻资产拉取资方还款计划
 *
 * @author zengxiaojie
 */
@Slf4j
@JobInfo(jobName = "lightCommSyncStagePlanJob")
public class LightCommSyncStagePlanJob extends FundcoreJobExecutor {

    @Autowired
    private LightCommSyncStagePlanService lightCommSyncStagePlanService;

    private static final String SPLIT_SYMBOL = "#";

    private static final String SYMBOL = "|";

    private static final String SYMBOL_ORDER = "@";

    @Override
    protected void executeInternal(String externalData) {
        if (externalData.contains(SPLIT_SYMBOL)) {
            String[] dateList = externalData.split(SPLIT_SYMBOL);
            List<Date> paramList = buildDateList(dateList[0], dateList[1]);
            if (Optional.ofNullable(paramList).isPresent()) {
                paramList.forEach(date -> lightCommSyncStagePlanService.execute(date));
            } else {
                log.warn("lightCommSyncStagePlanJob参数格式错误,{}", externalData);
            }
        } else if (externalData.contains(SYMBOL)) {
            String[] dateString = externalData.split(SYMBOL);
            if (Optional.ofNullable(dateString).isPresent()) {
                List<String> paramList = Arrays.asList(dateString);
                paramList.forEach(date -> lightCommSyncStagePlanService.execute(DateUtils.stringToDate(date, "yyyyMMdd")));
            } else {
                log.warn("lightCommSyncStagePlanJob参数格式错误,{}", externalData);
            }
        } else if (externalData.contains(SYMBOL_ORDER)) {
            String[] orderString = externalData.split(SYMBOL_ORDER);
            Arrays.stream(orderString).forEach(orderNo -> lightCommSyncStagePlanService.handleByOrderNo(orderNo));
        } else {
            Date date;
            if (StringUtils.isNotBlank(externalData)) {
                date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
            } else {
                date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
            }
            lightCommSyncStagePlanService.execute(date);
        }
    }

    public List<Date> buildDateList(String startDate, String end) {
        Date execDate = DateUtils.stringToDate(startDate, "yyyyMMdd");
        Date endDate = DateUtils.stringToDate(end, "yyyyMMdd");
        List<Date> listDate = new ArrayList<>();
        while (DateUtils.compareDate(execDate, endDate) < 1) {
            listDate.add(execDate);
            execDate = DateUtils.addDay(execDate, 1);
        }
        return listDate;
    }
}
