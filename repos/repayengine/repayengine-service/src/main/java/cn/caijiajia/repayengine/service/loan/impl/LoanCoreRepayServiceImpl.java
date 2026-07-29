package cn.caijiajia.repayengine.service.loan.impl;

import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeOrderTrial;
import cn.caijiajia.feecalculator.common.resp.repay.IncomePlanTrial;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.bo.RepayIncomeBo;
import cn.caijiajia.loan.common.constants.RepayOffStatusEnum;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.LockPlanResp;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.loan.feignclient.constant.LoanConstant;
import cn.caijiajia.loan.feignclient.util.CommonUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.client.feign.LoanCoreClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.repayengine.util.dto.LogPayLoadInvoke;
import cn.caijiajia.repayengine.util.exception.ResourceLockFailedException;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.enums.RepayExtraKey;
import cn.sunline.feignclient.model.tfb.TFBRefundNoticeReqFeign;
import cn.sunline.feignclient.model.tfc.*;
import cn.sunline.feignclient.model.tfc.repay.*;
import cn.sunline.feignclient.model.tfm.TFMCancelRepayPlansReqFeign;
import cn.sunline.feignclient.model.tfm.TFMCancelRepayPlansRespFeign;
import cn.sunline.feignclient.model.tfm.TFMRepayPlansReqFeign;
import cn.sunline.feignclient.model.tfm.TFMRepayPlansRespFeign;
import cn.sunline.feignclient.model.tfm.repay.RepayApplyReqFeign;
import cn.sunline.feignclient.model.tfm.repay.RepayApplyRespFeign;
import cn.sunline.feignclient.model.tfm.repay.RepayDetail;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/6/13 15:37
 **/
@Service
@Slf4j
public class LoanCoreRepayServiceImpl implements LoanCoreRepayService {

    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private LoanCoreClient loanCoreClient;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private CouponClient couponClient;
    @Autowired
    private IRepayCommonTrialService repayCommonTrialService;
    @Autowired
    private GrayApiConfigs grayApiConfigs;

    private static List<ComponentsEnum> normalDeductComponentList = new ArrayList<>();
    private static List<ComponentsEnum> principalComponentList = new ArrayList<>();
    private static List<ComponentsEnum> principalEarlyComponentList = new ArrayList<>();

    static {
        normalDeductComponentList.add(ComponentsEnum.PRINCIPAL);
        normalDeductComponentList.add(ComponentsEnum.FEE);
        normalDeductComponentList.add(ComponentsEnum.EARLY_SETTLE_FEE);
        normalDeductComponentList.add(ComponentsEnum.WARRANTY_FEE);
        normalDeductComponentList.add(ComponentsEnum.INTEREST);
        normalDeductComponentList.add(ComponentsEnum.LATE_FEE);
        normalDeductComponentList.add(ComponentsEnum.COMPOUND_INTEREST);
        principalComponentList.add(ComponentsEnum.PRINCIPAL);
        principalComponentList.add(ComponentsEnum.FEE);
        principalEarlyComponentList.add(ComponentsEnum.PRINCIPAL);
        principalEarlyComponentList.add(ComponentsEnum.FEE);
        principalEarlyComponentList.add(ComponentsEnum.EARLY_SETTLE_FEE);
    }

