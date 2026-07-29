/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.hbloandeal.service.thirdpay;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.repay.TransDetailBo;
import cn.caijiajia.hbloandeal.common.bo.PreRepaySubmitBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.StagePlanStatusEnum;
import cn.caijiajia.hbloandeal.common.req.PrePayReq;
import cn.caijiajia.hbloandeal.delegator.TradeOrderDelegator;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.PendingRepaymentService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.repay.EarlySettleService;
import cn.caijiajia.hbloandeal.service.repay.RepayAnyService;
import cn.caijiajia.hbloandeal.service.repay.WeChatRepayService;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderInfoResp;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by Harry on 2018/2/1.
 */
@Service
@Slf4j
public class WeChatPackServiceImpl implements IThirdPayService {

    @Autowired
    private TradeOrderDelegator tradeOrderDelegator;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Autowired
    private RepayAnyService repayAnyService;

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private WeChatRepayService weChatRepayService;


    private static final String PARAM_BIZ_CODE_PACK = "THIRD_PAY_PACK";

    @Override
    public Map<String, Object> getPayParam(PrePayReq prePayReq) {
        if (StringUtils.isEmpty(prePayReq.getStageOrderIdList())) {
            throw new CjjClientException(ErrorResponseConstants.STAGE_ORDER_ID_LIST_NOT_NULL_CODE, ErrorResponseConstants.STAGE_ORDER_ID_LIST_NOT_NULL_MSG);
        }
        String uid = prePayReq.getUid();
        List<String> stagePlanNoList = Splitter.on(",").splitToList(prePayReq.getStageOrderIdList());
        QueryPlanListReq queryPlanListDto = QueryPlanListReq.builder()
                .planNoList(stagePlanNoList)
                .uid(uid)
                .build();
        List<StagePlanResp> stagePlanDtoList = loanOrderFeignClient.getPlanInfo(queryPlanListDto);
        if (CollectionUtils.isEmpty(stagePlanDtoList)) {
            throw new CjjClientException(ErrorResponseConstants.CANT_FIND_STAGE_ORDER_CODE, ErrorResponseConstants.CANT_FIND_STAGE_ORDER_MSG);
        }
        checkRepayInOrder(stagePlanDtoList, uid);
        Map<String, Object> orderDetailMap = Maps.newHashMap();
        List<TransDetailBo> transDetailBos = Lists.newArrayList();
        PreRepaySubmitBo weChatPreRepaySubmitBo = weChatRepayService.getActualRepayAmount(uid, stagePlanNoList);
        if (earlySettleService.earlySettleSubmitSupported(uid, stagePlanNoList, PendingRepaymentTypeEnum.THIRTY_DAY.name())) {
            weChatRepayService.buildTransAndOrderDetailBySubmitBo(weChatPreRepaySubmitBo, transDetailBos, orderDetailMap, true);
        } else {
            buildTransAndOrderDetail(uid, stagePlanDtoList, transDetailBos, orderDetailMap);
        }

        Map<String, String> passbackParams = new HashMap<>();
        passbackParams.put("uid", uid);
        passbackParams.put("stagePlanList", prePayReq.getStageOrderIdList());
        passbackParams.put("bizCode", PARAM_BIZ_CODE_PACK);

        Map<String, Object> resultMap = Maps.newHashMap();
        resultMap.put(PARAM_KEY_PRINCIPAL, weChatPreRepaySubmitBo.getActualRepayAmount());
        resultMap.put(PARAM_KEY_PASS_BACK_PARAM, passbackParams);
        resultMap.put(PARAM_KEY_BODY, "还呗-还款");
        resultMap.put(PARAM_CLIENT_IP, prePayReq.getClientIp());
        resultMap.put(PARAM_BIZ_CODE, PARAM_BIZ_CODE_PACK);
        resultMap.put(PARAM_ORDER_DETAIL, orderDetailMap);
        resultMap.put(TRANS_DETAIL, transDetailBos);
        resultMap.put(PARAM_PACK, true) ;
        return resultMap;
    }

