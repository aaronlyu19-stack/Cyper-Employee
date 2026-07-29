package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.scene;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.CommonRepayReconBuilder;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Slf4j
@Service
public class TrustRepayReconBuilder extends CommonRepayReconBuilder {

    @Override
    protected boolean checkIfFillDue(ClearingRepayReconBo clearingRepayReconBo, StageOrder stageOrder) {
        boolean ifFill = super.checkIfFillDue(clearingRepayReconBo, stageOrder);
        if (!ifFill) {
            if (ClearingRepayLabelEnum.BUYBACK.getCode().equals(clearingRepayReconBo.getActualLabel())) {
                return true;
            }
        }
        return ifFill;
    }

    @Override
    public boolean supportBuild(BuildItemBo buildItemBo) {
        StageOrder stageOrder = buildItemBo.getStageOrder();
        return Arrays.asList(BankEnum.SDICTKTRUST.name(), BankEnum.SHTRUST.name(), BankEnum.XZTRUST.name()).contains(stageOrder.getFund());
    }
}
