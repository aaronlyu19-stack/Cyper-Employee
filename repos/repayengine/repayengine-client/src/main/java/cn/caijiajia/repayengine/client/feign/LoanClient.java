package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.feignclient.LoanBillFeignClient;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.feignclient.LoanProxyGrayFeignClient;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.bo.LockOrderDetail;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.loan.common.req.order.LockOrdersDetailQueryReq;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.loan.common.req.repay.LockPlanReq;
import cn.caijiajia.loan.common.req.repay.RepayTrialReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.common.resp.order.AccountAdjustOrderResp;
import cn.caijiajia.loan.common.resp.order.LockOrdersDetailQueryResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.common.resp.repay.ConfirmRepayPlanResp;
import cn.caijiajia.loan.common.resp.repay.LockPlanResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfoQueryReq;
import cn.caijiajia.loan.feignclient.constant.ErrorResponseConstants;
import cn.caijiajia.loan.feignclient.constant.ErrorRspCode;
import cn.caijiajia.loan.feignclient.constant.LoanConstant;
import cn.caijiajia.loan.feignclient.service.BillQueryProxyService;
import cn.caijiajia.loan.feignclient.service.StageOrderInfoService;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.req.TFMRepayPlansReq;
import cn.caijiajia.loan.intergration.resp.RespCode;
import cn.caijiajia.loan.intergration.resp.TFMRepayPlansResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.ProductGroupEnum;
import cn.caijiajia.repayengine.domain.StagePlanBO;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.sunline.feignclient.model.tnq.ContractInfoFeign;
import cn.sunline.feignclient.model.tnq.TNQContractReqFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lizhenjie
 * @desc loan feign 调用
 * @date 2019-10-15 16:17
 */
@Slf4j
@Service
public class LoanClient {

    @Autowired
    private LoanBillFeignClient loanBillFeignClient;
    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClientProxy;
    @Autowired
    private LoanFeignClient loanFeignClient;

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private LoanProxyGrayFeignClient loanProxyGrayFeignClient;

    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;

    @Autowired
    private LoanCoreClient loanCoreClient;

    @Autowired
    public StageOrderInfoService stageOrderInfoService;

    @Autowired
    private BillQueryProxyService billQueryProxyService;
    @Autowired
    private GrayApiConfigs grayApiConfigs;


    /**
     * 查询订单是否在loan的防腐层灰度范围内
     *
     * @param uid
     * @param orderType
     * @return boolean
     */
    public boolean inProxyGray(String uid, String orderType) {
        return loanProxyGrayFeignClient.gray(orderType, uid);
    }

    /**
     * 查询账单制信息
     *
     * @param billQueryReq bill
     * @return BillQueryResp resp
     */
    public BillQueryResp getBills(BillQueryReq billQueryReq) {
        return loanBillFeignClient.billQuery(billQueryReq);
    }

    /**
     * 根据分期号获取分期信息
     *
     * @param uid        uid
     * @param planNoList 分期号列表
     * @return StagePlanBO 分期明细
     */
    public List<StagePlanBO> getStagePlansByStagePlanNos(String uid, List<String> planNoList) {
        QueryPlanListReq queryPlanListReq = QueryPlanListReq.builder().uid(uid).planNoList(planNoList).build();
        List<StagePlanResp> stagePlanRespList = loanOrderFeignClientProxy.getPlanInfo(queryPlanListReq);
        return JSONObject.parseArray(JSONObject.toJSONString(stagePlanRespList), StagePlanBO.class);
    }

    /**
     * 根据分期号获取分期信息
     *
     * @param stagePlanNo 分期号
     * @return StagePlanBO 分期明细
     */
    public StagePlanBO getStagePlanByStagePlanNo(String stagePlanNo) {
        StagePlanResp stagePlanResp = loanOrderFeignClientProxy.getRepayInfoStagePlan(stagePlanNo);
        if (stagePlanResp != null) {
            return JSON.parseObject(JSONObject.toJSONString(stagePlanResp), StagePlanBO.class);
        }
        return null;
    }

    /**
     * 根据 uids 和 businessTypes 查询所有未结清订单信息(包含分期)，主要用于还享花
     *
     * @param uid              uid信息
     * @param businessTypeList 业务类型列表
     * @param orderNoList      订单号列表 信息
     * @return StageOrderWrapper
     */

