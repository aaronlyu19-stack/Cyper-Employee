package cn.caijiajia.hbloandeal.service.repay.builder;

import cn.caijiajia.hbloandeal.bo.repay.PendingRepayOrderInfo;
import cn.caijiajia.hbloandeal.bo.repay.StagePlanBo;
import cn.caijiajia.hbloandeal.common.resp.PackRepayCheckResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.TradeOrderDelegator;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.memoization.loan.QueryStagePlanListMemoizationService;
import cn.caijiajia.hbloandeal.service.memoization.tradeorder.QueryLendingStagePlanMemoizationService;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-12-18 10:28
 * @Description: 构建待还订单信息
 */
@Slf4j
@Service
public class PendingRepayOrderService {

    public static final String DETAILS = "DETAILS";

    @Autowired
    private TradeOrderDelegator tradeOrderDelegator;

    @Autowired
    private QueryLendingStagePlanMemoizationService queryLendingStagePlanMemoizationService;

    @Autowired
    private QueryStagePlanListMemoizationService queryStagePlanListMemoizationService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private Configs configs;

    public PendingRepayOrderInfo build(String uid, List<String> repaymentList, String repaymentType) {
        Map<String, List<StagePlanBo>> stagePlanMap = Maps.newHashMap();
        Map<String, String> bankMap = Maps.newHashMap();
        if (PendingRepaymentTypeEnum.TOTAL.name().equals(repaymentType)) {
            for (String orderNo : repaymentList) {
                StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder().fetchPendingPlan(true).orderNo(orderNo).uid(uid).build();
                List<StagePlanDom> stagePlanDoms = tradeOrderDelegator.queryStagePlan(stagePlanQueryReq);
                if (CollectionUtils.isEmpty(stagePlanDoms)) {
                    continue;
                }
                List<StagePlanBo> stagePlanBoList = stagePlanDoms.stream().map(stagePlanDom ->
                        StagePlanBo.builder()
                                .stagePlanNo(stagePlanDom.getPlanNo())
                                .stageNo(stagePlanDom.getCurrStage())
                                .leftAmount(stagePlanDom.getLeftAmount())
                                .build())
                        .collect(Collectors.toList());
                stagePlanMap.put(orderNo, stagePlanBoList);
                bankMap.put(orderNo, stagePlanDoms.get(0).getAssetBank());
            }
        } else {
            List<StagePlanResp> stagePlanList = queryStagePlanListMemoizationService.get(QueryStagePlanListMemoizationService.Param.builder()
                    .uid(uid)
                    .repayList(repaymentList)
                    .build());

            if (CollectionUtils.isNotEmpty(stagePlanList)) {
                stagePlanMap = stagePlanList.stream()
                        .collect(Collectors.groupingBy(StagePlanResp::getOrderNo,
                                Collectors.mapping(stagePlanDto -> StagePlanBo.builder()
                                        .stagePlanNo(stagePlanDto.getStagePlanNo())
                                        .stageNo(stagePlanDto.getStageNo())
                                        .leftAmount(stagePlanDto.getLeftAmount()).build(), Collectors.toList())));
                List<StagePlanDom> stagePlanDoms = queryLendingStagePlanMemoizationService.get(uid);
                if (CollectionUtils.isNotEmpty(stagePlanDoms)) {
                    Map<String, List<StagePlanDom>> stagePlanDomMap = stagePlanDoms.stream()
                            .filter(stagePlanDom -> StringUtils.isNotEmpty(stagePlanDom.getOrderNo())).collect(Collectors.groupingBy(StagePlanDom::getOrderNo));

                    for (StagePlanResp stagePlanResps : stagePlanList) {
                        if (null != stagePlanDomMap.get(stagePlanResps.getOrderNo())) {
                            bankMap.put(stagePlanResps.getOrderNo(), stagePlanDomMap.get(stagePlanResps.getOrderNo()).get(0).getAssetBank());
                        }
                    }
                }

            }

        }

        return PendingRepayOrderInfo.builder()
                .uid(uid)
                .stagePlanMap(stagePlanMap)
                .bankMap(bankMap)
                .build();
    }

