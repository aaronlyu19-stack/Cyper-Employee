package cn.caijiajia.repayengine.service.repay.repaytrialformer;

import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.couponfront.common.req.CouponVerifyReq;
import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.couponfront.common.vo.StagePlan;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum;
import cn.caijiajia.feecalculator.common.constant.TrialDeductTypeEnum;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.PayOffOrderBo;
import cn.caijiajia.feecalculator.common.v2.bo.PayOffPlanBo;
import cn.caijiajia.feecalculator.common.v2.resp.repay.*;
import cn.caijiajia.feecalculator.common.v3.bo.BankComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReqV3;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialRespV3;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.domain.bo.StageOrderTrialResult;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @desc: 还款试算 V3 处理工具类
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/12/25 15:56
 **/
@Slf4j
@Service("repayTrialV3Tool")
public class RepayTrialV3Tool {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;
    @Autowired
    private LoanClient loanClient;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private RepayEngineFunctions functions;

    /**
     * 初始化账期制试算处理类
     *
     * @param req RepayTrialReqV3
     * @return RepayTrialReqV3
     */
    public RepayTrialBoV3 initRepayTrialBo4Bill(RepayTrialReqV3 req) {

        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(req.getUid())
                .sceneCode(req.getSceneCode())
                .bizSerial(req.getBizSerial())
                .repayCategory(req.getRepayCategory())
                .build();

        if (CollectionUtils.isNotEmpty(req.getBillRepayTrialList())) {
            repayTrialBo.setBillNoList(req.getBillRepayTrialList().stream().map(RepayTrialReqV3.BillRepayTrial::getBillNo).collect(Collectors.toList()));
        }
        //更新还享花订单信息
        if (CollectionUtils.isNotEmpty(req.getStageRepayTrialList())) {
            repayTrialBo.setStageOrderNoList(req.getStageRepayTrialList().stream().map(RepayTrialReqV3.StageRepayTrial::getStageOrderNo).distinct().collect(Collectors.toList()));
            repayTrialBo.setStagePlanNoList(req.getStageRepayTrialList().stream().map(RepayTrialReqV3.StageRepayTrial::getStagePlanNo).distinct().collect(Collectors.toList()));
        }

        repayTrialBo.setBusinessTypeList(Lists.newArrayList(BusinessTypeEnum.ENJOY_PAY,BusinessTypeEnum.FUN_PAY));
        repayTrialBo.setStageOrderStatusList(Lists.newArrayList(StageOrderStatus.LENDING, StageOrderStatus.EXCEED));
        //更新订单信息
        refreshRepayTrialBoOrderInfo(repayTrialBo);

        if(configFunctions.checkNewHeavyRepayGray(RepayCategory.BILL.name(),req.getUid())){
            Map<String,String> extMap = Maps.newHashMap();
            extMap.put(CommonConst.GRAY_FLAG, CommonConst.V4_FLOW);
            repayTrialBo.setExtraMap(extMap);
        }
        return repayTrialBo;
    }

    /**
     * 初始化账期制试算处理类
     *
     * @param req RepayTrialReqV3
     * @return RepayTrialBoV3
     */
    public RepayTrialBoV3 initRepayTrialBo4Stage(RepayTrialReqV3 req) {

        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(req.getUid())
                .sceneCode(req.getSceneCode())
                .bizSerial(req.getBizSerial())
                .repayCategory(req.getRepayCategory())
                .repayReqAmount(req.getRepayAmount())
                .trialSubType(req.getTrialSubType())
                .build();

        // 要试算的订单号列表
        List<String> stageOrderNoList = req.getStageRepayTrialList().stream().map(RepayTrialReqV3.StageRepayTrial::getStageOrderNo).distinct().collect(Collectors.toList());

        // 要试算的分期号列表
        List<String> stagePlanNoList = req.getStageRepayTrialList().stream().filter(item -> StringUtils.isNotBlank(item.getStagePlanNo())).map(RepayTrialReqV3.StageRepayTrial::getStagePlanNo).distinct().collect(Collectors.toList());

        repayTrialBo.setStageOrderNoList(stageOrderNoList);
        repayTrialBo.setStagePlanNoList(stagePlanNoList);
        repayTrialBo.setBusinessTypeList(null);
        repayTrialBo.setStageOrderStatusList(Lists.newArrayList(StageOrderStatus.LENDING, StageOrderStatus.EXCEED));

        //更新订单信息
        refreshRepayTrialBoByStage(repayTrialBo);
        if(CollectionUtils.isEmpty(stagePlanNoList)){
            repayTrialBo.getStageOrderWrapperList().forEach( stageOrderWrapper -> {
                stageOrderWrapper.getStagePlanList().removeIf(item -> StagePlanStatus.PAY_OFF.name().equals(item.getLendStatus()));
                stageOrderWrapper.getPlanInfoList().removeIf(item -> StagePlanStatus.PAY_OFF.name().equals(item.getLendStatus()));
            });
        }

        refreshExtMap(repayTrialBo);
        return repayTrialBo;
    }

