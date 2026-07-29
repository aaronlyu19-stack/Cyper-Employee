package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;


/**
 * @author huchen
 */
@Slf4j
@Service
public class FundStandardOutRepayListQueryProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {

        RepayResult result = repayListTransBo.getRepayResult();
        if ( result == null && StringUtils.isNotBlank(redisSerivce.get(repayListTransBo.getRepayPausedRedisKey()))) {
            //减轻资方系统压力，给他们一点反应时间，先等待
            return createPausedProcessResult("Please wait a moment and repay check again");
        }
        try {
            String param = JSON.toJSONString(repayListTransBo);
            result = fundGatewayAdaptor.sendMsg(repayListTransBo.getBank(), TransCodeEnum.REPAY_FUND_QUERY, param, RepayResult.class);
            if (Objects.equals(result.getStatus(), StatusEnum.NOT_EXIST)) {
                handleNotExists(processContext, repayListTransBo, result);
            }
            // 根据结果设置fact
            if (!Objects.equals(result.getStatus(), StatusEnum.SUCCESS)
                    && !Objects.equals(result.getStatus(), StatusEnum.FAIL)) {
                return createPausedProcessResult("No repayment result was found");
            }
            repayListTransBo.setRepayResult(result);
            Optional.of(result).map(RepayResult::getRepayAmount).map(Long::intValue).ifPresent(repayListTransBo::setAmount);
            Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> repayListTransBo.getRepayResult().setRetMsg(retMsg));
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, result.getStatus());
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款结果查询异常,bizSerial={}", repayListTransBo.getBizSerial(), e);
            return createPausedProcessResult("Failed to check repayment result");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


    private void handleNotExists(ProcessContext<RepayListTransBo> processContext,
                                 RepayListTransBo repayListTransBo,
                                 RepayResult result) {
        RepayResult repayResult = repayListTransBo.getRepayResult() != null ? repayListTransBo.getRepayResult() : new RepayResult();
        String repayRetCode = repayResult.getRetCode();
        String repayRetMsg = repayResult.getRetMsg();
        // 为了记录支用时返回的错误信息
        result.setRetCode(Strings.isNullOrEmpty(repayRetCode) ? result.getRetCode() : repayRetCode);
        result.setRetMsg(Strings.isNullOrEmpty(repayRetMsg) ? result.getRetMsg() : repayRetMsg);

        final boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(repayListTransBo.getBizSerial(), getName(), processContext.getFacts(), null);

        if (isOverTimeLimit) {
            log.info("用户还款订单多次查询仍未查询到，设置为失败,bizSerial={}", repayListTransBo.getBizSerial());
            result.setStatus(StatusEnum.FAIL);
        }
    }
}
