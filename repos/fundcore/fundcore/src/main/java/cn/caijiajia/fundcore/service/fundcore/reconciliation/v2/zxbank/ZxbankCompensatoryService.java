package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zxbank;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankCompensateService;
import cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl.ZxbankCompensatoryAnalysisService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.standingbook.common.constants.assetlabel.AssetLabelEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;

/**
 * 振兴银行代偿处理
 */
@Slf4j
@Service
public class ZxbankCompensatoryService {

    @Autowired
    private HtbankCompensateService htcompensateService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ZxbankCompensatoryAnalysisService zxbankCompensatoryAnalysisService;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Transactional(rollbackFor = Exception.class)
    public void executeInternal(String dateStr) {
        String fileStr = htcompensateService.findReconFile(dateStr, ReconciliationConstant.TYPE_COMPENSATORY);
        if (fileStr != null) {
            List<JSONObject> list = zxbankCompensatoryAnalysisService.parseFile(fileStr, ReconciliationConstant.TYPE_COMPENSATORY);
            if (CollectionUtils.isNotEmpty(list)) {
                list.forEach(info -> {
                    RepayReconInfo reconInfo = JSON.toJavaObject(info, RepayReconInfo.class);
                    if (TransResultStatus.SUCCESS.equals(reconInfo.getTransStatus())) {
                        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(reconInfo.getTransId());
                        if (order != null) {
                            StagePlan stagePlan = stagePlanService.getStagePlan(order.getStageOrderNo(), Integer.valueOf(reconInfo.getStage()));
                            Date fundRepaidDate = DateUtils.stringToDate(reconInfo.getTransDate(), "yyyy-MM-dd");

                            StagePlan updatePlan = new StagePlan();
                            updatePlan.setId(stagePlan.getId());
                            //实际还款总金额，注意继承AbstractRepayResultAnalysisService进行了金额拆分
                            //reconInfo.getTotalAmount() : 实际还款总金额
                            updatePlan.setActualAmount(reconInfo.getTotalAmount().intValue());
                            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                            updatePlan.setReconState(ReconResultStatus.SUCCESS.toString());
                            updatePlan.setFundRepaidTime(fundRepaidDate);
                            updatePlan.setFundPreStatus(AssetLabelEnum.BUYBACK.toString());
                            updatePlan.setIsMargin(true);
                            stagePlanService.updateByPrimaryKeySelective(updatePlan);

                            // 二清代偿处理
                            clearingCompensatory(reconInfo, stagePlan);

                            // 订单状态更新为结清
                            if ("0".equals(reconInfo.getStage())) {
                                StageOrder updateRecord = new StageOrder();
                                updateRecord.setFundStatus(PAY_OFF.name());
                                updateRecord.setFundRepayTime(new Date());
                                updateRecord.setId(order.getId());
                                stageOrderService.updateByPrimaryKeySelective(updateRecord);
                            }

                        }
                    } else {
                        log.info("{}无此订单", info.getString("transId"));
                    }
                });
            } else {
                log.info("{}解析文件失败", ReconciliationConstant.TYPE_COMPENSATE);
            }
        } else {
            log.info("{}文件内容为空", ReconciliationConstant.TYPE_COMPENSATE);
        }
    }

    /**
     * 二清代偿落表
     *
     * @param repayReconInfo {@link RepayReconInfo}
     * @param stagePlan      还款计划
     */
    private void clearingCompensatory(RepayReconInfo repayReconInfo, StagePlan stagePlan) {
        repayReconInfo.setStage(stagePlan.getStageNo().toString());

        repayReconInfo.setActualRepaidPrincipal(repayReconInfo.getActualRepaidPrincipal());
        repayReconInfo.setActualRepaidInterest(repayReconInfo.getActualRepaidInterest());
        repayReconInfo.setActualRepaidPenalty(repayReconInfo.getActualRepaidPenalty());
        repayReconInfo.setActualLabel(ClearingRepayLabelEnum.BUYBACK.getCode());

        // 二清代偿对账处理
        clearingRepayReconAgentAdapter.handle(JSONObject.parseObject(JSON.toJSONString(repayReconInfo)));
    }
}