    private void checkRepayInOrder(List<StagePlanResp> stagePlanDtoList, String uid) {
        Map<String, List<Integer>> stagePlanMap = stagePlanDtoList.stream().collect(Collectors.groupingBy(StagePlanResp::getOrderNo, Collectors.mapping(StagePlanResp::getStageNo, Collectors.toList())));
        for (String orderNo : stagePlanMap.keySet()) {
            List<Integer> stagePlanNos = stagePlanMap.get(orderNo);
            Collections.sort(stagePlanNos);
            for (int i = 0; i < stagePlanNos.size(); i++) {
                if ((i + 1) < stagePlanNos.size() && !stagePlanNos.contains(stagePlanNos.get(i) + 1)) {
                    throw new CjjClientException(ErrorResponseConstants.REPAY_NOT_IN_TERM_CODE, ErrorResponseConstants.REPAY_NOT_IN_TERM_MSG);
                }
            }
        }
        for (String orderNo : stagePlanMap.keySet()) {
            List<StagePlanDom> stagePlanDoms = tradeOrderDelegator.queryStagePlan(StagePlanQueryReq.builder().uid(uid).orderNo(orderNo).fetchPendingPlan(true).build());

            if (CollectionUtils.isEmpty(stagePlanDoms)) {
                throw new CjjClientException(ErrorResponseConstants.CANT_FIND_STAGE_ORDER_CODE, ErrorResponseConstants.CANT_FIND_STAGE_ORDER_MSG);
            }
            List<String> stageNoList = stagePlanDoms.stream().map(StagePlanDom::getPlanNo).collect(Collectors.toList());
            for (StagePlanDom stagePlan : stagePlanDoms) {
                int planNo = stagePlan.getCurrStage();
                if (planNo < stagePlanMap.get(orderNo).get(0)) {
                    if (!StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getPlanStatus())) {
                        log.warn("未按顺序还款,orderNo:" + orderNo + ",planNo:" + Joiner.on(",").join(stageNoList));
                        throw new CjjClientException(ErrorResponseConstants.REPAY_NOT_IN_TERM_CODE, ErrorResponseConstants.REPAY_NOT_IN_TERM_MSG);
                    }
                }
            }
        }
    }

    private void buildTransAndOrderDetail(String uid, List<StagePlanResp> stagePlanDtoList, List<TransDetailBo> transDetailBos, Map<String, Object> orderDetailMap) {
        if (CollectionUtils.isEmpty(stagePlanDtoList)) {
            return;
        }
        Map<String, List<StagePlanResp>> stagePlanMap = stagePlanDtoList.stream().collect(Collectors.groupingBy(StagePlanResp::getOrderNo));
        for (String orderNo : stagePlanMap.keySet()) {
            List<StagePlanResp> stagePlanDtos = stagePlanMap.get(orderNo);
            List<String> stagePlanNos = stagePlanDtos.stream().map(StagePlanResp::getStagePlanNo).collect(Collectors.toList());
            StageOrderInfoResp stageOrder = loanOrderFeignClient.getStageOrder(orderNo, uid);
            boolean isRepayAny = BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo));
            boolean isContainLastPlan = stagePlanDtos.stream().anyMatch(stagePlanDto -> stagePlanDto.getStageTotal().equals(stagePlanDto.getStageNo()));

            //随借随还且结清
            if (isRepayAny && isContainLastPlan) {
                RepayTrialCalculationResp trialCalculationResp = repayAnyService.repayTrial(uid, stagePlanNos);
                if (trialCalculationResp != null && CollectionUtils.isNotEmpty(trialCalculationResp.getPlanRepayTrialList())) {
                    Map<Integer, Integer> planRepayMap = trialCalculationResp.getPlanRepayTrialList().stream().collect(Collectors.toMap(RepayTrialCalculationResp.PlanRepayTrial::getStageNo, RepayTrialCalculationResp.PlanRepayTrial::getAmount));
                    for (StagePlanResp stagePlanDto : stagePlanDtos) {
                        Integer stageRepayAmount = planRepayMap.get(stagePlanDto.getStageNo());
                        orderDetailMap.put(stagePlanDto.getStagePlanNo(), stageRepayAmount);
                        StagePlanResp stagePlan = loanOrderFeignClient.getRepayInfoStagePlan(stagePlanDto.getStagePlanNo());
                        transDetailBos.add(TransDetailBo.builder()
                                .bizCode(stagePlan.getBank())
                                .packed(true)
                                .stagePlanNo(stagePlan.getStagePlanNo())
                                .amount(stageRepayAmount)
                                .build());
                    }
                }
            } else if (commonService.isSeamless(stageOrder.getBank())) {
                //轻资产处理
                BankStageOrderBo bankGatewayOrder = pendingRepaymentService.getStageOrderFromBankGateway(stageOrder.getBank(), orderNo);
                for (StagePlanResp stagePlanDto : stagePlanDtos) {
                    BankStagePlanBo stagePlanBo = pendingRepaymentService.getSamePlanByStageNo(stagePlanDto.getStageNo(), bankGatewayOrder.getStagePlans());
                    orderDetailMap.put(stagePlanDto.getStagePlanNo(), stagePlanBo.getTotalAmount());
                    transDetailBos.add(TransDetailBo.builder()
                            .bizCode(stageOrder.getBank())
                            .packed(true)
                            .stagePlanNo(stagePlanDto.getStagePlanNo())
                            .amount(stagePlanBo.getTotalAmount())
                            .build());
                }
            } else {
                for (StagePlanResp stagePlanDto : stagePlanDtos) {
                    orderDetailMap.put(stagePlanDto.getStagePlanNo(), stagePlanDto.getLeftAmount());
                    transDetailBos.add(TransDetailBo.builder()
                            .bizCode(stageOrder.getBank())
                            .packed(true)
                            .stagePlanNo(stagePlanDto.getStagePlanNo())
                            .amount(stagePlanDto.getLeftAmount())
                            .build());
                }
            }
        }
    }
}