    private void refreshExtMap(RepayTrialBoV3 repayTrialBo) {
        //不在灰度内，直接返回，不传新流程标识
        if(!configFunctions.checkNewHeavyRepayGray(RepayCategory.STAGE.name(),repayTrialBo.getUid())){
            return;
        }
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        List<String> productCdList = stageOrderWrapperList.stream().map(StageOrderWrapper::getProductCd).distinct().collect(Collectors.toList());
        //既不存在小贷+担保的，也不存在灵活还款的，传新流程标识
        if(stageOrderWrapperList.stream().noneMatch(item -> configFunctions.focusLoanCore(item.getBank(), item.getAssetId()))
                    && productCdList.stream().noneMatch(item -> functions.checkFreeRepayByProductCd(item))){
            Map<String,String> extMap = Maps.newHashMap();
            extMap.put(CommonConst.GRAY_FLAG, CommonConst.V4_FLOW);
            repayTrialBo.setExtraMap(extMap);
            return;
        }

        //全部小贷+担保的，直接返回，不传新流程标识
        if(stageOrderWrapperList.stream().allMatch(item -> configFunctions.focusLoanCore(item.getBank(), item.getAssetId()))){
            return;
        }
        //即存在小贷+担保，也存在其它的，抛异常
        if(stageOrderWrapperList.stream().anyMatch(item -> configFunctions.focusLoanCore(item.getBank(), item.getAssetId()))){
            throw REExceptionUtils.newClientException(ErrorCode.BATCH_REPAY_LIMITED_BY_ASSET_DURING_GRAY);
        }
        //灵活还款订单，直接返回，不传新流程标识
        if(productCdList.stream().allMatch(item -> functions.checkFreeRepayByProductCd(item))){
            return;
        }
        //即存在灵活还款订单，也存在其它的，抛异常
        if(productCdList.stream().anyMatch(item -> functions.checkFreeRepayByProductCd(item))){
            throw REExceptionUtils.newClientException(ErrorCode.BATCH_REPAY_LIMITED_BY_ASSET_DURING_GRAY);
        }
        //其他场景，传新流程标识
        Map<String,String> extMap = Maps.newHashMap();
        extMap.put(CommonConst.GRAY_FLAG, CommonConst.V4_FLOW);
        repayTrialBo.setExtraMap(extMap);
    }

    /**
     * 更新账期制试算处理类
     *
     * @param req               RepayTrialReqV3
     * @param repayTrialBo      RepayTrialBoV3
     * @param couponWrapperList List<CouponWrapper>
     * @param accountWrapper    AccountWrapper
     */
    public void refreshRepayTrialBo4Bill(RepayTrialReqV3 req, List<CouponWrapper> couponWrapperList, AccountWrapper accountWrapper, RepayTrialBoV3 repayTrialBo) {
        repayTrialBo.setUid(req.getUid());
        repayTrialBo.setBizSerial(req.getBizSerial());
        repayTrialBo.setRepayReqAmount(req.getRepayAmount());
        repayTrialBo.setRepayCategory(req.getRepayCategory());
        repayTrialBo.setCouponWrapperList(couponWrapperList);
        repayTrialBo.setAccountWrapper(accountWrapper);
    }

    /**
     * 更新要试算的订单信息
     *
     * @param repayTrialBo RepayTrialBoV3
     */
    public void refreshRepayTrialBoByStage(RepayTrialBoV3 repayTrialBo) {
        //查询需要试算的分期向前
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayTrialBo.getUid(),
                repayTrialBo.getStageOrderNoList(), repayTrialBo.getStagePlanNoList(), ContractQueryRangeEnum.BNP.getRange(),
                null, repayTrialBo.getBusinessTypeList(),
                repayTrialBo.getStageOrderStatusList());

