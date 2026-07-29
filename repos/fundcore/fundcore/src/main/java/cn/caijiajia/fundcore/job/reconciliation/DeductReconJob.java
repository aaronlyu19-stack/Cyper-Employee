package cn.caijiajia.fundcore.job.reconciliation;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.DeductReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 支付对账job
 *
 * @Author wangjingyuan
 * @Date 2019-09-05 10:37
 * @Version 1.0
 **/
public abstract class DeductReconJob extends FundcoreJobExecutor {

    @Autowired
    private DeductReconService deductReconService;

    @Override
    protected void executeInternal(String externalData) {

        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        deductReconService.begin(date, ReconciliationConstant.TYPE_DEDUCT);
    }
}
