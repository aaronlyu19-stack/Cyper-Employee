package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.accountentry.common.util.JsonUtil;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderSnapshotExtBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateRemoteBo;
import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.DelegatorBuildService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.loancore.CreateOrderRequest;
import cn.caijiajia.accountingoperation.service.loancore.LoanCoreInterfaceErrorUtil;
import cn.caijiajia.accountingoperation.service.loancore.OrderInfoLCBo;
import cn.caijiajia.accountingoperation.service.loancore.TFDSetupWithdrawReqBo;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.CommonGrayUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountsettlement.common.request.settlementnotice.RepairOrderNoReq;
import cn.caijiajia.accountsettlement.common.response.ResponseMessage;
import cn.caijiajia.accountsettlement.feignclient.AccountSettlementFeignClient;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductGroupItem;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.req.UltraOrderResetStatusReq;
import cn.caijiajia.bankgateway.common.resp.UltraOrderResetStatusResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.SubTrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.hbloandeal.common.bo.RebuildLendRecordResponse;
import cn.caijiajia.hbloandeal.feignclient.TransLogFeignClient;
import cn.caijiajia.lendengine.common.req.RebuildOrderReq;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.feignclient.LendEngineFunctionFeignClient;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.CancelOrderReq;
import cn.caijiajia.loan.common.req.order.CreateOrderReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.feignclient.constant.ErrorRspCode;
import cn.caijiajia.loan.feignclient.constant.TFBPPSynStatusEnum;
import cn.caijiajia.loan.feignclient.service.ProductService;
import cn.caijiajia.loan.feignclient.service.ProxyCommonService;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.realrisk.common.req.SingleLimitAdjustReq;
import cn.caijiajia.realrisk.feignclient.LimitAdjustFeignClient;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.sunline.common.enums.Indicator;
import cn.sunline.feignclient.OrderClient;
import cn.sunline.feignclient.PpsynClient;
import cn.sunline.feignclient.model.tfd.*;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderReqFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderRespFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.yer.PushReqFeign;
import cn.sunline.feignclient.model.yer.PushRespFeign;
import cn.sunline.feignclient.model.yer.ScheduleReqFeign;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.loan.feignclient.constant.LoanConstant.TFDWITHDRAW_S;

/**
 * @author yuyizhao
 */
@Service
@Setter
@Slf4j
public class RecreateIntegrationService {
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private LoanRpcService loanRpcService;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private AccountSettlementFeignClient settlementFeignClient;
    @Autowired
    private LendEngineFunctionFeignClient functionFeignClient;
    @Autowired
    private TransLogFeignClient transLogFeignClient;

    @Autowired
    private DelegatorBuildService delegatorBuildService;
    @Autowired
    private LimitAdjustFeignClient limitAdjustFeignClient;
    @Autowired
    private Configs configs;

    @Autowired
    private CardProxy cardProxy;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;
    @Autowired
    private LoanTrialFeignClient loanTrialFeignClient;
    @Autowired
    private AssetAccountClient assetAccountClient;
    @Autowired
    private OrderClient orderClient;
    @Autowired
    private PpsynClient ppsynClient;
    @Resource
    private TnqBillClientProxy billClientProxy;
    @Autowired
    private LendEngineFunctionFeignClient lendEngineFunctionFeignClient;

    @Autowired
    private ProxyCommonService proxyCommonService;

    @Autowired
    private ProductService productProxyService;
    public BankStageOrderBo getStageOrder(String orderNo, String bank, String assetId) {
        GetStageOrderReq orderReq = new GetStageOrderReq();
        orderReq.setOrderNo(orderNo);
        orderReq.setBank(bank);
        orderReq.setAssetId(assetId);
        Map<String, Object> extParam = Maps.newHashMap();
        extParam.put(Constants.IS_EXTEND, true);
        orderReq.setExtParam(extParam);
        return this.bankGatewayProxyService.getStageOrder(orderReq);
    }

    public StageOrdersResp getOrdersInfo(List<String> orderNos, Boolean includePlan) {
        return loanFeignClientProxy.getOrdersInfo(null, null, orderNos, null, includePlan, false);
    }

    public CustomerResp getCustomer(String uid) {
        return loanRpcService.getCustomerByUid(uid);
    }



    /**
     * 超放订单状态重置接口.
     * @param bizSerial bizSerial
     * @param bank bank
     * @param stageOrderNo stageOrderNo
     * @param newOrderNo newOrderNo
     * @param uid uid
     * @return bo
     */
    public RecreateRemoteBo dockingResetStatus(String bizSerial, String bank, String stageOrderNo, String newOrderNo, String uid,Date loanInterestStartDate) {
        UltraOrderResetStatusReq statusReq = new UltraOrderResetStatusReq();
        statusReq.setBank(bank);
        statusReq.setBizSerial(bizSerial);
        statusReq.setStageOrderNo(stageOrderNo);
        statusReq.setUid(uid);
        statusReq.setNewStageOrderNo(newOrderNo);
        statusReq.setLoanInterestStartDate(loanInterestStartDate);
        UltraOrderResetStatusResp resp = bankGatewayProxyService.ultraOrderResetStatus(statusReq);
        Checker.checkArgument(resp != null, "ultraOrderResetStatus返回的结果为空");
        log.info("dockingResetStatus res {}", resp);
        if ("SUCCESS".equals(resp.getStatus())) {
            return new RecreateRemoteBo(true, resp.getRetMsg());
        }
        return new RecreateRemoteBo(false, resp.getRetMsg());
    }

