package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.filetransform.SyncHbRepayPlanBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.AmountUtil;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@FileGenType(value = FileGenTypeEnum.HB_REPAYMODIFYPLAN)
public class SyncHbModifyRepayPlanAnalysisService extends FileAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public String analysis(String bank, String record) {
        log.info("对客还款计划文件变更解析原始数据{}", record);
        SyncHbRepayPlanBo syncHbRepayPlanBo = JSON.parseObject(record, SyncHbRepayPlanBo.class);
        StringBuilder builder = new StringBuilder();
        try {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(syncHbRepayPlanBo.getOrderNo());
            builder.append(syncHbRepayPlanBo.getOrderNo()).append(",");
            builder.append(stageOrder.getLoanReceiptNo()).append(",");
            builder.append(syncHbRepayPlanBo.getInterestDate()).append(",");
            builder.append(AmountUtil.fenToYuan(syncHbRepayPlanBo.getTotalPrincipal())).append(",");
            builder.append(syncHbRepayPlanBo.getTotalStage()).append(",");
            builder.append(syncHbRepayPlanBo.getStage()).append(",");
            builder.append(syncHbRepayPlanBo.getRepayDate()).append(",");
            builder.append(syncHbRepayPlanBo.getStageAlreadyClear()).append(",");
            builder.append(syncHbRepayPlanBo.getStageClearDate()).append(",");
            builder.append(AmountUtil.fenToYuan(syncHbRepayPlanBo.getDuePrincipal())).append(",");
            builder.append(AmountUtil.fenToYuan(syncHbRepayPlanBo.getRepaidPrincipal())).append(",");
            builder.append(AmountUtil.fenToYuan(syncHbRepayPlanBo.getDueInterest())).append(",");
            builder.append(AmountUtil.fenToYuan(syncHbRepayPlanBo.getRepaidInterest())).append(",");
            builder.append(AmountUtil.fenToYuan(syncHbRepayPlanBo.getDueWarrantyFee())).append(",");
            builder.append(AmountUtil.fenToYuan(syncHbRepayPlanBo.getRepaidWarrantyFee())).append(",");
            builder.append(AmountUtil.fenToYuan(syncHbRepayPlanBo.getDuePenaltyInterest()).add(AmountUtil.fenToYuan(syncHbRepayPlanBo.getDueLateFee()))).append(",");
            builder.append(AmountUtil.fenToYuan(syncHbRepayPlanBo.getRepaidPenaltyInterest()).add(AmountUtil.fenToYuan(syncHbRepayPlanBo.getRepaidLateFee()))).append(",");
            builder.append(syncHbRepayPlanBo.getOrderAlreadyClear()).append(",");
            builder.append(syncHbRepayPlanBo.getEarlyStages()).append(",");
            builder.append(syncHbRepayPlanBo.getRepayPlanIsModify()).append(",");
            builder.append(mappingProductIdByBank(syncHbRepayPlanBo.getProductCode()));
            log.info("对客还款计划文件解析资方需要的格式返回{}", builder);
        } catch (Exception e) {
            log.warn("record解析失败", record);
        }
        return builder.toString();

    }

    private String mappingProductIdByBank(String bank) {
        switch (bank) {
            case "AIBANK":
                return "HUANBEI";
            case "AIBANKDCP":
                return "HUANBEIXYF";
            default:
                return "";
        }
    }
}


