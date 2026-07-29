package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.offlineRepay.dto.CompensatoryNotifyDto;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CompensatoryNotifyService;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonCompensatoryNotifyService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 贷后数据通知job
 *
 * @author wwy
 * @since 2025/11/18
 */
@Slf4j
@JobInfo(jobName = "commonCompensatoryNotifyJob")
public class CommonCompensatoryNotifyJob extends JobExecutor {

    @Autowired
    private List<CompensatoryNotifyService> compensatoryNotifyServices;

    @Autowired
    private CommonCompensatoryNotifyService commonCompensatoryNotifyService;

    @Override
    public JobResult execute(String externalData) {
        log.info("CommonCompensatoryNotifyJob start externalData={}", externalData);
        CompensatoryNotifyDto compensatoryNotifyDto = JSONObject.parseObject(externalData, CompensatoryNotifyDto.class);
        if (Objects.isNull(compensatoryNotifyDto) || StringUtils.isBlank(compensatoryNotifyDto.getBank())){
            return JobResult.success();
        }
        DbKeyThreadlocalStore.setBankThreadLocal(compensatoryNotifyDto.getBank());
        CompensatoryNotifyService compensatoryNotifyService = ServiceSupportUtils
                .getAnalysisService(compensatoryNotifyServices, BankEnum.valueOf(compensatoryNotifyDto.getBank()), commonCompensatoryNotifyService);

        if (StringUtils.isBlank(compensatoryNotifyDto.getBizDate())) {
            //每日执行d-1
            compensatoryNotifyService.execute(DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate());
            return JobResult.success();
        }else if (compensatoryNotifyDto.getBizDate().contains("-")) {
            //按时间范围通知
            String[] splitResult = compensatoryNotifyDto.getBizDate().split("-");
            Date date = DateUtils.stringToDate(splitResult[0].trim(), DateStyle.YYYYMMDD);
            Date endDate = DateUtils.stringToDate(splitResult[1].trim(), DateStyle.YYYYMMDD);
            if (date != null && endDate != null && DateTimeComparator.getInstance().compare(date, endDate) <= 0) {
                DateTime begin = new DateTime(date);
                DateTime end = new DateTime(endDate);
                log.info("开始推送日期从{}到{}", date, endDate);
                while (end.isAfter(begin)) {
                    compensatoryNotifyService.execute(begin.withTimeAtStartOfDay().toDate());
                    begin = begin.plusDays(1);
                }
            }
            return JobResult.success();
        }else if (compensatoryNotifyDto.getBizDate().contains(",")) {
            //指定日期通知
            List<String> dayList = Splitter.on(",").splitToList(compensatoryNotifyDto.getBizDate());
            dayList.forEach(d -> {
                Date date = DateUtils.stringToDate(d, DateStyle.YYYYMMDD);
                compensatoryNotifyService.execute(new DateTime(date).withTimeAtStartOfDay().toDate());
            });
        }
        return JobResult.success();
    }
}