    public List<StageOrderWrapper> getOrderDetailByConditions(String uid, List<String> businessTypeList,
                                                              List<String> orderNoList, List<String> status) {
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();

        StageOrdersResp response =
                loanFeignClientProxy.getOrdersInfo(uid, businessTypeList, orderNoList, status, Boolean.TRUE, Boolean.FALSE);
        if (response == null || CollectionUtils.isEmpty(response.getOrdersInfoList())) {
            log.warn("订单不存在，UID = " + uid + ",订单号 = " + JSONObject.toJSONString(orderNoList));
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        response.getOrdersInfoList().stream().forEach(ordersInfo -> {
            StageOrderWrapper stageOrderWrapper = StageOrderWrapper.builder().build();
            stageOrderWrapper.setTotalStage(ordersInfo.getStage());
            stageOrderWrapper.setPayOffDate(ordersInfo.getSettleDate());
            stageOrderWrapper.setUid(ordersInfo.getUid());
            stageOrderWrapper.setOrderStatus(ordersInfo.getLendStatus());
            stageOrderWrapper.setStageOrderNo(ordersInfo.getOrderNo());
            stageOrderWrapper.setOrderExceedStatus(ordersInfo.getExceedStatus());
            // modelMapper.map(ordersInfo, stageOrderWrapper);
            stageOrderWrapper.setFirstInterestDate(ordersInfo.getFirstInterestDate());
            BeanUtils.copyProperties(ordersInfo, stageOrderWrapper);
            stageOrderWrapper.setBusinessType(BusinessTypeEnum.valueOf(ordersInfo.getBusinessType()));
            stageOrderWrapper
                    .setProduct(ordersInfo.getProduct() != null ? ProductEnum.valueOf(ordersInfo.getProduct()) : null);
            stageOrderWrapper.setProductCd(ordersInfo.getProductCd());
            stageOrderWrapper.setBank(BankEnum.valueOf(ordersInfo.getBank()));
            stageOrderWrapper.setTotalStage(ordersInfo.getStage());
            stageOrderWrapper.setPrincipal(ordersInfo.getPrincipal());
            stageOrderWrapper.setCapitalIRR(ordersInfo.getCapitalIRR());
            stageOrderWrapper.setPlanInfoList(ordersInfo.getPlanInfoList());
            stageOrderWrapper.setCompensateRefundedAmount(ordersInfo.getCompensateRefundedAmount());
            List<StageOrderWrapper.StagePlan> stagePlanList = Lists.newArrayList();
            ordersInfo.getPlanInfoList().stream().forEach(item -> {
                StageOrderWrapper.StagePlan stagePlan = StageOrderWrapper.StagePlan.builder().build();
                BeanUtils.copyProperties(item, stagePlan);
                stagePlan.setSchdRebateAmt(item.getSchdTotRebateAmt());
                stagePlan.setSchdLeftRebateAmt(item.getLeftRebateAmt());
                stagePlan.setRebatedAmt(item.getRebatedAmt());
                stagePlan.setStageOrderNo(ordersInfo.getOrderNo());
                stagePlan.setStagePlanNo(item.getStagePlanNo());
                stagePlan.setAccountNo(ordersInfo.getAccountNo());
                stagePlan.setTotalNo(ordersInfo.getStage());
                stagePlan.setStageNo(item.getStageNo());
                stagePlan.setEarlySettleFee(item.getPrepaymentFee());
                stagePlan.setLendStatus(item.getLendStatus());
                stagePlan.setLeftEarlySettleFee(item.getLeftPrepaymentFee());
                stagePlan.setFeeFree(item.getWorkOrderFeeDownAmount());
                stagePlan.setLateFeeFree(item.getWorkOrderLateFeeDownAmount());
                stagePlan.setWarrantyFeeFree(item.getWorkOrderWarrantyFeeDownAmount());
                stagePlan.setInterestFree(item.getWorkOrderInterestDownAmount());
                stagePlanList.add(stagePlan);
            });
            stageOrderWrapper.setStagePlanList(stagePlanList);
            /****************wqw  apr新增透传参数 2020年09月17日11:14:11 start********************************/
            stageOrderWrapper.setSettleConfigs(ordersInfo.getSettleConfigs());
            stageOrderWrapper.setCalculatorVersion(ordersInfo.getCalculatorVersion());
            /****************wqw  apr新增透传参数 2020年09月17日11:14:11 end********************************/
            stageOrderWrapperList.add(stageOrderWrapper);
        });
        return stageOrderWrapperList;
    }

    public List<StageOrderWrapper> getOrderDetailNoActByConditions(String uid, List<String> businessTypeList,
                                                              List<String> orderNoList, List<String> status) {
        if(grayApiConfigs.getGrayLoanProxyGetOrderUidConfig().stream().noneMatch(uid::startsWith)){
            return getOrderDetailByConditions(uid, businessTypeList,orderNoList, status);
        }
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();

        StageOrdersResp response =
                loanFeignClientProxy.getOrdersInfo(uid, businessTypeList, orderNoList, status, Boolean.TRUE, Boolean.FALSE, Boolean.FALSE);
        if (response == null || CollectionUtils.isEmpty(response.getOrdersInfoList())) {
            log.warn("订单不存在，UID = " + uid + ",订单号 = " + JSONObject.toJSONString(orderNoList));
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        response.getOrdersInfoList().stream().forEach(ordersInfo -> {
            StageOrderWrapper stageOrderWrapper = StageOrderWrapper.builder().build();
            stageOrderWrapper.setTotalStage(ordersInfo.getStage());
            stageOrderWrapper.setPayOffDate(ordersInfo.getSettleDate());
            stageOrderWrapper.setUid(ordersInfo.getUid());
            stageOrderWrapper.setOrderStatus(ordersInfo.getLendStatus());
            stageOrderWrapper.setStageOrderNo(ordersInfo.getOrderNo());
            stageOrderWrapper.setOrderExceedStatus(ordersInfo.getExceedStatus());
            // modelMapper.map(ordersInfo, stageOrderWrapper);
            stageOrderWrapper.setFirstInterestDate(ordersInfo.getFirstInterestDate());
            BeanUtils.copyProperties(ordersInfo, stageOrderWrapper);
            stageOrderWrapper.setBusinessType(BusinessTypeEnum.valueOf(ordersInfo.getBusinessType()));
            stageOrderWrapper
                    .setProduct(ordersInfo.getProduct() != null ? ProductEnum.valueOf(ordersInfo.getProduct()) : null);
            stageOrderWrapper.setProductCd(ordersInfo.getProductCd());
            stageOrderWrapper.setBank(BankEnum.valueOf(ordersInfo.getBank()));
            stageOrderWrapper.setTotalStage(ordersInfo.getStage());
            stageOrderWrapper.setPrincipal(ordersInfo.getPrincipal());
            stageOrderWrapper.setCapitalIRR(ordersInfo.getCapitalIRR());
            stageOrderWrapper.setPlanInfoList(ordersInfo.getPlanInfoList());
            stageOrderWrapper.setCompensateRefundedAmount(ordersInfo.getCompensateRefundedAmount());
            List<StageOrderWrapper.StagePlan> stagePlanList = Lists.newArrayList();
            ordersInfo.getPlanInfoList().stream().forEach(item -> {
                StageOrderWrapper.StagePlan stagePlan = StageOrderWrapper.StagePlan.builder().build();
                BeanUtils.copyProperties(item, stagePlan);
                stagePlan.setSchdRebateAmt(item.getSchdTotRebateAmt());
                stagePlan.setSchdLeftRebateAmt(item.getLeftRebateAmt());
                stagePlan.setRebatedAmt(item.getRebatedAmt());
                stagePlan.setStageOrderNo(ordersInfo.getOrderNo());
                stagePlan.setStagePlanNo(item.getStagePlanNo());
                stagePlan.setAccountNo(ordersInfo.getAccountNo());
                stagePlan.setTotalNo(ordersInfo.getStage());
                stagePlan.setStageNo(item.getStageNo());
                stagePlan.setEarlySettleFee(item.getPrepaymentFee());
                stagePlan.setLendStatus(item.getLendStatus());
                stagePlan.setLeftEarlySettleFee(item.getLeftPrepaymentFee());
                stagePlan.setFeeFree(item.getWorkOrderFeeDownAmount());
                stagePlan.setLateFeeFree(item.getWorkOrderLateFeeDownAmount());
                stagePlan.setWarrantyFeeFree(item.getWorkOrderWarrantyFeeDownAmount());
                stagePlan.setInterestFree(item.getWorkOrderInterestDownAmount());
                stagePlanList.add(stagePlan);
            });
            stageOrderWrapper.setStagePlanList(stagePlanList);
            /****************wqw  apr新增透传参数 2020年09月17日11:14:11 start********************************/
            stageOrderWrapper.setSettleConfigs(ordersInfo.getSettleConfigs());
            stageOrderWrapper.setCalculatorVersion(ordersInfo.getCalculatorVersion());
            /****************wqw  apr新增透传参数 2020年09月17日11:14:11 end********************************/
            stageOrderWrapperList.add(stageOrderWrapper);
        });
        return stageOrderWrapperList;
    }

    /**
     * 入账前调账接口
     *
     * @param accountAdjustOrderReq accountAdjustOrderReq
     * @return AccountAdjustOrderResp accountAdjustOrderResp
     */
    public AccountAdjustOrderResp adjustStagePlan(AccountAdjustOrderReq accountAdjustOrderReq) {
        return loanFeignClientProxy.accountAdjust(accountAdjustOrderReq);
    }

    /**
     * 根据订单号和期次查询老核心的分期号，解决核心和资方分期号不一致的问题，仅用于轻资产航母计划的过渡方案
     *
     * @param uid          用户标志
     * @param stageOrderNo 订单号
     * @param stageNoList  期次列表
     * @return
     */
    @Deprecated
    public List<StageOrderWrapper.StagePlan> listStagePlanByOrderNo(String uid, String stageOrderNo,
                                                                    List<Integer> stageNoList) {
        LockOrdersDetailQueryReq request =
                LockOrdersDetailQueryReq.builder().uid(uid).orderNos(Lists.newArrayList(stageOrderNo)).build();
        List<StageOrderWrapper.StagePlan> stagePlanList = Lists.newArrayList();
        try {
            LockOrdersDetailQueryResp response = loanFeignClient.getLockOrdersDetail(request);
            for (LockOrderDetail lockOrderDetail :
                    response.getLockOrderDetailList()) {
                stagePlanList.addAll(filterStagePlanByStageNo(lockOrderDetail.getLockPlansDetailList(), stageOrderNo, stageNoList));
            }
        } catch (CjjClientException | CjjServerException | HttpClientException e) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, stageOrderNo);
        }
        return stagePlanList;
    }

