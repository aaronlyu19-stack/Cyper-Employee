package cn.caijiajia.fundcore.service.fundcore.batch.yillion;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.batch.zbank.ZbankOfflineRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;

/**
 * yillion银行线下还款推送资方
 */
@Slf4j
@Service
public class YillionOfflineRepayService extends ZbankOfflineRepayService {

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public void newPipelineTask(StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo(stagePlan.getStageOrderNo());
        repaySuccessInfo.setUid(stageOrder.getUid());
        repaySuccessInfo.setStageList(Collections.singletonList(stagePlan.getStageNo()));
        repaySuccessInfo.setBank(BankEnum.YILLION);

        createOfflineRepayFlow(repaySuccessInfo,stagePlan);
    }


    public void createOfflineRepayFlow(RepaySuccessInfo repaySuccessInfo,StagePlan stagePlan){

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repaySuccessInfo.getOrderNo());

        // 构造提前结清还款通知业务流
        RepayReq repayNotifyReq = RepayReq.builder()
                .orderNo(repaySuccessInfo.getOrderNo())
                .uid(repaySuccessInfo.getUid())
                .build();

        StagePlan plan = stagePlanService.getStagePlan(stagePlan.getStageOrderNo(), stagePlan.getStageNo());

        // 创建异步业务流
        String bizSerial = UUID.randomUUID().toString().replaceAll("-", "");
        JSONObject dataJson = new JSONObject();
        bizFlowFactory.createBizFlow("yillion_repay_notify",
                bizSerial,
                Maps.newHashMap(),
                RepayTransBo.builder()
                        .dataJson(dataJson)
                        .uid(repaySuccessInfo.getUid())
                        .bizSerial(bizSerial)
                        .bank(repaySuccessInfo.getBank().name())
                        .assetId(stageOrder.getAssetId())
                        .orderNo(repaySuccessInfo.getOrderNo())
                        .loanNo(stageOrder.getLoanReceiptNo())
                        .online(Boolean.FALSE)
                        .settle(Boolean.FALSE)
                        .repayReq(repayNotifyReq)
                        .stageNoList(repaySuccessInfo.getStageList())
                        .repayResult(RepayResult.builder().repayAmount(Long.valueOf(plan.getTotalAmount())).build())
                        .build());
    }
}
