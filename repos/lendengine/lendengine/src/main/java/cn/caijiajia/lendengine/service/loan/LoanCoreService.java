package cn.caijiajia.lendengine.service.loan;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendResultDataByLoanCoreBo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.TnqBillGatherReq;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.safetyrpc.CommonOrderQueryInput;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.order.CancelOrderReq;
import cn.caijiajia.loanutil.enums.Indicator;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.sunline.cls.base.service.api.tfb.BankScheduleReq;
import cn.sunline.cls.param.enums.CouponTypeEnum;
import cn.sunline.feignclient.*;
import cn.sunline.feignclient.model.tfd.*;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.model.yer.*;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModelProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zengxiaojie
 * 新核心对应接口
 */
@Slf4j
@Service
@SuppressWarnings("java:S1133")
public class LoanCoreService {

    private static final String TFDWITHDRAW_S = "S_000";
    /**
     * 订单不存在错误码
     */
    private static final int CODE_DO_CANCEL_ORDER_NOT_FOUND = 405;
    private static final String TFBPPSYN_Y = "Y";
    @Autowired
    private ContractClient contractClient;
    @Autowired
    private WithdrawClient withdrawClient;
    @Autowired
    private SetupWithdrawClient setupWithdrawClient;
    @Autowired
    private PpsynClient ppsynClient;
    @Autowired
    private OrderClient orderClient;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private TNQDefaultLoanTermClient tnqDefaultLoanTermClient;
    @Autowired
    private ProductClient productClient;
    @Autowired
    private TnqBillClient tnqBillClient;
    @Autowired
    private TnqBillClientV2 tnqBillClientV2;
    @Autowired
    private ILendRecordService lendRecordService;

    /**
     * 获取逾期罚息利率
     *
     * @return
     */
    public BigDecimal getPenRate(String uid, String orderNo) {
        TNQBillRespFeign tnqBillRespFeign = queryTnqBill(uid, orderNo);
        if (CollectionUtils.isNotEmpty(tnqBillRespFeign.getLoanList())) {
            return tnqBillRespFeign.getLoanList().get(0).getPenRate();
        }
        return null;
    }

