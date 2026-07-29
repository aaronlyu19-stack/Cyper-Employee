package cn.caijiajia.fundcore.job.buyback.xwbank;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xwbank.XwbankBuyBackFileParseService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 新网银行回购文件转换job
 */
@Slf4j
@Service
@JobInfo(jobName = "xwbankBuyBackFileParseJob")
public class XwbankBuyBackFileParseJob extends FundcoreJobExecutor {
    @Autowired
    private XwbankBuyBackFileParseService xwbankBuyBackFileParseService;

    @Override
    public void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYY_MM_DD);
        } else {
            date = DateTime.now().plusDays(-1).toDate();
        }
        xwbankBuyBackFileParseService.begin(date, ReconciliationConstant.TYPE_COMPENSATORY);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData 执行时间
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XWBANK.name());
        return externalData;
    }
}