    /**
     * 通过期数本地筛选满足条件的分期
     *
     * @param lockPlansDetailList
     * @param stageOrderNo
     * @param stageNoList
     */
    private List<StageOrderWrapper.StagePlan> filterStagePlanByStageNo(
            List<LockOrderDetail.LockPlansDetail> lockPlansDetailList, String stageOrderNo, List<Integer> stageNoList) {
        List<StageOrderWrapper.StagePlan> stagePlanList = Lists.newArrayList();
        for (LockOrderDetail.LockPlansDetail item : lockPlansDetailList) {
            if (stageNoList.contains(item.getStageNo())) {
                StageOrderWrapper.StagePlan stagePlan = StageOrderWrapper.StagePlan.builder().stageOrderNo(stageOrderNo)
                        .stagePlanNo(item.getStagePlanNo()).stageNo(item.getStageNo()).build();
                stagePlanList.add(stagePlan);
            }
        }
        return stagePlanList;
    }

    /**
     * 还款锁分期接口
     *
     * @param lockPlanReq lockPlanReq
     **/
    public List<LockPlanResp> tryRepayPlans(LockPlanReq lockPlanReq) {
        List<LockPlanResp> lockPlanRespList = this.lockPlans(lockPlanReq);
        return CollectionUtils.isEmpty(lockPlanRespList) ? null : lockPlanRespList;
    }

