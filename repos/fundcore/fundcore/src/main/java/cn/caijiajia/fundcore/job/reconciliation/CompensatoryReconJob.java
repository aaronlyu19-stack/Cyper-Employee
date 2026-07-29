package cn.caijiajia.fundcore.job.reconciliation;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CompensatoryReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 代偿对账
 *
 * @author wangyue
 */
public abstract class CompensatoryReconJob extends FundcoreJobExecutor {

    @Resource
    private CompensatoryReconService compensatoryReconService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        compensatoryReconService.begin(date, ReconciliationConstant.TYPE_COMPENSATORY);
    }

}
