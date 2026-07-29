package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 还款申请处理
 *
 * @author liuchenglong
 * @date 2021/12/29 下午5:00
 */
@Slf4j
@Service
public class FundStandardOutRepayApplyProcess extends AbstractStandardFundFlowControlProcess<RepayTransBo> {

    @Autowired
    private IRepayService repayService;

    @Autowired
    private RedisSerivce redisSerivce;


    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.REPAY, FundTransFLowStatusEnum.START);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<RepayTransBo> processContext, RepayTransBo context) {
        FundTransFlowContext fundTransFlowContext = super.buildBeforeContext(processContext, context);
        fundTransFlowContext.setBizNo(context.getRepayApplyNo());
        return fundTransFlowContext;
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult repayResult = null;
        try {
            String pausedKey = redisSerivce.setBizFlowPausedTime(repayTransBo.getRepayPausedRedisKey(), repayTransBo.getBank(), processContext.getBizSerial(), BizSupportEnum.REPAY.name());
            repayTransBo.setRepayPausedRedisKey(pausedKey);
            repayResult = repayService.repayApply(repayTransBo);

            // 判断当前是否需要验码，如果需要，则存入验码hold单缓存
            if (BooleanUtils.isTrue(repayTransBo.isVcodePostpositionAsset()) && BooleanUtils.isTrue(repayResult.getNeedVerifyVcode())) {
                redisSerivce.setVcodeRepayHoldKey(processContext.getBizSerial(),repayTransBo.getBank());
                processContext.getFacts().put("needVerifyVcode", true);
                repayResult.setVcodeMobile(repayTransBo.getRepayCardMobile());
            }
            repayTransBo.setRepayResult(repayResult);
            Optional.ofNullable(repayResult.getFee()).ifPresent(repayTransBo::setRepayApplyAmount);
            Optional.ofNullable(repayResult.getRepayExts()).ifPresent(v -> repayTransBo.getDataJson().put("repayExts", v));
        } catch (Exception e) {
            log.warn("还款申请，还款异常,bizSerial={}", repayTransBo.getBizSerial(), e);
        }

        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult != null ? repayResult.getStatus() : StatusEnum.PROCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