    public List<LockPlanResp> lockPlans(LockPlanReq lockPlanReq) {
        if (CollectionUtils.isNotEmpty(lockPlanReq.getStagePlanNoList()) && lockPlanReq.getStagePlanNoList().stream().anyMatch((planNo) -> planNo.startsWith("TT") || planNo.startsWith("TC") || planNo.startsWith("LM"))) {
            return null;
        } else {
            boolean bill = CollectionUtils.isEmpty(lockPlanReq.getStagePlanNoList()) && lockPlanReq.getLockAmount() != null && lockPlanReq.getLockAmount() > 0;
            List<LockPlanResp> lockPlanRespList = Lists.newArrayList();
            TFMRepayPlansReq tfmRepayPlansReq = this.buildTfmRepayPlansReq(lockPlanReq, bill, lockPlanRespList);
            List<StageOrderInfo> stageOrderInfos = Lists.newArrayList();
            if (CollectionUtils.isNotEmpty(lockPlanReq.getStagePlanNoList())) {
                Set<String> orderSet = lockPlanReq.getStagePlanNoList().stream().map((planNo) -> planNo.substring(0, planNo.length() - 4)).collect(Collectors.toSet());
                stageOrderInfos = stageOrderInfoService.queryStageOrderInfos(StageOrderInfoQueryReq.builder().uid(lockPlanReq.getUid()).includeStagePlan(true).orderNos(Lists.newArrayList(orderSet)).stagePlanNos(lockPlanReq.getStagePlanNoList()).build(), loanCoreFeignClient);
                if (StringUtils.isBlank(lockPlanReq.getUid()) && CollectionUtils.isNotEmpty(stageOrderInfos)) {
                    tfmRepayPlansReq.setUid((stageOrderInfos.get(0)).getUid());
                    lockPlanReq.setUid(stageOrderInfos.get(0).getUid());
                }


                if (CollectionUtils.isNotEmpty(stageOrderInfos) && stageOrderInfos.stream().anyMatch((stageOrderInfo) -> BusinessTypeEnum.ENJOY_PAY.name().equals(stageOrderInfo.getBusinessType()) || BusinessTypeEnum.FUN_PAY.name().equals(stageOrderInfo.getBusinessType()))) {
                    tfmRepayPlansReq.setLockAmount(stageOrderInfos.stream().mapToInt((stageOrderInfo) -> {
                        int sum = stageOrderInfo.getPlanInfoList().stream().mapToInt(StageOrderInfo.PlanInfo::getLeftAmount).sum();
                        return sum;
                    }).sum());
                    List<String> contrNoList = this.listContractNo(lockPlanReq.getUid());
                    if (CollectionUtils.isNotEmpty(contrNoList)) {
                        tfmRepayPlansReq.setContrNo(contrNoList.get(0));
                    }

                    Set<String> stmtNoSet = new HashSet();
                    stageOrderInfos.forEach((stageOrderInfo) -> stageOrderInfo.getPlanInfoList().forEach((planInfo) -> stmtNoSet.add(planInfo.getStmtNo())));
                    List<String> stmtNoList = Lists.newArrayList(stmtNoSet);
                    if (CollectionUtils.isNotEmpty(stmtNoList) && stmtNoList.size() > 1) {
                        throw new CjjClientException(103002, "不支持多账期还款");
                    }

                    if (CollectionUtils.isNotEmpty(stmtNoList) && stmtNoList.size() == 1) {
                        tfmRepayPlansReq.setStmtNo(stmtNoList.get(0));
                    }

                    tfmRepayPlansReq.setProductGroupType("Z");
                    tfmRepayPlansReq.setBillNoList(null);
                }
            }

            TFMRepayPlansResp tfmRepayPlansResp = loanCoreFeignClient.tfmRepayPlans(tfmRepayPlansReq);
            if ("8920".equals(tfmRepayPlansResp.getRespCode())) {
                throw new CjjClientException(ErrorRspCode.PAYING_ORDER_EXIST.getCode(), tfmRepayPlansResp.getRespDesc());
            } else if (!RespCode.isSuccess(tfmRepayPlansResp.getRespCode())) {
                throw new CjjClientException(104001, tfmRepayPlansResp.getRespDesc());
            } else {
                if (CollectionUtils.isNotEmpty(stageOrderInfos)) {
                    stageOrderInfos.forEach((stageOrderInfo) -> stageOrderInfo.getPlanInfoList().forEach((planInfo) -> lockPlanRespList.add(LockPlanResp.builder().stagePlanNo(planInfo.getStagePlanNo()).leftAmount(planInfo.getLeftAmount()).build())));
                }

                return lockPlanRespList;
            }
        }
    }

