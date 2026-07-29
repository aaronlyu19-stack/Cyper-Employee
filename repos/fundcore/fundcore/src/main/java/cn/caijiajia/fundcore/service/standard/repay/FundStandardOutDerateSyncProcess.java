package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.bo.repay.RepayDerateInfo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_DERATE_SYNC_RESULT;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_NEED_DERATE_SYNC_QUERY;
import static cn.caijiajia.fundcore.enums.StatusEnum.SUCCESS;

/**
 * 信息同步
 * 这里不一定是减免信息同步，也可以是支付信息同步，可通用化
 * @author liuchenglong
 * @date 2023/07/28/15:29
 */
@Slf4j
@Service
public class FundStandardOutDerateSyncProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CommonRepayService commonRepayService;
    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            if (repayTransBo.isDerateSuccess()) {
                log.info("已经通知成功后，不再继续调用->bizSerial:{}", repayTransBo.getBizSerial());
                // 已经减免成功后，不再继续调用
                return createSuccessProcessResult();
            }
            String bank = repayTransBo.getBank();

            if (!meetDegrate(repayTransBo)) {
                log.info("不满足减免通知条件，不推送->bizSerial:{}", repayTransBo.getBizSerial());
                // 不满足减免条件，不推送
                return createSuccessProcessResult();
            }

            repayTransBo.getDataJson().put("derateSyncApplyNo", sequenceUtil.getSeqNo(bank, BizSupportEnum.REPAY));
            CommonResult commonResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.DERATE_SYNC,
                    JSON.toJSONString(repayTransBo), CommonResult.class);

            if (commonResult != null && Objects.equals(SUCCESS, commonResult.getStatus())) {
                // 减免信息同步，通常情况不需要结果查询；个性资方需要结果查询时，可通过该方法设置业务流fact
                setQueryFacts(processContext, repayTransBo, commonResult);
                return createSuccessProcessResult();
            }

            return createPausedProcessResult("减免信息同步未成功，等待重试");
        } catch (Exception e) {
            log.warn("减免信息同步异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("减免信息同步异常");
        }
    }

    private boolean meetDegrate(RepayTransBo repayTransBo) {
        commonRepayService.putStagePlansIfAbsent(repayTransBo);
        Map<String, Integer> resultMap = repayTransBo.getResultMap();
        if (MapUtils.isNotEmpty(resultMap)
                && resultMap.containsKey(RepayCheckEnum.SETTLE_ADVANCE.name())
                && Objects.equals(resultMap.get(RepayCheckEnum.SETTLE_ADVANCE.name()), 1)) {
            // 提前结清，默认不推减免
            return false;
        }

        Map<Integer, StagePlan> localStagePlanMap = repayTransBo.getStagePlans().stream()
                .collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));
        List<RepayDerateInfo> repayDerateInfoList = new ArrayList<>();
        repayTransBo.getRepayReq().getStagePlans().forEach(reqStagePlan ->
                Optional.ofNullable(buildRepayDerateInfo(reqStagePlan, localStagePlanMap))
                        .ifPresent(repayDerateInfoList::add));

        if (CollectionUtils.isNotEmpty(repayDerateInfoList)) {
            repayTransBo.getDataJson().put("repayDerateInfoList", repayDerateInfoList);
            return true;
        }
        return false;
    }

    private RepayDerateInfo buildRepayDerateInfo(RepayReq.StagePlanBo reqStagePlan,
                                                 Map<Integer, StagePlan> localStagePlanMap) {
        if (reqStagePlan.getInterestFree() != null && reqStagePlan.getInterestFree() > 0) {
            RepayDerateInfo repayDerateInfo = RepayDerateInfo.builder()
                    .stageOrderNo(reqStagePlan.getStageOrderNo())
                    .stageNo(reqStagePlan.getStage())
                    .currentRepayPrincipal(reqStagePlan.getPrincipal())
                    .currentRepayInterest(reqStagePlan.getFee())
                    .reducedInterest(reqStagePlan.getInterestFree())
                    .build();
            StagePlan localStage = localStagePlanMap.get(reqStagePlan.getStage());
            if (localStage != null) {
                repayDerateInfo.setOriginalPrincipal(localStage.getPrincipal());
                repayDerateInfo.setOriginalInterest(localStage.getInterest());
            }
            return repayDerateInfo;
        }
        return null;
    }


    private void setQueryFacts(ProcessContext<RepayTransBo> processContext,
                               RepayTransBo repayTransBo,
                               CommonResult commonResult) {
        JSONObject result = (JSONObject) Optional.ofNullable(commonResult)
                .map(CommonResult::getResult)
                .orElse(null);
        if (result == null) {
            return;
        }
        Boolean needQuery = result.getBoolean("needQuery");
        if (Objects.equals(needQuery, Boolean.TRUE)) {
            processContext.addFact(FACT_NEED_DERATE_SYNC_QUERY, YesNoEnum.YES);
        } else {
            // 减免调用成功
            repayTransBo.setDerateSuccess(true);
            processContext.addFact(FACT_DERATE_SYNC_RESULT, SUCCESS);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