    /**
     * LE重建订单接口.
     */
    public RecreateRemoteBo leRebuild(String uid, String stageOrderNo, String newStageOrderNo,String cusOrderNo) {
        RebuildOrderReq orderReq = new RebuildOrderReq();
        orderReq.setUid(uid);
        orderReq.setNewOrderNo(newStageOrderNo);
        orderReq.setOldOrderNo(stageOrderNo);
        orderReq.setCusOrderNo(cusOrderNo);
        LendengineBaseResp order = functionFeignClient.rebuildOrder(orderReq);
        Checker.checkArgument(order != null, "leRebuild返回的结果为空");
        log.info("leRebuild res {}", order);
        if (order.getRespCode() == 200) {
            return new RecreateRemoteBo(true, order.getRespMsg());
        }
        return new RecreateRemoteBo(false, order.getRespMsg());
    }

    /**
     * LoanDeal重建订单接口.
     */
    public RecreateRemoteBo loanDealRebuild(String uid, String newStageOrderNo) {
        RebuildLendRecordResponse resp = transLogFeignClient.transLogList(uid, newStageOrderNo);
        Checker.checkArgument(resp != null, "loanDealRebuild返回的结果为空");
        log.info("loanDealRebuild res {}", resp);
        if ("SUCCESS".equals(resp.getStatus())) {
            return new RecreateRemoteBo(true, resp.getMessage());
        }
        return new RecreateRemoteBo(false, resp.getMessage());
    }

    /**
     * 额度查询接口.
     */
    public GetLimitResp listLimits(String uid, String businessType) {
        List<GetLimitResp> resps = creditAccountFeignClient.listLimits(uid, Lists.newArrayList(businessType), false);
        Checker.checkArgument(CollectionUtils.isNotEmpty(resps), "额度查询失败");
        return resps.get(0);
    }

    /**
     * 临时额度调整接口.
     */
    /**
     * 额度调整接口.
     *
     * @param bizSerial    bizSerial
     * @param uid          uid
     * @param businessType businessType
     * @param amount       amount
     * @param channel
     * @return bo
     */
    public RecreateRemoteBo adjustLimit(String bizSerial, String uid, String businessType, int amount, String channel) {
        if (StringUtils.equals(businessType, BusinessTypeEnum.API_ASSET.name())) {
            businessType = StringUtils.join(businessType, "_", channel);
        }
        SingleLimitAdjustReq adjust = new SingleLimitAdjustReq();
        adjust.setSerialNo(bizSerial);
        adjust.setUid(uid);
        adjust.setBusinessType(businessType);
        adjust.setIsTemporary(true);
        adjust.setLimit(amount);
        adjust.setSendMessage(false);
        adjust.setAdjustReason("重建订单");
        adjust.setExpireDate(DateUtil.addHours(new Date(),configs.getRecreateConfigBo().getLimitExpireHours()));
        limitAdjustFeignClient.singleLimitAdjust(adjust);
        return new RecreateRemoteBo(true, "");
    }

    /**
     * 结算重建接口.
     */
    public RecreateRemoteBo settlementRebuild(String bank, String stageOrderNo, String newStageOrderNo) {
        RepairOrderNoReq orderNoReq = new RepairOrderNoReq();
        orderNoReq.setBank(bank);
        orderNoReq.setOldOrderNo(stageOrderNo);
        orderNoReq.setNewOrderNo(newStageOrderNo);
        ResponseMessage responseMessage = settlementFeignClient.repairOrderNo(orderNoReq);
        Checker.checkArgument(responseMessage != null, "结算重建失败");
        Checker.checkArgument(responseMessage.getSuccess() != null && responseMessage.getSuccess(),
                responseMessage.getMessage());
        return new RecreateRemoteBo(true, responseMessage.getMessage());
    }

    /**
     * 创建订单接口.
     * @param snapshot 快照
     * @param creationSerial 流水
     * @param snapshotExtBo 扩展快照
     * @return 订单号
     */
    public void loanRebuildTry(RecreateOrderSnapshot snapshot, String creationSerial, RecreateOrderSnapshotExtBo snapshotExtBo){
        boolean createOrderNotThroughLoanSwitch = getCreateOrderNotThroughLoanSwitch(snapshot.getUid());
        if (createOrderNotThroughLoanSwitch) {
            createOrder(snapshot, creationSerial, snapshotExtBo);
        } else {
            //该分支已下线
            CreateOrderReq createOrderReq = buildTryCreateReq(snapshot, snapshotExtBo, creationSerial);
            loanFeignClientProxy.tryCreateOrder(createOrderReq).getOrderNo();
        }
    }

