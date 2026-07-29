package cn.caijiajia.repayengine.service.impl.repay.bill.handler;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.constant.RepayWayEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.client.feign.PersonasClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.domain.StagePlanBO;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.UserRealInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.impl.repay.function.RepaymentHelper;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * @author liMingLiang
 * @date 2018/11/29
 */
@Service
@Slf4j
public class RepaymentBillSplitter {


    @Autowired
    private LoanClient loanClient;


    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private PersonasClient personasClient;

    @Autowired
    private RepaymentHelper repaymentHelper;


    @Autowired
    private RepayEngineFunctions functions;


    /**
     * 直接获取拆分金额并进行拆分处理，直接调用payment扣款时使用
     */
    public List<Integer> splitByAmount(String uid, BankEnum assetBank, Integer amount, String cardNo, DeductBillExtInfo extInfo) {
        if (amount == null || amount < 0) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_SPLIT_AMOUNT_NOT_EQUAL, amount + "");
        }
        if (amount == 0) {
            return Lists.newArrayList();
        }
        String bizCode = functions.getPaymentBizCode(extInfo, assetBank);
        return splitAmount(uid, amount, cardNo, bizCode);
    }

    public List<Integer> safetySplitByAmount(String uid, Integer amount, String cardNo, String bizCode) {
        Preconditions.checkArgument(StringUtils.isNotBlank(uid), "uid 不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(cardNo), "cardNo 不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(bizCode), "bizCode 不能为空");
        Preconditions.checkArgument(amount > 0, "amount 不能为空");

        UserApplyInfoResp userApplyInfoResp = personasClient.getUserApplyInfoByUid(uid);
        UserRealInfo userRealInfo = UserRealInfo.builder()
                .uid(userApplyInfoResp.getUid())
                .name(userApplyInfoResp.getName())
                .idNo(userApplyInfoResp.getIdentificationNo())
                .build();
        return splitAmount(uid, amount, cardNo, bizCode, userRealInfo);
    }

    private List<Integer> splitAmount(String uid, Integer amount, String cardNo, String bizCode) {
        UserApplyInfoResp userApplyInfoResp =
                personasClient.getUserApplyInfoByUid(uid);
        UserRealInfo userRealInfo = null;
        if (userApplyInfoResp != null) {
            userRealInfo = UserRealInfo.builder()
                    .uid(userApplyInfoResp.getUid())
                    .name(userApplyInfoResp.getName())
                    .idNo(userApplyInfoResp.getIdentificationNo())
                    .build();
        }
        return splitAmount(uid, amount, cardNo, bizCode, userRealInfo);
    }

    private List<Integer> splitAmount(String uid, Integer amount, String cardNo, String bizCode, UserRealInfo userRealInfo) {
        Map<String, Object> preResult = paymentClient.preUserPay(userRealInfo, amount, bizCode, cardNo);
        List<Integer> splitAmountList = repaymentHelper.getSplitAmountV2(uid, cardNo, amount, preResult);
        if (CollectionUtils.isEmpty(splitAmountList)) {
            return Lists.newArrayList(amount);
        }
        return splitAmountList;
    }


    public PreRepayReq buildPreRepayReq(String uid, String cardNo, List<String> stagePlanNoList, BankEnum assetBank, Integer amount, Map<String, List<StagePlanItem>> stageOrderItemMap, DeductBillExtInfo deductBillExtInfo, RepayWay repayWay) {
        Map<String, String> orderBizTypeMap = getOrderBizTypeMap(stageOrderItemMap, deductBillExtInfo);
        List<StagePlanBO> stagePlanDtoList =
                loanClient.getStagePlansByStagePlanNos(uid, stagePlanNoList);
        List<RepayReq.StagePlanBo> planBoList = new ArrayList<>();
        for (StagePlanBO plan : stagePlanDtoList) {
            Integer totalStage = Integer.parseInt(plan.getStagePlanNo().substring(plan.getStagePlanNo().length() - 4, plan.getStagePlanNo().length() - 2));
            planBoList.add(RepayReq.StagePlanBo.builder()
                    .fee(plan.getLeftFee())
                    .interest(plan.getLeftInterest())
                    .lateFee(plan.getLeftLateFee())
                    .principal(plan.getLeftPrincipal())
                    .stage(plan.getStageNo())
                    .totalStage(totalStage)
                    .stageOrderNo(plan.getOrderNo())
                    .totalAmount(plan.getLeftAmount())
                    .build());
        }
        return PreRepayReq.builder()
                .bank(assetBank.name())
                .cardNo(cardNo)
                .repayTotal(amount)
                .repayTypeEnum(RepayTypeEnum.ONLINE)
                .stagePlans(planBoList)
                .uid(uid)
                .orderBizTypeMap(orderBizTypeMap)
                .repayWayEnum(repayWay != null ? RepayWayEnum.valueOf(repayWay.name()) : null)
                .build();
    }

    private Map<String, String> getOrderBizTypeMap(Map<String, List<StagePlanItem>> stageOrderItemMap, DeductBillExtInfo deductBillExtInfo) {
        Map<String, String> orderBizTypeMap = Maps.newHashMap();
        if (deductBillExtInfo != null) {
            if (BizTypeTag.hasRepayAnyTag(StringUtils.join(deductBillExtInfo.fetchTagList(), ','))) {
                for (String stageOrderNo : stageOrderItemMap.keySet()) {
                    orderBizTypeMap.put(stageOrderNo, BizTypeTag.REPAY_ANY);
                }
            }
        }
        return orderBizTypeMap;
    }
}
