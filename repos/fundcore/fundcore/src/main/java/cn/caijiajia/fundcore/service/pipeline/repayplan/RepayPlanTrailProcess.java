package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.LendTrialBo;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.lend.FundLendOrderReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 还款计划试算
 */
@Slf4j
@Component
public class RepayPlanTrailProcess extends AutoNameProcess<LendTransBo> {

    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private Configs configs;

    /**
     * 实际业务处理逻辑
     *
     * @param processContext 上下文
     * @param lendTransBo    原始业务流程请求参数
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            String openId = creditInfoService.obtainFundOpenId(lendTransBo.getCreditInfoCondition());
            LendTrialBo lendTrialBo = LendTrialBo.builder()
                    .bankAccountNo(openId)
                    .loanAmount(lendTransBo.getLendForm().getAmount())
                    .stageNo(lendTransBo.getLendForm().getTotalStage())
                    .channel(configs.getChannel().get(lendTransBo.getBank()))
                    .assetId(lendTransBo.getLendForm().getAssetId())
                    .uid(lendTransBo.getUid()).trialDate(new Date()).build();
            LendTrialResult lendTrialResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.LEND_TRIAL, JSON.toJSONString(lendTrialBo), LendTrialResult.class);

            if (lendTrialResult == null || !StatusEnum.SUCCESS.equals(lendTrialResult.getStatus())) {
                log.warn("资金方还款计划试算接口失败,稍后重新试算");
                return createPausedProcessResult(ErrorResponse.LEND_TRIAL_FAIL_MSG);
            }
            FundLendOrderReq fundLendOrderReq = new FundLendOrderReq().setLendTrialResult(lendTrialResult);
            lendTransBo.getLendProcess().setFundLendOrderReq(fundLendOrderReq);
            return createSuccessProcessResult();
        } catch (Exception ex) {
            log.warn("创建借钱订单时发生异常", ex);
        }
        return createPausedProcessResult("创建借钱订单时发生异常，暂停执行");
    }

    /**
     * process名称
     */
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
