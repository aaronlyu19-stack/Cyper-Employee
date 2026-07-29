package cn.sunline.cls.own.batch.loanarch.impl;

import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.LoanArchData;
import cn.sunline.cls.own.batch.loanarch.ClsArchProcessService;
import cn.sunline.cls.own.batch.loanarch.ClsLoanArchDataService;
import cn.sunline.cls.own.batch.loanarch.ClsLoanArchService;
import cn.sunline.cls.own.batch.loanarch.bo.ClsTermArchExternalData;
import cn.sunline.cls.own.batch.loanarch.bo.ClsTermArchRevertExternalData;
import cn.sunline.cls.own.batch.utils.SchedulerUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;

/**
 * <pre>
 * ob执行结清订单分期计划归档
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/29
 */
@Service
public class ClsArchProcessServiceImpl implements ClsArchProcessService {

    public Logger log = LoggerFactory.getLogger(getClass());

    public static final int MAX_WAIT_TASK_COUNT = 500;

    @Autowired
    private ClsLoanArchDataService clsLoanArchDataService;
    @Autowired
    private ClsLoanArchService clsLoanArchService;
    @Autowired
    private LoanCoreAppConfig loanCoreJobAppConfig;

    @Override
    public void processArchLoan(ClsTermArchExternalData clsTermArchExternalData) throws InterruptedException {
        if (Boolean.FALSE.equals(loanCoreJobAppConfig.getTermArchConfig().getLoanArchSwitch())) {
            return;
        }
        String batNo = fetchBatNo();
        SchedulerExt scheduler = getSchedulerExt(clsTermArchExternalData.getnThread());
        try {
            List<LoanArchData> loanArchDataList = clsLoanArchDataService.queryArchLoanData(batNo, clsTermArchExternalData.getLimit(),
                    clsTermArchExternalData.getShardingTotal(), clsTermArchExternalData.getShardingItem());
            this.arch(scheduler, loanArchDataList, clsLoanArchService::archLoan);
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    @Override
    public void processArchTerm(ClsTermArchExternalData clsTermArchExternalData) throws InterruptedException {
        if (Boolean.FALSE.equals(loanCoreJobAppConfig.getTermArchConfig().getTermArchSwitch())) {
            return;
        }
        String batNo = fetchBatNo();
        SchedulerExt scheduler = getSchedulerExt(clsTermArchExternalData.getnThread());
        try {
            List<LoanArchData> loanArchDataList = clsLoanArchDataService.queryArchTermData(batNo, clsTermArchExternalData.getLimit(),
                    clsTermArchExternalData.getShardingTotal(), clsTermArchExternalData.getShardingItem());
            this.arch(scheduler, loanArchDataList, clsLoanArchService::archTerm);
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    @Override
    public void processArchTermRevert(ClsTermArchRevertExternalData clsTermArchRevertExternalData) throws InterruptedException {
        List<String> billNos = clsTermArchRevertExternalData.getBillNos();
        if (CollectionUtils.isEmpty(billNos)) {
            log.warn("ClsTermArchRevert error by empty billNos");
            return;
        }
        SchedulerExt scheduler = getSchedulerExt(clsTermArchRevertExternalData.getnThread());
        try {
            List<ClsLoan> archedClsLoans = clsLoanArchDataService.queryArchedLoanData(billNos);
            if (CollectionUtils.isNotEmpty(archedClsLoans)) {
                for (ClsLoan archedClsLoan : archedClsLoans) {
                    SchedulerUtils.scheduler(scheduler, archedClsLoan, clsLoanArchService::archTermRevert);
                }
            }
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    /**
     * 从confplus配置获取批次号
     *
     * @return
     */
    private String fetchBatNo() {
        String batNo = loanCoreJobAppConfig.getTermArchConfig().getBatNo();
        if (StringUtils.isBlank(batNo)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "batNo cant be null");
        }
        return batNo;
    }

    /**
     * 构建异步调度对象
     *
     * @param nThread
     * @return
     */
    private SchedulerExt getSchedulerExt(Integer nThread) {
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, MAX_WAIT_TASK_COUNT);
        }
        return scheduler;
    }


    /**
     * 执行归档方法
     *
     * @param scheduler
     * @param loanArchData
     * @param consumer
     * @throws InterruptedException
     */
    private void arch(SchedulerExt scheduler, List<LoanArchData> loanArchData, Consumer<LoanArchData> consumer) throws InterruptedException {
        if (CollectionUtils.isNotEmpty(loanArchData)) {
            for (LoanArchData archData : loanArchData) {
                SchedulerUtils.scheduler(scheduler, archData, consumer);
            }
        }
    }
}
