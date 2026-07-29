package cn.caijiajia.fundcore.job.file.xwyh;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.xwyh.XwyhObtainPostLoanDataService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * 用于获取截止到昨天仍然逾期,发生还款（包括同步给资方代还）的订单在核心的贷后数据状态，并更新到post_loan_status中
 */
@JobInfo(jobName = "xwyhObtainPostLoanDataJob")
public class XwyhObtainPostLoanDataJob extends FundcoreJobExecutor {

    @Autowired
    private XwyhObtainPostLoanDataService xwyhObtainPostLoanDataService;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate = DateUtils.handleExternalData(externalData);
        Optional.ofNullable(parseDate).ifPresent(date -> xwyhObtainPostLoanDataService.execute(date));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XWYH.toString());
        return externalData;
    }
}