    /**
     * 构建锁分期参数
     * @param lockPlanReq
     * @param bill
     * @return
     */
    private TFMRepayPlansReq buildTfmRepayPlansReq(LockPlanReq lockPlanReq, boolean bill, List<LockPlanResp> lockPlanRespList) {
        TFMRepayPlansReq tfmRepayPlansReq = new TFMRepayPlansReq();
        tfmRepayPlansReq.setUid(lockPlanReq.getUid());
        tfmRepayPlansReq.setDeductType(lockPlanReq.getDeductType());
        tfmRepayPlansReq.setLockAmount(lockPlanReq.getLockAmount());
        tfmRepayPlansReq.setOrigExtBizOrderId(lockPlanReq.getLockSerial());
        tfmRepayPlansReq.setStmtNo(lockPlanReq.getBillCycle());
        tfmRepayPlansReq.setDeductType(StringUtils.defaultIfBlank(lockPlanReq.getDeductType(), DeductTypeEnum.MANUAL_REPAY.name()));
        tfmRepayPlansReq.setWorkOrder(convertWorkOrderType(lockPlanReq.getExtRepayType()));
        Map<String, String> loanTermDetails = Maps.newHashMap();
        List<String> billNoList = Lists.newArrayList();
        if (bill) {
            //账单按金额锁分期，获取可还分期信息
            List<StageOrderInfo.PlanInfo> lockPlans = getLockPlans(lockPlanReq.getUid(), lockPlanReq.getLockAmount());
            //组装锁订单返回信息
            lockPlans.forEach(planInfo -> lockPlanRespList.add(LockPlanResp.builder()
                    .leftAmount(planInfo.getLeftAmount())
                    .stagePlanNo(planInfo.getStagePlanNo())
                    .build()));
            billNoList.addAll(lockPlans.stream()
                    .map(planInfo -> planInfo.getStagePlanNo().substring(0, planInfo.getStagePlanNo().length() - 4))
                    .distinct().collect(Collectors.toList()));
            List<String> contratNoList = listContractNo(lockPlanReq.getUid());
            if (CollectionUtils.isNotEmpty(contratNoList)) {
                tfmRepayPlansReq.setContrNo(contratNoList.get(0));
            }
            Set<String> stmtNoSet = new HashSet<>();
            lockPlans.forEach(planInfo -> stmtNoSet.add(planInfo.getStmtNo()));
            List<String> stmtNoList = Lists.newArrayList(stmtNoSet);
            if (CollectionUtils.isNotEmpty(stmtNoList) && stmtNoList.size() > 1) {
                throw new CjjClientException(ErrorResponseConstants.REPAY_MULTI_STMT_ERROR_CODE, ErrorResponseConstants.REPAY_MULTI_STMT_ERROR_MSG);
            }
            if (CollectionUtils.isNotEmpty(stmtNoList) && stmtNoList.size() == 1) {
                tfmRepayPlansReq.setStmtNo(stmtNoList.get(0));
            }
            loanTermDetails.put("loanTermDetails", JSONObject.toJSONString(lockPlans.stream().map(StageOrderInfo.PlanInfo::getStagePlanNo).collect(Collectors.toList())));
            tfmRepayPlansReq.setProductGroupType("Z");
        } else {
            billNoList.addAll(lockPlanReq.getStagePlanNoList().stream().map(stagePlanNo -> stagePlanNo.substring(0, stagePlanNo.length() - 4))
                    .distinct().collect(Collectors.toList()));
            loanTermDetails.put("loanTermDetails", JSONObject.toJSONString(lockPlanReq.getStagePlanNoList()));
            tfmRepayPlansReq.setBillNoList(billNoList);
            tfmRepayPlansReq.setProductGroupType("D");
        }
        tfmRepayPlansReq.setLockTermDetails(JSONObject.toJSONString(loanTermDetails));
        return tfmRepayPlansReq;
    }

