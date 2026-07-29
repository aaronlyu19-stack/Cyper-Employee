package cn.caijiajia.accountingoperation.job.adjust;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderLockEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.adjust.AutoAdjustStatusEnum;
import cn.caijiajia.accountingoperation.constant.log.AoLogMonitorEnum;
import cn.caijiajia.accountingoperation.domain.AccountAdjustAutoPlan;
import cn.caijiajia.accountingoperation.job.repayreverse.BaseJob;
import cn.caijiajia.accountingoperation.log.LogMonitorUtils;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustTransLogRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.accountingoperation.service.adjust.AccountAdjustAutoPlanService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 账务调整-系统自动调增job
 * @author: xiajiyun
 */
@Slf4j
@JobInfo(jobName = "adjustAutoUpJob")
public class AdjustAutoUpJob extends BaseJob<AccountAdjustAutoPlan> {

    @Autowired
    private AccountAdjustAutoPlanService accountAdjustAutoPlanService;
    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;
    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;

    /**
     * 查询需要处理的数据
     *
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param limit         条数
     * @return
     */
    @Override
    public List<AccountAdjustAutoPlan> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit) {
        return accountAdjustAutoPlanService.selectHandleStatus(limit);
    }

    @Override
    protected String distributedLockKey(AccountAdjustAutoPlan bo) {
        return "AO:OR:adjustAutoUpJob:" + bo.getWorkOrderNo();
    }

    /**
     * 处理
     *
     * @param bo
     */
    @Override
    public void process(AccountAdjustAutoPlan bo) {
        log.info("处理账务调整-系统自动调增job, workOrderNo = {}", bo.getWorkOrderNo());
        try {
            accountAdjustAutoPlanService.processSelectHandleStatus(bo);
        } catch (Exception e) {
            log.warn("workOrderNo = {}, 自动调增工单号 = {}, 自动调增失败：", bo.getWorkOrderNo(), bo.getAutoWorkOrderNo(),e);
            LogMonitorUtils.logMonitor(AoLogMonitorEnum.ACCOUNT_ADJUST_AUTO_PLAN);
            // 更新account_adjust_auto_plan状态
            accountAdjustAutoPlanService.updateAccountAdjustAutoPlanStatus(bo.getId(),
                    null,
                    AutoAdjustStatusEnum.FAIL,
                    null,
                    StringUtils.left(e.getMessage(), 255));
            // 更新account_adjust_work_order表状态
            accountAdjustWorkOrderRepository.updatetAccountAdjustWorkOrderStatus(bo.getAutoWorkOrderNo(), WorkOrderStatusEnum.EXCEPTION);
            // 更新 account_adjust_trans_log 表状态
            accountAdjustTransLogRepository.updateAccountAdjustTransLogStatus(bo.getAutoWorkOrderNo(), WorkOrderLockEnum.FAIL);
        }
    }
}
