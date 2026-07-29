package cn.caijiajia.fundcore.job.reconciliation.bqdbank;

import cn.caijiajia.fundcore.config.job.BqdBankJobActive;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.BqdBankCompensatoryReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 青岛银行新系统代偿对账Job
 *
 * @author wangyue
 */
@JobInfo
@BqdBankJobActive
public class BqdBankCompensatoryReconJob extends FundcoreJobExecutor {

    @Resource
    private BqdBankCompensatoryReconService bqdBankCompensatoryReconService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        bqdBankCompensatoryReconService.begin(date, ReconciliationConstant.TYPE_COMPENSATORY);
    }

    /**
     * 设置动态数据源
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.BQDBANK.name());
        return externalData;
    }

}