    /**
     * 还款锁分期接口
     *
     * @deprecated 此方法bug较多，不可再用，请使用：{@link LoanCoreRepayServiceImpl#tryRepayPlansV2}
     **/
    @Override
    @Deprecated
    public List<LockPlanResp> tryRepayPlans(String uid, String contractNo, String billCycle,
                                            List<String> stageOrderNoList, String repayApplyNo, Integer lockAmount, ProductGroupType productGroupType,
                                            DeductType deductType) {
        TFMRepayPlansReqFeign tfmRepayPlansReq = new TFMRepayPlansReqFeign();
        List<LockPlanResp> lockPlanRespList = Lists.newArrayList();
        TFMRepayPlansRespFeign tfmRepayPlansResp = null;
        tfmRepayPlansReq.setUid(uid);
        tfmRepayPlansReq.setBillNoList(stageOrderNoList);
        tfmRepayPlansReq.setOrigExtBizOrderId(repayApplyNo);
        tfmRepayPlansReq.setLockAmount(lockAmount);
        tfmRepayPlansReq.setStmtNo(billCycle);
        tfmRepayPlansReq.setDeductType(deductType);
        tfmRepayPlansReq.setProductGroupType(productGroupType);
        tfmRepayPlansReq.setContrNo(contractNo);
        try {
            tfmRepayPlansResp = loanCoreClient.tryRepayPlans(tfmRepayPlansReq);
            List<Integer> errorCodes = configs.getTryRepayPlanErrorCode();
            TFMRepayPlansRespFeign finalTfmRepayPlansResp = tfmRepayPlansResp;
            if (finalTfmRepayPlansResp != null && StringUtils.isNotEmpty(finalTfmRepayPlansResp.getRespCode()) && errorCodes.stream().anyMatch(code -> finalTfmRepayPlansResp.getRespCode().equals(code.toString()))) {
                log.warn("订单锁定失败，请重试。详细信息:{}, {}", JSON.toJSON(tfmRepayPlansReq), finalTfmRepayPlansResp.getRespDesc());
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
            }
        } catch (HttpClientException e) {
            log.warn(String.format("网络异常订单锁定失败，请重试。详细信息:[%s] %s", JSON.toJSON(tfmRepayPlansReq), e.getMessage()), e);
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR, e);
        } catch (CjjClientException | CjjServerException e) {
            log.warn(String.format("订单锁定失败，请重试。详细信息:[%s] %s", JSON.toJSON(tfmRepayPlansReq), e.getMessage()), e);
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR, e);
        }
        tfmRepayPlansResp.getBillNoList().stream().forEach(item -> {
            LockPlanResp lockPlanResp = LockPlanResp.builder().stagePlanNo(item).build();
            lockPlanRespList.add(lockPlanResp);
        });
        return lockPlanRespList;
    }


    /**
     * 还款锁分期接口
     **/
    @Override
    public List<LockPlanResp> tryRepayPlansV2(String uid, String contractNo, String billCycle, List<String> stageOrderNoList, String repayApplyNo,
                                              Integer lockAmount, ProductGroupType productGroupType, DeductType deductType) {
        TFMRepayPlansReqFeign tfmRepayPlansReq = new TFMRepayPlansReqFeign();
        tfmRepayPlansReq.setUid(uid);
        tfmRepayPlansReq.setBillNoList(stageOrderNoList);
        tfmRepayPlansReq.setOrigExtBizOrderId(repayApplyNo);
        tfmRepayPlansReq.setLockAmount(lockAmount);
        tfmRepayPlansReq.setStmtNo(billCycle);
        tfmRepayPlansReq.setDeductType(deductType);
        tfmRepayPlansReq.setProductGroupType(productGroupType);
        tfmRepayPlansReq.setContrNo(contractNo);

        TFMRepayPlansRespFeign tfmRepayPlansResp = safetyTryRepayPlans(tfmRepayPlansReq);

        List<LockPlanResp> lockPlanRespList = Lists.newArrayList();
        tfmRepayPlansResp.getBillNoList().forEach(item -> {
            LockPlanResp lockPlanResp = LockPlanResp.builder().stagePlanNo(item).build();
            lockPlanRespList.add(lockPlanResp);
        });
        return lockPlanRespList;
    }

    /**
     * 还款锁分期接口
     **/
    @Override
    public void tryRepayPlansForStage(String uid, String lockSerial, List<String> stageOrderNoList, List<String> stagePlanNoList,
                                      DeductType deductType, String extRepayType) {
        TFMRepayPlansReqFeign tfmRepayPlansReq = new TFMRepayPlansReqFeign();
        tfmRepayPlansReq.setUid(uid);
        tfmRepayPlansReq.setOrigExtBizOrderId(lockSerial);
        tfmRepayPlansReq.setDeductType(TradeUtils.nvl(deductType, DeductType.MANUAL_REPAY));
        tfmRepayPlansReq.setWorkOrder(convertWorkOrderType(extRepayType));
        tfmRepayPlansReq.setBillNoList(stageOrderNoList);
        tfmRepayPlansReq.setProductGroupType(ProductGroupType.D);
        Map<String, String> loanTermDetails = Maps.newHashMap();
        loanTermDetails.put("loanTermDetails", JSON.toJSONString(stagePlanNoList));
        tfmRepayPlansReq.setLockTermDetails(JSON.toJSONString(loanTermDetails));
        //锁分期
        safetyTryRepayPlans(tfmRepayPlansReq);
    }

    private String convertWorkOrderType(String workOrderType) {
        if (StringUtils.isBlank(workOrderType)) {
            return null;
        }
        String afterWorkOrderType;
        switch (workOrderType) {
            case LoanConstant.AO_WORKTYPE_OFFLINE:
                afterWorkOrderType = LoanConstant.STANDINGBOOK_WORKTYPE_NORMAL;
                break;
            case LoanConstant.AO_WORKTYPE_REJECTED:
                afterWorkOrderType = LoanConstant.STANDINGBOOK_WORKTYPE_KICK_BACK;
                break;
            default:
                afterWorkOrderType = workOrderType;
        }
        return afterWorkOrderType;
    }

    /**
     * S_000：成功或幂等
     * 8920：无需重试的异常
     *
     * @throws ResourceLockFailedException:直接失败；其他异常，需要重试
     */
    private TFMRepayPlansRespFeign safetyTryRepayPlans(TFMRepayPlansReqFeign tfmRepayPlansReq) {
        TFMRepayPlansRespFeign tfmRepayPlansResp;
        try {
            tfmRepayPlansResp = loanCoreClient.tryRepayPlans(tfmRepayPlansReq);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("客户账订单锁定时出现异常，网络异常，正在重试", tfmRepayPlansReq));
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR, null, e);
        }
        if (tfmRepayPlansResp == null || StringUtils.isEmpty(tfmRepayPlansResp.getRespCode())) {
            RE_LOG.warn(null, LogPayLoad.of("客户账订单锁定时出现异常，响应有误，正在重试", tfmRepayPlansReq));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
        }
        if (StringUtils.equals("S_000", tfmRepayPlansResp.getRespCode())) {
            return tfmRepayPlansResp;
        }
        List<Integer> errorCodes = configs.getTryRepayPlanErrorCode();
        if (errorCodes != null && errorCodes.stream().anyMatch(code -> tfmRepayPlansResp.getRespCode().equals(code.toString()))) {
            RE_LOG.warn(null, LogPayLoadInvoke.of("客户账订单锁定时出现异常，无需重试直接失败", tfmRepayPlansReq, tfmRepayPlansResp));
            throw new ResourceLockFailedException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode(), ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getMsg());
        }
        RE_LOG.warn(null, LogPayLoadInvoke.of("客户账订单锁定时出现异常，未知异常，正在重试", tfmRepayPlansReq, tfmRepayPlansResp));
        throw REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
    }

    /**
     * 还款入账接口
     **/
    @Override
    public RepayIncomeResp repayIncome(RepayIncomeReq repayIncomeReq, List<StageOrderWrapper> stageOrderWrapperList, Map<String, BaseDeductBill> deductBillByIncomeSerialNo) {
        RepayIncomeReqFeign repayIncomeRequest = convert2RepayIncomeReq(repayIncomeReq, deductBillByIncomeSerialNo);
        // TODO 入账报错
        RepayIncomeRespFeign repayIncomeResponse = loanCoreClient.confirmRepayPlans(repayIncomeRequest);
        if (ObjectUtils.isEmpty(repayIncomeResponse) || !"S_000".equals(repayIncomeResponse.getRespCode())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION,
                    repayIncomeResponse.getRespDesc());
        }
        return buildRepayIncomeResp(repayIncomeReq, repayIncomeResponse, stageOrderWrapperList);
    }

    /**
     * 还款入账接口
     **/
    @Override
    public RepayIncomeResp repayIncomeV2(RepayIncomeReqFeign repayIncomeRequest, List<StageOrderWrapper> stageOrderWrapperList) {
        RepayIncomeRespFeign repayIncomeResponse = loanCoreClient.confirmRepayPlans(repayIncomeRequest);
        if (ObjectUtils.isEmpty(repayIncomeResponse) || !"S_000".equals(repayIncomeResponse.getRespCode())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION,
                    repayIncomeResponse.getRespDesc());
        }
        return buildRepayIncomeV2Resp(repayIncomeRequest.getTotalAmount(), repayIncomeResponse, stageOrderWrapperList);
    }

    /**
     * 还款入账接口
     * 合并入账试算和入账
     **/
    @Override
    public RepayIncomeV2RespFeign repayIncomeV3(RepayApplyBo repayApplyBo, List<DeductBill> deductBillList, List<String> billNoList, List<RepayLoanInfo> repayLoanInfoList, String repaymentBillNo) {

        RepayIncomeV2ReqFeign repayIncomeV2Req = new RepayIncomeV2ReqFeign();
        repayIncomeV2Req.setUid(repayApplyBo.getUid());
        repayIncomeV2Req.setOrigExtBizOrderId(repayApplyBo.getRepayApplyNo());
        repayIncomeV2Req.setRepayDate(DateUtil.toDate(repayApplyBo.getRepayApplyDate()));
        repayIncomeV2Req.setTotalAmount(deductBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum());
        repayIncomeV2Req.setOverPayAmount(mergeOverPayAmt(deductBillList));
        repayIncomeV2Req.setRepayCoupon(mergeCoupon(deductBillList));
        repayIncomeV2Req.setOrderConfigsBoMap(queryOrderConfigs(StringUtils.isNotBlank(repaymentBillNo) ? repaymentBillNo : repayApplyBo.getRepayApplyNo()));
        repayIncomeV2Req.setIncomeDetails(mergeIncomeDetails(deductBillList));
        repayIncomeV2Req.setRepayLoanInfos(repayLoanInfoList);
        repayIncomeV2Req.setRepayStmts(billNoList);
        repayIncomeV2Req.setRepayExtraInfo(refreshRepayExtraInfo(repayApplyBo));
        RepayIncomeV2RespFeign repayIncomeV2Resp = loanCoreClient.repayIncome(repayIncomeV2Req);
        if (ObjectUtils.isEmpty(repayIncomeV2Resp) || !"S_000".equals(repayIncomeV2Resp.getRespCode())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION,
                    repayIncomeV2Resp.getRespDesc());
        }
        if (StringUtils.isBlank(repayIncomeV2Resp.getSuccessInd()) || CommonConst.FLAG_N.equals(repayIncomeV2Resp.getSuccessInd())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION,
                    repayIncomeV2Resp.getRespDesc());
        }
        return repayIncomeV2Resp;
    }

    public Map<String, String> refreshRepayExtraInfo(RepayApplyBo repayApplyBo) {
        Map<String, String> loanExtraInfo = new HashMap<>();
        Map<String, String> repayExtraInfo = repayApplyBo.getExtInfoMap();
        if (repayExtraInfo == null || repayExtraInfo.isEmpty()) {
            repayExtraInfo = new HashMap<>();
        }
        List<String> repayExtraKeyList = RepayExtraKey.REPAY_INCOME_TRIAL.getExtraKey();
        Map<String, String> finalRepayExtraInfo = repayExtraInfo;
        repayExtraKeyList.forEach(repayExtraKeyItem -> loanExtraInfo.putIfAbsent(repayExtraKeyItem,
                ObjectUtils.defaultIfNull(finalRepayExtraInfo.get(repayExtraKeyItem), StringUtils.EMPTY)));
        return loanExtraInfo;
    }

    public Map<String, String> refreshRepayExtraInfo(RepayApply repayApply) {
        Map<String, String> loanExtraInfo = new HashMap<>();
        Map<String, String> repayExtraInfo = ConvertUtils.convertExtInfo(repayApply.getExtField());
        if (repayExtraInfo == null || repayExtraInfo.isEmpty()) {
            repayExtraInfo = new HashMap<>();
        }
        List<String> repayExtraKeyList = RepayExtraKey.REPAY_INCOME_TRIAL.getExtraKey();
        for (String repayExtraKeyItem : repayExtraKeyList) {
            if(repayExtraInfo.containsKey(repayExtraKeyItem)){
                loanExtraInfo.put(repayExtraKeyItem,repayExtraInfo.get(repayExtraKeyItem));
            }
        }
        loanExtraInfo.put(CommonConst.GRAY_FLAG, CommonConst.V4_FLOW);
        return loanExtraInfo;
    }

    /**
     * 还款入账接口
     * 合并入账试算和入账
     **/
    @Override
    public RepayIncomeV2RespFeign packageRepayIncome(RepayApplyBo repayApplyBo, Map<String, List<DeductBill>> successDeductBillListByRepaymentBillNoMap,
                                                     Map<String, List<String>> billNoListByRepaymentBillNoMap,
                                                     Map<String, List<RepayLoanInfo>> repayLoanInfoListByRepaymentBillNoMap, String trialBillNo) {

        PackageRepayIncomeReqFeign repayIncomeReq = new PackageRepayIncomeReqFeign();
        repayIncomeReq.setUid(repayApplyBo.getUid());
        repayIncomeReq.setOrigExtBizOrderId(repayApplyBo.getRepayApplyNo());
        repayIncomeReq.setRepayDate(DateUtil.toDate(repayApplyBo.getRepayApplyDate()));
        repayIncomeReq.setOrderConfigsBoMap(queryOrderConfigs(trialBillNo));

        List<PackageRepayIncomeFeign> packageRepayIncomeFeignList = Lists.newArrayList();
        successDeductBillListByRepaymentBillNoMap.forEach((repaymentBillNo, deductBillList) -> {
            PackageRepayIncomeFeign repayIncomeV2Req = new PackageRepayIncomeFeign();
            repayIncomeV2Req.setTotalAmount(deductBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum());
            repayIncomeV2Req.setOverPayAmount(mergeOverPayAmt(deductBillList));
            repayIncomeV2Req.setRepayCoupon(mergeCoupon(deductBillList));
            repayIncomeV2Req.setIncomeDetails(mergeIncomeDetails(deductBillList));
            repayIncomeV2Req.setRepayLoanInfos(repayLoanInfoListByRepaymentBillNoMap.getOrDefault(repaymentBillNo, Lists.newArrayList()));
            repayIncomeV2Req.setRepayStmts(billNoListByRepaymentBillNoMap.getOrDefault(repaymentBillNo, Lists.newArrayList()));
            packageRepayIncomeFeignList.add(repayIncomeV2Req);

        });
        repayIncomeReq.setRepayIncomes(packageRepayIncomeFeignList);
        repayIncomeReq.setRepayExtraInfo(refreshRepayExtraInfo(repayApplyBo));
        RepayIncomeV2RespFeign repayIncomeV2Resp = loanCoreClient.packageRepayIncome(repayIncomeReq);
        if (ObjectUtils.isEmpty(repayIncomeV2Resp) || !"S_000".equals(repayIncomeV2Resp.getRespCode())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION,
                    repayIncomeV2Resp.getRespDesc());
        }
        if (StringUtils.isBlank(repayIncomeV2Resp.getSuccessInd()) || CommonConst.FLAG_N.equals(repayIncomeV2Resp.getSuccessInd())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION,
                    repayIncomeV2Resp.getRespDesc());
        }
        return repayIncomeV2Resp;
    }

    @Override
    public RepayIncomeV2RespFeign packageRepayIncome(RepayApply repayApply, List<DeductBill> deductBillList, List<String> billNoList, List<RepayLoanInfo> repayLoanInfoList, String trialBillNo) {
        PackageRepayIncomeReqFeign repayIncomeReq = new PackageRepayIncomeReqFeign();
        repayIncomeReq.setUid(repayApply.getUid());
        repayIncomeReq.setOrigExtBizOrderId(repayApply.getRepayApplyNo());
        repayIncomeReq.setRepayDate(repayApply.getCreateAt());
        repayIncomeReq.setOrderConfigsBoMap(queryOrderConfigs(trialBillNo));

        List<PackageRepayIncomeFeign> packageRepayIncomeFeignList = Lists.newArrayList();
        PackageRepayIncomeFeign repayIncomeV2Req = new PackageRepayIncomeFeign();
        repayIncomeV2Req.setTotalAmount(deductBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum());
        repayIncomeV2Req.setOverPayAmount(mergeOverPayAmt(deductBillList));
        repayIncomeV2Req.setRepayCoupon(mergeCoupon(deductBillList));
        repayIncomeV2Req.setIncomeDetails(buildIncomeDetail(deductBillList));
        repayIncomeV2Req.setRepayLoanInfos(repayLoanInfoList);
        repayIncomeV2Req.setRepayStmts(billNoList);
        packageRepayIncomeFeignList.add(repayIncomeV2Req);


        repayIncomeReq.setRepayIncomes(packageRepayIncomeFeignList);
        repayIncomeReq.setRepayExtraInfo(refreshRepayExtraInfo(repayApply));
        RepayIncomeV2RespFeign repayIncomeV2Resp = loanCoreClient.packageRepayIncome(repayIncomeReq);
        if (ObjectUtils.isEmpty(repayIncomeV2Resp) || !"S_000".equals(repayIncomeV2Resp.getRespCode())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION,
                    repayIncomeV2Resp.getRespDesc());
        }
        if (StringUtils.isBlank(repayIncomeV2Resp.getSuccessInd()) || CommonConst.FLAG_N.equals(repayIncomeV2Resp.getSuccessInd())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION,
                    repayIncomeV2Resp.getRespDesc());
        }
        return repayIncomeV2Resp;
    }

    /**
     * 构建入账明细
     * @param deductBillList
     * @return
     */
    private List<IncomeDetail> buildIncomeDetail(List<DeductBill> deductBillList) {
        List<IncomeDetail> incomeDetailList = Lists.newArrayList();


        deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS == item.getDeductStatus())
                .filter(deductBillItem -> !PayType.isCouponPay(deductBillItem.getPayType()))
                .filter(deductBillItem -> !PayType.isDeductPay(deductBillItem.getPayType()))
                .forEach(deductBill -> {
                    IncomeDetail incomeDetail = new IncomeDetail();
                    incomeDetail.setIncomeNo(deductBill.getDeductSeqNo());
                    incomeDetail.setExtBizOrderId(deductBill.getDeductBillNo());
                    incomeDetail.setChannel(getRepayChannel(deductBill));
                    incomeDetail.setRepayAmount(deductBill.getRealDeductAmount());
                    incomeDetail.setDeductType(deductBill.fetchExtInfo().getDeductAmtType());
                    incomeDetail.setDockingIncomeDate(DateUtil.toDateOrNull(deductBill.fetchExtInfo().getDockingIncomeDate()));
                    incomeDetailList.add(incomeDetail);
                });
        return incomeDetailList;
    }

    /**
    /**
     * 获取扣款渠道
     * 合作方扣款时取值为合作方code码
     * 小贷无担保走DOCKING且非AO线下还款:使用deductBill.assetBank而不是实际扣款渠道
     * 小贷无担保走PAYMENT:使用实际扣款渠道
     * AO线下还款:保持原状,使用ExtInfo.repayChannel
     * @param deductBill 扣款单
     * @return 扣款渠道
     */
    private String getRepayChannel(DeductBill deductBill) {
        // 小贷无担保走DOCKING且非AO线下还款: 使用assetBank
        if (grayApiConfigs.getXdUnsecuredAssetList().contains(deductBill.fetchExtInfo().getAssetId())
                && PayChannel.DOCKING.equals(deductBill.getPayChannel())
                && !PayType.isAoOfflinePay(deductBill.getPayType())) {
            return deductBill.getAssetBank() == null ? null : deductBill.getAssetBank().name();
        }
        // 合作方扣款
        if(deductBill.getPayChannel().equals(PayChannel.PARTNER)){
            return deductBill.fetchExtInfo().getPartnerCode();
        }
        // 其他场景: 微信支付使用子商户号,其他使用ExtInfo.repayChannel
        return PayType.isWechatPay(deductBill.getPayType()) ? deductBill.fetchExtInfo().getWeChatSubAppPayChannel() : deductBill.fetchExtInfo().getRepayChannel();
    }

    @Deprecated
    private List<IncomeDetail> mergeIncomeDetails(List<DeductBill> deductBillList) {
        List<IncomeDetail> incomeDetailList = Lists.newArrayList();

        //新策略输出，包含该成分时客账不需要扣款单成分
        List<DeductBill> fundDeductList = deductBillList.stream().filter(
                deductBill -> DeductStatus.DEDUCT_SUCCESS == deductBill.getDeductStatus()
                        && CollectionUtils.isNotEmpty(deductBill.fetchExtInfo().getComponentsEnumList())
                        && deductBill.fetchExtInfo().getComponentsEnumList().contains(ComponentInfoEnum.FUND_DEDUCT))
                        .collect(Collectors.toList());

        deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS == item.getDeductStatus())
                .filter(deductBillItem -> !PayType.isCouponPay(deductBillItem.getPayType()))
                .filter(deductBillItem -> !PayType.isDeductPay(deductBillItem.getPayType()))
                .forEach(deductBill -> {
                    IncomeDetail incomeDetail = new IncomeDetail();
                    incomeDetail.setIncomeNo(deductBill.getDeductSeqNo());
                    incomeDetail.setExtBizOrderId(deductBill.getDeductBillNo());
                    incomeDetail.setChannel(PayType.isWechatPay(deductBill.getPayType())
                            ? deductBill.fetchExtInfo().getWeChatSubAppPayChannel()
                            : deductBill.fetchExtInfo().getRepayChannel());
                    incomeDetail.setRepayAmount(deductBill.getRealDeductAmount());
                    incomeDetail.setTrialComponents(CollectionUtils.isNotEmpty(fundDeductList) ? Lists.newArrayList() : fetchRepayComponents(deductBill));
                    incomeDetail.setTrialSubComponents(CollectionUtils.isNotEmpty(fundDeductList) ? Lists.newArrayList() : fetchRepaySubComponents(deductBill.fetchExtInfo().getComponentsEnumList()));
                    incomeDetail.setDockingIncomeDate(DateUtil.toDateOrNull(deductBill.fetchExtInfo().getDockingIncomeDate()));
                    incomeDetailList.add(incomeDetail);
                });
        return incomeDetailList;
    }

    private List<ComponentsEnum> fetchRepayComponents(DeductBill deductBill) {
        List<ComponentsEnum> componentList = Lists.newArrayList();
        if (DeductBillType.PRINCIPAL_INTEREST.equals(deductBill.getDeductBillType())) {
            componentList.addAll(principalComponentList);
            return componentList;
        }
        if (DeductBillType.PRINCIPAL_INTEREST_EARLY.equals(deductBill.getDeductBillType())) {
            componentList.addAll(principalEarlyComponentList);
            return componentList;
        }
        if(!StringUtils.equals("V2", deductBill.fetchExtInfo().getDcpFlag()) && CollectionUtils.isNotEmpty(deductBill.fetchExtInfo().getComponentsEnumList())){
            //2022年07月21日16:49:06 截止当前时间只有vh310、vr300会进到此逻辑  2023年11月01日17:01:13  vh400也会进入此逻辑
            List<ComponentInfoEnum> componentsEnumList = deductBill.fetchExtInfo().getComponentsEnumList();
            if(componentsEnumList.contains(ComponentInfoEnum.AMOUNT)){
                componentList.addAll(normalDeductComponentList);
                return componentList;
            }
            //该场景下不需要成分
            if(componentsEnumList.contains(ComponentInfoEnum.FUND_DEDUCT) || componentsEnumList.contains(ComponentInfoEnum.PAYMENT_DEDUCT)){
                return componentList;
            }


            //取出父成分
            List<ComponentInfoEnum> componentInfoEnumList = componentsEnumList.stream().filter(item -> item.getLevel() == 0).collect(Collectors.toList());
            componentInfoEnumList.forEach( componentInfoEnum -> {
                componentList.add(ComponentsEnum.valueOf(componentInfoEnum.name()));
            });
            //如果有子成分，但是没父成分则要加上父成分
            List<ComponentInfoEnum> subComponentInfoEnumList = componentsEnumList.stream().filter(item -> item.getLevel() == 1).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(subComponentInfoEnumList)){
                subComponentInfoEnumList.forEach(subComponentInfoEnum -> {
                    if(!componentList.contains(ComponentsEnum.valueOf(subComponentInfoEnum.getParentEnum().name()))){
                        componentList.add(ComponentsEnum.valueOf(subComponentInfoEnum.getParentEnum().name()));
                    }
                });
            }
            return componentList;
        }
        //默认所有成分
        componentList.addAll(normalDeductComponentList);
        return componentList;
    }

    private List<SubComponentsEnum> fetchRepaySubComponents(List<ComponentInfoEnum> componentsEnumList) {
        if(CollectionUtils.isEmpty(componentsEnumList) || componentsEnumList.stream().noneMatch(item -> item.getLevel() ==1)){
            return Lists.newArrayList();
        }
        List<ComponentInfoEnum> componentInfoEnumList = componentsEnumList.stream().filter(item -> item.getLevel() == 1).collect(Collectors.toList());

        List<SubComponentsEnum> componentList = Lists.newArrayList();
        componentInfoEnumList.forEach( componentInfoEnum -> {
            componentList.add(SubComponentsEnum.valueOf(componentInfoEnum.name()));
        });
        return componentList;
    }

    private Map<String, OrderConfigsBo> queryOrderConfigs(String trialBillNo) {
        JSONObject orderConfigJson = null;
        RepayTrialBill repayTrialBill = repayCommonTrialService.safetyGetOneByTrialBillNo(trialBillNo);
        if (ObjectUtils.isNotEmpty(repayTrialBill) && ObjectUtils.isNotEmpty(repayTrialBill.getExtInfo())) {
            orderConfigJson = repayTrialBill.getExtInfo().getRepayTrialConfigsMap();
        }
        return orderConfigJson != null ? JSONObject.parseObject(orderConfigJson.toJSONString(), new TypeReference<Map<String, OrderConfigsBo>>() {
        })
                : null;
    }

    private Integer mergeOverPayAmt(List<DeductBill> deductBillList) {
        List<DeductBill> overPayDeductBillList = deductBillList.stream().filter(item ->
                DeductStatus.DEDUCT_SUCCESS == item.getDeductStatus() && PayType.isOverPay(item.getPayType())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(overPayDeductBillList)) {
            return 0;
        }
        return overPayDeductBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum();
    }

    private RepayCoupon mergeCoupon(List<DeductBill> deductBillList) {
        List<DeductBill> couponDeductBillList = deductBillList.stream().filter(item -> DeductStatus.DEDUCT_SUCCESS == item.getDeductStatus()).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(couponDeductBillList)) {
            return null;
        }
        List<CouponWrapper> couponWrapperList = Lists.newArrayList();
        couponDeductBillList.forEach(deductBill -> {
            if (PayType.isCouponPay(deductBill.getPayType())) {
                CouponWrapper couponWrapper = couponClient.getCouponByCouponId(deductBill.getPayInstrumentNo());
                couponWrapper.setMaxCentAmt(deductBill.getRealDeductAmount());
                couponWrapperList.add(couponWrapper);
            }
            if (PayType.isDeductPay(deductBill.getPayType())) {
                CouponWrapper couponWrapper = couponClient.getCouponByCouponId(deductBill.getPayInstrumentNo());
                couponWrapper.setMaxCentAmt(deductBill.getRealDeductAmount());
                couponWrapperList.add(couponWrapper);
            }
        });
        List<RepayCoupon> repayCouponList = Lists.newArrayList();
        couponWrapperList.forEach(item -> {
            RepayCoupon repayCoupon = initRepayCoupon(item);
            repayCoupon.setCouponId(item.getCouponId());
            repayCoupon.setCouponType(item.getType());
            repayCouponList.add(repayCoupon);
        });
        return CollectionUtils.isEmpty(repayCouponList) ? null : repayCouponList.get(0);
    }

    private RepayCoupon initRepayCoupon(CouponWrapper couponWrapper) {
        RepayCoupon repayCoupon = new RepayCoupon();
        if (CouponTypeEnum.REPAY_INTEREST.name().equals(couponWrapper.getType().name())) {
            repayCoupon.setMaxValue(couponWrapper.getValue() * 100); // 转成分
            repayCoupon.setLeftValue(couponWrapper.getValue() * 100); // 转成分
            if (ObjectUtils.isNotEmpty(couponWrapper.getMaxCentAmt()) && couponWrapper.getMaxCentAmt() > 0) {
                repayCoupon.setMaxValue(couponWrapper.getMaxCentAmt());
                repayCoupon.setLeftValue(couponWrapper.getMaxCentAmt());
                return repayCoupon;
            }
        }
        if (CouponTypeEnum.REPAY_INTEREST_DISCOUNT.name().equals(couponWrapper.getType().name())) {
            CouponWrapper.UseCondition useCondition = getUseConditions(couponWrapper);
            repayCoupon.setRate(String.valueOf(useCondition.getDiscountRatioValue()));
            repayCoupon.setMaxValue(useCondition.getRedeemAmtMaxLimit() * 100);
            repayCoupon.setLeftValue(useCondition.getRedeemAmtMaxLimit() * 100);
            if (ObjectUtils.isNotEmpty(couponWrapper.getMaxCentAmt()) && couponWrapper.getMaxCentAmt() > 0) {
                repayCoupon.setMaxValue(couponWrapper.getMaxCentAmt());
                repayCoupon.setLeftValue(couponWrapper.getMaxCentAmt());
                return repayCoupon;
            }

        }
        return repayCoupon;
    }

    private CouponWrapper.UseCondition getUseConditions(CouponWrapper couponWrapper) {
        String useConditions = couponWrapper.getUseConditions();
        if (StringUtils.isBlank(useConditions)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_COUPON_INFO_ERROR);
        }
        List<CouponWrapper.UseCondition> useConditionList = JSON.parseArray(useConditions, CouponWrapper.UseCondition.class);
        if (org.apache.commons.collections.CollectionUtils.isEmpty(useConditionList)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_COUPON_INFO_ERROR);
        }
        return useConditionList.get(0);
    }

    /**
     * 构建入账返回
     */
    private RepayIncomeResp buildRepayIncomeV2Resp(int totalAmount, RepayIncomeRespFeign tfcRepayResp, List<StageOrderWrapper> stageOrderWrapperList) {
        List<RepayDetailBo> repayDetailBos = buildRepayDetailBo(tfcRepayResp, stageOrderWrapperList);
        AtomicInteger earlySettleAmount = new AtomicInteger();
        tfcRepayResp.getRepayDetailList().forEach(tfcRepayDetail ->
                earlySettleAmount.addAndGet(Integer.parseInt(CommonUtils.nvl(tfcRepayDetail.getEarlySettleAmount(), BigDecimal.ZERO).toString())));
        RepayOffStatusEnum repayStatus = ObjectUtils.defaultIfNull(tfcRepayResp.getActualAmount(), new BigDecimal(0)).intValue() < totalAmount
                ? RepayOffStatusEnum.PARTIAL_REPAYING : RepayOffStatusEnum.REPAID;
        return RepayIncomeResp.builder()
                .repayDetailBos(repayDetailBos)
                .totalAmount(totalAmount)
                .actualAmount(ObjectUtils.defaultIfNull(tfcRepayResp.getActualAmount(), new BigDecimal(0)).intValue())
                .repayStatus(repayStatus)
                .incomeDate(tfcRepayResp.getIncomeDate())
                .settleOrders(tfcRepayResp.getSettleBillList())
                .settlePlans(tfcRepayResp.getSettleTermList().stream().map(SettleTermFeign::getTermId).collect(Collectors.toList()))
                .earlySettleAmount(earlySettleAmount.get() > 0 ? earlySettleAmount.get() : null)
                .build();
    }

    /**
     * 构建入账返回
     */
    private RepayIncomeResp buildRepayIncomeResp(RepayIncomeReq repayIncomeReq, RepayIncomeRespFeign tfcRepayResp,
                                                 List<StageOrderWrapper> stageOrderWrapperList) {
        List<RepayDetailBo> repayDetailBos = buildRepayDetailBo(tfcRepayResp, stageOrderWrapperList);
        int totalAmount = repayIncomeReq.getRepayIncomeBos().stream()
                .mapToInt(repayIncomeBo -> repayIncomeBo.getIncomeOrderTrials().stream()
                        .mapToInt(incomeOrderTrial -> Optional.ofNullable(incomeOrderTrial.getRepayAmount()).orElse(0)).sum())
                .sum();

        AtomicInteger earlySettleAmount = new AtomicInteger();
        tfcRepayResp.getRepayDetailList().forEach(tfcRepayDetail -> earlySettleAmount.addAndGet(
                Integer.parseInt(CommonUtils.nvl(tfcRepayDetail.getEarlySettleAmount(), BigDecimal.ZERO).toString())));
        RepayOffStatusEnum repayStatus =
                ObjectUtils.defaultIfNull(tfcRepayResp.getActualAmount(), new BigDecimal(0)).intValue() < totalAmount
                        ? RepayOffStatusEnum.PARTIAL_REPAYING : RepayOffStatusEnum.REPAID;
        return RepayIncomeResp.builder().repayDetailBos(repayDetailBos).totalAmount(totalAmount)
                .actualAmount(ObjectUtils.defaultIfNull(tfcRepayResp.getActualAmount(), new BigDecimal(0)).intValue())
                .repayStatus(repayStatus).repayStatus(repayStatus).incomeDate(tfcRepayResp.getIncomeDate())
                .settleOrders(tfcRepayResp.getSettleBillList())
                .settlePlans(
                        tfcRepayResp.getSettleTermList().stream().map(SettleTermFeign::getTermId).collect(Collectors.toList()))
                .earlySettleAmount(earlySettleAmount.get() > 0 ? earlySettleAmount.get() : null).build();
    }

    /**
     * 构建入账返回明细
     */
    private List<RepayDetailBo> buildRepayDetailBo(RepayIncomeRespFeign tfcRepayResp,
                                                   List<StageOrderWrapper> stageOrderWrapperList) {
        Map<String, Integer> planLeftAmount = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, StageOrderWrapper.StagePlan::getLeftAmount));
        List<RepayDetailBo> repayDetailBos = Lists.newArrayList();
        tfcRepayResp.getRepayDetailList().forEach(tfcRepayDetail -> {
            List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList = Lists.newArrayList();
            AtomicInteger repayAmount = new AtomicInteger(0);
            AtomicInteger realRepayAmount = new AtomicInteger(0);
            if (CollectionUtils.isNotEmpty(tfcRepayDetail.getRepayDetailPlanList())) {
                tfcRepayDetail.getRepayDetailPlanList().forEach(tfcRepayDetailPlan -> {
                    repayAmount.addAndGet(Integer.parseInt(tfcRepayDetailPlan.getLeftAmount().toString()));
                    realRepayAmount.addAndGet(Integer.parseInt(tfcRepayDetailPlan.getRealRepayAmount().toString()));
                    repayDetailPlanList.add(RepayDetailBo.RepayDetailPlan.builder()
                            .uid(tfcRepayResp.getUid())
                            .stagePlanNo(tfcRepayDetailPlan.getTermId())
                            .stageNo(tfcRepayDetailPlan.getStageNo())
                            .orderNo(tfcRepayDetailPlan.getBillNo())
                            .principle(Integer.valueOf(tfcRepayDetailPlan.getPrinciple().toString()))
                            .fee(Integer.valueOf(tfcRepayDetailPlan.getFee().toString()))
                            .lateFee(Integer.valueOf(CommonUtils.nvl(tfcRepayDetailPlan.getLateFee(), new BigDecimal("0")).toString()))
                            .interest(Integer.valueOf(CommonUtils.nvl(tfcRepayDetailPlan.getInterest(), new BigDecimal("0")).toString()))
                            .warrantyFee(Integer.valueOf(CommonUtils.nvl(tfcRepayDetailPlan.getWarrantyFee(), new BigDecimal("0")).toString()))
                            .realRepayAmount(Integer.valueOf(tfcRepayDetailPlan.getRealRepayAmount().toString()))
                            .merchantFee(Integer.valueOf(CommonUtils.nvl(tfcRepayDetailPlan.getMerchantFee(), new BigDecimal("0")).toString()))
                            .prepaymentFee(Integer.valueOf(CommonUtils.nvl(tfcRepayDetailPlan.getPrepaymentFee(), new BigDecimal("0")).toString()))
                            .repayAmount(Integer.parseInt(tfcRepayDetailPlan.getRepayAmount().toString()))
                            .leftAmount(planLeftAmount.get(tfcRepayDetailPlan.getTermId()))
                            .stageTotal(tfcRepayDetailPlan.getStageTotal()).build());
                });
                RepayOffStatusEnum repayStatus = realRepayAmount.get() < repayAmount.get() ? RepayOffStatusEnum.PARTIAL_REPAYING : RepayOffStatusEnum.REPAID;
                repayDetailBos.add(RepayDetailBo.builder()
                        .uid(tfcRepayResp.getUid())
                        .incomeDetail(tfcRepayDetail.getExtBizOrderId())
                        .repayDetailPlanList(repayDetailPlanList)
                        .repayStatus(repayStatus)
                        .realTotalRepayAmount(realRepayAmount.get())
                        .build());
            }
        });
        return repayDetailBos;
    }

    private RepayIncomeReqFeign convert2RepayIncomeReq(RepayIncomeReq repayIncomeReq, Map<String, BaseDeductBill> deductBillByIncomeSerialNo) {
        RepayIncomeReqFeign repayIncomeRequest = new RepayIncomeReqFeign();
        repayIncomeRequest.setUid(repayIncomeReq.getUid());
        repayIncomeRequest.setOrigExtBizOrderId(repayIncomeReq.getLockSerial());
        Set<String> orderSet = new HashSet<>();
        Set<String> billCycleSet = new HashSet<>();
        // 查询订单结清减免金额
        Map<String, Integer> orderReduceAmtMap = groupByReduceAtByOrder(repayIncomeReq.getRepayIncomeBos());
        repayIncomeReq.getRepayIncomeBos()
                .forEach(repayIncomeBo -> repayIncomeBo.getIncomeOrderTrials().forEach(incomeOrderTrial -> {
                    if (StringUtils.isNotEmpty(incomeOrderTrial.getOrderNo())) {
                        orderSet.add(incomeOrderTrial.getOrderNo());
                    }
                }));
        repayIncomeReq.getRepayIncomeBos()
                .forEach(repayIncomeBo -> repayIncomeBo.getIncomeOrderTrials().forEach(incomeOrderTrial -> {
                    if (StringUtils.isNotEmpty(incomeOrderTrial.getBillCycle())) {
                        billCycleSet.add(incomeOrderTrial.getBillCycle());
                    }
                }));
        repayIncomeRequest.setUid(repayIncomeReq.getUid());
        if (CollectionUtils.isEmpty(billCycleSet)) {
            repayIncomeRequest.setBillNoList(Lists.newArrayList(orderSet));
        } else {
            repayIncomeRequest.setStmtNo(Lists.newArrayList(billCycleSet).get(0));
        }
        repayIncomeRequest.setCoupon(ObjectUtils.isEmpty(repayIncomeReq.getCoupon()) ? null
                : modelMapper.map(repayIncomeReq.getCoupon(), CouponFeign.class));
        List<IncomeBoFeign> incomeBoList = convert2RepayIncomeBos(repayIncomeReq, orderReduceAmtMap, deductBillByIncomeSerialNo);
        repayIncomeRequest.setRepayIncomeBos(incomeBoList);
        repayIncomeRequest.setRepayDate(repayIncomeReq.getRepayDate());
        repayIncomeRequest.setTotalAmount(repayIncomeReq.getTotalAmount());
        return repayIncomeRequest;
    }

    private List<IncomeBoFeign> convert2RepayIncomeBos(RepayIncomeReq repayIncomeReq,
                                                       Map<String, Integer> orderReduceAmountMap, Map<String, BaseDeductBill> deductBillByIncomeSerialNo) {
        List<IncomeBoFeign> incomeBoList = Lists.newArrayList();
        repayIncomeReq.getRepayIncomeBos().forEach(repayIncomeBo -> {
            List<IncomeOrderTrialFeign> tfcIncomeOrderTrials = Lists.newArrayList();
            repayIncomeBo.getIncomeOrderTrials().forEach(incomeOrderTrial -> {
                List<IncomePlanTrialFeign> tfcIncomePlanTrials = Lists.newArrayList();
                incomeOrderTrial.getIncomePlanTrial().forEach(incomePlanTrial -> {
                    tfcIncomePlanTrials.add(fetchIncomePlanTrialFeign(incomeOrderTrial, incomePlanTrial));
                });
                tfcIncomeOrderTrials
                        .add(fetchIncomeOrderTrialFeign(orderReduceAmountMap, incomeOrderTrial, tfcIncomePlanTrials));
            });
            IncomeBoFeign incomeBo = new IncomeBoFeign();
            incomeBo.setAmount(repayIncomeBo.getAmount());
            incomeBo.setExtBizOrderId(repayIncomeBo.getIncomeSerial());
            incomeBo.setChannel(repayIncomeBo.getChannel());
            incomeBo.setIncomeOrderTrialList(tfcIncomeOrderTrials);
            incomeBo.setIncomeNo(deductBillByIncomeSerialNo.get(repayIncomeBo.getIncomeSerial()).getDeductSeqNo());
            incomeBoList.add(incomeBo);
        });
        return incomeBoList;
    }

    private IncomeOrderTrialFeign fetchIncomeOrderTrialFeign(Map<String, Integer> orderReduceAmountMap,
                                                             IncomeOrderTrial incomeOrderTrial, List<IncomePlanTrialFeign> tfcIncomePlanTrials) {
        IncomeOrderTrialFeign incomeOrderTrialFeign = new IncomeOrderTrialFeign();
        incomeOrderTrialFeign.setAmount(incomeOrderTrial.getAmount());
        incomeOrderTrialFeign.setLeftAmount(incomeOrderTrial.getLeftAmount());
        incomeOrderTrialFeign.setRepayAmount(incomeOrderTrial.getRepayAmount());
        incomeOrderTrialFeign.setEarlySettleAmount(orderReduceAmountMap.get(incomeOrderTrial.getOrderNo()));
        incomeOrderTrialFeign.setBillNo(incomeOrderTrial.getOrderNo());
        incomeOrderTrialFeign.setIncomePlanTrialList(tfcIncomePlanTrials);
        return incomeOrderTrialFeign;
    }

    private IncomePlanTrialFeign fetchIncomePlanTrialFeign(IncomeOrderTrial incomeOrderTrial, IncomePlanTrial incomePlanTrial) {
        IncomePlanTrialFeign incomePlanTrialFeign = new IncomePlanTrialFeign();
        incomePlanTrialFeign.setAdjustAmountInfoMap(fetchAdjustAmountInfoMap(incomePlanTrial.getAdjustAmountInfoBo()));
        incomePlanTrialFeign.setStmtNo(incomeOrderTrial.getBillCycle());
        incomePlanTrialFeign.setAmount(incomePlanTrial.getAmount());
        incomePlanTrialFeign.setLeftAmount(incomePlanTrial.getLeftAmount());
        incomePlanTrialFeign.setRepayAmount(incomePlanTrial.getRepayAmount());
        incomePlanTrialFeign.setTermId(incomePlanTrial.getStagePlanNo());
        return incomePlanTrialFeign;
    }

    private Map<String, AdjustAmountInfoBoFeign>
    fetchAdjustAmountInfoMap(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap) {
        Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap = Maps.newHashMap();
        if (adjustAmountInfoBoMap != null && !adjustAmountInfoBoMap.isEmpty()) {
            adjustAmountInfoBoMap.entrySet().stream().forEach(item -> {
                adjustAmountInfoMap.computeIfAbsent(item.getKey().name(),
                        v -> convert2AdjustAmountInfoBoFeign(item.getValue()));
            });
        }
        return adjustAmountInfoMap;
    }

    private AdjustAmountInfoBoFeign convert2AdjustAmountInfoBoFeign(AdjustAmountInfoBo adjustAmountInfoBo) {
        AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = new AdjustAmountInfoBoFeign();
        BeanUtils.copyProperties(adjustAmountInfoBo, adjustAmountInfoBoFeign);
        return adjustAmountInfoBoFeign;
    }

    /**
     * 计算提前结清减免金额
     */
    private Map<String, Integer> groupByReduceAtByOrder(List<RepayIncomeBo> repayIncomeBos) {
        Map<String, Integer> orderReduceAmountMap = Maps.newHashMap();
        repayIncomeBos.forEach(repayIncomeBo -> repayIncomeBo.getIncomeOrderTrials().forEach(incomeOrderTrial -> {
            int earlySettleReduceAmount = incomeOrderTrial.getIncomePlanTrial().stream().mapToInt(incomePlanTrial -> {
                Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBos = incomePlanTrial.getAdjustAmountInfoBo();
                AdjustAmountInfoBo adjustAmountInfoBo = adjustAmountInfoBos.get(ComponentsEnum.AMOUNT);
                return adjustAmountInfoBo.getReduceValue();
            }).sum();
            int allReduceAmount = CommonUtils.nvl(orderReduceAmountMap.get(incomeOrderTrial.getOrderNo()), 0)
                    + CommonUtils.nvl(earlySettleReduceAmount, 0);
            orderReduceAmountMap.put(incomeOrderTrial.getOrderNo(), allReduceAmount);
        }));
        return orderReduceAmountMap;
    }

    /**
     * 还款解锁分期接口
     **/
    @Override
    public void cancelRepayPlans(String lockSerial) {
        TFMCancelRepayPlansReqFeign tfmCancelRepayPlansReq = new TFMCancelRepayPlansReqFeign();
        tfmCancelRepayPlansReq.setOrigExtBizOrderId(lockSerial);
        try {
            TFMCancelRepayPlansRespFeign repayPlansResp = loanCoreClient.cancelRepayPlans(tfmCancelRepayPlansReq);
            if (repayPlansResp == null ) {
                throw REExceptionUtils.newServerException(ErrorCode.STAGE_CAN_NOT_BE_UNLOCKED_DUE_TO_UNKNOWN_EXCEPTION,
                        "核心返回为null", lockSerial);
            }
            if ("E_042".equals(repayPlansResp.getRespCode())) {
                RE_LOG.warn(null, LogPayLoad.of("客户账订单解锁时交易记录不存在，自动忽略", lockSerial));
                return;
            }
            if(!"S_000".equals(repayPlansResp.getRespCode())){
                throw REExceptionUtils.newServerException(ErrorCode.STAGE_CAN_NOT_BE_UNLOCKED_DUE_TO_UNKNOWN_EXCEPTION,
                        repayPlansResp.getRespDesc(), lockSerial);
            }
        } catch (CjjClientException | CjjServerException | HttpClientException e) {
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_CAN_NOT_BE_UNLOCKED_DUE_TO_UNKNOWN_EXCEPTION,
                    e.getMessage(), lockSerial);
        }
    }

    /**
     * 还款返现接口
     **/
    @Override
    public void orderRefundIncome(RefundIncomeReq incomeReq) {
        TFBRefundNoticeReqFeign tfbRefundNoticeReq = new TFBRefundNoticeReqFeign();
        tfbRefundNoticeReq.setBillNo(incomeReq.getOrderNo());
        tfbRefundNoticeReq.setRefundChannel(incomeReq.getRefundChannel());
        tfbRefundNoticeReq.setSchRefundAmt(incomeReq.getRefundAmount());
        tfbRefundNoticeReq.setRefundSerNo(incomeReq.getRequestSerial());
        loanCoreClient.orderRefundIncome(tfbRefundNoticeReq);
    }

    @Override
    public void orderRebateIncome(RefundIncomeReq rebateIncomeReq) {
        TFBRefundNoticeReqFeign tfbRefundNoticeReq = new TFBRefundNoticeReqFeign();
        // 订单号
        tfbRefundNoticeReq.setBillNo(rebateIncomeReq.getOrderNo());
        // 返现请求流水号不能为空
        tfbRefundNoticeReq.setRefundSerNo(rebateIncomeReq.getRequestSerial());
        // 返现渠道
        tfbRefundNoticeReq.setRefundChannel(rebateIncomeReq.getRefundChannel());
        // 返现类型，优惠券返现类型
        tfbRefundNoticeReq.setRefundType(rebateIncomeReq.getRequestType().name());
        // 分期返现明细
        List<TFBRefundNoticeReqFeign.RebateDetail> rebateDetails = rebateIncomeReq.getRebateTerms()
                .stream()
                .map(rebateTerm -> {
                    TFBRefundNoticeReqFeign.RebateDetail rebateDetail = new TFBRefundNoticeReqFeign.RebateDetail();
                    // 分期号
                    rebateDetail.setTermId(rebateTerm.getTermId());
                    // 返现金额
                    rebateDetail.setRebateAmt(rebateTerm.getRebateAmt());
                    return rebateDetail;
                })
                .collect(Collectors.toList());
        tfbRefundNoticeReq.setRebateDetails(rebateDetails);
        tfbRefundNoticeReq.setRefundAmt(rebateIncomeReq.getRefundAmount());
        tfbRefundNoticeReq.setTransDate(rebateIncomeReq.getTransDate());
        loanCoreClient.orderRefundIncome(tfbRefundNoticeReq);
    }

    /**
     * 还款锁分期接口,支持多账期，多订单
     **/
    @Override
    public List<LockPlanResp> tryRepayPlansV3(String uid, List<String> billNoList, Map<String, List<String>> stagePlanNoByOrderNoMap, String repayApplyNo,
                                              Integer lockAmount, DeductType deductType, String extRepayType) {
        RepayApplyReqFeign repayApplyReqFeign = new RepayApplyReqFeign();
        repayApplyReqFeign.setUid(uid);
        repayApplyReqFeign.setOrigExtBizOrderId(repayApplyNo);
        repayApplyReqFeign.setLockAmount(lockAmount);
        repayApplyReqFeign.setDeductType(deductType);
        repayApplyReqFeign.setWorkOrder(convertWorkOrderType(extRepayType));
        repayApplyReqFeign.setLockStmts(billNoList);
        repayApplyReqFeign.setLockLoanList(fetchRepayDetail(stagePlanNoByOrderNoMap));

        RepayApplyRespFeign repayApplyRespFeign = repayTryRepayPlans(repayApplyReqFeign);

        List<LockPlanResp> lockPlanRespList = Lists.newArrayList();
        repayApplyRespFeign.getLockLoanList().forEach(item -> {
            LockPlanResp lockPlanResp = LockPlanResp.builder().stagePlanNo(item.getBillNo()).build();
            lockPlanRespList.add(lockPlanResp);
        });
        return lockPlanRespList;
    }

    private List<RepayDetail> fetchRepayDetail(Map<String, List<String>> stagePlanNoByOrderNoMap) {
        if (MapUtils.isEmpty(stagePlanNoByOrderNoMap)) {
            return null;
        }
        List<String> orderNoList = stagePlanNoByOrderNoMap.keySet().stream().map(String::toString).collect(Collectors.toList());
        List<RepayDetail> detailList = Lists.newArrayList();
        orderNoList.forEach(orderNo -> {
            RepayDetail repayDetail = new RepayDetail();
            repayDetail.setBillNo(orderNo);
            repayDetail.setLockTermDetails(stagePlanNoByOrderNoMap.getOrDefault(orderNo, Lists.newArrayList()));
            detailList.add(repayDetail);
        });
        return detailList;
    }

    /**
     * S_000：成功或幂等
     * successInd 为N，@throws ResourceLockFailedException:直接失败；不需重试解锁
     * 其他异常，需要重试
     */
    private RepayApplyRespFeign repayTryRepayPlans(RepayApplyReqFeign repayApplyReq) {
        RepayApplyRespFeign repayApplyResp;
        try {
            repayApplyResp = loanCoreClient.tryRepayPlans(repayApplyReq);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("客户账订单锁定时出现异常，网络异常，正在重试", repayApplyReq));
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR, null, e);
        }
        if (repayApplyResp == null || StringUtils.isEmpty(repayApplyResp.getRespCode())) {
            RE_LOG.warn(null, LogPayLoad.of("客户账订单锁定时出现异常，响应有误，正在重试", repayApplyReq));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
        }
        //成功
        if (StringUtils.equals("S_000", repayApplyResp.getRespCode())) {
            return repayApplyResp;
        }
        //还款账期顺序错误
        if (StringUtils.equals("repay_order_error", repayApplyResp.getRespCode())) {
            RE_LOG.warn(null, LogPayLoad.of("客户账订单锁定时出现异常,还款账期顺序错误", repayApplyResp));
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR,repayApplyResp.getRespDesc());
        }
        //有锁定中
        if (StringUtils.isNotBlank(repayApplyResp.getSuccessInd()) && CommonConst.FLAG_N.equals(repayApplyResp.getSuccessInd())) {
            RE_LOG.warn(null, LogPayLoadInvoke.of("客户账订单锁定时出现异常，无需重试直接失败", repayApplyReq, repayApplyResp));
            throw new ResourceLockFailedException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getCode(), ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR.getMsg());
        }
        RE_LOG.warn(null, LogPayLoadInvoke.of("客户账订单锁定时出现异常，未知异常，正在重试", repayApplyReq, repayApplyResp));
        throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_STATUS_ERROR);
    }
}
