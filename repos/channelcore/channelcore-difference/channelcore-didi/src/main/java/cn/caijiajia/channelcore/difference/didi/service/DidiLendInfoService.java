package cn.caijiajia.channelcore.difference.didi.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendDetailQueryResponse;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendQueryResponse;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendSubmitRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendTrialResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

import static cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant.EXCEED_STATUS_M0;
import static cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant.RouteName_Code;
import static cn.caijiajia.limit.common.constant.StageOrderStatus.PAY_OFF;

@Service
@Slf4j
public class DidiLendInfoService {

    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private RepayPlanServiceImpl repayPlanService;
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;


    /**
     * 获取借款详情--还款计划列表
     *
     */
    public Map getRepayPlanInfos(String loanOrderId, OrderInfoResp orderInfoResp){
        String orderInfoRespStr=JSON.toJSONString(orderInfoResp);
        log.info("DDJR 获取借款详情--还款计划列表 loanOrderId={},orderInfoResp={}",loanOrderId,orderInfoRespStr);
        Map<String,Object> map=new HashMap();
        if(orderInfoResp!=null && CollectionUtils.isNotEmpty(orderInfoResp.getPlans())){

            //总金额（分）
            int totalAmount=0;

            //本金（分）
            int principal=0;

            //利息（分）
            int fee=0;

            //罚息（分） = hb(罚息) +hb(滞纳金)
            int penalty=0;

            //担保费
            int guaranteeFee=0;


            //剩余 总金额（分）
            int leftTotalAmount=0;

            //剩余 本金（分）
            int leftPrincipal=0;

            //剩余 利息（分）
            int leftFee=0;

            //剩余 罚息（分）
            int leftPenalty=0;

            //剩余 担保费
            int leftGuaranteeFee=0;


            //repayPlanList 供 借款记录详情查询 使用
            List<DidiLendDetailQueryResponse.RepayPlan> repayPlanList=new ArrayList<>();

            //  供 借款提交/借款结果查询/推送 使用
            List<DidiLendSubmitRequest.RepayPlan> submitRepayPlanList=new ArrayList<>();
            //分期计划
            for(OrderPlanResp orderPlanResp:orderInfoResp.getPlans()){
                // 逾期天数
                int overdueDays=DateUtil.getDiffDays(orderPlanResp.getRepaymentDate(),new Date());
                repayPlanList.add(
                        DidiLendDetailQueryResponse.RepayPlan.builder()
//                                .loanNumber(orderPlanResp.getStageNo())
//                                .repayPlanBeginDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(this.interestStartDate(orderPlanResp.getRepaymentDate())))
//                                .repayPlanEndDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(orderPlanResp.getRepaymentDate()))
//                                .residualPrincipal(0)

                                .loanOrderId(loanOrderId)
                                .durationNum(orderPlanResp.getStageNo())
                                .planBeginTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(this.interestStartDate(orderPlanResp.getRepaymentDate())))
                                .planEndTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(orderPlanResp.getRepaymentDate()))
                                //借款金额
                                .loanAmountInfo(
                                        DidiLendTrialResponse.AmountInfo.builder()
                                                .totalAmount(orderPlanResp.getAmount())
                                                .principal(orderPlanResp.getPrincipal())
                                                .interest(orderPlanResp.getFee())
                                                .principalPenalty(orderPlanResp.getInterest() + orderPlanResp.getLateFee())
                                                .interestPenalty(0)
                                                .insuranceFee(0)
                                                .guaranteeConsultFee(0)
                                                .guaranteeFee(orderPlanResp.getWarrantyFee())
                                                .build()
                                )
                                //待还金额
                                .needPayAmountInfo(
                                        DidiLendTrialResponse.AmountInfo.builder()
                                                .totalAmount(orderPlanResp.getLeftAmount())
                                                .principal(orderPlanResp.getLeftPrincipal())
                                                .interest(orderPlanResp.getLeftFee())
                                                .principalPenalty(orderPlanResp.getLeftInterest() + orderPlanResp.getLeftLateFee())
                                                .interestPenalty(0)
                                                .insuranceFee(0)
                                                .guaranteeConsultFee(0)
                                                .guaranteeFee(orderPlanResp.getLeftWarrantyFee())
                                                .build()
                                )
                                //已还金额
                                .paidAmountInfo(
                                        DidiLendTrialResponse.AmountInfo.builder()
                                                .totalAmount(orderPlanResp.getAmount()-orderPlanResp.getLeftAmount())
                                                .principal(orderPlanResp.getPrincipal()-orderPlanResp.getLeftPrincipal())
                                                .interest(orderPlanResp.getFee()-orderPlanResp.getLeftFee())
                                                .principalPenalty(orderPlanResp.getInterest() + orderPlanResp.getLateFee()
                                                        -orderPlanResp.getLeftInterest()
                                                        -orderPlanResp.getLeftLateFee())
                                                .interestPenalty(0)
                                                .insuranceFee(0)
                                                .guaranteeConsultFee(0)
                                                .guaranteeFee(orderPlanResp.getWarrantyFee()-orderPlanResp.getLeftWarrantyFee())
                                                .build()
                                )
                                .clearFlag(PAY_OFF.name().equals(orderPlanResp.getLendStatus())?1:0)
                                .overdueFlag(EXCEED_STATUS_M0.equals(orderPlanResp.getExceedStatus())?0:1)
                                .repayable(overdueDays<0?0:1)
                                .overdueDays(overdueDays)
                                .build()
                );

                // 供借款提交接口用
                submitRepayPlanList.add(
                        DidiLendSubmitRequest.RepayPlan.builder()
                        .loanNumber(orderPlanResp.getStageNo())
                        .repayPlanBeginDate(new SimpleDateFormat("yyyy-MM-dd").format(this.interestStartDate(orderPlanResp.getRepaymentDate())))
                        .repayPlanEndDate(new SimpleDateFormat("yyyy-MM-dd").format(orderPlanResp.getRepaymentDate()))
                        .residualPrincipal(orderInfoResp.getPrincipal()-principal)
                        .loanAmountInfo(
                                DidiLendTrialResponse.AmountInfo.builder()
                                        .totalAmount(orderPlanResp.getAmount())
                                        .principal(orderPlanResp.getPrincipal())
                                        .interest(orderPlanResp.getFee())
                                        .principalPenalty(orderPlanResp.getInterest() + orderPlanResp.getLateFee())
                                        .interestPenalty(0)
                                        .insuranceFee(0)
                                        .guaranteeConsultFee(0)
                                        .guaranteeFee(orderPlanResp.getWarrantyFee())
                                        .build()
                        )
                        .build()
                );

                // 各项总数值（订单维度=每期求和）
                totalAmount+=orderPlanResp.getAmount();
                principal+=orderPlanResp.getPrincipal();
                fee+=orderPlanResp.getFee();
                penalty+=orderPlanResp.getInterest() + orderPlanResp.getLateFee();
                guaranteeFee+=orderPlanResp.getWarrantyFee();

                // 各项剩余(待还)总数值（订单维度=每期求和）
                leftTotalAmount+=orderPlanResp.getLeftAmount();
                leftPrincipal+= orderPlanResp.getLeftPrincipal();
                leftFee+=orderPlanResp.getLeftFee();
                leftPenalty+=orderPlanResp.getLeftInterest() + orderPlanResp.getLeftLateFee();
                leftGuaranteeFee+=orderPlanResp.getLeftWarrantyFee();

            }


