package cn.caijiajia.fundcore.job.reconciliation.zybank;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zybank.ZyBankRepayReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 中原银行-还款对账文件JOB
 * 基于数禾标准接口文档的对账方式：资方 -> sftp -> S3
 *
 * /home/zybank/B001/${CURR_DATE#DATE:yyyyMMdd|-1}/zyBank-repayDetail-${CURR_DATE#DATE:yyyyMMdd|-1}.txt
 * Reconciliation_ZYBANK/repay/${CURR_DATE#DATE:yyyyMMdd|-1}
 * @author Zack
 * @since 2020-09-04
 */
@Slf4j
@JobInfo(jobName = "zyBankRepayReconJob")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ZyBankRepayReconJob extends FundcoreJobExecutor {

    private final ZyBankRepayReconService zyBankRepayReconService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        zyBankRepayReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYBANK.name());
        return externalData;
    }
}
