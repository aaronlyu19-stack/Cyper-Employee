package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author huchen
 */
@Slf4j
@Service
public class FundStandardOutRepayListApplyProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        RepayResult repayResult = null;
        try {
            String pausedKey = redisSerivce.setBizFlowPausedTime(repayListTransBo.getRepayPausedRedisKey(), repayListTransBo.getBank(), processContext.getBizSerial(), BizSupportEnum.REPAY.name());
            repayListTransBo.setRepayPausedRedisKey(pausedKey);

            // todo 有条件再多做点校验
            String param = JSON.toJSONString(repayListTransBo);
            repayResult = fundGatewayAdaptor.sendMsg(repayListTransBo.getBank(), TransCodeEnum.REPAY_FUND_APPLY, param, RepayResult.class);
            repayListTransBo.setRepayResult(repayResult);
        } catch (Exception e) {
            log.warn("还款申请，还款异常,bizSerial={}", repayListTransBo.getBizSerial(), e);
        }
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult != null ? repayResult.getStatus() : StatusEnum.PROCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