            /**总贷款金额，单位分**/
            DidiLendTrialResponse.AmountInfo totalLoanAmountInfo=DidiLendTrialResponse.AmountInfo.builder()
                    .totalAmount(totalAmount)
                    .principal(principal)
                    .interest(fee)
                    .principalPenalty(penalty)
                    .interestPenalty(0)
                    .insuranceFee(0)
                    .guaranteeConsultFee(0)
                    .guaranteeFee(guaranteeFee)
                    .build();


            /**总待还金额**/
            DidiLendTrialResponse.AmountInfo totalNeedPayAmountInfo=DidiLendTrialResponse.AmountInfo.builder()
                    .totalAmount(leftTotalAmount)
                    .principal(leftPrincipal)
                    .interest(leftFee)
                    .principalPenalty(leftPenalty)
                    .interestPenalty(0)
                    .insuranceFee(0)
                    .guaranteeConsultFee(0)
                    .guaranteeFee(leftGuaranteeFee)
                    .build();


            /** 总已还金额= 总贷款金额 - 总待还金额  **/
            DidiLendTrialResponse.AmountInfo totalPaidAmountInfo=DidiLendTrialResponse.AmountInfo.builder()
                    .totalAmount(totalAmount-leftTotalAmount)
                    .principal(principal-leftPrincipal)
                    .interest(fee-leftFee)
                    .principalPenalty(penalty-leftPenalty)
                    .interestPenalty(0)
                    .insuranceFee(0)
                    .guaranteeConsultFee(0)
                    .guaranteeFee(guaranteeFee-leftGuaranteeFee)
                    .build();


