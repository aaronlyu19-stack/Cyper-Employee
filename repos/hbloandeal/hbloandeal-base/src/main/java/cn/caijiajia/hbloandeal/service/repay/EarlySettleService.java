package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.common.bo.repay.BreakCashAmountInfo;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EarlySettleService {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private LoanOrderFeignClientProxy loanStagePlanFeignClient;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    private final String LIGHT_ASSET = "lightAsset";

    private final String HEAVY_ASSET = "heavyAsset";

    /**
     * 根据还款订单或分期列表，优惠券减免信息
     *
     * @param uid
     * @param orderNoList
     * @return
     */
    public Integer getCouponLoseInfo(String uid, List<String> orderNoList) {
        //todo 优惠券减免信息通过订单去核心查询
        return 0;
    }

    /**
     * 根据还款订单或分期列表，优惠券减免信息
     *
     * @param uid
     * @param orderNoList
     * @return
     */
    public List<BreakCashAmountInfo> getBreakCashAmount(String uid, List<String> orderNoList) {

        StageOrdersResp stageOrdersResp = loanFeignClient.getOrdersInfo(uid, null, orderNoList, null, false, false);
        if (stageOrdersResp != null && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())) {
            return stageOrdersResp.getOrdersInfoList().stream().map(ordersInfo -> BreakCashAmountInfo.builder()
                    .breakAmount(ordersInfo.getEarlySettleReduceAmount())
                    .cashBackAmount(ordersInfo.getRefundAmount())
                    .build()).collect(Collectors.toList());
        }
        return null;
    }

    /**
     * 支持提前结 展示判断
     */
    public boolean earlySettleDisplaySupported(String uid, List<String> repayList, String repaymentType) {
        if (AppVersionConfig.supported(AppVersionEnum.EARLY_SETTLE_DEDUCT, configs)) {
            return earlySettle(uid, repayList, repaymentType);
        }
        return false;
    }

    /**
     * 支持提前结清 提交判断
     */
    public boolean earlySettleSubmitSupported(String uid, List<String> repayList, String repaymentType) {
        return earlySettle(uid, repayList, repaymentType);
    }

    /**
     * 判断是否提前结清
     * 从loan中获取订单信息，然后调用资金判断轻重
     * 由提前结清开关：区分轻重资产
     *
     * @param uid
     * @param repayList
     * @param repaymentType
     * @return
     */
    private boolean earlySettle(String uid, List<String> repayList, String repaymentType) {
        Map<String, Boolean> earlySettleSwitchMap = configs.getEarlySettleAssetSwitch();
        if (MapUtils.isNotEmpty(earlySettleSwitchMap)) {
            boolean seamless;
            if (PendingRepaymentTypeEnum.TOTAL.name().equals(repaymentType)) {
                //获取订单所有分期
                StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(uid, null,
                        repayList, null, false, false);
                seamless = ordersInfo.getOrdersInfoList().stream().allMatch(orderInfo -> assetBankConfigService.isLightAssetBank(orderInfo.getBank()));
            } else {
                List<StagePlanResp> stagePlanDtoList = getStagePlanDtoList(uid, repayList);
                Map<String, List<StagePlanResp>> stagePlanDtoMap = stagePlanDtoList.stream().collect(Collectors.groupingBy(StagePlanResp::getOrderNo));
                List<String> orderNoList = new ArrayList<>(stagePlanDtoMap.keySet());
                StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(uid, null, orderNoList, null, false, false);
                seamless = ordersInfo.getOrdersInfoList().stream().allMatch(orderInfo -> assetBankConfigService.isLightAssetBank(orderInfo.getBank()));
            }

            if (seamless) {
                return BooleanUtils.isTrue(earlySettleSwitchMap.get(LIGHT_ASSET));
            } else {
                return BooleanUtils.isTrue(earlySettleSwitchMap.get(HEAVY_ASSET));
            }
        }
        return false;
    }

    /**
     * 根据分期号，获取分期信息
     *
     * @param uid
     * @param planNoList
     * @return
     */
    public List<StagePlanResp> getStagePlanDtoList(String uid, List<String> planNoList) {
        QueryPlanListReq queryPlanListDto = new QueryPlanListReq();
        queryPlanListDto.setPlanNoList(planNoList);
        queryPlanListDto.setUid(uid);
        return loanStagePlanFeignClient.getPlanInfo(queryPlanListDto);
    }

}
