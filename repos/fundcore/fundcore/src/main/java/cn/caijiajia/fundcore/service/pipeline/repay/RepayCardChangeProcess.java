package cn.caijiajia.fundcore.service.pipeline.repay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayBo;
import cn.caijiajia.fundcore.constant.yuecai.BizFlowConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.CardBindStatus;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.RepayUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class RepayCardChangeProcess extends AutoNameProcess<RepayBo> {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayUtils repayUtils;
    @Autowired
    private ValidationLogService validationLogService;

    public final static List<String> BIND_STATUS_SUCCESS = Lists.newArrayList(CardBindStatus.SUCCESS.toString(), CardBindStatus.REPAY_BIND_SUCCESS.toString(), CardBindStatus.CAN_NOT_BE_UNBOUND.toString());


    @Override
    protected ProcessResult doProcess(ProcessContext<RepayBo> processContext, RepayBo repayBo) {
        RepayReq requestParam = repayBo.getRepayReq();
        ValidationLog validationLog = validationLogService.queryValidationLog(requestParam.getUid(), requestParam.getCardNo(), requestParam.getBank());
        if (validationLog == null) {
            processContext.addFact(BizFlowConstant.FACT_CREDIT_REPAY_CARD_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.ERROR).build();
        } else {
            if (!BIND_STATUS_SUCCESS.contains(validationLog.getStatus())) {
                repayUtils.repayFile(requestParam.getBizSerial(), "还款失败还款卡未绑定" + requestParam.getCardNo(), true);
                processContext.addFact(BizFlowConstant.FACT_CREDIT_REPAY_CARD_STATUS, StatusEnum.FAIL);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.ERROR).build();
            }
            ValidationLog updateValidationLog = validationLogService.updateRepayAccountIfNecessary(validationLog, () -> !transLogService.isCurrentTranLogDone(requestParam.getBizSerial()));
            if (updateValidationLog != null && updateValidationLog.getCardNo().equals(validationLog.getCardNo())) {
                processContext.addFact(BizFlowConstant.FACT_CREDIT_REPAY_CARD_STATUS, StatusEnum.SUCCESS);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }
            processContext.addFact(BizFlowConstant.FACT_CREDIT_REPAY_CARD_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.ERROR).build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
