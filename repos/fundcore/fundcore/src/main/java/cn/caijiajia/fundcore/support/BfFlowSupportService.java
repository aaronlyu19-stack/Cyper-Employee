package cn.caijiajia.fundcore.support;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 还款业务流创建辅助类
 *
 * @Author wangjingyuan
 * @Date 2020/12/15 3:26 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class BfFlowSupportService {

    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 创建决策流
     *
     * @param repayInfo
     * @param stagePlanList
     */
    public void createRepayBizFlowTask(RepaySuccessInfo repayInfo, List<StagePlan> stagePlanList, String bizSerial) {
        createRepayBizFlowTask(repayInfo, stagePlanList, bizSerial, null, null);
    }

    /**
     * 创建决策流
     *
     * @param repayInfo
     * @param stagePlanList
     * @param bizSerial
     * @param amount
     * @param isSettleAdvance
     */
    public void createRepayBizFlowTask(RepaySuccessInfo repayInfo, List<StagePlan> stagePlanList,
                                       String bizSerial, Integer amount, Boolean isSettleAdvance) {
        createRepayBizFlowTask(repayInfo, null, stagePlanList, bizSerial, amount, isSettleAdvance, null);
    }

    /**
     * 创建还款业务流
     *
     * @param repayInfo
     * @param stageOrder
     * @param stagePlanList
     * @param bizSerial
     * @param amount
     * @param isSettleAdvance
     * @param resultMap
     */
    public void createRepayBizFlowTask(RepaySuccessInfo repayInfo, StageOrder stageOrder, List<StagePlan> stagePlanList,
                                       String bizSerial, Integer amount, Boolean isSettleAdvance, Map<String, Integer> resultMap) {
        String bank = repayInfo.getBank().name();
        if (stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayInfo.getOrderNo());
        }
        String bsKey = getRepayBsKey(bank, stageOrder.getAssetId());
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        for (StagePlan plan : stagePlanList) {
            RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                    .stageOrderNo(repayInfo.getOrderNo())
                    .totalStage(stageOrder.getTotalStage())
                    .stage(plan.getStageNo())
                    .build();
            stagePlans.add(stagePlanBo);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("dataJson", Optional.ofNullable(repayInfo.getExt()).map(ext->ext.get("ext")).orElse(null));

        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSupport(BizSupportEnum.REPAY)
                .bizSerial(bizSerial)
                .bank(bank)
                .assetId(stageOrder.getAssetId())
                .repayReq(RepayReq.builder()
                        .orderNo(repayInfo.getOrderNo())
                        .uid(stageOrder.getUid())
                        .stagePlans(stagePlans)
                        .bizSerial(bizSerial)
                        .repayTotal(amount)
                        .cardNo(stageOrder.getLendCardNo()).build())
                .dataJson(jsonObject)
                .stageNoList(stagePlans.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .settle(isSettleAdvance)
                .repayDate(repayInfo.getRepayTime())
                .amount(amount)
                .resultMap(resultMap)
                .build();
        log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, bo);
    }


    /**
     * 智能获取线下还款业务流
     *
     * @param bank
     * @param assetId
     * @return
     */
    private String getRepayBsKey(String bank, String assetId) {
        if (Strings.isNullOrEmpty(assetId)) {
            String offlineBsKey = repayConfigs.getRepayBizkey().get(bank + ".OFFLINE");
            return Strings.isNullOrEmpty(offlineBsKey) ? repayConfigs.getRepayBizkey().get(bank) : offlineBsKey;
        }

        String bsKey = getRepayBsKey(bank + "." + assetId, null);
        if (Strings.isNullOrEmpty(bsKey)) {
            return getRepayBsKey(bank, null);
        }
        return bsKey;
    }

}
