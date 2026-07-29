package cn.caijiajia.fundcore.job.margin;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.MarginService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;


/**
 * 标准化推送回购数据
 *
 * @author zengxiaojie
 */
@JobInfo
public class FundStandardPushClaimJob extends FundcoreJobExecutor {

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
        marginService.doBuyBack(startDt, DbKeyThreadlocalStore.getBankThreadLocal());
    }

}
