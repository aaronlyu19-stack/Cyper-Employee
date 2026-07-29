package cn.caijiajia.fundcore.service.reconv2.fileporter;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.LendResultStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.LendReconBo;
import cn.caijiajia.fundrecon.service.reconv2.fileporter.scene.LendReconFilePorter;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SpdBankLendReconFilePorter extends LendReconFilePorter {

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
    protected LendReconBo buildBo(FileReconContext context, String line) {
        LendReconBo lendReconBo = super.buildBo(context, line);
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(lendReconBo.getBankTransNo());
        if (stageOrder == null) {
            return lendReconBo;
        }
        TransLog transLog = transLogService.findByOrderNoAndFailed(stageOrder.getStageOrderNo(), TranType.LEND.name());
        if (transLog != null && LendResultStatusEnum.HTHC.getCode().equals(transLog.getRespCode())) {
            log.info("浦发对账，退汇剔除,{}",line);
            return null;
        }

        return lendReconBo;
    }
}
