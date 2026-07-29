package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.fundcore.sync.plan.SyncPlanToLocalFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.math.RandomUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * @author huchen
 * description 创建异步业务流同步资方还款计划
 */
@Slf4j
@Service
public class FundStandardRepayListSyncPlanProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private FundLimitRateService fundLimitRateService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SyncPlanToLocalFactory syncPlanToLocalFactory;

    @Autowired
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        List<RepayTransBo> repayTransBoList = repayListTransBo.getRepayTransBoList();
        int failedCount = 0;
        try {
            for (RepayTransBo repayTransBo : repayTransBoList) {
                Map<String, Integer> resultMap = repayTransBo.getResultMap();
                String repayAdvance = RepayCheckEnum.REPAY_ADVANCE.toString();
                TransLog transLog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
                NotifyResultBo repayResult = JSON.parseObject(transLog.getRespInfo(), NotifyResultBo.class);
                if (resultMap.containsKey(repayAdvance) && resultMap.get(repayAdvance) == 1) {
                    // 是否已经同步
                    if (CollectionUtils.isNotEmpty(repayResult.getRepayPlanList())) {
                        continue;
                    }
                    // 限流查询资方还款计划
                    while (fundLimitRateService.ifLimit(repayListTransBo.getBank(), BizSupportEnum.REPAY_PLAN)) {
                        Thread.sleep(RandomUtils.nextInt(9) * 100L);
                    }
                    RepayPlanStoreResult result = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_PLAN_QUERY,
                            JSON.toJSONString(repayTransBo), RepayPlanStoreResult.class);
                    // 未获取到还款计划 待后续重试
                    if (result == null || StatusEnum.SUCCESS != result.getStatus()
                            || CollectionUtils.isEmpty(result.getPlans())) {
                        failedCount++;
                        continue;
                    }
                    List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                    syncPlanToLocalFactory.sysStagePlan(plans, repayTransBo);
                    repayResult.setRepayPlanList(plans);
                } else {
                    repayResult.setType(IncomeNotifyDetailResp.IncomeStatus.IGNORE.name());
                }
                transLog.setRespInfo(JSON.toJSONString(repayResult));
                transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
            }
            if (failedCount != 0) {
                return createPausedProcessResult("同步还款计划未全部成功，待重试！");
            }
        } catch (Exception e) {
            log.warn("同步资方还款计划异常!-{}", e.getMessage());
            return createPausedProcessResult("同步资方还款计划异常，待重试！");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}