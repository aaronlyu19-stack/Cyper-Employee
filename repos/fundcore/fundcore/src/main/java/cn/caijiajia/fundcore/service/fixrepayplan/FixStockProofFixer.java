package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.job.esign.qinnobank.QinoBankCertificateFundJob;
import cn.caijiajia.fundcore.job.esign.qinnobank.qinnoService.QinoBankCertDto;
import cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofBankDto;
import cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofBizFlowService;
import cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.settlecert.DefaultSettleCertService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * @desc ：修复线上转线下
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixStockProofFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonProofBizFlowService commonProofBizFlowService;

    @Autowired
    private QinoBankCertificateFundJob qinoBankCertificateFundJob;
    @Autowired
    private Configs configs;

    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {
        try {
            CommFixRepayPlanReq bizData = context.getBizData();
            String stageOrderNo = bizData.getStageOrderNo();
            Integer stageNo = Integer.parseInt(bizData.getStageNo());
            // 是否标准_凭证类型_是否修复（可没有）
            List<String> extraParam = Splitter.on("_").splitToList((bizData.getExtraParams()));
            boolean ifCommon = extraParam.get(0).equals("COMM");
            CommonProofEnum proofEnum = CommonProofEnum.getByName(extraParam.get(1));
            boolean fixProof = extraParam.size() > 2 ? extraParam.get(2).equals("FIX") : false;
            if (ifCommon) {
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
                if (fixProof) {
                    stageOrder.setTotalStage(stageNo);
                    commonProofBizFlowService.fixProof(stageOrder, proofEnum);
                    return;
                }
                stageOrder.setTotalStage(stageNo);
                commonProofBizFlowService.handApplyProofFlow(Arrays.asList(stageOrder), proofEnum, new CommonProofBankDto());

            } else if (DefaultSettleCertService.bankCollection.contains(context.getBank())) {
                fixOld(context,proofEnum);
            }
        } catch (Exception e) {
            log.warn("FixRestoreRepayPlanFixer,异常,bizData:{}", JSONObject.toJSONString(context), e);
        }
    }


    public void fixOld(FixRepayPlanContext<CommFixRepayPlanReq> context, CommonProofEnum proofEnum) {
        CommFixRepayPlanReq bizData = context.getBizData();
        String stageOrderNo = bizData.getStageOrderNo();
        Integer stageNo = Integer.parseInt(bizData.getStageNo());
        try {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

            stageOrder.setTotalStage(stageNo);
            QinoBankCertDto qinoBankCertDto = new QinoBankCertDto();
            qinoBankCertDto.setBank(stageOrder.getFund());

            switch (proofEnum) {
                case SETTLE:
                    qinoBankCertDto.setOnSettle(true);
                    break;
                case LOAN:
                    qinoBankCertDto.setOnLending(true);
                    break;
                case COMPENSATION:
                    qinoBankCertDto.setOnSubstitute(true);
                    break;
            }
            qinoBankCertificateFundJob.createOrderListProcess(QinoBankCertificateFundJob.OSS, qinoBankCertDto, Arrays.asList(stageOrderNo));

        } catch (Exception e) {
            log.warn("FixRestoreRepayPlanFixer,异常,bizData:{}", JSONObject.toJSONString(bizData), e);
        }
    }

    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_STOCK_PROOF.equals(context.getFixRepayPlanScene());
    }
}
