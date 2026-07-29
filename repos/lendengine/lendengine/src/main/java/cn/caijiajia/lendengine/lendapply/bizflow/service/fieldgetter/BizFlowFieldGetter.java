package cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter;

import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.FlowTransfer;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit.LeLoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;

import java.util.Date;

/**
 * 流程实时参数获取，可获取到当前实时的上下文参数
 *
 * @author limingliang
 */
@Slf4j
public class BizFlowFieldGetter {

    private BizFlowFieldGetter() {
    }

    /**
     * 是否为第一次 lend
     * @param lendApplyBo 借据信息
     * @return  true 为第一次 | false 为非第一次
     */
    public static boolean firstLend(LendApplyBo lendApplyBo) {
        if (lendApplyBo.getIsFirstLend() != null) {
            return lendApplyBo.getIsFirstLend();
        }
        if (lendApplyBo.getTnqBillCountBeforeLend() == null) {
            // 默认false
            LELog.warn(log, null, () -> LogPayLoad.of("用户已有的借款订单数量为空", lendApplyBo.getStageOrderNo()));
            return false;
        }
        return lendApplyBo.getTnqBillCountBeforeLend() == 0;
    }

    public static int lendAmount(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        if (lendApplyBo.fetchAmount().getLendAmount() != null) {
            return lendApplyBo.fetchAmount().getLendAmount();
        }
        return input.getLendAmount();
    }

    public static int applyPrincipal(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        if (lendApplyBo.fetchAmount().getApplyPrincipal() != null) {
            return lendApplyBo.fetchAmount().getApplyPrincipal();
        }
        return input.getLendAmount();
    }

    public static Integer stageStr(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        return stage(input, lendApplyBo);
    }

    public static int stage(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        if (lendApplyBo.getStage() != null) {
            return lendApplyBo.getStage();
        }
        return input.getStage();
    }

    public static String parentBizSerial(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        if (lendApplyBo.getParentBizSerial() != null) {
            return lendApplyBo.getParentBizSerial();
        }
        LELog.warn(log, null, () -> LogPayLoad.of("此逻辑不应该走到 lendApplyBo#getParentBizSerial", input.getBizSerial()));
        return input.getBizSerial();
    }

    public static LendTypeCode lendType(LendApplyCommitInput input) {
        if (input.getLendType() == null) {
            return LendTypeCode.LOAN;
        }
        return input.getLendType();
    }

    public static Date dockingLendDate(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        Date dockingLendDate = lendRecordDataBo.fetchDockingResult().getBizDate();
        if (dockingLendDate == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("dockingLendDate字段必须有值，不然可能导致试算和入账数据有误",
                    lendRecordDataBo.getBank() + " - " + lendRecordDataBo.getAssetId(), input.getBizSerial(), lendRecordDataBo.getBizSerial()));
            return new Date();
        }
        return dockingLendDate;
    }

    public static FlowTransfer flowTransfer(LendApplyCommitContext context) {
        if (ObjectUtils.isEmpty(context.getFlowTransfer())) {
            context.setFlowTransfer(new FlowTransfer());
        }
        return context.getFlowTransfer();
    }

    /**
     * 借款审核为明确的被拒绝状态
     */
    public static boolean loanAuditRejected(LendApplyBo lendApplyBo) {
        LendApplyBo.LoanAudit loanAudit = lendApplyBo.fetchLoanAudit();
        if (loanAudit.getAuditStatusAfterDockingFailed() != null) {
            return loanAudit.getAuditStatusAfterDockingFailed() == LeLoanAuditStatusEnum.REJECT;
        }
        return loanAudit.getLoanAuditStatus() == LoanAuditStatusEnum.REJECT
                || loanAudit.getLoanAuditInnerStatus() == LoanAuditStatusEnum.REJECT
                || loanAudit.getLoanAuditThirdPartyStatus() == LoanAuditStatusEnum.REJECT;
    }

    public static boolean manualRebuildOrder(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        if (BooleanUtils.isNotTrue(lendApplyBo.getManualRebuildOrder())) {
            return false;
        }
        LELog.error(log, null, () -> LogPayLoad.of("手动重建订单标识符判断通过，请谨慎处理", input));
        return true;
    }
}
