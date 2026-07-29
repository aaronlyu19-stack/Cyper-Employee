package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.bo.RepayEngineLocalRepayChannelDecisionConfig;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.RepayChannelStrategyRespParser;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.parseFact;

/**
 * 蚁盾决策结果解析
 *
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP065028S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepayPropertyValidator validator;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P065028S3;
    }

    @Override
    public void destroy() {
    }
    @Autowired
    private ConfigFunctions configFunctions;
    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        try {
            dealInitFacts(processContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "蚁盾决策结果解析「P065028S3」异常");
            throw e;
        }
    }

    private void dealInitFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayContext.getBo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        RepayChannelStrategyResp strategyResp = resolveRepayChannelStrategyResp(processContext.getFacts(), repaymentBill.getAssetBank(),repaymentBill.getAssetId());
        repaymentBill.setRepayChannelStrategyResp(strategyResp);
        PayType payType = getPayType(repayApplyBo.getPayToolItemList());
        if (payType == PayType.AO_OFFLINE_PAY || payType == PayType.WECHAT_PAY) {
            return;
        }
    }

    private RepayChannelStrategyResp resolveRepayChannelStrategyResp(Map<String, Object> facts, BankEnum assetBank,String assetId) {
        if (StringUtils.equals("accept", parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT)))) {
            return RepayChannelStrategyRespParser.resolveRepayChannelStrategyResp(facts);
        }
        if(configFunctions.repayChannelNotByBottom(assetBank, assetId)){
            return null;
        }
        return RepayEngineLocalRepayChannelDecisionConfig.satetyFetchDowngradingStrategyResp(configs, RouteConvertUtils.toStr(facts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR)));
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

    private PayType getPayType(List<PayToolItem> payToolItemList) {
        if (payToolItemList.size() != 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payToolItemList));
        }
        return payToolItemList.get(0).getPayType();
    }
}
