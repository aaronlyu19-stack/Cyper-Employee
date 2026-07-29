package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.common.constants.ReconciliationTypeEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.Reconciliation;
import cn.caijiajia.accountingoperation.domain.ReconciliationExample;
import cn.caijiajia.accountingoperation.mapper.ReconciliationMapper;
import cn.caijiajia.accountingoperation.service.ReconciliationService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Slf4j
@JobInfo
public class ChargeOffReconciliationFixJob extends JobExecutor {

    @Autowired
    private ReconciliationService reconciliationService;

    @Autowired
    private ReconciliationMapper reconciliationMapper;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern(DateUtil.NYR));
        log.info("-------------重跑修复销帐对账数据开始执行{}-------------", date);
        log.info("job执行的参数：{}", externalData);
        long startTime = System.currentTimeMillis();
        if (StringUtils.isNotBlank(externalData)) {
            String[] split = externalData.split("&");
            ReconciliationExample reconciliationExample = new ReconciliationExample();
            if (split.length == 2) {
                reconciliationExample.createCriteria().andBusinessDateBetween(split[0], split[1])
                        .andReconciliationTypeEqualTo(ReconciliationTypeEnum.ACCOUNT_CHARGE_OFF.name());
            } else {
                String[] dateStrings = externalData.split(",");
                reconciliationExample.createCriteria().andBusinessDateIn(Arrays.asList(dateStrings))
                        .andReconciliationTypeEqualTo(ReconciliationTypeEnum.ACCOUNT_CHARGE_OFF.name());
            }
            List<Reconciliation> reconciliations = reconciliationMapper.selectByExample(reconciliationExample);
            log.info("查询到的销帐对账数据{}条", reconciliations.size());
            for (Reconciliation reconciliation : reconciliations) {
                try {
                    if (configs.getChargeOffLogReconSwitch()) {
                        reconciliationService.chargeOffReconciliationV2(reconciliation);
                    } else {
                        reconciliationService.chargeOffReconciliation(reconciliation);
                    }
                } catch (Exception e) {
                    log.warn("该条销帐对账数据重跑异常！！businessDate:{}", reconciliation.getBusinessDate());
                }
            }
        }
        long endTime = System.currentTimeMillis();
        log.info("-------------重跑修复销帐对账数据执行结束{}----总耗时{}--------", date,endTime-startTime);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