    /**
     * 查询还享花合同
     * @param uid
     * @return
     */
    private List<String> listContractNo(String uid) {
        TNQContractReqFeign req = new TNQContractReqFeign();
        req.setUid(uid);
        req.setRange("C");
        req.setProductGroupCd(Lists.newArrayList(ProductGroupEnum.DCP_GROUP.name()));
        TNQContractRespFeign resp = loanCoreClient.getOrderDetail(req);
        return resp == null ? null : resp.getContrList().stream().map(ContractInfoFeign::getContrNo).collect(Collectors.toList());
    }

    /**
     * 根据锁分期金额，获取待还的分期信息列表
     * @param uid
     * @param lockAmount
     * @return
     */
    private List<StageOrderInfo.PlanInfo> getLockPlans(String uid, Integer lockAmount) {
        List<StageOrderInfo.PlanInfo> lockPlans = Lists.newArrayList();
        BillQueryReq billQueryReq = new BillQueryReq();
        billQueryReq.setUid(uid);
        billQueryReq.setExcludePayOff(true);
        BillQueryResp billQueryResp = billQueryProxyService.billQuery(billQueryReq, loanCoreFeignClient);
        List<BillDetailBo> billDetailBos = billQueryResp.getBills().stream().sorted(Comparator.comparing(BillDetailBo::getBillCycle)).collect(Collectors.toList());
        for (BillDetailBo billDetailBo : billDetailBos) {
            List<StageOrderInfo.PlanInfo> planInfoList = getLendingStagePlanInfo(uid, billDetailBo.getPlanNos());
            if (lockAmount >= billDetailBo.getLeftAmount()) {
                lockPlans.addAll(planInfoList);
                lockAmount -= billDetailBo.getLeftAmount();
            } else {
                for (StageOrderInfo.PlanInfo planInfo : planInfoList) {
                    if (lockAmount > 0) {
                        lockPlans.add(planInfo);
                        lockAmount -= planInfo.getLeftAmount();
                    }
                }
            }
        }
        return lockPlans;
    }