    /**
     * 通过loancore
     *
     * @param uid
     * @param orderNo
     * @return
     */
    public LendResultDataByLoanCoreBo getLendResultDataByLoanCoreBo(String uid, String orderNo) {
        LendResultDataByLoanCoreBo lendResultDataByLoanCoreBo = new LendResultDataByLoanCoreBo();

        TnqBillRespFeignV2 tnqBillRespFeignV2 = queryTnqBillV2(uid, orderNo);
        if (CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList())) {
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBillRespFeignV2.getLoanList().get(0);
            lendResultDataByLoanCoreBo.setPenRate(loanInfoNewItemFeignV2.getPenRate());
            // 获取优惠券信息
            lendResultDataByLoanCoreBo.setCouponEffectiveType(loanInfoNewItemFeignV2.getSettleConfigs() != null ? loanInfoNewItemFeignV2.getSettleConfigs().getCouponEffectiveType() : null);
            lendResultDataByLoanCoreBo.setCouponAmount(LoanInfoMapping.getLoanCoupAmt(loanInfoNewItemFeignV2));
        }
        return lendResultDataByLoanCoreBo;
    }

    /**
     * 取借据信息
     * range:L，只能查到订单信息，不返回分期信息
     *
     * @deprecated 接口提供方变更响应字段类型「BigDecimal 变更为 Integer」，可以使用 {@link #queryTnqBillV2(String, String)} 需要稍微关注下性能问题
     */
    @Deprecated
    public TNQBillRespFeign queryTnqBill(String uid, String orderNo) {
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setUid(uid);
        req.setBillNos(Lists.newArrayList(orderNo));
        req.setRange("L");
        TNQBillRespFeign tnqBillRespFeign = tnqBillClient.tnqBill(req);
        return tnqBillRespFeign;
    }

    /**
     * 取借据信息
     * range:T，返回所有信息
     */
    public TnqBillRespFeignV2 queryTnqBillV2(String uid, String orderNo) {
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setUid(uid);
        req.setBillNos(Lists.newArrayList(orderNo));
        req.setRange(ContractQueryRangeEnum.TERM.getRange());
        return tnqBillClientV2.tnqBillV2(req);
    }

    public TnqBillRespFeignV2 queryTnqBillV2(TnqBillGatherReq tnqBillGatherReq) {
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setUid(tnqBillGatherReq.getUid());
        if (StringUtils.isNotBlank(tnqBillGatherReq.getStageOrderNo())) {
            req.setBillNos(Lists.newArrayList(tnqBillGatherReq.getStageOrderNo()));
        }
        req.setRange(ContractQueryRangeEnum.LOAN.getRange());
        if (CollectionUtils.isNotEmpty(tnqBillGatherReq.getStatusList())) {
            req.setStatuses(tnqBillGatherReq.getStatusList());
        }
        return tnqBillClientV2.tnqBillV2(req);
    }

    /**
     * 取借据信息，包含分期
     *
     * @deprecated 接口提供方变更响应字段类型「BigDecimal 变更为 Integer」，可以使用 {@link #queryTnqBillV2(String, String)}
     */
    @Deprecated
    public TNQBillRespFeign queryTnqBillWithPlan(String uid, String orderNo) {
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setUid(uid);
        req.setBillNos(Lists.newArrayList(orderNo));
        req.setRange(ContractQueryRangeEnum.TERM.getRange());
        return tnqBillClient.tnqBill(req);
    }

    /**
     * 取借据信息数量
     */
    public long queryTnqBillCount(String uid) {
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setUid(uid);
        req.setRange(ContractQueryRangeEnum.LOAN_COUNT.getRange());
        TNQBillRespFeign tnqBillRespFeign = tnqBillClient.tnqBill(req);
        Long count = tnqBillRespFeign.getLoanCount();
        if (count == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.BILL_INFO_NOT_EXIST);
        }
        return count;
    }

    public TnqBillRespFeignV2 queryTnqBillV2(CommonOrderQueryInput commonInput) {
        TNQBillReqFeign req = getTnqBillReqFeign(commonInput);
        //默认T
        if (StringUtils.isBlank(req.getRange())) {
            req.setRange(ContractQueryRangeEnum.TERM.getRange());
        }
        return tnqBillClientV2.tnqBillV2(req);
    }

    /**
     * 获取订单数量
     *
     * @param commonInput
     * @return
     */
    public long queryTnqBillCount(CommonOrderQueryInput commonInput) {
        TNQBillReqFeign req = getTnqBillReqFeign(commonInput);
        req.setRange(ContractQueryRangeEnum.LOAN_COUNT.getRange());
        TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(req);
        return TradeUtils.nvl(tnqBillRespFeignV2.getLoanCount(), 0L);
    }

    private TNQBillReqFeign getTnqBillReqFeign(CommonOrderQueryInput commonInput) {
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setUid(commonInput.getUid());
        req.setRange(commonInput.getRange());
        if (CollectionUtils.isNotEmpty(commonInput.getOrderNos())) {
            req.setBillNos(commonInput.getOrderNos());
        }
        if (CollectionUtils.isNotEmpty(commonInput.getBusinessTypes())) {
            req.setBusinessTypes(commonInput.getBusinessTypes());
        }
        if (CollectionUtils.isNotEmpty(commonInput.getLendStatus())) {
            req.setLendStatus(commonInput.getLendStatus());
        } else if (CollectionUtils.isNotEmpty(commonInput.getStatuses())) {
            req.setStatuses(commonInput.getStatuses());
        }
        return req;
    }


    /**
     * 账单开户前合同查询
     *
     * @param uid
     * @param productGroupCd
     * @return
     */
    public TNQContractRespFeign queryTNQContractForBill(String uid, String productGroupCd) {
        TNQContractReqFeign tnqContractQueryReq = new TNQContractReqFeign();
        tnqContractQueryReq.setUid(uid);
        tnqContractQueryReq.setRange(ContractQueryRangeEnum.CONTRACT.getRange());
        tnqContractQueryReq.setProductGroupCd(Arrays.asList(productGroupCd));
        TNQContractRespFeign tnqContractResp = this.queryTnqContract(tnqContractQueryReq);
        return tnqContractResp;
    }

    /**
     * 账单制try
     *
     * @param tfdSetupWithdrawReqBo
     */
    public void withdrawForBillWithContract(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TFDWithdrawRespFeign tfdWithdrawLCResp = lendWithdraw(tfdSetupWithdrawReqBo);
        if (tfdWithdrawLCResp == null || !TFDWITHDRAW_S.equals(tfdWithdrawLCResp.getRespCode())) {
            LoanCoreInterfaceErrorUtil.throwExceptionByErrorCode(tfdWithdrawLCResp);
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_WITHDRAW__ERROR);
        }
    }

    /**
     * 账单制-贷款提用
     *
     * @param tfdSetupWithdrawReqBo
     * @return
     */
    public TFDWithdrawRespFeign lendWithdraw(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TFDWithdrawReqFeign withdrawReq = new TFDWithdrawReqFeign();
        withdrawReq.setContrNo(tfdSetupWithdrawReqBo.getContractNo());
        withdrawReq.setWithdrawReq(buildWithdrawReq(tfdSetupWithdrawReqBo));
        withdrawReq.setAgreementRateReq(buildAgreementRateReq(tfdSetupWithdrawReqBo));
        if (tfdSetupWithdrawReqBo.getCoupon() != null) {
            withdrawReq.setCoupon(modelMapper.map(tfdSetupWithdrawReqBo.getCoupon(), CouponFeign.class));
        }

        //调用提款借款
        TFDWithdrawRespFeign withdrawResp = this.tryCreateBillOrder(withdrawReq);
        return withdrawResp;
    }

    public WithdrawReqFeign buildWithdrawReq(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        WithdrawReqFeign withdrawLCReq = new WithdrawReqFeign();
        withdrawLCReq.setBillNo(tfdSetupWithdrawReqBo.getOriginalOrderNo());
        //对客订单号
        withdrawLCReq.setCusOrderNo(tfdSetupWithdrawReqBo.getCusOrderNo());
        withdrawLCReq.setBank(tfdSetupWithdrawReqBo.getBank());
        withdrawLCReq.setAssetId(tfdSetupWithdrawReqBo.getAssetId());
        withdrawLCReq.setProductCd(tfdSetupWithdrawReqBo.getProductCd());
        withdrawLCReq.setProductSubCd(tfdSetupWithdrawReqBo.getProductSubCd());
        withdrawLCReq.setBussinessType(tfdSetupWithdrawReqBo.getBusinessType());
        if (tfdSetupWithdrawReqBo.getLendCard() != null) {
            withdrawLCReq.setBankCardId(tfdSetupWithdrawReqBo.getLendCard().getId());
        }
        withdrawLCReq.setExBizOrderId(tfdSetupWithdrawReqBo.getCreationSerial());
        withdrawLCReq.setLoanTerm(tfdSetupWithdrawReqBo.getStage());
        withdrawLCReq.setWithdrawAmt(tfdSetupWithdrawReqBo.getPrincipal());
        withdrawLCReq.setRepayMethod(tfdSetupWithdrawReqBo.getRepayMethod());
        withdrawLCReq.setExtOrderType(tfdSetupWithdrawReqBo.getOrderType() == null ? null : tfdSetupWithdrawReqBo.getOrderType().name());
        withdrawLCReq.setChannel(tfdSetupWithdrawReqBo.getChannel());
        withdrawLCReq.setCycleInterval(tfdSetupWithdrawReqBo.getCycleInterval());
        withdrawLCReq.setJointLoan(BooleanUtils.isTrue(tfdSetupWithdrawReqBo.getJointLoan()) ?
                cn.sunline.common.enums.Indicator.Y : cn.sunline.common.enums.Indicator.N);
        return withdrawLCReq;
    }

    public AgreementRateReqFeign buildAgreementRateReq(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        AgreementRateReqFeign agreementRateReq = new AgreementRateReqFeign();
        agreementRateReq.setRiskIntRate(tfdSetupWithdrawReqBo.getRiskIntRate());
        agreementRateReq.setFundCostIntRate(tfdSetupWithdrawReqBo.getFundCostIntRate());
        agreementRateReq.setInterestRate(tfdSetupWithdrawReqBo.getInterestRate());
        return agreementRateReq;
    }

    /**
     * 分期制借款try
     *
     * @param tfdSetupWithdrawReqBo
     */
    public void setupWithdrawForOrder(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TFDSetupWithdrawRespFeign tfdSetupWithdrawResp = lendSetupWithdraw(tfdSetupWithdrawReqBo);
        if (tfdSetupWithdrawResp == null || StringUtils.isBlank(tfdSetupWithdrawResp.getContrNo())) {
            LoanCoreInterfaceErrorUtil.throwExceptionByErrorCode(tfdSetupWithdrawResp);
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_SETUP_WITHDRAW_ERROR);
        }
    }

    /**
     * 借款-订单开户借款
     *
     * @param tfdSetupWithdrawReqBo
     * @return
     */
    private TFDSetupWithdrawRespFeign lendSetupWithdraw(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TFDSetupWithdrawReqFeign req = new TFDSetupWithdrawReqFeign();
        req.setApplyNo(tfdSetupWithdrawReqBo.getCreationSerial());
        req.setApplyDate(DateUtil.convert2Date((DateUtil.convert2Str(TradeUtils.nvl(tfdSetupWithdrawReqBo.getApplyDate(), new Date()), DateUtil.N_Y_R)), DateUtil.N_Y_R));
        req.setProductGroupCd(tfdSetupWithdrawReqBo.getProductGroupCd());
        req.setChannel(tfdSetupWithdrawReqBo.getChannel());
        CustInfoFeign custInfo = new CustInfoFeign();
        custInfo.setUid(tfdSetupWithdrawReqBo.getUid());
        req.setCustInfo(custInfo);
        req.setWithdrawReq(buildWithdrawReq(tfdSetupWithdrawReqBo));
        req.setAgreementRateReq(buildAgreementRateReq(tfdSetupWithdrawReqBo));
        if (tfdSetupWithdrawReqBo.getCoupon() != null) {
            req.setCoupon(modelMapper.map(tfdSetupWithdrawReqBo.getCoupon(), cn.sunline.feignclient.model.tfc.CouponFeign.class));
        }
        // 放款
        TFDSetupWithdrawRespFeign tfdSetupWithdrawResp = this.tryCreateOrder(req);
        return tfdSetupWithdrawResp;
    }

    /**
     * 仅移除了防腐层依赖
     */
    public OrderInfoLCBo queryLoanOrderV2(NewConfirmOrderReq newCreateOrderReq) {
        TNQOrderReqFeign orderReq = new TNQOrderReqFeign();
        orderReq.setBillNoList(Lists.newArrayList(newCreateOrderReq.getOrderNo()));
        orderReq.setExBizOrderId(newCreateOrderReq.getCreationSerial());
        orderReq.setOrderType(Lists.newArrayList(OrderType.WITHDRAW));

        TNQOrderRespFeign tnqOrderResp = this.queryTNQOrder(orderReq);
        if (tnqOrderResp == null || org.apache.commons.collections.CollectionUtils.isEmpty(tnqOrderResp.getOrderList())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.BILL_INFO_NOT_EXIST);
        }

        LoanOrderItemFeign order = tnqOrderResp.getOrderList().get(0);
        OrderInfoLCBo orderInfoLCBo = new OrderInfoLCBo();
        orderInfoLCBo.setBusinessType(order.getBusinessType());
        orderInfoLCBo.setBank(newCreateOrderReq.getBank());
        orderInfoLCBo.setPrincipal(order.getOrderAmt());
        orderInfoLCBo.setStage(order.getTerm());
        orderInfoLCBo.setUid(order.getUid());
        orderInfoLCBo.setChannel(order.getChannel());
        orderInfoLCBo.setOrderNo(newCreateOrderReq.getOrderNo());
        orderInfoLCBo.setOrderStatusForLC(order.getOrderStatus().name());
        return orderInfoLCBo;
    }


    /**
     * 订单确认ConfirmCreateOrderReq
     */
    public void confirmOrderV2(NewConfirmOrderReq confirmOrderReq, OrderInfoLCBo stageOrderInfo) {
        PushReqFeign pushReq = toTFBPPSynConfirmReqV2(confirmOrderReq, stageOrderInfo);

        // 支付回调
        PushRespFeign pushResp = this.confirmOrder(pushReq);
        if (pushResp == null || !TFBPPSYN_Y.equals(pushResp.getSuccessInd().name())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.TFBPP_SYN_ERROR);
        }
    }

    /**
     * 借款流程中，借款失败时取消订单
     */
    public void simpleCancelOrderV2(String bizSerial, boolean rejected, Integer lendAmount, String apiRejectHlOwner) {
        CancelOrderReq req = CancelOrderReq.builder()
                .creationSerial(bizSerial)
                .loanStatus(calcLoanStatus(rejected))
                .build();
        PushReqFeign pushReq = buildCancelReq(req, lendAmount);
        pushReq.setOuterRiskCode(apiRejectHlOwner);

        try {
            PushRespFeign pushResp = this.confirmOrder(pushReq);
            if (pushResp == null || !TFBPPSYN_Y.equals(pushResp.getSuccessInd().name())) {
                throw ExceptionUtils.newClientException(ErrorRspCode.STAGE_ORDER_CANCEL_ERROR);
            }
        } catch (HttpClientException e) {
            if (e.getErrorResponse() != null && e.getErrorResponse().getCode() == CODE_DO_CANCEL_ORDER_NOT_FOUND) {
                return;
            }
            throw e;
        }
    }

    private String calcLoanStatus(boolean rejected) {
        if (rejected) {
            return StageOrderStatus.LOAN_DENIED.name();
        }
        return StageOrderStatus.LEND_FAIL.name();
    }

    @SuppressWarnings("DuplicatedCode")
    public PushReqFeign toTFBPPSynConfirmReqV2(NewConfirmOrderReq confirmOrderReq, OrderInfoLCBo stageOrderInfo) {
        PushReqFeign tfbppSynReq = new PushReqFeign();
        tfbppSynReq.setExBizOrderId(confirmOrderReq.getCreationSerial());
        tfbppSynReq.setBank(confirmOrderReq.getBank());
        tfbppSynReq.setAssetId(confirmOrderReq.getAssetId());
        tfbppSynReq.setLendFundCode(confirmOrderReq.getLendFundCode());
        tfbppSynReq.setDealTime(confirmOrderReq.getLendDate() == null ? new Date() : confirmOrderReq.getLendDate());
        tfbppSynReq.setChannel(stageOrderInfo.getChannel());
        tfbppSynReq.setBankCardId(confirmOrderReq.getLendCardId());
        //成功码
        tfbppSynReq.setRespCode(TFBPPSynStatusEnum.S_000.name());
        tfbppSynReq.setRespDesc(TFBPPSynStatusEnum.S_000.getDesc());
        tfbppSynReq.setBillNo(stageOrderInfo.getOrderNo());
        tfbppSynReq.setRiskIntRate(stageOrderInfo.getRiskIntRate());
        tfbppSynReq.setFundCostIntRate(stageOrderInfo.getFundCostIntRate());
        tfbppSynReq.setInterestRate(stageOrderInfo.getInterestRate());
        tfbppSynReq.setOuterRiskCode(confirmOrderReq.getOuterRiskCode());
        if (confirmOrderReq.getCouponInput() != null) {
            tfbppSynReq.setCoupon(buildCouponForOrderIncome(confirmOrderReq.getCouponInput()));
        } else if (confirmOrderReq.getCoupon() != null) {
            LELog.warn(log, null, () -> "此逻辑不应该走到 Coupon");
            tfbppSynReq.setCoupon(modelMapper.map(confirmOrderReq.getCoupon(), cn.sunline.feignclient.model.tfc.CouponFeign.class));
        }
        List<ScheduleReqFeign> scheduleBos = new ArrayList<>();
        // 构建计划
        stageOrderInfo.getStagePlanNewBos().forEach(item -> scheduleBos.add(toTFBPPSynScheduleLendReqNew(item)));
        tfbppSynReq.setScheduleList(scheduleBos);

        tfbppSynReq.setLoanConfigs(stageOrderInfo.getLoanConfigs());
        tfbppSynReq.setTransAmt(confirmOrderReq.getLendAmount());
        stageOrderInfo.setPrincipal(confirmOrderReq.getLendAmount());
        tfbppSynReq.setApplyPrincipal(confirmOrderReq.getApplyPrincipal());
        tfbppSynReq.setMarketingAmt(confirmOrderReq.getReducePrincipal());

        // 构建合作主体
        buildCollaborativeEntity(confirmOrderReq, tfbppSynReq);

        // 构建联合贷子分期
        buildJoinLoanSubStage(confirmOrderReq, tfbppSynReq);

        // 构建AMC
        buildAmcTag(confirmOrderReq, tfbppSynReq);

        return tfbppSynReq;
    }

    // 构建amc标识
    private void buildAmcTag(NewConfirmOrderReq confirmOrderReq, PushReqFeign tfbppSynReq) {
        if (confirmOrderReq.getBankOrderInfoBo() == null) {
            return;
        }
        if(Boolean.TRUE.equals(confirmOrderReq.getBankOrderInfoBo().isWhetherAMC())){
            tfbppSynReq.setWhetherAmc(cn.sunline.common.enums.Indicator.Y);
            tfbppSynReq.setAmcCompany(confirmOrderReq.getBankOrderInfoBo().getAmcCompanyCode());
        }
    }


    /**
     * 构建联合贷子分期
     */
    private void buildJoinLoanSubStage(NewConfirmOrderReq confirmOrderReq, PushReqFeign tfbppSynReq) {
        if (confirmOrderReq.getBankOrderInfoBo() == null) {
            // 是否联合贷传参
            tfbppSynReq.setJointLoan(cn.sunline.common.enums.Indicator.N);
            return;
        }
        Indicator fzxdJointLoan = confirmOrderReq.getBankOrderInfoBo().getFzxdJointLoan();
        if (Indicator.Y.equals(fzxdJointLoan)) {
            // 是否联合贷传参
            tfbppSynReq.setJointLoan(cn.sunline.common.enums.Indicator.Y);
            // 转换为 loancore 的数据结构
            List<SubLoanReqFeign> subLoanReqList = confirmOrderReq.getBankOrderInfoBo().getSubLoanOrderBoList().stream().map(item -> {
                SubLoanReqFeign subLoanReq = new SubLoanReqFeign();
                subLoanReq.setLeadBank(Indicator.Y.equals(item.getLeadBank()) ? cn.sunline.common.enums.Indicator.Y : cn.sunline.common.enums.Indicator.N);
                subLoanReq.setSubBank(item.getSubFund());
                subLoanReq.setSubAssetId(item.getSubAssetId());
                subLoanReq.setLoanPrin(item.getSubLoanActualLoanAmount());
                subLoanReq.setSubFundInterestRate(item.getSubFundInterestRate());
                subLoanReq.setLoanRatio(item.getLoanRatio());
                subLoanReq.setSubBillNo(item.getSubStageOrderNo());
                subLoanReq.setSubTermList(item.getSubLoanPlanBoList().stream().map(planBo -> {
                    SubTermReqFeign subTermReq = new SubTermReqFeign();
                    subTermReq.setSubTermId(planBo.getSubStagePlanNo());
                    subTermReq.setTermNo(planBo.getStageNo());
                    subTermReq.setOrigSchdPrin(planBo.getPrincipal());
                    subTermReq.setOrigSchdGuarFee(planBo.getCharge());
                    subTermReq.setOrigSchdInt(planBo.getInterest());
                    subTermReq.setOrigSchdPreFee(planBo.getBreachEarlySettle());
                    subTermReq.setOrigSchdPen(planBo.getPenalty());
                    return subTermReq;
                }).collect(Collectors.toList()));
                return subLoanReq;
            }).collect(Collectors.toList());
            tfbppSynReq.setSubLoanList(subLoanReqList);
        } else {
            // 是否联合贷传参
            tfbppSynReq.setJointLoan(cn.sunline.common.enums.Indicator.N);
        }

    }

    private cn.sunline.feignclient.model.tfc.CouponFeign buildCouponForOrderIncome(Coupon couponInput) {
        cn.sunline.feignclient.model.tfc.CouponFeign couponFeign = new cn.sunline.feignclient.model.tfc.CouponFeign();
        couponFeign.setCouponId(couponInput.getCouponId());
        couponFeign.setCouponTypeEnum(CouponTypeEnum.valueOf(couponInput.getCouponType().name()));
        couponFeign.setUseConditions(couponInput.getUseConditions());
        couponFeign.setValue(couponInput.getValue());
        return couponFeign;
    }

    /**
     * 入账还款计划组装
     * @param stagePlanBo
     * @return
     */
    public ScheduleReqFeign toTFBPPSynScheduleLendReqNew(StagePlanNewBo stagePlanBo) {
        ScheduleReqFeign scheduleBo = new ScheduleReqFeign();
        scheduleBo.setTermNo(stagePlanBo.getStageNo());
        scheduleBo.setTermId(stagePlanBo.getStagePlanNo());
        scheduleBo.setPmtDueDate(DateUtil.convert2Date(DateUtil.convert2Str(stagePlanBo.getRepaymentDate(), DateUtil.N_Y_R), DateUtil.N_Y_R));
        //原始
        scheduleBo.setOrigSchdPrin(nullToZeroInt(stagePlanBo.getOriginalPrincipal()));
        //AMC 费用
        scheduleBo.setSchdTotalAmcFee(nullToZeroInt(stagePlanBo.getAmcFee()));

        //利息
        scheduleBo.setOrigSchdInt(nullToZeroInt(stagePlanBo.getOriginalInterest()));
        scheduleBo.setOrigSchdGuarFee(nullToZeroInt(stagePlanBo.getOriginalWarrantyFee()));
        scheduleBo.setOrigSchdAmcFee(nullToZeroInt(stagePlanBo.getOriginalAmcFee()));
        scheduleBo.setOrigSchdAmt(getOrigSchdAmt(scheduleBo));
        //应还的
        scheduleBo.setSchdPrin(nullToZeroInt(stagePlanBo.getPrincipal()));
        scheduleBo.setSchdInt(nullToZeroInt(stagePlanBo.getInterest()));
        scheduleBo.setSchdGuaranteeFee(nullToZeroInt(stagePlanBo.getWarrantyFee()));
        scheduleBo.setSchdAmcFee(nullToZeroInt(stagePlanBo.getAmcFee()));
        scheduleBo.setSchdAmt(getSchdAmt(scheduleBo));

        //优惠
        scheduleBo.setCoupPrin(stagePlanBo.getCouponPrincipal());
        scheduleBo.setCoupInt(stagePlanBo.getCouponInterest());
        scheduleBo.setCoupGuarFee(stagePlanBo.getCouponWarrantyFee());
        scheduleBo.setCoupAmcFee(stagePlanBo.getCouponAmcFee());
        scheduleBo.setCoupAmt(getCouponAmt(scheduleBo));
        //调减
        scheduleBo.setAdjPrin(convertToNegativeInteger(stagePlanBo.getAdjustPrincipal()));
        scheduleBo.setAdjGuarFee(convertToNegativeInteger(stagePlanBo.getAdjustWarrantyFee()));
        scheduleBo.setAdjInt(convertToNegativeInteger(stagePlanBo.getAdjustInterest()));
        scheduleBo.setAdjAmcFee(convertToNegativeInteger(stagePlanBo.getAdjustAmcFee()));
        scheduleBo.setAdjAmt(getAdjustAmt(scheduleBo));

        scheduleBo.setSchdTotalPrin(scheduleBo.getSchdPrin());
        scheduleBo.setSchdTotalGuarFee(scheduleBo.getSchdGuaranteeFee());
        scheduleBo.setSchdTotalInt(scheduleBo.getSchdInt());
        //未还
        scheduleBo.setUnpaidPrin(scheduleBo.getSchdPrin());
        scheduleBo.setUnpaidInt(scheduleBo.getSchdInt());
        scheduleBo.setUnpaidGuarFee(scheduleBo.getSchdGuaranteeFee());
        scheduleBo.setUnpaidAmcFee(scheduleBo.getSchdTotalAmcFee());

        //返现
        scheduleBo.setRebatePrin(stagePlanBo.getSchdTotRebatePrincipal());
        scheduleBo.setRebateInt(stagePlanBo.getSchdTotRebateInterest());
        scheduleBo.setRebateGuaranteeFee(stagePlanBo.getSchdTotRebateWarrantyFee());
        scheduleBo.setRebateAmcFee(nullToZeroInt(stagePlanBo.getSchdTotRebateAmcFee()));

        // 双保费相关
        scheduleBo.setOrigSchdGuarFeeIn(stagePlanBo.getOrigSchdGuarFeeIn());
        scheduleBo.setOrigSchdGuarFeeOut(stagePlanBo.getOrigSchdGuarFeeOut());
        scheduleBo.setSchdTotalGuarFeeIn(stagePlanBo.getSchdTotalGuarFeeIn());
        scheduleBo.setSchdTotalGuarFeeOut(stagePlanBo.getSchdTotalGuarFeeOut());
        scheduleBo.setCoupGuarFeeIn(stagePlanBo.getCoupGuarFeeIn());
        scheduleBo.setCoupGuarFeeOut(stagePlanBo.getCoupGuarFeeOut());
        scheduleBo.setAdjGuarFeeIn(convertToNegativeInteger(stagePlanBo.getAdjGuarFeeIn()));
        scheduleBo.setAdjGuarFeeOut(convertToNegativeInteger(stagePlanBo.getAdjGuarFeeOut()));

        // 双保费应还
        scheduleBo.setSchdGuaranteeFeeIn(nullToZeroInt(scheduleBo.getSchdTotalGuarFeeIn()));
        scheduleBo.setSchdGuaranteeFeeOut(nullToZeroInt(scheduleBo.getSchdTotalGuarFeeOut()));

        // 双保费未还
        scheduleBo.setUnpaidGuarFeeIn(nullToZeroInt(scheduleBo.getSchdTotalGuarFeeIn()));
        scheduleBo.setUnpaidGuarFeeOut(nullToZeroInt(scheduleBo.getSchdTotalGuarFeeOut()));



        return scheduleBo;
    }

    public BankScheduleReq toTFBPPSynScheduleLendReqForFocusLoan(StagePlanNewBo stagePlanBo) {
        BankScheduleReq scheduleBo = new BankScheduleReq();
        scheduleBo.setTermNo(stagePlanBo.getStageNo());
        scheduleBo.setTermId(stagePlanBo.getStagePlanNo());
        scheduleBo.setPmtDueDate(DateUtil.convert2Date(DateUtil.convert2Str(stagePlanBo.getRepaymentDate(), DateUtil.N_Y_R), DateUtil.N_Y_R));
        //原始
        scheduleBo.setOrigSchdPrin(nullToZeroBigDecimal(stagePlanBo.getOriginalPrincipal()));
        //利息
        scheduleBo.setOrigSchdInt(nullToZeroBigDecimal(stagePlanBo.getOriginalInterest()));
        scheduleBo.setOrigSchdAmt(getOrigSchdAmt(scheduleBo));
        //应还的
        scheduleBo.setSchdPrin(nullToZeroBigDecimal(stagePlanBo.getPrincipal()));
        scheduleBo.setSchdInt(nullToZeroBigDecimal(stagePlanBo.getInterest()));
        scheduleBo.setSchdAmt(getSchdAmt(scheduleBo));

        //优惠
        scheduleBo.setCoupPrin(nullToZeroBigDecimal(stagePlanBo.getCouponPrincipal()));
        scheduleBo.setCoupInt(nullToZeroBigDecimal(stagePlanBo.getCouponInterest()));
        scheduleBo.setCoupAmt(getCouponAmt(scheduleBo));
        //调减
        scheduleBo.setAdjPrin(convertToNegativeBigDecimal(stagePlanBo.getAdjustPrincipal()));
        scheduleBo.setAdjInt(convertToNegativeBigDecimal(stagePlanBo.getAdjustInterest()));
        scheduleBo.setAdjAmt(getAdjustAmt(scheduleBo));

        scheduleBo.setSchdTotalPrin(scheduleBo.getSchdPrin());
        scheduleBo.setSchdTotalInt(scheduleBo.getSchdInt());
        //未还
        scheduleBo.setUnpaidPrin(scheduleBo.getSchdPrin());
        scheduleBo.setUnpaidInt(scheduleBo.getSchdInt());
        return scheduleBo;
    }

    private BigDecimal convertToNegativeBigDecimal(Integer value) {
        if (value == null) {
            return null;
        }
        return BigDecimal.valueOf(value * (-1));
    }

    private Integer convertToNegativeInteger(Integer value) {
        if (value == null) {
            return null;
        }
        return value * (-1);
    }

    private Integer getOrigSchdAmt(ScheduleReqFeign scheduleBo) {
        return plusAll(scheduleBo.getOrigSchdPrin(), scheduleBo.getOrigSchdInt(), scheduleBo.getOrigSchdGuarFee(), scheduleBo.getOrigSchdAmcFee());
    }

    private BigDecimal getOrigSchdAmt(BankScheduleReq scheduleBo) {
        return plusAllForBigDecimal(scheduleBo.getOrigSchdPrin(), scheduleBo.getOrigSchdInt());
    }


    public int nullToZeroInt(Integer i) {
        return i != null ? i : 0;
    }

    public BigDecimal nullToZeroBigDecimal(Integer i) {
        return i != null ? BigDecimal.valueOf(i) : BigDecimal.valueOf(0);
    }

    public int plusAll(Integer before, Integer... integers) {
        int result = nullToZeroInt(before);
        if (integers == null) {
            return result;
        } else {
            Integer[] var3 = integers;
            int var4 = integers.length;

            for (int var5 = 0; var5 < var4; ++var5) {
                Integer i = var3[var5];
                result += nullToZeroInt(i);
            }

            return result;
        }
    }

    public BigDecimal plusAllForBigDecimal(BigDecimal before, BigDecimal... bigDecimals) {
        BigDecimal result = before == null ? new BigDecimal(0) : before;
        if (bigDecimals == null) {
            return result;
        } else {
            BigDecimal[] var3 = bigDecimals;
            int var4 = bigDecimals.length;

            for (int var5 = 0; var5 < var4; ++var5) {
                BigDecimal i = var3[var5] == null ? new BigDecimal(0) : var3[var5];
                result = result.add(i);
            }

            return result;
        }
    }

    private Integer getSchdAmt(ScheduleReqFeign scheduleBo) {
        return plusAll(scheduleBo.getSchdPrin(), scheduleBo.getSchdInt(), scheduleBo.getSchdGuaranteeFee(), scheduleBo.getSchdAmcFee());
    }

    private BigDecimal getSchdAmt(BankScheduleReq scheduleBo) {
        return plusAllForBigDecimal(scheduleBo.getSchdPrin(), scheduleBo.getSchdInt());
    }

    private int getCouponAmt(ScheduleReqFeign scheduleBo) {
        return plusAll(scheduleBo.getCoupPrin(), scheduleBo.getCoupInt(), scheduleBo.getCoupGuarFee(), scheduleBo.getCoupAmcFee());
    }

    private BigDecimal getCouponAmt(BankScheduleReq scheduleBo) {
        return plusAllForBigDecimal(scheduleBo.getCoupPrin(), scheduleBo.getCoupInt());
    }

    private Integer getAdjustAmt(ScheduleReqFeign scheduleBo) {
        return plusAll(scheduleBo.getAdjPrin(), scheduleBo.getAdjInt(), scheduleBo.getAdjGuarFee(), scheduleBo.getAdjAmcFee());
    }

    private BigDecimal getAdjustAmt(BankScheduleReq scheduleBo) {
        return plusAllForBigDecimal(scheduleBo.getAdjPrin(), scheduleBo.getAdjInt());
    }

    public PushReqFeign buildCancelReq(CancelOrderReq cancelOrderReq, Integer lendAmount) {
        PushReqFeign pushReq = new PushReqFeign();
        pushReq.setDealTime(new Date());
        pushReq.setTransAmt(lendAmount);
        pushReq.setExBizOrderId(cancelOrderReq.getCreationSerial());
        pushReq.setRespCode(TFBPPSynStatusEnum.E_000.name());
        pushReq.setRespDesc(StringUtils.isEmpty(cancelOrderReq.getLoanStatus()) ?
                StageOrderStatus.CANCELLED.name() : StageOrderStatus.valueOf(cancelOrderReq.getLoanStatus()).name());
        return pushReq;
    }

    /**
     * 查询开户协议
     *
     * @param req
     * @return
     */
    private TNQContractRespFeign queryTnqContract(TNQContractReqFeign req) {
        return contractClient.tnqContract(req);
    }

    /**
     * 分期订单查询
     *
     * @param req
     * @return
     */
    private TNQOrderRespFeign queryTNQOrder(TNQOrderReqFeign req) {
        return orderClient.tnqOrder(req);
    }

    /**
     * 账单制贷款
     *
     * @param req
     * @return
     */
    private TFDWithdrawRespFeign tryCreateBillOrder(TFDWithdrawReqFeign req) {
        return withdrawClient.tfdWithdraw(req);
    }


    /**
     * 放款
     *
     * @param req
     */
    private TFDSetupWithdrawRespFeign tryCreateOrder(TFDSetupWithdrawReqFeign req) {
        return setupWithdrawClient.tfdSetupWithdraw(req);
    }

    /**
     * 放款支付回调入
     *
     * @param req
     * @return
     */
    private PushRespFeign confirmOrder(PushReqFeign req) {
        return ppsynClient.tfbPPSyn(req);
    }

    /**
     * 默认分期期数查询
     */
    public TNQDefaultLoanTermRespFeign queryTradeStage(TNQDefaultLoanTermReqFeign req) {
        try {
            return tnqDefaultLoanTermClient.tnqDefaultLoanTermGroup(req);
        } catch (HttpClientException ex) {
            log.warn(String.format("/loancore/tnqDefaultLoanTerm HttpClientException by req %s", req.toString()), ex);
        } catch (Exception ex) {
            log.error(String.format("/loancore/tnqDefaultLoanTerm Exception by req %s", req.toString()), ex);
        }
        return null;
    }

    /**
     * 产品工厂
     *
     * @param req
     * @return
     */
    public TNQProductRespFeign queryProductInfo(TNQProductReqFeign req) {
        try {
            return productClient.tnqProduct(req);
        } catch (HttpClientException ex) {
            log.warn(String.format("/loancore/tnqProduct HttpClientException by req %s", req.toString()), ex);
        } catch (Exception ex) {
            log.error(String.format("/loancore/tnqProduct Exception by req %s", req.toString()), ex);
        }
        return null;
    }

    /**
     * 开户
     */
    public TFDSetupWithdrawRespFeign openAccount(String uid, String channel, String productGroupCd) {
        CustInfoFeign custInfo = new CustInfoFeign();
        custInfo.setUid(uid);
        TFDSetupWithdrawReqFeign tfdSetupWithdrawReq = new TFDSetupWithdrawReqFeign();
        tfdSetupWithdrawReq.setApplyNo(UUID.randomUUID().toString());
        tfdSetupWithdrawReq.setApplyDate(new Date());
        tfdSetupWithdrawReq.setProductGroupCd(productGroupCd);
        tfdSetupWithdrawReq.setCustInfo(custInfo);
        tfdSetupWithdrawReq.setDefaultTerm(1);
        tfdSetupWithdrawReq.setChannel(channel);

        return setupWithdrawClient.tfdSetupWithdraw(tfdSetupWithdrawReq);
    }

    /**
     * 构建合作实体信息
     *
     * @param confirmOrderReq 确认订单请求
     * @param pushReqFeign    推送请求的Feign客户端，用于设置合作实体信息
     */
    private void buildCollaborativeEntity(NewConfirmOrderReq confirmOrderReq, PushReqFeign pushReqFeign) {
        String bizSerial = confirmOrderReq.getCreationSerial();
        try {

            // 根据业务序列号获取借贷记录对象
            List<LendRecord> lendRecordList = lendRecordService.getListByOrderNo(pushReqFeign.getBillNo(), true);
            if (CollectionUtils.isEmpty(lendRecordList)) {
                return;
            }
            LendRecord lendRecord = lendRecordList.stream().filter(record ->
                            (StringUtils.equals(record.getAssetBank(), confirmOrderReq.getBank())
                                    && StringUtils.equals(record.getAssetProductId(), confirmOrderReq.getAssetId())))
                    .findFirst().orElse(null);
            if (null == lendRecord) {
                return;
            }
            // 将借贷快照转换为LendApplyBo对象
            LendApplyBo lendApplyBo = JSON.parseObject(lendRecord.getLendSnapshot(), LendApplyBo.class);

            // 如果转换后的LendApplyBo对象为空，则直接返回
            if (Objects.isNull(lendApplyBo)) {
                return;
            }
            // 如果LendApplyBo对象不为空且合作实体信息存在，则将其设置到v2Req对象中
            if (StringUtils.isNotEmpty(lendApplyBo.getCollaborativeEntity())) {
                pushReqFeign.setCollaborativeEntity(lendApplyBo.getCollaborativeEntity());
            }
            // 如果反担保实体信息存在，则将其设置到v2Req对象中
            if (StringUtils.isNotEmpty(lendApplyBo.getReverseGuaranteeEntity())) {
                pushReqFeign.setReverseGuaranteeEntity(lendApplyBo.getReverseGuaranteeEntity());
            }
            // 如果联合反担保主体存在，则将其设置到v2Req对象中
            if (StringUtils.isNotEmpty(lendApplyBo.getUnionMasterReverseGuaranteeEntity())) {
                pushReqFeign.setUnionMasterReverseGuaranteeEntity(lendApplyBo.getUnionMasterReverseGuaranteeEntity());
            }
            // 如果联合担保联合反担保主体存在，则将其设置到v2Req对象中
            if (StringUtils.isNotEmpty(lendApplyBo.getUnionUnionReverseGuaranteeEntity())) {
                pushReqFeign.setUnionUnionReverseGuaranteeEntity(lendApplyBo.getUnionUnionReverseGuaranteeEntity());
            }
        } catch (Exception e) {
            // 日志记录异常信息
            log.warn("放款入账时，构建助贷平台异常error : bizSerial-{} ", bizSerial, e);
        }
    }
}
