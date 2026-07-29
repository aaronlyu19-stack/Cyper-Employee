package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.CommonConstant.NEED_SYN_PLAN_TO_FUND_QUERY;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_NEED_SYN_PLAN_TO_FUND_QUERY;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_SYN_PLAN_TO_FUND_RESULT;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.SYNC_REPAY_PLAN_APPLY_NO;
import static cn.caijiajia.fundcore.enums.BizSupportEnum.REPAY_PLAN;
import static cn.caijiajia.fundcore.enums.StatusEnum.SUCCESS;


/**
 * 同步还款计划给资方
 */
@Slf4j
@Service
public class FundStandardOutSynPlanToFundProcess extends AbstractStandardBizFlowProcess<JSONObject> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<JSONObject> processContext, JSONObject context) {
        String bank = context.getString("bank");
        String orderNo = context.getString(GwParamKeyConstant.STAGE_ORDER);
        String bizSerial = processContext.getBizSerial();
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);

        if (CollectionUtils.isEmpty(stagePlans)) {
            return createPausedProcessResult(orderNo + "还款计划未落库");
        }

        context.putIfAbsent(GwParamKeyConstant.REPAY_PLANS, stagePlans);
        context.put(SYNC_REPAY_PLAN_APPLY_NO, sequenceUtil.getSeqNo(bank, REPAY_PLAN));

        CommonResult commonResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.REPAY_PLAN_SYNC,
                JSON.toJSONString(context), CommonResult.class);
        if (commonResult != null && StatusEnum.SUCCESS == commonResult.getStatus()) {
            // 还款计划推送至资方，通常情况不需要结果查询；个性资方需要结果查询时，可通过该方法设置业务流fact
            setQueryFacts(processContext, commonResult, bank);
            return createSuccessProcessResult();
        }
        return createPausedProcessResult("资方:" + bank + "流水号:" + bizSerial + "还款计划推送资方业务流重试");
    }

    private void setQueryFacts(ProcessContext<JSONObject> processContext, CommonResult commonResult, String bank) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get(NEED_SYN_PLAN_TO_FUND_QUERY))
                .orElse(null);
        if (CollectionUtils.isEmpty(configBankList) || !configBankList.contains(bank)) {
            // 当前资方未配置还款计划推送结果查询
            return;
        }
        JSONObject result = (JSONObject) Optional.ofNullable(commonResult).map(CommonResult::getResult).orElse(null);
        if (result == null) {
            return;
        }
        Boolean needQuery = result.getBoolean("needQuery");
        if (Objects.equals(needQuery, Boolean.TRUE)) {
            processContext.addFact(FACT_NEED_SYN_PLAN_TO_FUND_QUERY, YesNoEnum.YES);
        } else {
            processContext.addFact(FACT_SYN_PLAN_TO_FUND_RESULT, SUCCESS);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