    private void createOrder(RecreateOrderSnapshot snapshot, String creationSerial, RecreateOrderSnapshotExtBo snapshotExtBo) {
        boolean isBill = this.proxyCommonService.isBillOrder(snapshot.getBusinessType());
         if (isBill) {
             createOrderForBill(snapshot, creationSerial, snapshotExtBo);
         }
        createOrderForOrder(snapshot, creationSerial, snapshotExtBo);
    }

    private void createOrderForBill(RecreateOrderSnapshot snapshot, String creationSerial, RecreateOrderSnapshotExtBo snapshotExtBo) {
        TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo = stageOrderTryPrepare(snapshot, creationSerial, snapshotExtBo);
        String contractNo = resolveContractNo(snapshot.getUid(), tfdSetupWithdrawReqBo);
        tfdSetupWithdrawReqBo.setContractNo(contractNo);
        withdrawForBillWithContract(tfdSetupWithdrawReqBo);
    }

    /**
     * 账单制try
     *
     * @param tfdSetupWithdrawReqBo
     */
    private void withdrawForBillWithContract(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TFDWithdrawRespFeign tfdWithdrawLCResp = lendWithdraw(tfdSetupWithdrawReqBo);
        if (tfdWithdrawLCResp == null || !TFDWITHDRAW_S.equals(tfdWithdrawLCResp.getRespCode())) {
            LoanCoreInterfaceErrorUtil.throwExceptionByErrorCode(tfdWithdrawLCResp);
            throw ExceptionUtils.newClientException(cn.caijiajia.lendengine.common.constant.ErrorRspCode.LEND_WITHDRAW__ERROR);
        }
    }

    /**
     * 账单制-贷款提用
     *
     * @param tfdSetupWithdrawReqBo
     * @return
     */
    private TFDWithdrawRespFeign lendWithdraw(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TFDWithdrawReqFeign withdrawReq = new TFDWithdrawReqFeign();
        withdrawReq.setContrNo(tfdSetupWithdrawReqBo.getContractNo());
        withdrawReq.setWithdrawReq(buildWithdrawReq(tfdSetupWithdrawReqBo));
        withdrawReq.setAgreementRateReq(buildAgreementRateReq(tfdSetupWithdrawReqBo));
        //调用提款借款
        return billClientProxy.tryCreateBillOrder(withdrawReq);
    }
    private String resolveContractNo(String uid, TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TNQContractRespFeign tnqContractResp = billClientProxy.queryTNQContractForBill(uid, tfdSetupWithdrawReqBo.getProductGroupCd());
        String contractNo;
        // 如果不存在合同，进行开户
        if (!validateContract(tnqContractResp)) {
            contractNo = openAccount(uid, tfdSetupWithdrawReqBo);
        } else {
            contractNo = tnqContractResp.getContrList().get(0).getContrNo();
        }
        return contractNo;
    }

    private String openAccount(String uid, TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TFDSetupWithdrawRespFeign tfdSetupWithdrawResp = billClientProxy.openAccount(uid, tfdSetupWithdrawReqBo.getChannel(), tfdSetupWithdrawReqBo.getProductGroupCd());
        if (tfdSetupWithdrawResp == null || Strings.isNullOrEmpty(tfdSetupWithdrawResp.getContrNo())) {
            throw new CjjServerException(500, "开户异常");
        }
        return tfdSetupWithdrawResp.getContrNo();
    }
    private static boolean validateContract(TNQContractRespFeign tnqContractResp) {
        if (Objects.nonNull(tnqContractResp) &&
                CollectionUtils.isNotEmpty(tnqContractResp.getContrList()) &&
                StringUtils.isNotBlank(tnqContractResp.getContrList().get(0).getContrNo()) &&
                Indicator.Y.equals(tnqContractResp.getContrList().get(0).getIsValid())) {
            return true;
        }
        return false;
    }

    private void createOrderForOrder(RecreateOrderSnapshot snapshot, String creationSerial, RecreateOrderSnapshotExtBo snapshotExtBo) {
        TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo = stageOrderTryPrepare(snapshot, creationSerial, snapshotExtBo);
        setupWithdrawForOrder(tfdSetupWithdrawReqBo);
    }


    private TFDSetupWithdrawRespFeign setupWithdrawForOrder(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        TFDSetupWithdrawReqFeign req = new TFDSetupWithdrawReqFeign();
        req.setApplyNo(tfdSetupWithdrawReqBo.getCreationSerial());
        req.setApplyDate(DateUtil.getStartOfToday());
        req.setProductGroupCd(tfdSetupWithdrawReqBo.getProductGroupCd());
        req.setChannel(tfdSetupWithdrawReqBo.getChannel());
        CustInfoFeign custInfo = new CustInfoFeign();
        custInfo.setUid(tfdSetupWithdrawReqBo.getUid());
        req.setCustInfo(custInfo);
        req.setWithdrawReq(buildWithdrawReq(tfdSetupWithdrawReqBo));
        req.setAgreementRateReq(buildAgreementRateReq(tfdSetupWithdrawReqBo));
        // 放款
        TFDSetupWithdrawRespFeign tfdSetupWithdrawResp = billClientProxy.tryCreateOrder(req);
        if (tfdSetupWithdrawResp == null || StringUtils.isBlank(tfdSetupWithdrawResp.getContrNo())) {
            LoanCoreInterfaceErrorUtil.throwExceptionByErrorCode(tfdSetupWithdrawResp);
            throw ExceptionUtils.newClientException(cn.caijiajia.lendengine.common.constant.ErrorRspCode.LEND_SETUP_WITHDRAW_ERROR);
        }
        return tfdSetupWithdrawResp;
    }