    public PendingRepayOrderInfo build(String uid, List<String> repaymentList, String repaymentType, String scene) {
        Map<String, List<StagePlanBo>> stagePlanMap = Maps.newHashMap();
        Map<String, String> bankMap = Maps.newHashMap();

        if (DETAILS.equals(scene)) {
            return build(uid, repaymentList, repaymentType);
        }

        List<StagePlanDom> stagePlanDomList = Lists.newArrayList();
        if (PendingRepaymentTypeEnum.TOTAL.name().equals(repaymentType)) {
            StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                    .fetchPendingPlan(true)
                    .orderNoList(repaymentList)
                    .uid(uid)
                    .build();
            // 查询tradeOrder 订单分期查询
            stagePlanDomList = tradeOrderDelegator.queryStagePlan(stagePlanQueryReq);
        } else {
            List<StagePlanDom> stagePlanDoms = queryLendingStagePlanMemoizationService.get(uid);
            for (String stagePlanNo : repaymentList) {
                List<StagePlanDom> planDoms = stagePlanDoms.stream().filter(stagePlanDom -> stagePlanDom.getPlanNo().equals(stagePlanNo)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(planDoms)) {
                    stagePlanDomList.add(planDoms.get(0));
                }
            }
        }

        if (CollectionUtils.isNotEmpty(stagePlanDomList)) {
            stagePlanMap = stagePlanDomList.stream()
                    .collect(Collectors.groupingBy(StagePlanDom::getOrderNo, Collectors.mapping(stagePlanResp ->
                            StagePlanBo.builder()
                                    .stagePlanNo(stagePlanResp.getPlanNo())
                                    .stageNo(stagePlanResp.getCurrStage())
                                    .leftAmount(stagePlanResp.getLeftAmount())
                                    .build(), Collectors.toList())));
            bankMap = stagePlanDomList.stream().collect(Collectors.toMap(StagePlanDom::getOrderNo, StagePlanDom::getAssetBank, (key1, key2) -> key1));
        }

        return PendingRepayOrderInfo.builder()
                .uid(uid)
                .stagePlanMap(stagePlanMap)
                .bankMap(bankMap)
                .build();
    }


    /**
     * 填充bank,assertId
     *
     * @param uid
     * @param repaymentList
     * @param repaymentType
     * @param repayCheckResp
     */
    public void fillSignBank(String uid, List<String> repaymentList, String repaymentType, PackRepayCheckResp repayCheckResp) {
        List<StagePlanDom> stagePlanDomList = Lists.newArrayList();
        if (PendingRepaymentTypeEnum.TOTAL.name().equals(repaymentType)) {
            StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                    .fetchPendingPlan(true)
                    .orderNoList(repaymentList)
                    .uid(uid)
                    .build();
            // 查询tradeOrder 订单分期查询
            stagePlanDomList = tradeOrderDelegator.queryStagePlan(stagePlanQueryReq);
        } else {
            List<StagePlanDom> stagePlanDoms = queryLendingStagePlanMemoizationService.get(uid);
            for (String stagePlanNo : repaymentList) {
                List<StagePlanDom> planDoms = stagePlanDoms.stream().filter(stagePlanDom -> stagePlanDom.getPlanNo().equals(stagePlanNo)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(planDoms)) {
                    stagePlanDomList.add(planDoms.get(0));
                }
            }
        }

        if (CollectionUtils.isNotEmpty(stagePlanDomList)) {
            for (StagePlanDom stagePlanDom : stagePlanDomList) {
                if (StringUtils.isNotEmpty(stagePlanDom.getAssetBank()) && assetBankConfigService.requireProtocolPayment(stagePlanDom.getAssetBank(), stagePlanDom.getAssetProductId())) {
                    repayCheckResp.setBank(stagePlanDom.getAssetBank());
                    repayCheckResp.setAssetId(stagePlanDom.getAssetProductId());
                    log.info("get stagePlanDom assertId {} {} {}", stagePlanDom.getOrderNo(), stagePlanDom.getAssetBank(), stagePlanDom.getAssetProductId());
                }
            }
        }

    }
}
