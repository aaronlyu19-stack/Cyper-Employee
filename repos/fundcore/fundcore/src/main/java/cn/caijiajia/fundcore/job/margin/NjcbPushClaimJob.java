package cn.caijiajia.fundcore.job.margin;

import cn.caijiajia.fundcore.dockingmigration.service.NjcbGrayChecker;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.MarginService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 用于南京推送回购数据
 *
 * Created by huangshimin on 2022-07-14.
 */
@Slf4j
@JobInfo
public class NjcbPushClaimJob extends FundcoreJobExecutor {

    @Autowired
    private MarginService marginService;
    @Autowired
    private NjcbGrayChecker njcbGrayChecker;

    @Override
    protected void executeInternal(String externalData) {
        Date startDt;
        if (Strings.isNotEmpty(externalData)) {
            startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
        } else {
            startDt = DateTime.now().withTimeAtStartOfDay().toDate();
        }
        if (!njcbGrayChecker.checkGrayIncomeNotify()) {
            log.info("未开启迁移docking,不符合灰度规则");
            return;
        }
        log.info("开启迁移docking,符合灰度规则");
        marginService.doBuyBack(startDt, BankEnum.NJCB.name());
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NJCB.name());
        return externalData;
    }
}
