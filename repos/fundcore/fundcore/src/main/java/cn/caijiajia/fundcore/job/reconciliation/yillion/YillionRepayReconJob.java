package cn.caijiajia.fundcore.job.reconciliation.yillion;

import cn.caijiajia.fundcore.config.job.YillionJobActive;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.YillionRepayResultReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 亿联银行还款对账
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 6:54 下午
 * @Version 1.0
 **/
@JobInfo
@YillionJobActive
public class YillionRepayReconJob extends FundcoreJobExecutor {

    @Autowired
    private YillionRepayResultReconService repayResultReconService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        repayResultReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YILLION.toString());
        return externalData;
    }
}
