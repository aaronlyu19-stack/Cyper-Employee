package cn.caijiajia.fundcore.service.reconv2.fileporter;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.LendResultStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.service.reconv2.fileporter.scene.RepayReconFilePorter;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SpdBankRepayReconFilePorter extends RepayReconFilePorter {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public boolean support(FileReconContext context) {
        return super.support(context) && BankEnum.SPDBANK.name().equals(context.getBank());
    }

    @Override
    public int orderBy() {
        return Level.HIGH_LEVEL.getLevel();
    }

    @Override
    protected RepayReconBo buildBo(FileReconContext context, String line) {
        RepayReconBo repayReconBo = super.buildBo(context, line);
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(repayReconBo.getBankTransNo());
        if (stageOrder == null) {
            return repayReconBo;
        }
        TransLog transLog = transLogService.findByOrderNoAndFailed(stageOrder.getStageOrderNo(), TranType.LEND.name());
        if (transLog != null && LendResultStatusEnum.HTHC.getCode().equals(transLog.getRespCode())) {
            log.info("浦发对账，退汇剔除,{}",line);
            return null;
        }

        return repayReconBo;
    }
}
