package cn.caijiajia.fundcore.job.debt;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.standard.FundStandardFileOperateFactory;
import cn.caijiajia.fundcore.job.file.standard.FundStandardFileOperateService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.metrics.client.api.ServiceMetrics;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@JobInfo(jobName = "generateDebtOrderFileJob")
public class GenerateDebtOrderFileJob extends JobExecutor {

    @Autowired
    private FundStandardFileOperateFactory fileOperateFactory;

    @Autowired
    private Configs configs;

    @Autowired
    private ServiceMetrics serviceMetrics;


    @Override
    public JobResult execute(String externalData) {
        // 判断当天是否是工作日
        Map<String, List<String>> workDayMap = configs.getWorkDayMap();
        List<String> workDayList = workDayMap.get(String.valueOf(DateUtils.getYear(new Date())));
        if (workDayList == null) {
            log.info("工作日为空");
//            serviceMetrics.count("fund.workday.empty");
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数不能为空");
        }

        if (!workDayList.contains(DateUtils.getDate(new Date()))) {
            log.info("今天不是工作日，不生成文件");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        try {
            if (Strings.isNullOrEmpty(externalData)) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数不能为空");
            }
            Map map = JSON.parseObject(externalData, Map.class);
            String bank = map.get("bank").toString();
            DbKeyThreadlocalStore.setBankThreadLocal(bank);

            Date execDate = new DateTime().plusDays(-1).toDate();
            if (map.containsKey("execDate")) {
                execDate = DateUtils.stringToDate(map.get("execDate").toString(), DateStyle.YYYYMMDD);
            }

            FundStandardFileOperateService service = fileOperateFactory.getSupportService(bank);
            service.execute(execDate, bank, FileGenTypeEnum.DEBTTRANSFERFILE);

            return JobResult.success();
        } catch (Exception e) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "generate debt file error: " + e.getMessage());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

}