    /**
     * 获取用户账单待还分期信息
     *
     * @param uid
     * @param planNoList
     * @return
     */
    private List<StageOrderInfo.PlanInfo> getLendingStagePlanInfo(String uid, List<String> planNoList) {
        List<StageOrderInfo.PlanInfo> planInfoList = Lists.newArrayList();
        Set<String> orders = new HashSet<>();
        planNoList.forEach(planNo -> orders.add(planNo.substring(0, planNo.length() - 4)));
        List<StageOrderInfo> stageOrderInfoList = stageOrderInfoService.queryStageOrderInfos(StageOrderInfoQueryReq.builder()
                .uid(uid)
                .includeStagePlan(true)
                .orderNos(Lists.newArrayList(orders))
                .stagePlanNos(planNoList)
                .build(), loanCoreFeignClient);
        if (CollectionUtils.isNotEmpty(stageOrderInfoList)) {
            //将lending分期信息放入列表
            stageOrderInfoList.forEach(stageOrderInfo -> stageOrderInfo.getPlanInfoList().forEach(planInfo -> {
                if (StagePlanStatus.LENDING.name().equals(planInfo.getLendStatus()) || StagePlanStatus.THIRD_PAYING.name().equals(planInfo.getLendStatus())) {
                    planInfoList.add(planInfo);
                }
            }));
        }
        //将分期信息按还款日志创建日期排序
        return planInfoList.stream()
                .sorted(Comparator.comparing(StageOrderInfo.PlanInfo::getRepaymentDate)
                        .thenComparing(StageOrderInfo.PlanInfo::getCreatedAt))
                .collect(Collectors.toList());
    }

    private String convertWorkOrderType(String workOrderType){
        if(StringUtils.isBlank(workOrderType)){
            return null;
        }
        String afterWorkOrderType;
        switch (workOrderType) {
            case LoanConstant.AO_WORKTYPE_OFFLINE:
                afterWorkOrderType = LoanConstant.STANDINGBOOK_WORKTYPE_NORMAL;
                break;
            case LoanConstant.AO_WORKTYPE_REJECTED:
                afterWorkOrderType= LoanConstant.STANDINGBOOK_WORKTYPE_KICK_BACK;
                break;
            default:
                afterWorkOrderType = workOrderType;
        }
        return afterWorkOrderType;
    }

    /**
     * 还款解锁分期接口
     *
     * @param lockSerial 锁分期流水号
     **/
    public void cancelRepayPlans(String lockSerial) {
        loanFeignClientProxy.unlockPlans(lockSerial);
    }

    /**
     * 还款入账接口
     *
     * @param incomeReq 入账入参
     **/
    public ConfirmRepayPlanResp confirmRepayPlans(IncomeReq incomeReq) {
        return loanFeignClientProxy.income(incomeReq);
    }

    /**
     * 调用loan还款试算接口
     *
     * @param repayTrialReq 试算入参
     **/
    public RepayTrialResp repayTrialPlans(RepayTrialReq repayTrialReq) {
        return loanFeignClientProxy.repayInfoTrial(repayTrialReq);
    }

    /**
     * 还款退款（返现）通知
     */
    public void orderRefundIncome(RefundIncomeReq incomeReq) {
        loanOrderFeignClientProxy.orderRefundIncome(incomeReq);
    }

}
