package cn.caijiajia.fundcore.job.reconciliation;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayResultReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 对账
 *
 * @Author wangjingyuan
 * @Date 2019-06-23 14:14
 * @Version 1.0
 **/
public abstract class RepayReconJob extends FundcoreJobExecutor {

    @Autowired
    private RepayResultReconService repayReconService;


    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        repayReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
    }
}
