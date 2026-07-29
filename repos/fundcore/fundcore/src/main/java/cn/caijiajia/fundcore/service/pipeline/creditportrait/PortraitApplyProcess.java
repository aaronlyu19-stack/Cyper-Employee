package cn.caijiajia.fundcore.service.pipeline.creditportrait;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.LprApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.preCredit.PreCreditService;
import cn.caijiajia.fundcore.service.fundcore.preCredit.PreCreditServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.PORTRAIT_APPLY_NO;

/**
 * 人行征信请求process
 *
 *
 **/
@Slf4j
@Component
public class PortraitApplyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private PreCreditServiceFactory preCreditServiceFactory;

    @Autowired
    private RedisSerivce redisSerivce;

    /**
     * 人行授信申请
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 支持的银行卡
        String bankSupport = lendForm.getBank();

        PreCreditService creditApplyService = preCreditServiceFactory.getService(bankSupport);

        LprApplyResult result;
        try {
            String pausedKey = redisSerivce.setBizFlowPausedTime(lendTransBo.getCreditAndLendPausedRedisKey(), lendTransBo.getBank(), context.getBizSerial(), BizSupportEnum.UNITE_RISK_CONTROL.name());
            lendTransBo.setCreditAndLendPausedRedisKey(pausedKey);

            CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                    .uid(uid).bank(bankSupport).applyNo(lendTransBo.getDataJson().getString(PORTRAIT_APPLY_NO))
                    .amount(lendForm.getAmount()).dataJson(lendTransBo.getDataJson())
                    .applyDt(new Date())
                    .build();

            // 授信申请处理，并返回结果
            result = creditApplyService.applyLpr(lendForm, creditApplyInfo);

            // 如果返回结果为空，则设置为处理中状态
            if (result == null) {
                result = LprApplyResult.builder()
                        .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg(String.format(ErrorResponse.RESPONSE_BLANK_MSG, TransCodeEnum.PRE_CREDIT.getBizName()))
                        .build();
            }
            // 将授信结果存储到上下文中
            lendTransBo.getLendProcess().setPortraitResult(result);
            lendTransBo.getLendProcess().setEntrustDt(new Date());
            // 设置输入项，走查询路线
            context.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS,
                    result.getStatus() == StatusEnum.SUCCESS ? StatusEnum.SUCCESS : StatusEnum.PROCESS);

            //人行征信请求接口PAUSED，直到请求成功。如果需要像借款申请接口一样直接成功，请在fundgw脚本直接设置SUCCESS
            // 和资方确认是否可多次调用，是否幂等
            return ProcessResult.builder().
                    processExecStatus(result.getStatus() == StatusEnum.SUCCESS ? BizFlowStatus.SUCCESS : BizFlowStatus.PAUSED).
                    build();
        } catch (CjjClientException ex) {
            log.warn(String.format("用户%s的人行%s异常", uid, ex));
            context.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult(String.format("用户%s的人行%s异常", uid, ex.getMessage()));
        } catch (Exception e) {
            log.warn(String.format("用户%s的人行%s异常", uid, e));
            // 设置输入项，走查询路线确认结果
            context.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult(String.format("用户%s的人行%s异常", uid, e.getMessage()));
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
