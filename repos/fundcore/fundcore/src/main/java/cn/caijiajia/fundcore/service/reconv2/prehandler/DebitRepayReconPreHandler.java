package cn.caijiajia.fundcore.service.reconv2.prehandler;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;
import cn.caijiajia.fundrecon.enums.ReconFlowStatus;
import cn.caijiajia.fundrecon.enums.RepayActualType;
import cn.caijiajia.fundrecon.enums.RepayReconTransStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2022/9/2
 * @desc 没有期数的，还款对账 拼接器
 **/
@Slf4j
@Service
public class DebitRepayReconPreHandler extends AbstractRepayReconPreHandler {


    @Override
    public void preHand(StageOrder stageOrder, RepayReconLineContext lineContext, FundCoreRepayReconContext repayReconContext) {
        RepayReconBo reconBo = lineContext.getReconBo();
        reconBo.setTransStatus(RepayReconTransStatus.G.name());
        reconBo.setActualType(RepayActualType.DEBT_REPAY.name());
        repayReconContext.setSkipUpdateData(true);
        if (reconChecker.needMergeTrans(lineContext.getReconBo().getBank())) {
            List<RepayReconBo> reconBoByTransNos = lineContext.getReconBoByTransNos().stream()
                    .filter(v -> reconBo.getBankTransNo().equals(v.getBankTransNo()) && reconBo.getBankRepayNo().equals(v.getBankRepayNo()))
                    .filter(v -> reconBo.getStageNo().equals(v.getStageNo()))
                    .filter(v -> !v.getReconId().equals(reconBo.getReconId()))
                    .filter(v -> !ReconFlowStatus.S.name().equals(v.getFlowStatus()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(reconBoByTransNos)) {
                return;
            }

            List<Long> updateReconIds = new ArrayList<>();
            for (RepayReconBo repayReconBo : reconBoByTransNos) {
                repayReconBo.setAssetId(stageOrder.getAssetId());
                repayReconBo.setTransStatus(RepayReconTransStatus.G.name());
                repayReconBo.setActualType(RepayActualType.DEBT_REPAY.name());
                updateReconIds.add(repayReconBo.getReconId());
            }
            lineContext.setUpdateReconIds(updateReconIds);
        }
    }

    @Override
    public int orderBy() {
        return Level.HIGH_LEVEL.getLevel();
    }

    @Override
    public boolean support(StageOrder stageOrder, RepayReconLineContext lineContext, FundCoreRepayReconContext repayReconContext) {
        TransLog transLog = repayReconContext.getTransLog();
        return transLog != null && TransType.DEBT_REPAY.name().equals(transLog.getTransType());
    }
}
