package cn.caijiajia.channelcoreapi.processor.credit.result;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyExtendFacts;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.user.UserLabelService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 授信进件结果检查
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplyResultCheck extends BaseAsyncCreditApplyProcess {

    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private UserLabelService userLabelService;

    /**
     * 1.检查用户映射是否已存在
     * 2.用户映射不存在调用用户注册接口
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
        final CreditApplyAuditBO applySubmitRecord = creditQueryService.getApplySubmitRecord(creditApplyBO);
        if (applySubmitRecord != null && CreditAuditStatus.approved(applySubmitRecord.getResult())) {
            // 更新授信记录状态
            if (CreditAuditStatus.ACCEPTED.equals(applySubmitRecord.getResult())) {
                // 检查额度
                final RiskAccountLimitBO riskAccountLimitBO = riskAccountService.queryRiskAccountLimit(creditApplyContext.getChannel(), creditApplyBO.getUid());
                final Indicator indicator = riskAccountService.checkActiveLimit(riskAccountLimitBO);
                if (!Indicator.isTrue(indicator)) {
                    creditApplyBO.setCode(ResponseEnum.CREDIT_APPLY_ACCEPT_RISK_ACCOUNT_ERROR);
                    creditApplyBO.setMsg(ResponseEnum.CREDIT_APPLY_ACCEPT_RISK_ACCOUNT_ERROR.getMsg());
                    creditApplyService.updateApplyRecord(creditApplyBO);
                    return createPausedProcessResult(ResponseEnum.CREDIT_APPLY_ACCEPT_RISK_ACCOUNT_ERROR.getMsg());
                }
                creditApplyBO.setCreditApplyStatus(CreditApplyStatus.ACCEPTED);
                creditApplyBO.setMsg(CreditApplyStatus.ACCEPTED.getMessage());
                // 保存授信额度在扩展字段中
                final CreditApplyExtendFacts creditApplyExtendFacts = Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts()).orElse(new CreditApplyExtendFacts());
                creditApplyExtendFacts.setCreditLimit(riskAccountLimitBO.getRiskCreditAcl());
                creditApplyExtendFacts.setRiskAccountExpireDate(riskAccountLimitBO.getExpireDate());
                // 保存业务类型在扩展字段中
                final ApiBusinessTypeEnum businessTypeEnum = userLabelService.getUserLabel(creditApplyBO.getUid(), creditApplyContext.getChannel());
                creditApplyExtendFacts.setBusinessTypeEnum(businessTypeEnum);
                creditApplyBO.setCreditApplyExtendFacts(creditApplyExtendFacts);
            }
            if (CreditAuditStatus.denied(applySubmitRecord.getResult())) {
                creditApplyBO.setCreditApplyStatus(CreditApplyStatus.DENIED);
                // 保存审核状态在扩展字段中
                final CreditApplyExtendFacts creditApplyExtendFacts = Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts()).orElse(new CreditApplyExtendFacts());
                creditApplyExtendFacts.setCreditAuditStatus(Optional.of(applySubmitRecord).map(CreditApplyAuditBO::getResult).orElse(null));
                creditApplyBO.setCreditApplyExtendFacts(creditApplyExtendFacts);
                creditApplyBO.setMsg(StringUtils.defaultIfBlank(applySubmitRecord.getReason(), CreditApplyStatus.DENIED.getMessage()));
            }
            creditApplyBO.setCode(ResponseEnum.SUCCESS);
            creditApplyService.updateApplyRecord(creditApplyBO);
            return createSuccessProcessResult();
        } else {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.AUDITING);
            creditApplyBO.setCode(ResponseEnum.SUCCESS);
            creditApplyBO.setMsg(CreditApplyStatus.AUDITING.getMessage());
            creditApplyService.updateApplyRecord(creditApplyBO);
            return createPausedProcessResult(CreditApplyStatus.AUDITING.getMessage());
        }
    }

    @Override
    protected void handException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        // 更新查询失败
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        creditApplyBO.setCode(ResponseEnum.CREDIT_APPLY_RESULT_QUERY_ERROR);
        creditApplyBO.setMsg(StringUtils.defaultIfBlank(exception.getMessage(), ResponseEnum.CREDIT_APPLY_RESULT_QUERY_ERROR.getMsg()));
        creditApplyService.updateApplyRecord(creditApplyBO);
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        return true;
    }

    @Override
    public String getName() {
        return "授信进件结果查询";
    }
}
