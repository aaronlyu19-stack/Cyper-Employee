package cn.caijiajia.feecalculator.service.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.feecalculator.common.v2.bo.PreRepaymentTrialConfigs;
import cn.caijiajia.feecalculator.common.v2.resp.repay.*;
import cn.caijiajia.feecalculator.service.process.AbstractRepayBizFlowService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/18 15:09
 */
@Slf4j
@Service("P010030")
public class RepaymentTrialBizFlowP010030Service extends AbstractRepayBizFlowService {

    @Override
    public ProcessResult process(RepaymentTrialContext repayContext) {
        RepaymentTrialRespV2 repaymentTrialRespV2 = BeanCopyUtil.depthCopy(repayContext.getResp(), RepaymentTrialRespV2.class);

        repaymentTrialRespV2.getRepaySplitDetails().forEach(repaySplitDetail -> {
            Map<String, AssetSplitDetails> repayTrialAssetDetails = Maps.newHashMap();

            repaySplitDetail.getRepayTrialOrderResps().forEach(repayTrialOrderResp -> {
                PreRepaymentTrialConfigs orderConfig = repayContext.getPreRepaymentTrialConfigsMap().get(repayTrialOrderResp.getStageOrderNo());
                repayTrialOrderResp.setRepayTrialConfig(orderConfig.getRepayTrialConfigsV2());
                if(orderConfig.getBankEarlySettleInfo() != null){
                    repayTrialOrderResp.setBankAdjustedComponents(orderConfig.getBankEarlySettleInfo().getBankAdjustedComponents());
                    if(repayTrialOrderResp.getRepayTrialConfig() != null) {
                        BankEarlySettleInfo bankEarlySettleInfo = BeanCopyUtil.depthCopy(orderConfig.getBankEarlySettleInfo(), BankEarlySettleInfo.class);
                        repayTrialOrderResp.getRepayTrialConfig().setBankEarlySettleInfo(bankEarlySettleInfo);
                    }
                }

                String assetKey = orderConfig.getBank() + "-" + orderConfig.getAssetId();
                if(!repayTrialAssetDetails.containsKey(assetKey)) {
                    repayTrialAssetDetails.put(assetKey, new AssetSplitDetails());
                }
                updateAssetSplitDetail(repayTrialOrderResp, repayTrialAssetDetails.get(assetKey));
            });
            repaySplitDetail.setRepayTrialAssetDetails(repayTrialAssetDetails);
        });
        repayContext.setRepaymentTrialRespV2(repaymentTrialRespV2);
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.P010030;
    }

    /**
     * 根据bank-assetId分组
     * @param orderResp
     * @param assetSplitDetails
     */
    private void updateAssetSplitDetail(RepayTrialOrderResp orderResp, AssetSplitDetails assetSplitDetails) {

        List<AssetPlanResps> assetPlanRespsList = Lists.newArrayList();
        orderResp.getRepayTrialPlanRespList().forEach(repayTrialPlanResp -> {
            AssetPlanResps assetPlanResps = AssetPlanResps.builder()
                    .stagePlanNo(repayTrialPlanResp.getStagePlanNo())
                    .stageNo(repayTrialPlanResp.getStageNo())
                    .build();
            assetPlanRespsList.add(assetPlanResps);
        });


        AssetOrderResps assetOrderResps = AssetOrderResps.builder()
                .stageOrderNo(orderResp.getStageOrderNo())
                .billCycle(orderResp.getBillCycle())
                .assetPlanResps(assetPlanRespsList)
                .build();

        if(assetSplitDetails.getAssetOrderResps() == null) {
            assetSplitDetails.setAssetOrderResps(Lists.newArrayList());
        }

        assetSplitDetails.getAssetOrderResps().add(assetOrderResps);
        assetSplitDetails.setCardRepayAmount(IntegerUtil.plus(assetSplitDetails.getCardRepayAmount(), orderResp.getCardRepayAmount()));
        assetSplitDetails.setOverRepayAmount(IntegerUtil.plus(assetSplitDetails.getOverRepayAmount(), orderResp.getOverRepayAmount()));
        assetSplitDetails.setCouponDownAmount(IntegerUtil.plus(assetSplitDetails.getCouponDownAmount(), orderResp.getCouponReduceAmount()));


    }
}
