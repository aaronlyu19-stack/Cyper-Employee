package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineProcessExt;
import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveProcessQueryBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.service.repayreserve.HandleOfflineReserveRepayProcessService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineReserveQueryService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Slf4j
@JobInfo(jobName = "handleOfflineReserveRepayProcessJob")
public class HandleOfflineReserveRepayProcessJob extends BaseJob<OfflineRepayReserveProcess> {

    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;

    @Autowired
    private HandleOfflineReserveRepayProcessService handleOfflineReserveRepayProcessService;


    @Override
    protected List<OfflineRepayReserveProcess> queryNeedHandleData(Integer shardingTotal,
                                                                   Integer shardingItem,
                                                                   int limit) {
        // 查询匹配成功状态的流程信息
        OfflineReserveProcessQueryBo queryBo = OfflineReserveProcessQueryBo.builder()
                .reserveStatus(ReserveStatusEnum.MATCH.name())
                .shardingTotal(shardingTotal)
                .shardingItem(shardingItem)
                // 昨天凌晨0点
                .startTime(DateUtil.getYesterdayZero())
                .endTime(DateUtil.getEndOfToday())
                .limit(limit)
                .build();
        return offlineReserveQueryService.queryNeedHandleData(queryBo);
    }

    @Override
    protected String distributedLockKey(OfflineRepayReserveProcess bo) {
        return "AO:OR:handleOfflineReserveRepayProcessJob:" + bo.getReserveNo();
    }

    @Override
    public void process(OfflineRepayReserveProcess bo) {
        OfflineProcessExt offlineProcessExt = HandleOfflineReserveRepayProcessService.getOfflineProcessExt(bo.getExtend());
        Boolean newMatchChargeUpLogSwitch = Optional.ofNullable(offlineProcessExt).map(OfflineProcessExt::isNewMatchChargeUpLogSwitch).orElse(false);
        handleOfflineReserveRepayProcessService.offlineReserveRunBizFlow(bo, newMatchChargeUpLogSwitch);
    }
}
