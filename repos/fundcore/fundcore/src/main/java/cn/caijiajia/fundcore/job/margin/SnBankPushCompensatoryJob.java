package cn.caijiajia.fundcore.job.margin;


import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.snbank.SnBankPushCompService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 苏宁银行发起代偿信息流
 */
@JobInfo(jobName = "snBankPushCompensatoryJob")
public class SnBankPushCompensatoryJob extends FundcoreJobExecutor {

    @Resource
    private SnBankPushCompService snBankPushCompService;

    @Override
    public void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        //代偿还款
        snBankPushCompService.execute(date);
    }

    /**
     * 设置动态数据源
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SNBANK.name());
        return externalData;
    }

}

