package cn.caijiajia.accountingoperation.service.recreate.pipeline;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderSnapshotExtBo;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateCommonService;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStageOrderExtendBo;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.sunline.common.enums.Indicator;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author yuyizhao
 */
@Slf4j
@Service
public class DockingWaitResetSuccessProcess extends RecreatePipelineProcess {
    @Autowired
    private CheckAccountBalanceProcess accountBalanceProcess;

    @Autowired
    private RecreateCommonService recreateCommonService;

    @Override
    protected ProcessResult doProcess(ProcessParameter processParameter,
                                      RecreateTicket recreateTicket,
                                      RecreateOrderSnapshot snapshot) {
        log.info("recreateOrder dockingWaitResetSuccessProcess start");
        BankStageOrderBo stageOrder = integrationService.getStageOrder(snapshot.getLoanNewOrderNo(),
                snapshot.getDockingBank(), snapshot.getDockingAssetId());

        if (StringUtils.equals(stageOrder.getHbStatus(), StageOrderStatus.LENDING.name())
                && CollectionUtils.isNotEmpty(stageOrder.getStagePlans())) {
            log.info("Recreate order wait docking reset {} {} {}", recreateTicket.getRecreateNo(),
                    stageOrder.getHbStatus(), CollectionUtils.size(stageOrder.getStagePlans()));
            CardWrapper cardWrapper = integrationService.getCardInfoFromCardByCardNo(stageOrder.getLendCardNo(), stageOrder.getUid());
            if(cardWrapper == null || cardWrapper.getCard() == null || StringUtils.isBlank(cardWrapper.getCard().getCardId())){
                return pauseCurrent(processParameter);
            }
            setCardIdForSnapshotExtBo(cardWrapper, snapshot);
            setCollaborativeInfoForSnapshotExtBo(stageOrder, snapshot);
            //保存分期
            mapperProxy.savePlanSnapshot(snapshot, stageOrder.getStagePlans());
            return ProcessResult.builder()
                    .nextProcess(accountBalanceProcess)
                    .processExecStatus(PipelineExecStatus.DONE)
                    .resultParam(processParameter.getRequestParam())
                    .build();

        }
        return pauseCurrent(processParameter);
    }

    @Override
    protected ProcessResult handleException(ProcessParameter processParameter, RecreateTicket recreateTicket,
                                            RecreateOrderSnapshot snapshot,
                                            Exception ex) {
        log.warn("recreateOrder dockingWaitResetSuccessProcess异常:", ex);
        return pauseCurrent(processParameter);
    }

    private void setCardIdForSnapshotExtBo(CardWrapper cardWrapper, RecreateOrderSnapshot snapshot){
        RecreateOrderSnapshotExtBo snapshotExtBo = recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData());
        snapshotExtBo.setLendCardId(cardWrapper.getCard().getCardId());
        snapshot.setExtData(JSON.toJSONString(snapshotExtBo));
    }

    /**
     * 设置主体信息
     * @param bankStageOrderBo bankStageOrderBo
     * @param snapshot snapshot
     */
    private void setCollaborativeInfoForSnapshotExtBo(BankStageOrderBo bankStageOrderBo, RecreateOrderSnapshot snapshot){
        RecreateOrderSnapshotExtBo snapshotExtBo = recreateCommonService.getRecreateOrderSnapshotExtBo(snapshot.getExtData());
        BankStageOrderExtendBo bankStageOrderExtendBo = bankStageOrderBo.getBankStageOrderExtendBo();
        String reverseGuaranteeEntity = Optional.ofNullable(bankStageOrderExtendBo).map(BankStageOrderExtendBo::getReverseGuaranteeEntity).orElse(null);
        String unionMasterReverseGuaranteeEntity = Optional.ofNullable(bankStageOrderExtendBo).map(BankStageOrderExtendBo::getUnionMasterReverseGuaranteeEntity).orElse(null);
        String unionUnionReverseGuaranteeEntity = Optional.ofNullable(bankStageOrderExtendBo).map(BankStageOrderExtendBo::getUnionUnionReverseGuaranteeEntity).orElse(null);
        snapshotExtBo.setCollaborativeEntity(bankStageOrderBo.getCollaborativeEntity());
        snapshotExtBo.setReverseGuaranteeEntity(reverseGuaranteeEntity);
        snapshotExtBo.setUnionMasterReverseGuaranteeEntity(unionMasterReverseGuaranteeEntity);
        snapshotExtBo.setUnionUnionReverseGuaranteeEntity(unionUnionReverseGuaranteeEntity);
        snapshotExtBo.setFundInterestRate(bankStageOrderBo.getFundInterestRate());
        snapshotExtBo.setAmcCompany(bankStageOrderBo.getAmcCompanyCode());
        snapshotExtBo.setWhetherAmc(bankStageOrderBo.isWhetherAMC() ? Indicator.Y.name() : Indicator.N.name());
        snapshot.setExtData(JSON.toJSONString(snapshotExtBo));
    }


}