        //查询出来的所有的分期应该属于同一账期，不能跨账期还款
        if (RepayCategory.isBill(repayTrialBo.getRepayCategory())) {
            //因为核心查询不支持按照账期查询，查询结果把不属于当前账期的分期过滤掉
            //本次账期的分期列表
            List<StageOrderWrapper.StagePlan> stagePlanWrapperList = Lists.newArrayList();
            stageOrderWrapperList.forEach(
                    stageOrderWrapper -> {
                        List<StageOrderWrapper.StagePlan> stagePlanList = stageOrderWrapper.getStagePlanList().stream().filter(item -> ObjectUtils.isEmpty(repayTrialBo.getBillNo()) || item.getBillCycle().equals(repayTrialBo.getBillNo())).collect(Collectors.toList());
                        stageOrderWrapper.setStagePlanList(stagePlanList);
                        stagePlanWrapperList.addAll(stagePlanList);
                    }
            );

            //校验是否还存在跨账期还款的情况
            List<String> billCycleStream = stagePlanWrapperList.stream().map(StageOrderWrapper.StagePlan::getBillCycle).distinct().collect(Collectors.toList());
            if (billCycleStream.size() != 1) {
                RE_LOG.info(String.format("当前账期[%s]待还款分期号:%s", repayTrialBo.getBillNo(), stagePlanWrapperList.stream().map(StageOrderWrapper.StagePlan::getStagePlanNo).collect(Collectors.toList()).toString()));
                throw REExceptionUtils.newClientException(ErrorCode.BILLS_NOT_EXIST_OR_NOT_SUPPORT, JSON.toJSONString(billCycleStream));
            }

            repayTrialBo.setBillNo(billCycleStream.get(0));
        }
        repayTrialBo.setStageOrderWrapperList(stageOrderWrapperList);
    }

    /**
     * 更新要试算的订单信息
     *
     * @param repayTrialBo RepayTrialBoV3
     */
    public void refreshRepayTrialBoOrderInfo(RepayTrialBoV3 repayTrialBo) {
        //查询需要试算的分期向前
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listRepayStageOrderWrapper(repayTrialBo.getUid(),
                repayTrialBo.getStageOrderNoList(), repayTrialBo.getStagePlanNoList(), ContractQueryRangeEnum.BNP.getRange(),
                null, repayTrialBo.getBusinessTypeList(),
                repayTrialBo.getStageOrderStatusList(),CommonConst.FLAG_Y);

        if (RepayCategory.isBill(repayTrialBo.getRepayCategory())) {
            //因为核心查询不支持按照账期查询，查询结果把不属于当前账期的分期过滤掉
            //本次还款账期的分期列表
            List<StageOrderWrapper.StagePlan> stagePlanWrapperList = Lists.newArrayList();
            stageOrderWrapperList.forEach(
                    stageOrderWrapper -> {
                        List<StageOrderWrapper.StagePlan> stagePlanList = stageOrderWrapper.getStagePlanList().stream().
                                filter(item -> CollectionUtils.isEmpty(repayTrialBo.getBillNoList()) || repayTrialBo.getBillNoList().contains(item.getBillCycle())).collect(Collectors.toList());
                        stageOrderWrapper.setStagePlanList(stagePlanList);
                        stagePlanWrapperList.addAll(stagePlanList);
                    }
            );

            //获取账期号集合
            List<String> billNoList = stagePlanWrapperList.stream().map(StageOrderWrapper.StagePlan::getBillCycle).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(billNoList)) {
                throw REExceptionUtils.newClientException(ErrorCode.BILLS_NOT_EXIST_OR_NOT_SUPPORT, JSON.toJSONString(repayTrialBo.getBillNoList()));
            }
            repayTrialBo.setBillNoList(billNoList);
        }
        repayTrialBo.setStageOrderWrapperList(stageOrderWrapperList);
    }
    /**
     * 构建调用 CouponFront 请求入参
     *
     * @param repayTrialBo repayTrialBo
     * @return CouponVerifyReq
     */
    public CouponVerifyReq convert2CouponVerifyReq(RepayTrialBoV3 repayTrialBo) {
        List<StageOrderWrapper.StagePlan> stagePlanList = new ArrayList<>();
        repayTrialBo.getStageOrderWrapperList().forEach(item -> stagePlanList.addAll(item.getStagePlanList()));
        return CouponVerifyReq.builder()
                .uid(repayTrialBo.getUid())
                .couponList(convert2CouponList(repayTrialBo.getCouponWrapperList()))
                .repayCategory(repayTrialBo.getRepayCategory().name())
                .repayAmount(repayTrialBo.getTotalLeftAmount())
                .stagePlanList(ConvertUtils.convertByMapper(stagePlanList, StagePlan.class, modelMapper))
                .build();
    }


    /**
     * 构建优惠券校验结果对象
     *
     * @param repayTrialBo     RepayTrialBoV3
     * @param couponVerifyResp CouponVerifyResp
     * @return List<CouponVerifyResp.CouponVerify>
     */
    private List<CouponVerifyResp.CouponVerify> convert2couponVerifyResp(CouponVerifyResp couponVerifyResp, RepayTrialBoV3 repayTrialBo) {
        List<CouponVerifyResp.CouponVerify> couponVerifyList = couponVerifyResp != null ? couponVerifyResp.getCouponVerifyList() : Lists.newArrayList();

        if (CollectionUtils.isEmpty(couponVerifyList)) {
            return Lists.newArrayList();
        }
        List<CouponWrapper> couponWrapperList = repayTrialBo.getCouponWrapperList();
        Map<String, CouponWrapper> couponWrapperMap = couponWrapperList.stream().collect(Collectors.toMap(CouponWrapper::getCouponId, Function.identity()));
        if (couponWrapperMap.isEmpty()) {
            return couponVerifyList;
        }
        couponVerifyList.forEach(obj -> {
            Coupon coupon = obj.getCoupon();
            CouponWrapper couponWrapper = couponWrapperMap.get(coupon.getCouponId());
            if (couponWrapper != null) {
                coupon.setUseConditions(couponWrapper.getUseConditions());
                coupon.setApplyToApp(couponWrapper.getApplyToApp());
            }
        });
        return couponVerifyList;
    }

    /**
     * Coupon 互转处理方法
     *
     * @param couponWrapperList RepayEngine Coupon 对象
     * @return ProductConfig Coupon 对象
     */
    private List<Coupon> convert2CouponList(List<CouponWrapper> couponWrapperList) {
        List<Coupon> couponList = Lists.newArrayList();
        couponWrapperList.forEach(item -> {
            Coupon coupon = new Coupon();
            coupon.setCouponTypeEnum(item.getType());
            coupon.setCouponId(item.getCouponId());
            couponList.add(coupon);
        });
        return couponList;
    }

    /**
     * 试算过程对象转换成接口响应对象-分期制
     *
     * @param repayTrialBo 还款试算处理对象
     * @return V3还款试算响应报文
     */
    public RepayTrialRespV3 convert2RepayTrialRespV3(RepayTrialBoV3 repayTrialBo) {
        return RepayTrialRespV3.builder()
                .uid(repayTrialBo.getUid())
                .bizSerial(repayTrialBo.getBizSerial())
                .totalLeftAmount(repayTrialBo.getTotalLeftAmount())
                .repayAmount(repayTrialBo.getRepayRespAmount())
                .rebateAmount(repayTrialBo.getRebateRespAmount())
                .refundAmount(repayTrialBo.getRefundRespAmount())
                .orderRepayTrialList(repayTrialBo.getOrderRepayTrialList())
                .paymentTypeList(convert2PaymentTypesList(repayTrialBo))
                .build();
    }

    /**
     * 试算过程对象转换成接口响应对象-账期制
     *
     * @param repayTrialBo            还款试算处理对象
     * @param repaymentTrialRespV3Map 还款试算结果
     * @param couponVerifyResp        优惠券校验结果
     * @return V3还款试算响应报文
     */
    public RepayTrialRespV3 convert2RepayTrialRespV3(RepayTrialBoV3 repayTrialBo, Map<String, RepaymentTrialRespV3> repaymentTrialRespV3Map, CouponVerifyResp couponVerifyResp) {
        return RepayTrialRespV3.builder()
                .uid(repayTrialBo.getUid())
                .bizSerial(repayTrialBo.getBizSerial())
                .totalLeftAmount(repayTrialBo.getTotalLeftAmount())
                .repayAmount(repayTrialBo.getRepayRespAmount())
                .rebateAmount(repayTrialBo.getRebateRespAmount())
                .orderRepayTrialList(repayTrialBo.getOrderRepayTrialList())
                .paymentTypeList(convert2PaymentTypesList(repayTrialBo, repaymentTrialRespV3Map))
                .couponVerifyList(convert2couponVerifyResp(couponVerifyResp, repayTrialBo))
                .build();
    }

    /**
     * 入账试算结果报文类型转换（V3->V2）
     *
     * @param repaymentTrialRespV3 还款试算、入账试算V3处理对象
     * @return V2入账试算响应报文
     */
    public IncomeTrialRespV2 convert2IncomeTrialRespV2(RepayTrialBoV3 repayTrialBoV3, RepaymentTrialRespV3 repaymentTrialRespV3) {
        List<IncomeDetailByDeduct> incomeDetailByDeductList = Lists.newArrayList();
        repaymentTrialRespV3.getRepaymentDetailByDeducts().forEach(repaymentDetailByDeduct -> {
            IncomeDetailByDeduct incomeDetailByDeduct = IncomeDetailByDeduct.builder()
                    .bizSerial(repaymentDetailByDeduct.getBizSerial())
                    .incomeSerial(repaymentDetailByDeduct.getBizSerial())
                    .couponUseAmount(repaymentDetailByDeduct.getCouponUseAmount())
                    .incomeOrder(repaymentDetailByDeduct.getIncomeOrder())
                    .incomeOrderTrials(convert2IncomeOrderTrialList(repaymentDetailByDeduct.getRepaymentOrderInfos()))
                    .build();
            incomeDetailByDeductList.add(incomeDetailByDeduct);
        });

        List<PayOffOrderBo> payOffOrderBoList = Lists.newArrayList();
        List<PayOffPlanBo> payOffPlanBoList = Lists.newArrayList();

        repaymentTrialRespV3.getOrderResultMap().forEach((k, v) -> {
            if (EarlySettleTypeEnum.ALL_EARLY_SETTLE.name().equals(v.getEarlySettleType().name())) {
                PayOffOrderBo payOffOrderBo = PayOffOrderBo.builder().orderNo(v.getOrderNo()).build();
                payOffOrderBoList.add(payOffOrderBo);
            }
        });
        return IncomeTrialRespV2.builder()
                .incomeDetailByDeducts(incomeDetailByDeductList)
                .payOffOrderBoList(payOffOrderBoList)
                .payOffStagePlanNoList(payOffPlanBoList)
                .reduceValue(null)
                .repayDate(DateUtil.toDate(repayTrialBoV3.getRepayDate()))
                .build();
    }


    public List<IncomeOrderTrial> convert2IncomeOrderTrialList(List<IncomeOrderTrialFeign> incomeOrderTrialFeignList) {
        List<IncomeOrderTrial> incomeOrderTrialList = Lists.newArrayList();
        incomeOrderTrialFeignList.forEach(incomeOrderTrialFeign -> {
            IncomeOrderTrial incomeOrderTrial = IncomeOrderTrial.builder()
                    .orderNo(incomeOrderTrialFeign.getBillNo())
                    .billCycle(incomeOrderTrialFeign.getStmtNo())
                    .amount(incomeOrderTrialFeign.getAmount())
                    .leftAmount(incomeOrderTrialFeign.getLeftAmount())
                    // .reduceValue(incomeOrderTrialFeign.getReduceValue())
                    .repayAmount(incomeOrderTrialFeign.getRepayAmount())
                    .incomePlanTrial(convert2IncomePlanTrialList(incomeOrderTrialFeign.getIncomePlanTrialList()))
                    .build();
            incomeOrderTrialList.add(incomeOrderTrial);
        });
        return incomeOrderTrialList;
    }


    public List<IncomePlanTrial> convert2IncomePlanTrialList(List<IncomePlanTrialFeign> incomePlanTrialFeignList) {
        List<IncomePlanTrial> incomePlanTrialList = Lists.newArrayList();
        incomePlanTrialFeignList.forEach(incomePlanTrialFeign -> {
            IncomePlanTrial incomePlanTrial = IncomePlanTrial.builder()
                    .stagePlanNo(incomePlanTrialFeign.getTermId())
                    .stageNo(Integer.valueOf(incomePlanTrialFeign.getTermNo()))
                    .amount(incomePlanTrialFeign.getAmount())
                    .leftAmount(incomePlanTrialFeign.getLeftAmount())
                    .repayAmount(incomePlanTrialFeign.getRepayAmount())
                    .adjustAmountInfoBo(convert2AdjustAmountInfoBoMap(incomePlanTrialFeign.getAdjustAmountInfoMap()))
                    .build();
            incomePlanTrialList.add(incomePlanTrial);
        });
        return incomePlanTrialList;
    }


    public Map<ComponentsEnum, AdjustAmountInfoBo> convert2AdjustAmountInfoBoMap(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap) {
        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newConcurrentMap();
        adjustAmountInfoMap.forEach((k, v) -> {
            AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
            BeanUtils.copyProperties(v, adjustAmountInfoBo);
            adjustAmountInfoBoMap.put(ComponentsEnum.valueOf(k), adjustAmountInfoBo);
        });
        return adjustAmountInfoBoMap;
    }

    /**
     * 分期制还款生成组合支付方式
     *
     * @param repayTrialBo 还款试算处理对象
     * @return 组合支付方式
     */
    private List<List<RepayTrialRespV3.PaymentType>> convert2PaymentTypesList(RepayTrialBoV3 repayTrialBo) {
        //支付方式组合列表
        List<List<RepayTrialRespV3.PaymentType>> paymentTypesList = Lists.newArrayList();
        //支付方式组合
        List<RepayTrialRespV3.PaymentType> paymentTypeList = Lists.newArrayList();
        if (IntegerUtil.nullToZeroInt(repayTrialBo.getRepayRespAmount()) > 0) {
            RepayTrialRespV3.PaymentType paymentType = RepayTrialRespV3.PaymentType.builder()
                    .paymentAmount(repayTrialBo.getRepayRespAmount()).payType(PayType.DEBIT_CARD).build();
            paymentTypeList.add(paymentType);
            paymentTypesList.add(paymentTypeList);
        }
        return paymentTypesList;
    }

    /**
     * 分期制还款生成组合支付方式
     *
     * @param repayTrialBo            还款试算处理对象
     * @param repaymentTrialRespV3Map 算费系统还款试算结果
     * @return 组合支付方式
     */
    private List<List<RepayTrialRespV3.PaymentType>> convert2PaymentTypesList(RepayTrialBoV3 repayTrialBo, Map<String, RepaymentTrialRespV3> repaymentTrialRespV3Map) {
        //支付方式组合列表
        List<List<RepayTrialRespV3.PaymentType>> paymentTypesList = Lists.newArrayList();
        repaymentTrialRespV3Map.forEach((couponKey, trialRespV3Item) -> {
            List<RepayTrialRespV3.PaymentType> paymentTypeList = Lists.newArrayList();
            //说明有使用优惠券，在使用优惠券的情况下组装其他支付方式
            RepayTrialRespV3.PaymentType couponPayTemplate = RepayTrialRespV3.PaymentType.builder().build();

            if (couponKey.startsWith(CouponTypeEnum.REPAY_INTEREST.name())) {
                couponPayTemplate.setPayType(PayType.COUPON_PAY);
                couponPayTemplate.setPaymentId(couponKey.split(CommonConst.CHAR_SEPARATOR_DELIMITER)[1]);
            }
            if (couponKey.startsWith(CouponTypeEnum.REPAY_INTEREST_DISCOUNT.name())) {
                couponPayTemplate.setPayType(PayType.DEDUCT_PAY);
                couponPayTemplate.setPaymentId(couponKey.split(CommonConst.CHAR_SEPARATOR_DELIMITER)[1]);
            }

            AtomicInteger couponRepayAmount = new AtomicInteger(0);
            AtomicInteger balanceRepayAmount = new AtomicInteger(0);
            AtomicInteger debitRepayAmount = new AtomicInteger(0);

            RepayTrialRespV3.PaymentType debitPay = RepayTrialRespV3.PaymentType.builder().paymentAmount(debitRepayAmount.get()).payType(PayType.DEBIT_CARD).build();
            RepayTrialRespV3.PaymentType balancePay = RepayTrialRespV3.PaymentType.builder().paymentAmount(balanceRepayAmount.get()).payType(PayType.OVER_PAY).build();

            //解析银行卡和溢缴款支付信息
            trialRespV3Item.getRepaymentDetailByDeducts().forEach(item -> {
                //累加优惠券的支付金额
                couponRepayAmount.addAndGet(item.getCouponUseAmount());
                if (TrialDeductTypeEnum.OVER_PAY.equals(item.getType())) {
                    balanceRepayAmount.addAndGet(item.getRepaymentOrderInfos().stream().mapToInt(IncomeOrderTrialFeign::getRepayAmount).sum());
                }
                if (TrialDeductTypeEnum.CASH_PAY.equals(item.getType())) {
                    debitRepayAmount.addAndGet(item.getRepaymentOrderInfos().stream().mapToInt(IncomeOrderTrialFeign::getRepayAmount).sum());
                }
            });

            if (ObjectUtils.isNotEmpty(couponPayTemplate) && couponRepayAmount.get() > 0) {
                couponPayTemplate.setPaymentAmount(couponRepayAmount.get());
                paymentTypeList.add(couponPayTemplate);
            }
            if (ObjectUtils.isNotEmpty(debitPay) && debitRepayAmount.get() > 0) {
                debitPay.setPaymentAmount(debitRepayAmount.get());
                paymentTypeList.add(debitPay);
            }
            if (ObjectUtils.isNotEmpty(balancePay) && balanceRepayAmount.get() > 0) {
                balancePay.setPaymentAmount(balanceRepayAmount.get());
                balancePay.setPaymentId(repayTrialBo.getAccountWrapper().getAccountNo());
                paymentTypeList.add(balancePay);
            }
            paymentTypesList.add(paymentTypeList);
        });
        return paymentTypesList;
    }


    /**
     * 获取还款试算订单的所属的 assetId 列表
     *
     * @param req RepayTrialReq
     * @return List<String>
     */
    public List<String> listRepayTrialStageOrderAssetId(RepayTrialReq req) {
        List<String> assetIdList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(req.getStageRepayTrialList())) {
            return assetIdList;
        }
        List<String> stageOrderNoList = req.getStageRepayTrialList().stream().map(RepayTrialReq.StageRepayTrial::getStageOrderNo).distinct().collect(Collectors.toList());
        // 要试算的分期号列表
        //List<String> stagePlanNoList = req.getStageRepayTrialList().stream().map(RepayTrialReq.StageRepayTrial::getStagePlanNo).distinct().collect(Collectors.toList());
        //查询需要试算的分期向前

        List<StageOrderWrapper> trialStageOrderList = loanClient.getOrderDetailNoActByConditions(req.getUid(), null, stageOrderNoList, Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name()));

        assetIdList = trialStageOrderList.stream().map(StageOrderWrapper::getAssetId).distinct().collect(Collectors.toList());
        return assetIdList;
    }


    /**
     * 还款试算结果转换 V3->V2
     *
     * @param repayTrialRespV3 RepayTrialRespV3
     * @return RepayTrialResp
     */
    public RepayTrialResp convert2RepayTrialResp(RepayTrialRespV3 repayTrialRespV3) {
        List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList = Lists.newArrayList();
        List<RepayTrialResp.StageRepayTrial> planRepayTrialList = Lists.newArrayList();
        //V3试算结果按照订单号分组
        Map<String, List<OrderRepayTrial>> orderTrialResultMap = repayTrialRespV3.getOrderRepayTrialList().stream().collect(Collectors.groupingBy(OrderRepayTrial::getStageOrderNo));
        orderTrialResultMap.forEach((stageOrderNo, orderTrialListItem) -> {

            RepayTrialResp.OrderRepayTrial orderRepayTrial = RepayTrialResp.OrderRepayTrial.builder()
                    .stageOrderNo(stageOrderNo)
                    .orderRefundAmount(orderTrialListItem.get(0).getOrderRefundAmount())
                    .earlySettle(EarlySettleTypeEnum.ALL_EARLY_SETTLE.equals(orderTrialListItem.get(0).getEarlySettleTypeEnum()))
                    .totalStage(orderTrialListItem.get(0).getTotalStage())
                    .realTotPrincipal(orderTrialListItem.get(0).getRealTotPrincipal())
                    .realTotFee(orderTrialListItem.get(0).getRealTotFee())
                    .realTotWarrantyFee(orderTrialListItem.get(0).getRealTotWarrantyFee())
                    .realTotEarlySettleFee(orderTrialListItem.get(0).getRealTotEarlySettleFee())
                    .realTotLateFee(orderTrialListItem.get(0).getRealTotLateFee())
                    .realTotInterest(orderTrialListItem.get(0).getRealTotInterest())
                    .realTotMerchantFee(orderTrialListItem.get(0).getRealTotMerchantFee())
                    .realTotAmcFee(orderTrialListItem.get(0).getRealTotAmcFee())
                    .realTotCompoundInterest(orderTrialListItem.get(0).getRealTotCompoundInterest())
                    .realTotCouponDownAmt(orderTrialListItem.get(0).getRealTotCouponDownAmt())
                    .build();

            orderTrialListItem.stream().forEach(stageOrderItem -> {
                stageOrderItem.getPlanRepayTrialList().stream().forEach(stagePlanItem -> {
                    RepayTrialResp.StageRepayTrial stageRepayTrial = RepayTrialResp.StageRepayTrial.builder()
                            .stageOrderNo(stagePlanItem.getStageOrderNo())
                            .stagePlanNo(stagePlanItem.getStagePlanNo())
                            .stageNo(stagePlanItem.getStageNo())
                            .totalAmount(stagePlanItem.getTotalLeftAmount())
                            .pmtDueDate(stagePlanItem.getPmtDueDate())
                            .planRepayAmount(stagePlanItem.getPlanRepayAmount())
                            .principal(stagePlanItem.getPrincipal())
                            .interest(stagePlanItem.getInterest())
                            .fee(stagePlanItem.getFee())
                            .lateFee(stagePlanItem.getLateFee())
                            .amcFee(stagePlanItem.getAmcFee())
                            .earlySettleFee(stagePlanItem.getEarlySettleFee())
                            .warrantyFee(stagePlanItem.getWarrantyFee())
                            .postTotalAmount(stagePlanItem.getPostTotalAmount())
                            .postPrincipal(stagePlanItem.getPostPrincipal())
                            .postFee(stagePlanItem.getPostFee())
                            .postAmcFee(stagePlanItem.getPostAmcFee())
                            .postEarlySettleFee(stagePlanItem.getPostEarlySettleFee())
                            .postLateFee(stagePlanItem.getPostLateFee())
                            .postInterest(stagePlanItem.getPostInterest())
                            .postWarrantyFee(stagePlanItem.getPostWarrantyFee())
                            .build();
                    planRepayTrialList.add(stageRepayTrial);
                });
            });
            orderRepayTrialList.add(orderRepayTrial);
        });

        RepayTrialResp repayTrialResp = RepayTrialResp.builder()
                .bizSerial(repayTrialRespV3.getBizSerial())
                .uid(repayTrialRespV3.getUid())
                .totalAmount(repayTrialRespV3.getTotalLeftAmount())
                .repayAmount(repayTrialRespV3.getRepayAmount())
                .rebateAmount(repayTrialRespV3.getRebateAmount())
                .refundAmount(repayTrialRespV3.getRefundAmount())
                .repayTotPrincipal(orderRepayTrialList.stream().filter(item -> item.getRealTotPrincipal() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotPrincipal).sum())
                .repayTotFee(orderRepayTrialList.stream().filter(item -> item.getRealTotFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotFee).sum())
                .repayTotWarrantyFee(orderRepayTrialList.stream().filter(item -> item.getRealTotWarrantyFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotWarrantyFee).sum())
                .repayTotEarlySettleFee(orderRepayTrialList.stream().filter(item -> item.getRealTotEarlySettleFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotEarlySettleFee).sum())
                .repayTotLateFee(orderRepayTrialList.stream().filter(item -> item.getRealTotLateFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotLateFee).sum())
                .repayTotInterest(orderRepayTrialList.stream().filter(item -> item.getRealTotInterest() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotInterest).sum())
                .repayTotAmcFee(orderRepayTrialList.stream().filter(item -> item.getRealTotAmcFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotAmcFee).sum())
                .repayTotMerchantFee(orderRepayTrialList.stream().filter(item -> item.getRealTotMerchantFee() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotMerchantFee).sum())
                .repayTotCompoundInterest(orderRepayTrialList.stream().filter(item -> item.getRealTotCompoundInterest() != null).mapToInt(RepayTrialResp.OrderRepayTrial::getRealTotCompoundInterest).sum())
                .couponVerifyList(repayTrialRespV3.getCouponVerifyList())
                .paymentTypeList(convert2PaymentTypesList(repayTrialRespV3.getPaymentTypeList()))
                .orderRepayTrialList(orderRepayTrialList)
                .planRepayTrialList(planRepayTrialList)
                .build();
        return repayTrialResp;
    }

    /**
     * 还款试算结果支付方式组合转换 V3->V2
     *
     * @param payTypeListV3 List<List<RepayTrialRespV3.PaymentType>>
     * @return List<List < RepayTrialResp.PaymentType>>
     */

    public List<List<RepayTrialResp.PaymentType>> convert2PaymentTypesList(List<List<RepayTrialRespV3.PaymentType>> payTypeListV3) {
        List<List<RepayTrialResp.PaymentType>> payTypeListsV2 = Lists.newArrayList();
        payTypeListV3.stream().forEach(payTypeListV3Item -> {
            List<RepayTrialResp.PaymentType> payTypeListV2 = Lists.newArrayList();
            payTypeListV3Item.forEach(payTypeV3Item -> {
                RepayTrialResp.PaymentType payTypeV2 = new RepayTrialResp.PaymentType();
                BeanUtils.copyProperties(payTypeV3Item, payTypeV2);
                payTypeV2.setPayemntAmount(payTypeV3Item.getPaymentAmount());
                payTypeV2.setPaymentAmount(payTypeV3Item.getPaymentAmount());
                payTypeListV2.add(payTypeV2);
            });
            payTypeListsV2.add(payTypeListV2);
        });
        return payTypeListsV2;
    }

    /**
     * 还款试算请求对象转换 V2->V3
     *
     * @param req RepayTrialReq
     * @return RepayTrialReqV3
     */

    public RepayTrialReqV3 convert2RepayTrialReqV3(RepayTrialReq req) {
        List<RepayTrialReqV3.StageRepayTrial> stageRepayTrialList = Lists.newArrayList();
        List<RepayTrialReqV3.BillRepayTrial> billRepayTrialList = Lists.newArrayList();

        if (CollectionUtils.isNotEmpty(req.getStageRepayTrialList())) {
            req.getStageRepayTrialList().stream().forEach(item -> {
                RepayTrialReqV3.StageRepayTrial stageRepayTrial = RepayTrialReqV3.StageRepayTrial.builder()
                        .stageOrderNo(item.getStageOrderNo())
                        .stagePlanNo(item.getStagePlanNo())
                        .stageNo(item.getStageNo()).
                                build();

                stageRepayTrialList.add(stageRepayTrial);
            });
        }
        if (CollectionUtils.isNotEmpty(req.getBillRepayTrialList())) {
            req.getBillRepayTrialList().stream().forEach(item -> {
                RepayTrialReqV3.BillRepayTrial billRepayTrial = RepayTrialReqV3.BillRepayTrial.builder()
                        .billNo(item.getBillNo())
                        .billAmount(item.getBillAmount())
                        .build();

                billRepayTrialList.add(billRepayTrial);
            });
        }


        RepayTrialReqV3 repayTrialReqV3 = RepayTrialReqV3.builder()
                .sceneCode(req.getSceneCode())
                .bizSerial(req.getBizSerial())
                .uid(req.getUid())
                .repayCategory(req.getRepayCategory())
                .repayAmount(req.getRepayAmount())
                .billRepayTrialList(billRepayTrialList)
                .stageRepayTrialList(stageRepayTrialList)
                .trialSubType(req.getTrialSubType())
                .build();

        return repayTrialReqV3;
    }


    public void refreshOrderPayTrialResultList(RepayTrialBoV3 repayTrialBo, RepaymentTrialRespV3 repaymentTrialRespV3) {
        List<StageOrderTrialResult> stageOrderTrialResultList = Lists.newArrayList();
        repaymentTrialRespV3.getRepaymentDetailByDeducts().forEach(repaymentDetailByDeductItem -> {
            repaymentDetailByDeductItem.getRepaymentOrderInfos().forEach(incomeOrderTrialFeignItem -> {
                PayToolItem payToolItem = PayToolItem.builder()
                        .payAmount(incomeOrderTrialFeignItem.getRepayAmount())
                        .payableAmount(incomeOrderTrialFeignItem.getRepayAmount())
                        .limitedAmount(incomeOrderTrialFeignItem.getRepayAmount())
                        .payedAmount(0)
                        .build();
                if (TrialDeductTypeEnum.OVER_PAY.equals(repaymentDetailByDeductItem.getType())) {
                    payToolItem.setPayType(PayType.OVER_PAY);
                }
                if (TrialDeductTypeEnum.CASH_PAY.equals(repaymentDetailByDeductItem.getType())) {
                    payToolItem.setPayType(PayType.DEBIT_CARD);
                }
                if (ObjectUtils.isNotEmpty(payToolItem.getPayType())) {
                    stageOrderTrialResultList.add(StageOrderTrialResult.builder()
                            .stageOrderNo(incomeOrderTrialFeignItem.getBillNo())
                            .payToolItem(payToolItem).build());
                }

            });
        });

        repaymentTrialRespV3.getOrderResultMap().forEach((k, v) -> {
            PayToolItem couponPayTemplate = PayToolItem.builder()
                    .payAmount(v.getCouponReduceValue())
                    .payableAmount(v.getCouponReduceValue())
                    .limitedAmount(v.getCouponReduceValue())
                    .payedAmount(0)
                    .build();
            if (repayTrialBo.getRepayCouponKey().startsWith(CouponTypeEnum.REPAY_INTEREST.name())) {
                couponPayTemplate.setPayType(PayType.COUPON_PAY);
                couponPayTemplate.setPayInstrumentNo(repayTrialBo.getRepayCouponKey().split(CommonConst.CHAR_SEPARATOR_DELIMITER)[1]);
            }
            if (repayTrialBo.getRepayCouponKey().startsWith(CouponTypeEnum.REPAY_INTEREST_DISCOUNT.name())) {
                couponPayTemplate.setPayType(PayType.DEDUCT_PAY);
                couponPayTemplate.setPayInstrumentNo(repayTrialBo.getRepayCouponKey().split(CommonConst.CHAR_SEPARATOR_DELIMITER)[1]);
            }
            if (ObjectUtils.isNotEmpty(couponPayTemplate.getPayType())) {
                stageOrderTrialResultList.add(StageOrderTrialResult.builder()
                        .stageOrderNo(k)
                        .payToolItem(couponPayTemplate)
                        .build());
            }
        });
        repayTrialBo.setStageOrderTrialResultList(stageOrderTrialResultList);
    }

    /**
     * 对订单的支付方式按照资产包进行合并
     *
     * @param stageOrderTrialResultList 订单支付方式明细列表
     * @return BY assetKey 的支付方式列表（合并后)
     **/
    public Map<String, List<PayToolItem>> mergePayToolItemByAssetKey(List<StageOrderTrialResult> stageOrderTrialResultList) {

        Map<String, List<PayToolItem>> payToolItemListMap = Maps.newConcurrentMap();
        //按照资产包分组
        Map<String, List<StageOrderTrialResult>> stageOrderTrialResultListMap = stageOrderTrialResultList.stream().collect(Collectors.groupingBy(StageOrderTrialResult::getAssetKey));
        //相同资产包项目的支付方式相同的合并
        stageOrderTrialResultListMap.forEach((kAssetKey, vStageOrderTrialResultList) -> {
            Map<PayType, List<PayToolItem>> payToolItemMap = vStageOrderTrialResultList.stream().map(StageOrderTrialResult::getPayToolItem).collect(Collectors.groupingBy(PayToolItem::getPayType));
            List<PayToolItem> payToolItemList = Lists.newArrayList();
            payToolItemMap.forEach((kPayType, vPayToolItemList) -> {
                PayToolItem payToolItem = PayToolItem.builder()
                        .payType(kPayType)
                        .payedAmount(vPayToolItemList.stream().mapToInt(PayToolItem::getPayedAmount).sum())
                        .limitedAmount(vPayToolItemList.stream().mapToInt(PayToolItem::getLimitedAmount).sum())
                        .payAmount(vPayToolItemList.stream().mapToInt(PayToolItem::getPayAmount).sum())
                        .payableAmount(vPayToolItemList.stream().mapToInt(PayToolItem::getPayableAmount).sum())
                        .build();
                payToolItemList.add(payToolItem);
            });
            payToolItemListMap.put(kAssetKey, payToolItemList);
        });
        return payToolItemListMap;
    }

    /**
     * 相同的订单分组，相同的支付方式汇总
     */
    public void mergeOrderPayTrialResultList(RepayTrialBoV3 repayTrialBo) {
        //支付方式按照订单维度分组
        Map<String, List<PayToolItem>> payToolItemMap4StageOrder = fetchPayToolItemMapByStageOrder(repayTrialBo);

        List<StageOrderTrialResult> stageOrderTrialResultList = mergePayToolItemByPayType4StageOrder(payToolItemMap4StageOrder);

        repayTrialBo.setStageOrderTrialResultList(stageOrderTrialResultList);
    }

    public List<StageOrderTrialResult> mergePayToolItemByPayType4StageOrder(Map<String, List<PayToolItem>> payToolItemMap4StageOrder) {
        List<StageOrderTrialResult> stageOrderTrialResultList = Lists.newArrayList();

        //同一订单相同支付方式合并
        payToolItemMap4StageOrder.forEach((kStageOrderNo, vPayToolItemList) -> {
            //BY 支付方式分组，相同支付方式为一组
            Map<PayType, List<PayToolItem>> payToolItemMap4PayType = vPayToolItemList.stream().collect(Collectors.groupingBy(PayToolItem::getPayType));

            //相同支付方式合并
            payToolItemMap4PayType.forEach((payType, payToolItemList) -> {
                PayToolItem payToolItem = PayToolItem.builder()
                        .payType(payType)
                        .payAmount(payToolItemList.stream().mapToInt(PayToolItem::getPayAmount).sum())
                        .payableAmount(payToolItemList.stream().mapToInt(PayToolItem::getPayableAmount).sum())
                        .build();

                StageOrderTrialResult stageOrderTrialResult = StageOrderTrialResult.builder().stageOrderNo(kStageOrderNo).payToolItem(payToolItem).build();
                stageOrderTrialResultList.add(stageOrderTrialResult);
            });
        });
        return stageOrderTrialResultList;
    }


    private Map<String, List<PayToolItem>> fetchPayToolItemMapByStageOrder(RepayTrialBoV3 repayTrialBo) {
        Map<String, List<PayToolItem>> payToolItemByStageOrderMap = Maps.newConcurrentMap();
        Map<String, List<StageOrderTrialResult>> orderPayTrialResultMap = repayTrialBo.getStageOrderTrialResultList().
                stream().collect(Collectors.groupingBy(StageOrderTrialResult::getStageOrderNo));
        orderPayTrialResultMap.forEach((k, v) -> {
            payToolItemByStageOrderMap.put(k, v.stream().map(StageOrderTrialResult::getPayToolItem).collect(Collectors.toList()));
        });
        return payToolItemByStageOrderMap;
    }


    public List<StagePlanRepayComponent> convert2RepayComponentList(CommonRepayTrialResp commonRepayTrialResp) {
        if(commonRepayTrialResp == null || CollectionUtils.isEmpty(commonRepayTrialResp.getBalanceItemList())){
            return Lists.newArrayList();
        }
        return commonRepayTrialResp.getBalanceItemList().stream().map(this::buildBankStagePlanComponent).collect(Collectors.toList());
    }

    private StagePlanRepayComponent buildBankStagePlanComponent(CommonRepayTrialResp.BalanceItemPlan balanceItemPlan) {
        Map<ComponentsEnum, RepayComponentInfo> componentAmountMap = Maps.newHashMap();
        for (CommonRepayTrialResp.BalanceItem component : balanceItemPlan.getBalanceItems()) {
            ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, component.getType()).orNull());
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
            componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
            componentAmountMap.get(componentsEnum).setRepayAmount(component.getAmount());
        }
        for (CommonRepayTrialResp.BalanceItem component : balanceItemPlan.getCurrentItems()) {
            ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, component.getType()).orNull());
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
            componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
            componentAmountMap.get(componentsEnum).setTotalAmount(component.getAmount());
        }
        StagePlanRepayComponent bankStagePlan = new StagePlanRepayComponent();
        bankStagePlan.setStageNo(balanceItemPlan.getStage());
        bankStagePlan.setRepayComponentInfoList(Lists.newArrayList(componentAmountMap.values()));
        return bankStagePlan;
    }

    public List<BankStagePlan> assembleBankStagePlansV3(List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        if(CollectionUtils.isEmpty(stagePlanRepayComponentList)){
            return Lists.newArrayList();
        }
        return stagePlanRepayComponentList.stream().map(this::buildBankStagePlan).collect(Collectors.toList());
    }

    private BankStagePlan buildBankStagePlan(StagePlanRepayComponent repayComponent){
        Map<ComponentsEnum, BankComponentAmount> componentAmountMap = Maps.newHashMap();
        for (RepayComponentInfo repayComponentInfo : repayComponent.getRepayComponentInfoList()){
            ComponentsEnum componentsEnum = repayComponentInfo.getComponentsEnum();
            componentAmountMap.computeIfAbsent(componentsEnum,item -> new BankComponentAmount());
            componentAmountMap.get(componentsEnum).setRepayAmount(repayComponentInfo.getRepayAmount());
            componentAmountMap.get(componentsEnum).setAmount(repayComponentInfo.getTotalAmount());
        }
        BankStagePlan bankStagePlan = new BankStagePlan();
        bankStagePlan.setStageNo(repayComponent.getStageNo());
        bankStagePlan.setComponentAmountMap(componentAmountMap);
        return bankStagePlan;
    }

    public List<BankStagePlan> assembleBankStagePlansV3(CommonRepayTrialResp commonRepayTrialResp) {
        if(commonRepayTrialResp == null || CollectionUtils.isEmpty(commonRepayTrialResp.getBalanceItemList())){
            return null;
        }
        return convert2RepayComponentList(commonRepayTrialResp).stream().map(this::buildBankStagePlan).collect(Collectors.toList());
    }

    public boolean checkRechargeType(String rechargeType){
        if(StringUtils.isBlank(rechargeType)){
            return false;
        }
         return RechargeTypeEnum.ALL_RECHARGE.name().equals(rechargeType) || RechargeTypeEnum.PF_RECHARGE.name().equals(rechargeType);
    }
}
