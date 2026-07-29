package cn.caijiajia.lendengine.lendapply.bizflow.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.Date;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DCP_CMBC_MERCH_PAY_PREPARE)
public class BfLendApplyDcpCmbcMerchPayPrepareModule extends AbstractLendApplyCommitBizFlowService {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = context.getLendApplyBo().fetchLendRecordDataBo();
        if (!BankEnum.FOCUS_LOAN.name().equals(lendRecordDataBo.getBank())) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.DCP_CMBC_MERCH_PAY_BANK_NOT_SUPPORT.getMsg(), lendRecordDataBo));
            throw ExceptionUtils.newClientException(ErrorRspCode.DCP_CMBC_MERCH_PAY_BANK_NOT_SUPPORT);
        }
        lendRecordDataBo.fetchDockingResult().setNeedCmbcMerchPay(Boolean.TRUE);
        lendRecordDataBo.fetchDockingResult().setBizDate(Date.from(Instant.now()));
        context.getLendApplyBo().fetchTime().setDoLendTime(Date.from(Instant.now()));

        return createSuccessProcessResult();
    }
}
