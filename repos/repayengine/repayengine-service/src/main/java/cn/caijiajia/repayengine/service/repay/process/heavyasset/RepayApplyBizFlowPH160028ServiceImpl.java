package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.configuration.bo.RepayEngineLocalRepayChannelDecisionConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.DeductChannelStrategyRespParser;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.parseFact;
import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.toBoolean;

/**
 * @description: 渠道策略出参
 * @author: wuqingwu
 * @create: 2023/09/06 14:43
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160028)
public class RepayApplyBizFlowPH160028ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private FundConfig fundConfig;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160028;
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        try {
            dealInitFacts(processContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "策略结果解析「PH160028」异常");
            throw e;
        }
    }

    private void dealInitFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayContext.getBo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());

        RepayChannelStrategyResp strategyResp = resolveRepayChannelStrategyResp(processContext.getFacts(), repaymentBill.getAssetBank(),repaymentBill.getAssetId());
        repaymentBill.setRepayChannelStrategyResp(strategyResp);
    }

    private RepayChannelStrategyResp resolveRepayChannelStrategyResp(Map<String, Object> facts, BankEnum assetBank, String assetId) {
        //策略正常输出成功
        if (StringUtils.equals(Constant.ACCEPT, parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT)))) {
            return DeductChannelStrategyRespParser.resolveRepayChannelStrategyResp(facts);
        }
        //策略输出拒绝
        if (StringUtils.equals(Constant.REFUSED, parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT)))) {
            return null;
        }
        //策略异常判断是否支持兜底扣款
        if(!fundConfig.checkSupportPayment(assetBank.name(), assetId)){
            return null;
        }
        //策略异常时获取兜底扣渠道及相关信息
        return RepayEngineLocalRepayChannelDecisionConfig.satetyFetchStrategyResp(configs, getDefaultBizCode(facts));
    }

    private String getDefaultBizCode(Map<String, Object> facts) {
        String payType = parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE));
        boolean packRepay = toBoolean(facts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_PACK_REPAY));
        if(PayType.ALIPAY_SDK.name().equals(payType) && BooleanUtils.isTrue(packRepay)){
            return CommonConst.BIZ_CODE_ALI_PAY_BK;
        }
        String compensator = RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR));
        if(StringUtils.isBlank(compensator)){
            return CommonConst.SHUHE + CommonConst.BIZ_CODE_END_BAR_BK;
        }
        return compensator + CommonConst.BIZ_CODE_END_BAR_BK;
    }
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }


}
