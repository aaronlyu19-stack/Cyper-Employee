package cn.caijiajia.fundcore.service.standard.lend.focusloan;

import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.riskbizcore.RiskBizCoreSystemService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.riskbizcore.common.resp.RiskAuditStatusResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 小贷第二次提审更新状态
 *
 * @author huchen
 * @date 2025/02/26
 */
@Service
@Slf4j
public class FundStandardXDSecondUpdateStatusProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private RiskBizCoreSystemService riskBizCoreSystemService;

    private static final List<StatusEnum> TERMINAL_STATUS = Arrays.asList(StatusEnum.SUCCESS, StatusEnum.FAIL);

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        Map<String, Object> facts = context.getFacts();
        String creditScene = (String) facts.get(DecisionInputConstant.CREDIT_SCENE);
        // 贷中无需授信 或者 调额 直接更新为成功
        if (CreditScene.LOAN_CENTRE.name().equals(creditScene) || CreditScene.ADJUST_LIMIT.name().equals(creditScene)) {
            creditPortraitService.updateCreditPortraitDone(CreditPortraitResult.builder()
                    .status(StatusEnum.SUCCESS)
                    .hbAuditStatus(StatusEnum.SUCCESS.name())
                    .build(), lendTransBo.getBizSerial(), facts);
            return createSuccessProcessResult();
        }
        CreditPortraitResult creditPortraitResult = buildCreditPortraitResult(lendTransBo);
        if (creditPortraitResult != null && TERMINAL_STATUS.contains(creditPortraitResult.getStatus())) {
            creditPortraitService.updateCreditPortraitDone(creditPortraitResult, lendTransBo.getBizSerial(), facts);
            return createSuccessProcessResult();
        }
        return createPausedProcessResult("客户风控审核中，待重试！");

    }

    private CreditPortraitResult buildCreditPortraitResult(LendTransBo lendTransBo) {
        CreditPortraitResult creditPortraitResult = CreditPortraitResult.builder().build();
        List<CreditPortrait> creditPortraits = creditPortraitService.queryCreditPortraitByBizSerialAndBank(lendTransBo.getBizSerial(), lendTransBo.getBank());
        creditPortraits.stream().filter(creditPortrait -> TERMINAL_STATUS.contains(StatusEnum.valueOf(creditPortrait.getStatus())))
                .findFirst().ifPresent(creditPortrait -> {
                    creditPortraitResult.setStatus(StatusEnum.valueOf(creditPortrait.getStatus()));
                    creditPortraitResult.setHbAuditStatus(creditPortrait.getHbAuditStatus());
                });
        if (StringUtils.isNotBlank(creditPortraitResult.getHbAuditStatus())) {
            return creditPortraitResult;
        }
        RiskAuditStatusResp riskAuditStatusResp = riskBizCoreSystemService.getHbCreditAuditStatus(lendTransBo.getUid(), lendTransBo.getBizSerial());
        if (riskAuditStatusResp == null) {
            return null;
        }
        StatusEnum statusEnum = convertStatus(riskAuditStatusResp.getHeavyStatus());
        return CreditPortraitResult.builder()
                .status(statusEnum)
                .hbAuditStatus(statusEnum.name())
                .build();
    }

    private StatusEnum convertStatus(String heavyStatus) {
        if (StringUtils.isBlank(heavyStatus)) {
            return StatusEnum.PROCESS;
        }
        return CreditStatusEnum.ACCEPTED.name().equals(heavyStatus) ? StatusEnum.SUCCESS : StatusEnum.FAIL;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
