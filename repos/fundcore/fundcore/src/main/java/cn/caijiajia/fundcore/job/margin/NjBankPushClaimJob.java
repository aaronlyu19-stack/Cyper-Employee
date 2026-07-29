package cn.caijiajia.fundcore.job.margin;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.MarginService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 用于南京推送回购数据
 *
 * Created by huangshimin on 2022-07-14.
 */
@JobInfo
public class NjBankPushClaimJob extends FundcoreJobExecutor {

    @Autowired
    private MarginService marginService;

    @Override
    protected void executeInternal(String externalData) {
        Date startDt;
        if (Strings.isNotEmpty(externalData)) {
            startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
        } else {
            startDt = DateTime.now().withTimeAtStartOfDay().toDate();
        }
        marginService.doBuyBack(startDt, BankEnum.NJBANK.name());
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NJBANK.name());
        return externalData;
    }
}
