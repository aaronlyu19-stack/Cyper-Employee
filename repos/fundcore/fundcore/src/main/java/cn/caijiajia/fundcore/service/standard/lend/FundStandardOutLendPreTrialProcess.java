package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendPreTrialService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 放款前置试算节点
 *
 * 调资方试算接口拿最新 loanTrialNo，写入 LendProcessParam.loanTrialNo，
 * 供下游放款申请节点透传到 QuotaHandleInfoBo。
 *
 * 业务流画布上仅 YIZHIFU 路径会进入本节点（前置 LOGIC_JUDGE 已按 bank 路由），
 * 因此本节点内部不再做资方白名单判断，跑到即执行。
 *
 * 异常一律内部捕获，节点对外永远 return SUCCESS，
 * 靠 facts.lendPreTrialStatus 驱动下游 LOGIC_JUDGE 节点判断成功/失败分支。
 *
 * 不挂 @SupportBizFlowStatus，不参与 stage_order 状态机。
 */
@Slf4j
@Component
public class FundStandardOutLendPreTrialProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {

    private static final String FACT_KEY = "lendPreTrialStatus";

    @Autowired
    private LendPreTrialService lendPreTrialService;

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> ctx, LendTransBo bo) {
        String bank = bo.getLendForm() == null ? null : bo.getLendForm().getBank();
        try {
            String newLoanTrialNo = lendPreTrialService.refreshLoanTrialNo(bo);
            LendProcessParam lp = bo.getLendProcess();
            if (lp == null) {
                throw new RuntimeException("lendProcess 为 null,无法写入 loanTrialNo");
            }
            lp.setLoanTrialNo(newLoanTrialNo);
            ctx.addFact(FACT_KEY, "SUCCESS");
        } catch (Exception e) {
            log.warn("放款前试算失败,bank={},uid={},bizSerial={}",
                    bank,
                    bo.getLendForm() == null ? null : bo.getLendForm().getUid(),
                    bo.getBizSerial(), e);
            ctx.addFact(FACT_KEY, "FAILED");
            if (bo.getLendProcess() != null) {
                bo.getLendProcess().setLendResult(
                        QuotaHandleResult.builder()
                                .status(StatusEnum.FAILED)
                                .retMsg("放款前试算失败: " + e.getMessage())
                                .build());
            }
        }

        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.LEND, FundTransFLowStatusEnum.START);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<LendTransBo> processContext, LendTransBo bo) {
        FundTransFlowContext ftc = super.buildBeforeContext(processContext, bo);
        if (bo.getLendProcess() != null) {
            ftc.setBizNo(bo.getLendProcess().getApplyNo());
        }
        return ftc;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
