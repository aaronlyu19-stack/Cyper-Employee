package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderReq;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderResp;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class FundOrderCheckProcess extends AutoNameProcess<LendTransBo> {

    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        FundLendOrderReq fundLendOrderReq = lendTransBo.getLendProcess().getFundLendOrderReq();
        FundLendOrderResp fundLendOrderResp = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.QUERY_FUND_LEND_ORDER,
                JSONObject.toJSONString(fundLendOrderReq), FundLendOrderResp.class);
        if (fundLendOrderResp == null || StatusEnum.PROCESS.equals(fundLendOrderResp.getStatus())) {
            return createPausedProcessResult("查询资金方订单失败，稍后重试");
        }
        lendTransBo.getLendProcess().setLoanNo(fundLendOrderResp.getFundOrderNo());
        lendTransBo.getLendProcess().setFundLendOrderResp(fundLendOrderResp);
        // 根据资金方返回的订单状态走对应的process
        processContext.addFact(DecisionInputConstant.FACT_FUND_CREATE_ORDER_STATUS, fundLendOrderResp.getStatus());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
