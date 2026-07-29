package cn.caijiajia.fundcore.job.repayPlan.lightFundStagePlan;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.TcqzcRepayPlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import javax.annotation.Resource;
import java.util.Date;

@JobInfo(jobName = "ppdaifundAutoLightFundStagePlanJob")
public class PpdaiFundAutoLightFundStagePlanJob extends AutoLightFundStagePlanJob {
    @Resource
    private TcqzcRepayPlanService tcqzcRepayPlanService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.PPDAIFUND.name());
        tcqzcRepayPlanService.run(date, "repayPlan");
    }
}
