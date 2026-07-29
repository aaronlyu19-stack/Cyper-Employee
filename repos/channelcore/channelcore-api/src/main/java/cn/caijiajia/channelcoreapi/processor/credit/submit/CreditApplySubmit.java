package cn.caijiajia.channelcoreapi.processor.credit.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyExtendFacts;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 进件提交
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplySubmit extends BaseAsyncCreditApplyProcess {

    /**
     * 进件提交资料审核不通过
     */
    private static final String CREDIT_DATA_NOT_PASS = "E_C_3";

    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private RiskAccountService riskAccountService;

    /**
     * 1.进件提交AC
     * 2.渠道归因上传
     *
     * @param processContext     业务流上下文
     * @param creditApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 进件业务对象检查
        super.loadCheck(creditApplyContext);
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        // 增加是否重复进件扩展字段-特征依赖
        final RiskAccountLimitBO riskAccountLimitBO = riskAccountService.queryRiskAccountLimit(creditApplyBO.getChannel(), creditApplyBO.getUid());
        if (riskAccountLimitBO != null && AccountStatus.INACTIVE.equals(riskAccountLimitBO.getAccountStatus())) {
            final CreditApplyExtendFacts creditApplyExtendFacts = Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts()).orElse(new CreditApplyExtendFacts());
            creditApplyExtendFacts.setApplyIsRepeatRiskMark("1");
            creditApplyBO.setCreditApplyExtendFacts(creditApplyExtendFacts);
            creditApplyService.updateApplyRecord(creditApplyBO);
        }
        // 进件提交AC
        final CreditApplySubmitBO creditApplySubmitBO = creditApplyService.channelApply(creditApplyBO);
        creditApplyContext.setCreditApplyBO(creditApplyBO);
        this.setCreditApplyResult(creditApplyBO, creditApplySubmitBO);
        // 更新进件记录-进件提交处理中
        creditApplyService.updateApplyRecord(creditApplyBO);
        // 渠道归因上传
        creditApplyService.applyCompleteUpload(creditApplyBO);

        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult idempotent(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        final CreditApplyRecord creditApplyRecord = creditQueryService.findApplyRecord(creditApplyContext.getChannel(), creditApplyContext.getApplySerial());
        if (creditApplyRecord != null && creditApplyRecord.getCreditStatus().getOrder() >= CreditApplyStatus.SUBMIT_SUCCESS.getOrder()) {
            return createSuccessProcessResult();
        }
        return null;
    }

    /**
     * 转换进件出参
     *
     * @param creditApplyBO       进件入参
     * @param creditApplySubmitBO 进件提交出参
     */
    private void setCreditApplyResult(CreditApplyBO creditApplyBO, CreditApplySubmitBO creditApplySubmitBO) {
        // 进件提交失败
        if (creditApplySubmitBO == null || !Indicator.isTrue(creditApplySubmitBO.getSuccess())) {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.DENIED);
            if (creditApplySubmitBO != null && CREDIT_DATA_NOT_PASS.equals(creditApplySubmitBO.getErrorCode())) {
                creditApplyBO.setCode(ResponseEnum.CREDIT_DATA_NOT_PASS);
                creditApplyBO.setMsg(StringUtils.defaultIfBlank(creditApplySubmitBO.getReturnMessage(), ResponseEnum.CREDIT_DATA_NOT_PASS.getMsg()));
            } else {
                creditApplyBO.setCode(ResponseEnum.CREDIT_APPLY_SUBMIT_ERROR);
                creditApplyBO.setMsg(Optional.ofNullable(creditApplySubmitBO).map(CreditApplySubmitBO::getReturnMessage).orElse(ResponseEnum.CREDIT_APPLY_SUBMIT_ERROR.getMsg()));
            }
        } else {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_SUCCESS);
            creditApplyBO.setCode(ResponseEnum.SUCCESS);
            creditApplyBO.setMsg(StringUtils.defaultIfBlank(creditApplySubmitBO.getReturnMessage(), CreditApplyStatus.SUBMIT_SUCCESS.getMessage()));
        }
    }


    @Override
    public String getName() {
        return "进件提交";
    }
}