    /**
     * 构建提款请求
     * @param tfdSetupWithdrawReqBo 请求
     * @return 请求
     */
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
        return withdrawLCReq;
    }

    /**
     * 构建协议利率请求
     * @param tfdSetupWithdrawReqBo 请求
     * @return 请求体
     */
    public AgreementRateReqFeign buildAgreementRateReq(TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo) {
        AgreementRateReqFeign agreementRateReq = new AgreementRateReqFeign();
        agreementRateReq.setRiskIntRate(tfdSetupWithdrawReqBo.getRiskIntRate());
        agreementRateReq.setFundCostIntRate(tfdSetupWithdrawReqBo.getFundCostIntRate());
        agreementRateReq.setInterestRate(tfdSetupWithdrawReqBo.getInterestRate());
        return agreementRateReq;
    }

    private TFDSetupWithdrawReqBo stageOrderTryPrepare(RecreateOrderSnapshot snapshot, String creationSerial, RecreateOrderSnapshotExtBo snapshotExtBo) {
        OrderInfoLCBo stageOrderInfo = buildTryOrderInfoLCBo(snapshot, snapshotExtBo);
        return buildTFDSetupWithdrawReqBo(stageOrderInfo, creationSerial, snapshotExtBo, snapshot);
    }
    private TFDSetupWithdrawReqBo buildTFDSetupWithdrawReqBo(OrderInfoLCBo orderInfoLCBo, String creationSerial, RecreateOrderSnapshotExtBo snapshotExtBo, RecreateOrderSnapshot snapshot) {


        TFDSetupWithdrawReqBo tfdSetupWithdrawReqBo = new TFDSetupWithdrawReqBo();
        tfdSetupWithdrawReqBo.setCreationSerial(creationSerial);
        tfdSetupWithdrawReqBo.setUid(orderInfoLCBo.getUid());
        tfdSetupWithdrawReqBo.setPrincipal(orderInfoLCBo.getPrincipal());
        tfdSetupWithdrawReqBo.setStage(orderInfoLCBo.getStage());
        tfdSetupWithdrawReqBo.setBusinessType(orderInfoLCBo.getBusinessType());
        tfdSetupWithdrawReqBo.setChannel(orderInfoLCBo.getChannel());
        tfdSetupWithdrawReqBo.setProduct(orderInfoLCBo.getProduct());
        tfdSetupWithdrawReqBo.setFeeType("LOAN");
        tfdSetupWithdrawReqBo.setBank(orderInfoLCBo.getBank());
        tfdSetupWithdrawReqBo.setAssetId(orderInfoLCBo.getAssetId());
        tfdSetupWithdrawReqBo.setOriginalOrderNo(orderInfoLCBo.getOrderNo());
        tfdSetupWithdrawReqBo.setIgnoreLimit(true);
        tfdSetupWithdrawReqBo.setCusOrderNo(orderInfoLCBo.getCusOrderNo());

        tfdSetupWithdrawReqBo.setRiskIntRate(orderInfoLCBo.getRiskIntRate());
        tfdSetupWithdrawReqBo.setFundCostIntRate(orderInfoLCBo.getFundCostIntRate());
        tfdSetupWithdrawReqBo.setInterestRate(orderInfoLCBo.getInterestRate());

        tfdSetupWithdrawReqBo.setProductGroupCd(orderInfoLCBo.getProductGroupCd());
        tfdSetupWithdrawReqBo.setProductCd(orderInfoLCBo.getProductCd());
        tfdSetupWithdrawReqBo.setProductSubCd(orderInfoLCBo.getProductSubCd());
        tfdSetupWithdrawReqBo.setRepayMethod(orderInfoLCBo.getRepayMethod());

        CreateOrderRequest.LendCard lendCard = CreateOrderRequest.LendCard.builder()
                    .id(snapshotExtBo.getLendCardId())
                    .build();
        tfdSetupWithdrawReqBo.setLendCard(lendCard);
        return tfdSetupWithdrawReqBo;
    }
    private OrderInfoLCBo buildTryOrderInfoLCBo(RecreateOrderSnapshot snapshot, RecreateOrderSnapshotExtBo snapshotExtBo) {
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = billClientProxy.findByBillNo(snapshot.getLoanOrderNo(), RangeType.L);
        ProductGroupMapping productGroupMapping = this.productProxyService.getProductGroupMapping(snapshot.getBusinessType());
        String cusOrderNo = lendEngineFunctionFeignClient.generateCusOrderNo(snapshot.getUid());
        Checker.checkArgument(StringUtils.isNotBlank(cusOrderNo),"生成客户订单号失败："+snapshot.getUid()+"，"+snapshot.getBusinessType());
        snapshotExtBo.setCusOrderNo(cusOrderNo);
        return OrderInfoLCBo.builder()
                .businessType(snapshot.getBusinessType())
                .bank(snapshot.getDockingBank())
                .assetId(snapshot.getDockingAssetId())
                .principal(snapshot.getDockingTotalPrinciple())
                .stage(snapshot.getDockingTotalStage())
                .uid(snapshot.getUid())
                .channel(snapshotExtBo.getChannel())
                .product(snapshotExtBo.getProduct())
                .orderNo(snapshot.getLoanNewOrderNo())
                .cusOrderNo(cusOrderNo)
                .riskIntRate(loanInfoNewItemFeignV2.getRiskIntRate())
                .fundCostIntRate(divide100WithHalfUp(snapshotExtBo.getFundInterestRate()))
                .interestRate(loanInfoNewItemFeignV2.getInterestRate())
                .productGroupCd(productGroupMapping.getProductGroup())
                .productCd(loanInfoNewItemFeignV2.getProductCd())
                .productSubCd(loanInfoNewItemFeignV2.getProductSubCd())
                .repayMethod(loanInfoNewItemFeignV2.getRepayMethod())
                .build();
    }

    /**
     * loan数据库是6为精度，保持一致
     * @param bigDecimal
     * @return
     */
    public static BigDecimal divide100WithHalfUp(BigDecimal bigDecimal) {
        if(bigDecimal == null){
            return null;
        }
        return bigDecimal.divide(new BigDecimal(100),8, RoundingMode.HALF_UP);
    }
    private CreateOrderReq buildTryCreateReq(RecreateOrderSnapshot snapshot, RecreateOrderSnapshotExtBo snapshotExtBo, String creationSerial) {
        //获取重建订单的订单号和客户订单号
        //RecreateOrderNoBo recreateOrderNoBo = adFunctions.getRecreateOrderNo(snapshot.getBusinessType(),snapshot.getUid());

        String cusOrderNo = lendEngineFunctionFeignClient.generateCusOrderNo(snapshot.getUid());
        Checker.checkArgument(StringUtils.isNotBlank(cusOrderNo),"生成客户订单号失败："+snapshot.getUid()+"，"+snapshot.getBusinessType());

        CreateOrderReq createOrderReq = new CreateOrderReq();
        createOrderReq.setCreationSerial(creationSerial);
        createOrderReq.setUid(snapshot.getUid());
        createOrderReq.setPrincipal(snapshot.getDockingTotalPrinciple());
        createOrderReq.setStage(snapshot.getDockingTotalStage());
        createOrderReq.setBusinessType(snapshot.getBusinessType());
        createOrderReq.setRepayDateRule(CreateOrderReq.RepayDateRule.builder().interval(1).unit("MONTH").build());
        createOrderReq.setFeeRate(snapshot.getFeeRate());
        createOrderReq.setChannel(snapshotExtBo.getChannel());
        createOrderReq.setProduct(snapshotExtBo.getProduct());
        createOrderReq.setBank(snapshot.getDockingBank());
        JSONObject ext = new JSONObject();
        ext.put("isLoanPay", false);
        createOrderReq.setExt(ext);
        createOrderReq.setLendCard(CreateOrderReq.LendCard.builder().id(snapshotExtBo.getLendCardId()).build());
        createOrderReq.setAssetId(snapshot.getDockingAssetId());
        createOrderReq.setOrderType(OrderTypeEnum.OVER_REBUILD);
        createOrderReq.setOriginalOrderNo(snapshot.getLoanNewOrderNo());
        createOrderReq.setCusOrderNo(cusOrderNo);
        snapshotExtBo.setCusOrderNo(cusOrderNo);
        return createOrderReq;
    }
    /**
     * 切换sdk开关
     * @param bizSerial 业务流水号
     * @return  切换sdk开关
     */
    public boolean getCreateOrderNotThroughLoanSwitch(String bizSerial) {
        // 获取灰度配置
        CommonGraySwitchConfigBo configBo = configs.getCreateOrderNotThroughLoanSwitch();
        // 判断是否在灰度内
        return CommonGrayUtil.inGray(configBo, bizSerial);
    }
    /**
     * 不走防腐层
     * @param snapshot snapshot
     * @return TransResultStatus
     */
    public TransResultStatus loanConfirmNew(RecreateOrderSnapshot snapshot){
        String newOrderNo = snapshot.getLoanNewOrderNo();
        RecreateOrderSnapshotExtBo extBo = JSON.parseObject(snapshot.getExtData(), RecreateOrderSnapshotExtBo.class);
        // 查询请款交易
        LoanOrderItemFeign loanOrderItemFeign = getLoanOrderItemFeign(extBo.getCreationSerial(), newOrderNo);
        // 试算
        LoanTrialReq loanTrialReq = buildLoanTrialReq(snapshot, extBo.getLoanOrderCreatedAt(), loanOrderItemFeign);
        LoanTrialResp loanTrialResp = loanTrialFeignClient.getLoanTrial(loanTrialReq);
        // 回调loancore
        PushReqFeign pushReqFeign = toTFBPPSynConfirmReq(snapshot, extBo, loanOrderItemFeign, loanTrialResp);
        log.info("loanRebuildConfirm newOrderNo:{}, pushReqFeign:{}", newOrderNo, JsonUtil.toJSONString(pushReqFeign));
        PushRespFeign pushRespFeign = ppsynClient.tfbPPSyn(pushReqFeign);
        if (pushRespFeign == null || !SuccessType.Y.equals(pushRespFeign.getSuccessInd())) {
            throw new CjjClientException(ErrorRspCode.TFBPP_SYN_ERROR.getCode(), ErrorRspCode.TFBPP_SYN_ERROR.getMsg());
        }
        return TransResultStatus.SUCCESS;
    }

    /**
     * 查询请款交易
     * @param creationSerial 业务流水号
     * @param newOrderNo 新订单号
     * @return LoanOrderItemFeign
     */
    public LoanOrderItemFeign getLoanOrderItemFeign(String creationSerial, String newOrderNo) {
        TNQOrderReqFeign orderReqFeign = new TNQOrderReqFeign();
        orderReqFeign.setBillNoList(Lists.newArrayList(newOrderNo));
        orderReqFeign.setExBizOrderId(creationSerial);
        orderReqFeign.setOrderType(Collections.singletonList(OrderType.WITHDRAW));
        TNQOrderRespFeign orderRespFeign = orderClient.tnqOrder(orderReqFeign);
        if(orderRespFeign == null || CollectionUtils.isEmpty(orderRespFeign.getOrderList())){
            throw new CjjClientException(ErrorRspCode.BILL_INFO_NOT_EXIST.getCode(), ErrorRspCode.BILL_INFO_NOT_EXIST.getMsg());
        }
        return orderRespFeign.getOrderList().get(0);
    }

    private PushReqFeign toTFBPPSynConfirmReq(RecreateOrderSnapshot snapshot, RecreateOrderSnapshotExtBo extBo, LoanOrderItemFeign loanOrderItemFeign, LoanTrialResp loanTrialResp) {
        PushReqFeign tfbppSynReq = new PushReqFeign();
        tfbppSynReq.setExBizOrderId(extBo.getCreationSerial());
        tfbppSynReq.setBank(snapshot.getDockingBank());
        tfbppSynReq.setAssetId(snapshot.getDockingAssetId());
        tfbppSynReq.setDealTime(extBo.getLoanOrderCreatedAt());
        tfbppSynReq.setChannel(loanOrderItemFeign.getChannel());
        //成功码
        tfbppSynReq.setRespCode(TFBPPSynStatusEnum.S_000.name());
        tfbppSynReq.setRespDesc(TFBPPSynStatusEnum.S_000.getDesc());
        tfbppSynReq.setBillNo(snapshot.getLoanNewOrderNo());
        tfbppSynReq.setRiskIntRate(loanOrderItemFeign.getRiskIntRate());
        tfbppSynReq.setFundCostIntRate(loanTrialResp.getCapitalIRR());
        tfbppSynReq.setInterestRate(loanOrderItemFeign.getInterestRate());
        List<ScheduleReqFeign> scheduleBos = exchangeTerms(loanTrialResp, snapshot);
        tfbppSynReq.setScheduleList(scheduleBos);
        tfbppSynReq.setLoanConfigs(loanTrialResp.getLoanConfigs());
        tfbppSynReq.setApplyPrincipal(snapshot.getDockingTotalPrinciple());
        tfbppSynReq.setCollaborativeEntity(extBo.getCollaborativeEntity());
        tfbppSynReq.setReverseGuaranteeEntity(extBo.getReverseGuaranteeEntity());
        tfbppSynReq.setUnionMasterReverseGuaranteeEntity(extBo.getUnionMasterReverseGuaranteeEntity());
        tfbppSynReq.setUnionUnionReverseGuaranteeEntity(extBo.getUnionUnionReverseGuaranteeEntity());
        tfbppSynReq.setAmcCompany(extBo.getAmcCompany());
        tfbppSynReq.setWhetherAmc(Indicator.valueOf(StringUtils.defaultIfBlank(extBo.getWhetherAmc(),Indicator.N.name())));

        return tfbppSynReq;
    }

    private List<ScheduleReqFeign> exchangeTerms(LoanTrialResp loanTrialResp, RecreateOrderSnapshot snapshot) {
        return loanTrialResp.getTrialStagePlans().stream().map(stagePlanBo -> {
            ScheduleReqFeign scheduleBo = new ScheduleReqFeign();
            scheduleBo.setTermNo(stagePlanBo.getStageNo());
            String termId = generateStagePlanNo(snapshot.getLoanNewOrderNo(), snapshot.getDockingTotalStage(), stagePlanBo.getStageNo() - 1);
            scheduleBo.setTermId(termId);
            scheduleBo.setPmtDueDate(stagePlanBo.getRepaymentDate());
            //原始
            scheduleBo.setOrigSchdPrin(IntegerUtil.nullToZeroInt(stagePlanBo.getOriginalPrincipal()));
            scheduleBo.setOrigSchdInt(IntegerUtil.nullToZeroInt(stagePlanBo.getOriginalInterest()));
            scheduleBo.setOrigSchdGuarFee(IntegerUtil.nullToZeroInt(stagePlanBo.getOriginalWarrantyFee()));
            scheduleBo.setOrigSchdAmcFee(IntegerUtil.nullToZeroInt(stagePlanBo.getOriginalAmcFee()));
            scheduleBo.setOrigSchdAmt(IntegerUtil.nullToZeroInt(stagePlanBo.getOriginalTotalAmount()));
            //应还的
            scheduleBo.setSchdPrin(IntegerUtil.nullToZeroInt(stagePlanBo.getPrincipal()));
            scheduleBo.setSchdInt(IntegerUtil.nullToZeroInt(stagePlanBo.getInterest()));
            scheduleBo.setSchdGuaranteeFee(IntegerUtil.nullToZeroInt(stagePlanBo.getWarrantyFee()));
            scheduleBo.setSchdAmcFee(IntegerUtil.nullToZeroInt(stagePlanBo.getAmcFee()));
            scheduleBo.setSchdAmt(IntegerUtil.nullToZeroInt(stagePlanBo.getTotalAmount()));
            //优惠
            scheduleBo.setCoupPrin(stagePlanBo.getCouponPrincipal());
            scheduleBo.setCoupInt(stagePlanBo.getCouponInterest());
            scheduleBo.setCoupGuarFee(stagePlanBo.getCouponWarrantyFee());
            scheduleBo.setCoupAmcFee(stagePlanBo.getCouponAmcFee());
            scheduleBo.setCoupAmt(IntegerUtil.plusAll(stagePlanBo.getCouponPrincipal(), stagePlanBo.getCouponInterest(), stagePlanBo.getCouponWarrantyFee()));
            //调减
            scheduleBo.setAdjPrin(convertToNegative(stagePlanBo.getAdjustPrincipal()));
            scheduleBo.setAdjInt(convertToNegative(stagePlanBo.getAdjustInterest()));
            scheduleBo.setAdjGuarFee(convertToNegative(stagePlanBo.getAdjustWarrantyFee()));
            scheduleBo.setAdjAmcFee(convertToNegative(stagePlanBo.getAdjustAmcFee()));
            scheduleBo.setAdjAmt(IntegerUtil.plusAll(scheduleBo.getAdjPrin(), scheduleBo.getAdjInt(), scheduleBo.getAdjGuarFee()));
            //返现
            scheduleBo.setRebatePrin(stagePlanBo.getSchdTotRebatePrincipal());
            scheduleBo.setRebateInt(stagePlanBo.getSchdTotRebateInterest());
            scheduleBo.setRebateGuaranteeFee(stagePlanBo.getSchdTotRebateWarrantyFee());
            scheduleBo.setRebateAmcFee(stagePlanBo.getSchdTotRebateAmcFee());
            //未还
            scheduleBo.setUnpaidPrin(scheduleBo.getSchdPrin());
            scheduleBo.setUnpaidInt(scheduleBo.getSchdInt());
            scheduleBo.setUnpaidGuarFee(scheduleBo.getSchdGuaranteeFee());
            scheduleBo.setUnpaidAmcFee(scheduleBo.getSchdAmcFee());

            scheduleBo.setSchdTotalPrin(scheduleBo.getSchdPrin());
            scheduleBo.setSchdTotalGuarFee(scheduleBo.getSchdGuaranteeFee());
            scheduleBo.setSchdTotalInt(scheduleBo.getSchdInt());
            scheduleBo.setSchdTotalAmcFee(scheduleBo.getSchdAmcFee());
            // 子成分
            if (CollectionUtils.isNotEmpty(loanTrialResp.getSubTrialStagePlans())) {
                buildSubAmt(loanTrialResp.getSubTrialStagePlans(), stagePlanBo, scheduleBo);
            }
            return scheduleBo;
        }).collect(Collectors.toList());
    }

    private static void buildSubAmt(List<SubTrialStagePlan> subTrialStagePlans, TrialStagePlan stagePlanBo, ScheduleReqFeign scheduleBo) {
        SubTrialStagePlan subTrialStagePlan = subTrialStagePlans.stream()
                .filter(e -> stagePlanBo.getStageNo().equals(e.getStageNo()))
                .findFirst().orElse(new SubTrialStagePlan());
        // 原始
        scheduleBo.setOrigSchdGuarFeeIn(subTrialStagePlan.getOrigSchdGuarFeeIn());
        scheduleBo.setOrigSchdGuarFeeOut(subTrialStagePlan.getSchdTotalGuarFeeOut());
        // 应还
        scheduleBo.setSchdTotalGuarFeeIn(subTrialStagePlan.getSchdTotalGuarFeeIn());
        scheduleBo.setSchdTotalGuarFeeOut(subTrialStagePlan.getSchdTotalGuarFeeOut());
        // 调整
        scheduleBo.setAdjGuarFeeIn(subTrialStagePlan.getAdjGuarFeeIn());
        scheduleBo.setAdjGuarFeeOut(subTrialStagePlan.getAdjGuarFeeOut());
        // 优惠
        scheduleBo.setCoupGuarFeeIn(subTrialStagePlan.getCoupGuarFeeIn());
        scheduleBo.setCoupGuarFeeOut(subTrialStagePlan.getCoupGuarFeeOut());
        // 应还(兼容)
        scheduleBo.setSchdGuaranteeFeeIn(subTrialStagePlan.getSchdTotalGuarFeeIn());
        scheduleBo.setSchdGuaranteeFeeOut(subTrialStagePlan.getSchdTotalGuarFeeOut());
        // 已还
        scheduleBo.setPaidGuaranteeFeeIn(0);
        scheduleBo.setPaidGuaranteeFeeOut(0);
        // 未还
        scheduleBo.setUnpaidGuarFeeIn(subTrialStagePlan.getSchdTotalGuarFeeIn());
        scheduleBo.setUnpaidGuarFeeOut(subTrialStagePlan.getSchdTotalGuarFeeOut());
    }

    /**
     * @return 分期订单号 + 2位分期总期数 + 2位期数(从0开始)
     */
    public String generateStagePlanNo(String orderNo, int stage, int i) {
        return orderNo + leftPadWithZero(stage, 2) + leftPadWithZero(i, 2);
    }
    private String leftPadWithZero(Integer value, int size) {
        return StringUtils.leftPad(String.valueOf(value), size, '0');
    }

    private Integer convertToNegative(Integer value){
        if(value == null){
            return null;
        }
        return value * (-1);
    }

    private LoanTrialReq buildLoanTrialReq(RecreateOrderSnapshot snapshot, Date lendDate, LoanOrderItemFeign orderRespFeign) {
        LoanTrialReq loanTrialReq = new LoanTrialReq();
        loanTrialReq.setTotalStage(snapshot.getDockingTotalStage());
        loanTrialReq.setBank(snapshot.getDockingBank());
        loanTrialReq.setAssetId(snapshot.getDockingAssetId());
        loanTrialReq.setLendDate(lendDate);
        loanTrialReq.setLendTrialScene(LendTrialSceneEnum.LEND_INCOME.name());
        loanTrialReq.setPrincipal(snapshot.getDockingTotalPrinciple());
        loanTrialReq.setUid(snapshot.getUid());
        List<BankStagePlan> bankStagePlans = exchangeBankPlans(snapshot);
        loanTrialReq.setBankStagePlans(bankStagePlans);
        loanTrialReq.setBusinessType(snapshot.getBusinessType());
        PFProductGroupItem groupItem = assetAccountClient.queryProductGroupCd(snapshot.getBusinessType());
        loanTrialReq.setProductGroupCd(groupItem.getProductGroupCd());
        loanTrialReq.setProductCd(orderRespFeign.getProductCd());
        loanTrialReq.setProductSubCd(orderRespFeign.getProductSubCd());
        loanTrialReq.setAnnualFeeRate(orderRespFeign.getRiskIntRate());
        return loanTrialReq;
    }

    private List<BankStagePlan> exchangeBankPlans(RecreateOrderSnapshot snapshot) {
        String orderNo = snapshot.getLoanNewOrderNo();
        BankStageOrderBo bankStageOrderBo = getStageOrder(orderNo, snapshot.getDockingBank(), snapshot.getDockingAssetId());
        if (bankStageOrderBo == null) {
            return null;
        }
        // 因recreate_order_plan_snapshot表未保存保费信息，重建confirm时重新查资金接口获取数据，不用recreate_order_plan_snapshot中数据
        return CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans()) ? null :
                bankStageOrderBo.getStagePlans().stream().map(planInfo ->
                        BankStagePlan.builder()
                                .principal(planInfo.getPrincipal())
                                .interest(planInfo.getInterest())
                                .repaymentDate(planInfo.getRepayDate())
                                .stageNo(planInfo.getStageNo())
                                .warrantyFee(
                                        planInfo.getComponents() == null ? null :
                                                planInfo.getComponents().stream()
                                                        .filter(e -> ComponentsEnum.WARRANTY_FEE.name().equals(e.getType()))
                                                        .map(BankStagePlanBo.BalanceItem::getAmount)
                                                        .findFirst().orElse(0)
                                )
                                .build()
                ).collect(Collectors.toList());
    }

    public TransResultStatus loanRebuildConcel(CancelOrderReq cancelOrderReq){
        return delegatorBuildService.cancelCreateOrder(cancelOrderReq);
    }

    public CardWrapper getCardInfoFromCardByCardNo(String cardNo, String uid){
        return cardProxy.getCardByCardNo(cardNo, uid, null);

    }

    public List<PFProductSubItem> queryProductSubByProductCd(String productCd) {
        return assetAccountClient.queryProductSubByProductCd(productCd);
    }


}
