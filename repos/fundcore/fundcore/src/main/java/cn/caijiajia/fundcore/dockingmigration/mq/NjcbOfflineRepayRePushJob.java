package cn.caijiajia.fundcore.dockingmigration.mq;

import cn.caijiajia.fundcore.dockingmigration.service.NjcbGrayChecker;
import cn.caijiajia.fundcore.dockingmigration.service.NjcbOfflineRepayService;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * @author  :  MAJC
 * @create  :  2022/11/15
 * @Description: 通用提前还当期hold账处理
 */
@Slf4j
@JobInfo
public class NjcbOfflineRepayRePushJob extends FundcoreJobExecutor {

    @Autowired
    private NjcbOfflineRepayService njcbOfflineRepayService;

    @Autowired
    private NjcbGrayChecker njcbGrayChecker;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate;
        if (StringUtils.isNotBlank(externalData)) {
            parseDate = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            parseDate = DateTime.now().minusDays(1).withTimeAtStartOfDay().toDate();
        }
        if (!njcbGrayChecker.checkGrayIncomeNotify()) {
            log.info("未开启迁移docking,不符合灰度规则");
            return;
        }
        log.info("开启迁移docking,符合灰度规则");
        Optional.ofNullable(parseDate).ifPresent(date -> njcbOfflineRepayService.execute(date));
    }
}
