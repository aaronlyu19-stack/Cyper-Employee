package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.base;

import cn.caijiajia.applycenter.common.bo.FundLoaningAuditBo;
import cn.caijiajia.applycenter.common.bo.LastLendApplyInfoBo;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.constant.IParamValueWithApplyCreditContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.util.NumberArithmeticUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;


/**
 * @author handian
 * @Date 2022/4/6 10:40
 * @Description:
 */
@Slf4j
public abstract class BfLendApplyCreditAuditSubmitCommonModule extends AbstractLendApplyCommitBizFlowService implements IParamValueWithApplyCreditContext {

    @Autowired
    protected LoanMapService loanMapService;
    @Autowired
    private ApplycenterFeignClient applycenterFeignClient;
    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        if (!BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY).orElse(Boolean.FALSE)) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY, Boolean.TRUE);
            return createPausedProcessResult("授信审核异步处理");
        }
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        loanMapHandle(input.getUid(), input.getBizSerial());
        applycenterFeignClient.loaningFundAudit(buildFundLoaningAuditBo(lendApplyBo, input, processContext));
        facadeLendApplySpecialRepository.updateLendDataForCrediting(input, lendApplyBo, lendApplyBo.getLendResultReason(), LendTypeCode.isLightPreLoan(input.getLendType()), processContext);
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY);
        // 创建授信提交时间
        lendApplyBo.setCreditAuditSubmitTime(new Date());
        return createSuccessProcessResult();
    }

    private FundLoaningAuditBo buildFundLoaningAuditBo(LendApplyBo lendApplyBo, LendApplyCommitInput input, ProcessContext<LendApplyCommitContext> processContext) {
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = lendApplyBo.fetchBankRoute().getBankInfo();
        FundLoaningAuditBo.FundBo fundBo = new FundLoaningAuditBo.FundBo();
        fundBo.setFundCode(bankInfo.getBank());
        fundBo.setFundAssetId(bankInfo.getAssetId());
        FundLoaningAuditBo fundLoaningAuditBo = FundLoaningAuditBo.builder()
                .uid(input.getUid())
                .reqSerialNo(input.getBizSerial())
                //借款的 loanlifetoken
                .lawId(input.getBizSerial())
                .fsFlag("LIGHT_TAG")
                .scene(buildScene(bankInfo))
                .channel(LendSourceService.transferToAlias(input.getLendSource()))
                .forceBankList(Lists.newArrayList(fundBo))
                .build();

        // 重转轻 - 轻资产轮询需求
        dealH2LPollingScene(lendApplyBo, fundLoaningAuditBo, bankInfo, input);
        return fundLoaningAuditBo;
    }

    /**
     * 根据流程上下文构建场景字符串。
     * 本方法主要用于根据贷款申请的流程上下文信息，确定具体的贷款场景。
     * 特别是对于轻资产贷款申请，需要区分是预借款流程还是正常的贷款流程。
     *
     * @param bankInfo 流程上下文，包含贷款申请的详细信息和状态。
     * @return 返回构建的场景字符串，用于后续的贷款处理逻辑。
     */
    private String buildScene(LendApplyBo.BankRoute.RouteBankInfo bankInfo) {
        String scene = getCreditAuditBo().getScene();
        // 包含轻资产预借款或者正常轻资产轮询
        if ("LOAN_LIGHT".equals(scene)) {
            if (bankInfo.getIsLightPreLoan()) {
                return "LOAN_LIGHT_PRELOAN";
            } else {
                return "LOAN_LIGHT_LEND_FAILED";
            }
        }
        return scene;
    }

    /**
     * 重转轻轮询场景
     *
     * @param lendApplyBo        贷款申请业务对象，包含贷款相关的申请信息，其中需要提取重贷实际年化费率。
     * @param fundLoaningAuditBo 贷款审核业务对象，用于接收并存储最后的贷款申请信息，包括经过处理的重贷实际年化费率。
     */

    private void dealH2LPollingScene(LendApplyBo lendApplyBo, FundLoaningAuditBo fundLoaningAuditBo, LendApplyBo.BankRoute.RouteBankInfo bankInfo, LendApplyCommitInput input) {
        try {
            // 重转轻or轻资产轮询场景替换流水
            if (CollectionUtils.isNotEmpty(lendApplyBo.fetchPollingBanksBos())) {
                fundLoaningAuditBo.setLawId(bankInfo.getBizSerial());
                fundLoaningAuditBo.setReqSerialNo(bankInfo.getBizSerial());
            }
            // 如果重贷实际年化费率为空，则提前返回，不进行后续处理
            if (StringUtils.isEmpty(lendApplyBo.getHeavyActualAnnualFeeRate())) {
                return;
            }
            fundLoaningAuditBo.setLastLendApplyInfoBo(LastLendApplyInfoBo.builder()
                    .lendFeeRate(NumberArithmeticUtils.feeRateByScaleDown(lendApplyBo.getHeavyActualAnnualFeeRate(), 4))
                    .lendAmount(input.getLendAmount())
                    .build());
        } catch (Exception e) {
            log.warn("dealH2LPollingScene error: feeRate-{}", lendApplyBo.getHeavyActualAnnualFeeRate(), e);
        }
    }
}
