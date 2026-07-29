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
import cn.caijiajia.fundcore.service.bizflow.BizFlowService;
import cn.caijiajia.fundcore.service.fundcore.preCredit.PreCreditService;
import cn.caijiajia.fundcore.service.fundcore.preCredit.PreCreditServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CREDIT_APPLY_NO;

/**
 * 授信申请process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 17:09
 * @Version 1.0
 **/
@Slf4j
@Component
public class HtPortraitApplyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private PreCreditServiceFactory preCreditServiceFactory;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BizFlowService bizFlowService;

    /**
     * 授信申请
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
        // 获取序列号并保存到数据库中
        String creditApplyNo = sequenceUtil.getSeqNo(bankSupport, BizSupportEnum.CREDIT_PORTRAIT);

        lendTransBo.setBizSupport(BizSupportEnum.CREDIT_PORTRAIT);

        lendTransBo.getDataJson().put(CREDIT_APPLY_NO, creditApplyNo);

        PreCreditService creditApplyService = preCreditServiceFactory.getService(bankSupport);

        LprApplyResult result;
        try {
            CreditApplyInfoBo creditApplyInfo = CreditApplyInfoBo.builder()
                    .uid(uid).bank(bankSupport).applyNo(creditApplyNo)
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
            context.addFact(DecisionInputConstant.FACT_CONTRACT_TO_UPLOAD, StatusEnum.SUCCESS);
            String bsKey = "fundcore_ImageAndFileRePush";
            String bizSerial = creditApplyNo;
            bizFlowFactory.runBizFlow(bankSupport, bsKey, bizSerial, Maps.newHashMap(), lendTransBo);
        } catch (
                CjjClientException ex) {
            log.warn(String.format("用户%s的华通人行%s异常", uid, ex));
        } catch (
                Exception e) {
            log.warn(String.format("用户%s的华通人行%s异常", uid, e));
            // 设置输入项，走查询路线确认结果
            context.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.PROCESS);
        }
        return ProcessResult.builder().
                processExecStatus(BizFlowStatus.SUCCESS).
                build();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