            map.put("repayPlanList",repayPlanList);
            map.put("submitRepayPlanList",submitRepayPlanList);
            map.put("totalLoanAmountInfo",totalLoanAmountInfo);
            map.put("totalNeedPayAmountInfo",totalNeedPayAmountInfo);
            map.put("totalPaidAmountInfo",totalPaidAmountInfo);
        }
        return map;
    }

    /**
     * 起息日: 以还款日减一个月加一天为本期的按月计息的起息日
     *
     */
    private Date interestStartDate(Date repaymentAt) {

        LocalDate interestStartDate = repaymentAt.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .plusMonths(-1)
                .plusDays(1);
        return Date.from(interestStartDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }


    /**
     * 借还详情--> 供 借款结果查询/推送 使用
     *
     */
    public DidiLendQueryResponse getLendInfo() {
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get("serviceDataOrder");

        int loanStatus = this.getLendStatus(lendOrder.getLoanStatus());
        UserInfo userInfo = userInfoWrapMapper.queryByCuid(lendOrder.getCuid());
        LendOrderExt lendOrderExt=lendOrderExtWrapMapper.queryExtBySerialAndChannel(lendOrder.getSerial(),RouteName_Code);
        //实际放款方列表
        List<DidiLendQueryResponse.RealFund> realFundsList = new ArrayList<>();
        if(lendOrderExt!=null){
            realFundsList.add(
                    DidiLendQueryResponse.RealFund.builder()
                            .realFundsName(lendOrderExt.getAssetId())
                            .realFundsRatio(1000000)
                            .build()
            );
        }

        UserApplyLog applyLog = userApplyLogWrapMapper.getUserApplyLogByUidLatest(userInfo.getUid(), userInfo.getChannel());
        JSONObject json = JSON.parseObject(applyLog.getApplyInfo());
        DidiLendQueryResponse.DidiLendQueryResponseBuilder didiRespBuilder = DidiLendQueryResponse.builder();
        didiRespBuilder
                .loanOrderId(lendOrder.getSerial())
                .loanAmount(lendOrder.getAmount())
                .totalInstallment(lendOrder.getStage())
                .interestType(2)
                .realFundsList(realFundsList)
                .name(userInfo.getName())
                .idNo(json.getJSONObject("userBaseInfoBO").getString("identificationNo"))
                .bankCardNo(lendOrder.getBankCardNo())
                .mobile(userInfo.getMobile())
                .status(loanStatus);
        if (loanStatus==1) {
            //查询还款计划
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
            Map repayInfos = this.getRepayPlanInfos(lendOrder.getSerial(), orderInfoResp);
            List<DidiLendSubmitRequest.RepayPlan> repayPlanList = JSONArray.parseArray(JSONObject.toJSONString(repayInfos.get("submitRepayPlanList")) , DidiLendSubmitRequest.RepayPlan.class);
            didiRespBuilder
                    //日利率
					.loanRating(NumberUtil.transNum(orderInfoResp.getAnnualFeeRate(),BigDecimal.valueOf(365),BigDecimal.valueOf(10000)))
                    //日罚息利率
					.penaltyInterestRate(NumberUtil.transNum(orderInfoResp.getInterestRate(),BigDecimal.valueOf(1),BigDecimal.valueOf(10000)))
                    .issueTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(lendOrder.getLentTime()))
                    .tranSerNum(lendOrder.getSerial())
                    .repayPlanList(repayPlanList)
                    .build();
        }
        if(loanStatus==2){
            didiRespBuilder
                    .code("22001")
                    .message(lendOrder.getMessage());
        }
        return didiRespBuilder.build();

    }


    // 转 订单状态
    public int getLendStatus(String loanStatus){
        LendOrderStatusEnum lendOrderStatusEnum=LendOrderStatusEnum.valueOf(loanStatus);
        switch (lendOrderStatusEnum){
            case CREATED:
                return 3;
            case PROCESSING:
                return 3;
            case LEND_SUCCESS:
                return 1;
            case PAY_OFF:
                return 1;
            case LEND_FAIL:
                return 2;
            case SUBMIT_FAIL:
                return 2;
            default:
                return 3;
        }
    }





}
