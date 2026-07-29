package cn.caijiajia.fundcore.job.buyback.xmgjbank;

import cn.caijiajia.fundcore.config.job.XmgjBankJobActive;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 厦门国际发起回购信息流
 */
@JobInfo(jobName = "xmgjBankPushBuyBackJob")
@XmgjBankJobActive
public class XmgjBankPushBuyBackJob extends FundcoreJobExecutor {

    @Resource
    private XmgjBankPushBuyBackService xmgjBankPushBuyBackService;
    @Override
    public void executeInternal(String externalData) {

        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        //回购还款
        xmgjBankPushBuyBackService.execute(date);
    }

    /**
     * 设置动态数据源
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XMGJBANK.name());
        return externalData;
    }
}