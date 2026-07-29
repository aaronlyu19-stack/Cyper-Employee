package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.strategy.DeductStrategyOutputBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.DeductChannelStrategyRespParser;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.parseFact;

/**
 * @description: 渠道策略出参
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160028V1)
public class RepayApplyBizFlowPH160028V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {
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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160028V1;
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayContext.getBo();
        BaseRepaymentBill repaymentBill=  RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        //指定扣款明细时
        if(CollectionUtils.isNotEmpty(repaymentBill.getDeductDetailInfos())){
            repaymentBill.setDeductChannelStrategyBoList(DeductChannelStrategyRespParser.satetyFetchOfflinePayStrategy(repaymentBill.getDeductDetailInfos()));
            return;
        }
        List<DeductStrategyOutputBo> deductChannelStrategyBoList = resolveDeductChannelStrategyResp(processContext.getFacts(), repaymentBill.getAssetBank(),repaymentBill.getAssetId());
        repaymentBill.setDeductChannelStrategyBoList(deductChannelStrategyBoList);
    }


    private List<DeductStrategyOutputBo> resolveDeductChannelStrategyResp(Map<String, Object> facts, BankEnum assetBank, String assetId) {
        //策略正常输出成功
        if (StringUtils.equals(Constant.ACCEPT, parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT)))) {
            List<DeductStrategyOutputBo> strategyOutputBoList = DeductChannelStrategyRespParser.resolveDeductChannelStrategyResp(facts);
            if(CollectionUtils.isNotEmpty(strategyOutputBoList)){
                return strategyOutputBoList;
            }
        }
        //策略输出拒绝
        if (StringUtils.equals(Constant.REFUSED, parseFact(facts.get(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT)))) {
            return DeductChannelStrategyRespParser.buildDeductStrategyForSystemChannel();
        }
        //策略异常判断是否支持兜底扣款
        if(!fundConfig.checkSupportPayment(assetBank.name(), assetId)){
            return DeductChannelStrategyRespParser.buildDeductStrategyForSystemChannel();
        }
        //策略异常时获取兜底扣渠道及相关信息
        return DeductChannelStrategyRespParser.satetyFetchStrategyResp(facts);
    }




    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }


}
