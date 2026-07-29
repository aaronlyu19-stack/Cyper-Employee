package cn.caijiajia.fundcore.service.fundcore;

import cn.caijiajia.bankgateway.common.bo.*;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.dto.*;
import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.*;
import cn.caijiajia.bankgateway.common.resp.*;
import cn.caijiajia.bankgateway.common.resp.DeductDetailResp.DeductDetail;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.lendrule.RechargeTypeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.bo.credit.*;
import cn.caijiajia.fundcore.bo.customerinfo.CustomerLevelDto;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.req.GetStageOrderReqEx;
import cn.caijiajia.fundcore.bo.fundcorebo.req.QueryTradeReqEx;
import cn.caijiajia.fundcore.bo.req.SupplementaryFileReq;
import cn.caijiajia.fundcore.bo.resp.BankCardDto;
import cn.caijiajia.fundcore.bo.resp.QueryBindCardResp;
import cn.caijiajia.fundcore.bo.stageorder.StageOrderListForDeregisterCheckResp;
import cn.caijiajia.fundcore.bo.track.LightAssetCreditAccessTrackBO;
import cn.caijiajia.fundcore.bo.ycbo.request.QueryTrustAccountRequest;
import cn.caijiajia.fundcore.bo.ycbo.response.QueryTrustAccountResponse;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.common.ResponseConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.consumer.credit.CreditLimitChangesService;
import cn.caijiajia.fundcore.infrustracture.mq.producer.EventTrackingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.proxy.AbstractBankApp;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configs.StandardErrorCodeService;
import cn.caijiajia.fundcore.service.fixrepayplan.FixRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.availablestage.AvailableStageFactory;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingDataFixService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingDataSyncService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.common.factory.SupportBankCardFactory;
import cn.caijiajia.fundcore.service.fundcore.contract.multi.MultiContractUrlServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.contract.thridurl.ContractUrlServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.*;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.FundCreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.ContractEsignSelector;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder.ContractBuilder;
import cn.caijiajia.fundcore.service.fundcore.face.FaceCheckService;
import cn.caijiajia.fundcore.service.fundcore.incomeDetail.IncomeDetailFactory;
import cn.caijiajia.fundcore.service.fundcore.incomeDetail.IncomeDetailService;
import cn.caijiajia.fundcore.service.fundcore.lend.pre.PreLendService;
import cn.caijiajia.fundcore.service.fundcore.lend.synPlan.SynPlanToFundService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.ILendTrialService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendTrialCacheService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.LendTrialFactory;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.openacct.OpenAcctServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.order.OrderQueryServiceFacotry;
import cn.caijiajia.fundcore.service.fundcore.order.OrderStatusChangeService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.parser.ReconFileParser;
import cn.caijiajia.fundcore.service.fundcore.reexChange.impl.OrderReexChangeService;
import cn.caijiajia.fundcore.service.fundcore.repay.defaultCard.DefaultCardServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.message.BuyBackService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.pre.PreRepayFactory;
import cn.caijiajia.fundcore.service.fundcore.risk.CommonAdmissionServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.riskcontrol.UniteRiskControlService;
import cn.caijiajia.fundcore.service.fundcore.setdefaultcard.SetDefaultCardFactory;
import cn.caijiajia.fundcore.service.fundcore.settle.SettleAmountGroup;
import cn.caijiajia.fundcore.service.fundcore.settlecert.SettleCertServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.supplement.SupplementQueryServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.trustplan.impl.TrustPlanServiceImpl;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.sensorsdata.SensorsDataService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.paymentcore.common.req.DepositReq;
import cn.caijiajia.paymentcore.common.resp.DepositResp;
import cn.caijiajia.paymentcore.feignclient.DepositTradeFeignClient;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.ContractConstant.REDIS_KEY;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.PROCESSING;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.UNCREATED;

/**
 * 核心服务类
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 11:12
 * @Version 1.0
 **/
@Slf4j
@Service
public class FundCoreService extends AbstractBankApp {

    @Autowired
    private LendTrialFactory lendTrialFactory;
    @Autowired
    private SupportBankCardFactory supportBankCardFactory;
    @Autowired
    private DefaultCardServiceFactory defaultCardServiceFactory;
    @Autowired
    private PreRepayFactory preRepayFactory;
    @Autowired
    private CommonBindCardService commonBindCardService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CreditInfoSnapshotService creditInfoSnapshotService;
    @Autowired
    private TrustPlanServiceImpl trustPlanService;
    @Autowired
    private ReconFileParser reconFileParser;
    @Autowired
    private CreditAccountServiceFactory creditAccountServiceFactory;
    @Autowired
    private UniteRiskControlService uniteRiskControlService;
    @Autowired
    private OrderQueryServiceFacotry orderQueryServiceFacotry;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CommonAdmissionServiceFactory commonAdmissionServiceFactory;
    @Autowired
    private FundCreditAccessService fundCreditAccessService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private SettleAmountGroup settleAmountGroup;
    @Autowired
    private ContractEsignSelector contractEsignSelector;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private OrderReexChangeService orderReexChangeService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private OrderStatusChangeService orderStatusChangeService;
    @Autowired
    private OpenAcctServiceFactory openAcctServiceFactory;
    @Autowired
    private List<PreLendService> preLendServiceList;
    @Autowired
    private ContractUrlServiceFactory contractUrlServiceFactory;
    @Autowired
    private IncomeNotifyServiceFactory incomeNotifyServiceFactory;
    @Autowired
    private FaceCheckService faceCheckService;
    @Autowired
    private SettleCertServiceFactory settleCertServiceFactory;
    @Autowired
    private SetDefaultCardFactory setDefaultCardFactory;
    @Autowired
    private MultiContractUrlServiceFactory multiContractUrlServiceFactory;
    @Autowired
    private AvailableStageFactory availableStageFactory;
    @Autowired
    private LightAssetCreditService lightAssetCreditService;
    @Autowired
    private CustomerLevelServiceFactory customerLevelServiceFactory;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private CreditAccessService creditAccessService;
    @Autowired
    private CommonCreditSubmitService commonCreditSubmitService;
    @Autowired
    private StageService stageService;
    @Autowired
    private ClearingDataSyncService clearingDataSyncService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private CreditLimitChangesService creditLimitChangesService;
    @Autowired
    private SynPlanToFundService synPlanToFundService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private LendTrialCacheService lendTrialCacheService;
    @Autowired
    private BuyBackService buyBackService;
    @Autowired
    private MixedCreditFlowService mixedCreditFlowService;
    @Autowired
    private ClearingDataFixService clearingDataFixService;
    //回购打标标识,老标签
    private static final String FUND_PRE_STATUS_FLAG = "OVERDUE_REBUY_SUCCESS";
    @Autowired
    private SupplementQueryServiceFactory supplementQueryServiceFactory;
    @Autowired
    private ClearingRepayQueryService clearingRepayQueryService;
    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private DepositTradeFeignClient depositTradeFeignClient;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private FixRepayPlanService fixRepayPlanService;
    @Autowired
    private IncomeDetailFactory incomeDetailFactory;
    @Autowired
    private OperationFileService operationFileService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private EventTrackingProducer eventTrackingProducer;

    @Resource
    private RepayPlanService repayPlanService;

    @Autowired
    private StandardErrorCodeService standardErrorCodeService;
    @Autowired
    private SensorsDataService sensorsDataService;

    @Autowired
    private ConfigsService configsService;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private IRepayService repayService;


    @Override
    public OpenAcctResp openAcct(OpenAcctReq openAcctReq) {
        return openAcctServiceFactory.getService(openAcctReq.getBankEnum()).openAcct(openAcctReq);
    }

    @Override
    public PreLendResp preLend(PreLendReq preLendReq) {
        return ServiceSupportUtils.getAnalysisService(preLendServiceList, BankEnum.valueOf(preLendReq.getBankEnum().name())).preLend(preLendReq);

    }

    /**
     * 授信申请
     *
     * @param applyCreditReq 授信申请请求参数
     * @return 授信申请返回结果
     */
    @Override
    public ApplyCreditResp applyCredit(ApplyCreditReq applyCreditReq) {
        Map<String, Object> params = applyCreditReq.getParams();
        String applyType = "";
        if (params != null) {
            applyType = (String) params.get("applyType");
        }
        if (applyCreditReq.getBankEnum() == BankEnum.JDGOLDBAR && !"RAISE_LIMIT".equals(applyType)) {
            //京东金条特殊授信流程
            return mixedCreditFlowService.mixCredit(applyCreditReq);
        }
        return creditAccountServiceFactory.getCreditAccountService(applyCreditReq.getBankEnum().name()).applyCredit(applyCreditReq);

    }

    /**
     * 还款计划试算
     *
     * @param req 还款计划试算请求报文
     * @return 还款计划试算返回结果
     */
    @Override
    public StageOrderTrialResp queryStageOrderTrialInfo(StageOrderTrialReq req) {
        // 校验是否支持的资方
        String bank = req.getBank();
        checkBank(bank);
        ILendTrialService lendTrialService = lendTrialFactory.getService(bank);
        StageOrderTrialResp resp;
        try {
            resp = lendTrialService.makeStageOrderTrial(req);
        } catch (Exception e) {
            if (e instanceof CjjClientException) {
                String retMsg = e.getMessage();
                StandardErrorCodeBo standardCodeBo = standardErrorCodeService.getStandardErrorCodeBo(TransCodeEnum.LEND_TRIAL.name(), bank, e.getMessage());
                sensorsDataService.sendLoanTrialFailedMsg(req, retMsg, standardCodeBo);
                //标准错误码,message 产品要求传资方返回的描述,而非标准码值含义
                throw new CjjClientException(standardCodeBo.getApiStandardErrorCode(), retMsg, standardCodeBo.getBusinessStandardCode());
            } else {
                throw e;
            }
        }
        return resp;
    }

    /**
     * 绑卡申请
     *
     * @param tryBindCardReq 绑卡申请请求报文
     * @return 绑卡申请返回报文
     */
    @Override
    public TryBindCardResp tryBindCard(TryBindCardReq tryBindCardReq) {
        // 校验是否支持的资方
        checkBank(tryBindCardReq.getBank());
        checkTryBindCardParams(tryBindCardReq);
        return commonBindCardService.tryBindCard(tryBindCardReq);
    }

    private void checkTryBindCardParams(TryBindCardReq tryBindCardReq) {
        //校验银行卡鉴权入参
        StringBuilder errorMsg = new StringBuilder();

        if (StringUtils.isBlank(tryBindCardReq.getBank())) {
            errorMsg.append("bank不能为空");
        }
        if (StringUtils.isEmpty(tryBindCardReq.getIdNumber())) {
            errorMsg.append("idNumber不能为空");
        }
        if (StringUtils.isEmpty(tryBindCardReq.getUserMobile())) {
            errorMsg.append(" userMobile不能为空");
        }
        if (StringUtils.isEmpty(tryBindCardReq.getUserName())) {
            errorMsg.append(" userName不能为空");
        }
        if (StringUtils.isEmpty(tryBindCardReq.getCardNo())) {
            errorMsg.append(" cardNo不能为空");
        }

        if (StringUtils.isNotBlank(errorMsg)) {
            throw new cn.caijiajia.framework.exceptions.CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, errorMsg.toString());
        }
    }

    /**
     * 绑卡确认
     *
     * @param confirmBindCardReq
     * @return
     */
    @Override
    public ConfirmBindCardResp confirmBindCard(ConfirmBindCardReq confirmBindCardReq) {
        // 校验是否支持的资方
        checkBank(confirmBindCardReq.getBank());
        return commonBindCardService.confirmBindCard(confirmBindCardReq);
    }

    @Override
    public void handleESignResultMsg(ESignResultMsgBo eSignResultMsgBo) {

    }

    /**
     * 预还款
     * 1、校验是否多笔
     * 2、逾期
     *
     * @param req
     * @return
     */
    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.REPAY_CHECK_RULE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public PreRepayResp preRepay(@FlowNodeBizData(type = ContextBizDataType.PROXY) PreRepayReq req) {
        checkBank(req.getBank());
        log.info("preRepay请求参数:{}", JSONObject.toJSONString(req));
        if (RepayWayEnum.MANUAL_DEDUCT.equals(req.getRepayWayEnum())
                && commonConfigs.getPrerepayAdjustSupportFund().contains(req.getBank())) {
            return PreRepayResp.builder()
                    .canSplit(false)
                    .channel(RepayChannelEnum.PAYMENT)
                    .repayDimensionEnum(RepayDimensionEnum.ORDER)
                    .build();
        }

        checkParams(req);

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getStagePlans().get(0).getStageOrderNo());
        // 还款校验灰度内的，preRepay不走校验，直接返回
        if (standardGrayChecker.support(StandardBusinessTypeEnum.PRE_REPAY.name(), stageOrder.getFund(), stageOrder.getUid(), stageOrder.getAssetId())) {
            return PreRepayResp.builder()
                    .canSplit(false)
                    .channel(RepayChannelEnum.PAYMENT)
                    .repayDimensionEnum(RepayDimensionEnum.ORDER)
                    .build();
        }

        Map<String, String> assetIdList = configs.getChannelByAssetId().get(req.getBank());
        if (assetIdList != null) {
            if (buyBack(req)) {
                return PreRepayResp.builder()
                        .canSplit(true)
                        .channel(RepayChannelEnum.PAYMENT)
                        .repayDimensionEnum(RepayDimensionEnum.ORDER)
                        .build();
            } else if (assetIdList.containsKey(stageOrder.getAssetId())) {
                return PreRepayResp.builder()
                        .canSplit(false)
                        .channel(RepayChannelEnum.valueOf(assetIdList.get(stageOrder.getAssetId())))
                        .repayDimensionEnum(RepayDimensionEnum.ORDER)
                        .build();
            }
            return PreRepayResp.builder()
                    .canSplit(false)
                    .channel(RepayChannelEnum.valueOf(assetIdList.get(req.getBank())))
                    .repayDimensionEnum(RepayDimensionEnum.ORDER)
                    .build();
        } else if (BankEnum.CEBTRUST.toString().equals(req.getBank())) {
            return PreRepayResp.builder()
                    .canSplit(false)
                    .channel(buyBack(req) ? RepayChannelEnum.PAYMENT : RepayChannelEnum.PAYMENT_SPLIT_ACCOUNT)
                    .repayDimensionEnum(RepayDimensionEnum.ORDER)
                    .build();
        } else if (BankEnum.ZYXJ.toString().equals(req.getBank())) {
            return PreRepayResp.builder()
                    .canSplit(true)
                    .channel(RepayChannelEnum.PAYMENT)
                    .repayDimensionEnum(RepayDimensionEnum.ORDER)
                    .build();
        } else {
            return preRepayFactory.preRepay(req.getBank(), req);
        }
    }

    /**
     * 查询授信申请情况
     *
     * @param creditInfoDto
     * @return
     */
    @Override
    public CreditInfoMsg queryCreditInfo(CreditInfoDto creditInfoDto) {
        if (DbKeyThreadlocalStore.getBankThreadLocal().equals(BankEnum.MIBANK.toString())) {
            Integer creditLimit = 0; // 授信额度
            Integer creditAvailableLimit = 0; // 可用额度
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(creditInfoDto.getUid()).bank(creditInfoDto.getChannel())
                    .assetId(creditInfoDto.getAssetId()).build());
            if (creditInfo != null) {
                if (CreditStatusEnum.CREATED.toString().equals(creditInfo.getCreditStatus())) {
                    return buildCreditInfoMsg(creditLimit, creditAvailableLimit, PROCESSING, creditInfoDto.getUid());
                } else {
                    return buildCreditInfoMsg(creditInfo.getCreditLimit(), creditInfo.getCreditAvailableLimit(),
                            CreditStatusEnum.valueOf(creditInfo.getCreditStatus()), creditInfo.getUid());
                }
            }
            return buildCreditInfoMsg(creditLimit, creditAvailableLimit, UNCREATED, creditInfoDto.getUid());
        } else {
            return creditAccountServiceFactory.getCreditAccountService(creditInfoDto.getChannel()).queryCreditInfo(creditInfoDto);
        }
    }

    /**
     * 查询授信账户信息
     *
     * @param req
     * @return
     */
    @Override
    public CreditAccountResp getCreditAccountInfo(CreditAccountReq req) {
        if (DbKeyThreadlocalStore.getBankThreadLocal().equals(BankEnum.MIBANK.toString())) {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(req.getUid()).bank(req.getBank())
                    .assetId(req.getAssetId()).build());
            String creditStatus = creditInfo == null ? null : creditInfo.getCreditStatus();
            // 为空或非成功状态,直接返回0
            if (creditInfo == null || !CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
                return buildCreditAccountResp(req.getUid(), 0, 0, 0, null, creditStatus);
            }

            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.UID, req.getUid());
            CreditAccountResult resp = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.CREDIT_LIMIT_QUERY, JSON.toJSONString(dataJson), CreditAccountResult.class);
            return buildCreditAccountResp(req.getUid(), resp.getCreditLimitAmount(), resp.getCreditAvailableAmount(), resp.getCreditAvailableAmount(), resp.getCreditEndDt(), creditStatus);
        } else {
            return creditAccountServiceFactory.getCreditAccountService(req.getBank()).getCreditAccountInfo(req);
        }
    }

    /**
     * 查询授信账户信息-资方共用
     *
     * @param req req
     * @return CreditAccountRespExtend
     */
    public CreditAccountRespExtend getCreditAccountInfoCommon(CreditAccountReq req) {
        if (commonConfigs.getAccountInfoSupportFund().contains(req.getBank())) {
            return creditAccountServiceFactory.getCreditAccountService(req.getBank()).getCreditAccountInfoCommon(req);
        } else {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(req.getUid()).bank(req.getBank())
                    .assetId(req.getAssetId()).build());
            log.info("fundCoreService getCreditAccountInfoCommon {},{}", creditInfo, req.getUid());
            if (creditInfo != null && CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
                return buildCreditAccountRespExtend(req.getUid(), creditInfo.getCreditLimit(), creditInfo.getCreditAvailableLimit(),
                        creditInfo.getCreditAvailableLimit(), creditInfo.getCreditAt(), creditInfo.getFundInterestRate(), StringUtils.isNotBlank(creditInfo.getAccountStatus()) ? creditInfo.getAccountStatus() : "0");
            }
        }
        return buildCreditAccountRespExtend(req.getUid(), 0, 0,
                0, null, null, "");
    }

    /**
     * build 查询授信账户信息 返回
     *
     * @param uid
     * @param creditLimit
     * @param availLimit
     * @param canLendAmount
     * @param creditEndDate
     * @return
     */
    private CreditAccountRespExtend buildCreditAccountRespExtend(String uid, Integer creditLimit, Integer availLimit, Integer canLendAmount, Date creditEndDate, BigDecimal rate, String accountStatus) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("rate", rate);
        return CreditAccountRespExtend.builder()
                .uid(uid)
                .creditLimit(creditLimit)
                .availableLimit(availLimit)
                .canLendMaxAmount(canLendAmount)
                .creditEndDate(creditEndDate)
                .extraInfo(JSONObject.toJSONString(jsonObject))
                .accountStatus(changeAccountStatus(accountStatus))
                .build();
    }

    /**
     * accountStatus转义
     *
     * @param accountStatus 额度状态
     * @return String
     */
    public String changeAccountStatus(String accountStatus) {
        if (!Optional.ofNullable(accountStatus).isPresent()) {
            return "";
        }
        switch (accountStatus) {
            case "N":
                return "NORMAL";
            case "P":
                return "TEMPORARY_FREEZE";
            case "F":
                return "TEMPORARY_FREEZE";
            case "E":
                return "PERMANENT_FREEZE";
            case "C":
                return "PERMANENT_FREEZE";
            case "0":
                return "NORMAL";
            case "1":
                return "TEMPORARY_FREEZE";
            case "2":
                return "PERMANENT_FREEZE";
            case "":
                return "";
            default:
                return "NORMAL";
        }
    }

    @Override
    public List<GetAvailableStagesResp> getAvailableStages(GetAvailableStagesReq getAvailableStagesReq) {
        String uid = getAvailableStagesReq.getUid();
        String redisKey = String.format(REDIS_KEY, "availableStages", getAvailableStagesReq.getAssetId(), uid);
        String redisValue = redisSerivce.get(redisKey);
        List<GetAvailableStagesResp> getAvailableStagesRespList = JSON.parseObject(redisValue, new TypeReference<List<GetAvailableStagesResp>>() {
        });
        if (CollectionUtils.isNotEmpty(getAvailableStagesRespList)) {
            return getAvailableStagesRespList;
        }
        List<GetAvailableStagesResp> availableStages = availableStageFactory.getAvailableStages(getAvailableStagesReq);
        redisSerivce.setCache(redisKey, availableStages);
        return availableStages;
    }

    /**
     * build 查询授信账户信息 返回
     *
     * @param uid
     * @param creditLimit
     * @param availLimit
     * @param canLendAmount
     * @param creditEndDate
     * @return
     */
    private CreditAccountResp buildCreditAccountResp(String uid, Integer creditLimit,
                                                     Integer availLimit, Integer canLendAmount, Date creditEndDate, String creditStatus) {
        return CreditAccountResp.builder()
                .uid(uid)
                .creditLimit(creditLimit)
                .availableLimit(availLimit)
                .canLendMaxAmount(canLendAmount)
                .creditEndDate(creditEndDate)
                .creditStatus(creditStatus)
                .build();
    }

    /**
     * 构建授信信息
     *
     * @param creditLimit      授信额度
     * @param availLimit       可用额度
     * @param creditStatusEnum 授信状态
     * @param uid              uid
     * @return CreditInfoMsg
     */
    public CreditInfoMsg buildCreditInfoMsg(Integer creditLimit, Integer availLimit, CreditStatusEnum creditStatusEnum, String uid) {
        return CreditInfoMsg.builder()
                .creditAvailableLimit(availLimit)
                .creditLimit(creditLimit)
                .creditStatus(creditStatusEnum.toString())
                .uncleared(getUncleared(uid, creditStatusEnum))
                .build();
    }

    /**
     * 是否存在放款中或未知放款
     *
     * @param uid              uid
     * @param creditStatusEnum 授信状态
     * @return Boolean
     */
    public Boolean getUncleared(String uid, CreditStatusEnum creditStatusEnum) {
        if (creditStatusEnum.toString().equals(CreditStatusEnum.SUCCESS.toString())) {
            List<StageOrder> stageOrders = stageOrderService.queryStageOrderByUid(uid);
            if (CollectionUtils.isNotEmpty(stageOrders)) {
                for (StageOrder stageOrder : stageOrders) {
                    if (StageOrderStatus.LENDING.toString().equals(stageOrder.getHbStatus()) ||
                            StageOrderStatus.UNKNOWN.toString().equals(stageOrder.getHbStatus())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 除了@param stageOrderNo 之外是否还存在放款中或未知放款
     *
     * @param uid              uid
     * @param stageOrderNo     订单号
     * @param creditStatusEnum 授信状态
     * @return Boolean
     */
    public Boolean getUncleared(String uid, String stageOrderNo, CreditStatusEnum creditStatusEnum) {
        if (creditStatusEnum.toString().equals(CreditStatusEnum.SUCCESS.toString())) {
            List<StageOrder> stageOrders = stageOrderService.queryStageOrderByUid(uid);
            if (CollectionUtils.isNotEmpty(stageOrders)) {
                for (StageOrder stageOrder : stageOrders) {
                    if (!stageOrder.getStageOrderNo().equals(stageOrderNo) && (StageOrderStatus.LENDING.toString().equals(stageOrder.getHbStatus()) ||
                            StageOrderStatus.UNKNOWN.toString().equals(stageOrder.getHbStatus()))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 检验参数
     *
     * @param preRepayReq
     */
    private void checkParams(PreRepayReq preRepayReq) {
        if (preRepayReq == null || CollectionUtils.isEmpty(preRepayReq.getStagePlans())) {
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE,
                    ErrorResponse.REQ_PARAM_ERROR_MSG, "invalid parameters: " + JSON.toJSONString(preRepayReq));
        }
    }

    /**
     * 获取默认卡-粤财本次不上线
     *
     * @param getDefaultCard
     * @return
     */
    @Override
    public DefaultCardInfo getDefaultCardInfo(GetDefaultCard getDefaultCard) {

        return defaultCardServiceFactory.getService(getDefaultCard.getBank()).getDefaultCardInfo(getDefaultCard);
    }

    /**
     * 是否需要人脸识别
     *
     * @param needFaceDetectReq
     * @return
     */
    @Override
    public NeedFaceDetectResp needFaceDetect(NeedFaceDetectReq needFaceDetectReq) {
        return faceCheckService.needFaceDetect(needFaceDetectReq);
    }

    /**
     * 支持银行卡信息
     *
     * @param querySupportBankReq
     * @return
     */
    @Override
    public QuerySupportBankResp querySupportBank(QuerySupportBankReq querySupportBankReq) {
        return supportBankCardFactory.findConcreteService(querySupportBankReq.getBankEnum().name())
                .querySupportBankResp(querySupportBankReq);
    }

    /**
     * 绑卡进度查询
     *
     * @param validationLogDto
     * @return
     */
    @Override
    public ValidationLogDto queryValidationInfo(ValidationLogDto validationLogDto) {
        if (StringUtils.isBlank(validationLogDto.getTransSerialNo())) {
            validationLogDto.setStatus(StatusEnum.FAILED.toString());
            validationLogDto.setMessage("流水号入参不能为空");
            return validationLogDto;
        }
        ValidationLogExample validationLogExample = new ValidationLogExample();
        validationLogExample.createCriteria().andUidEqualTo(validationLogDto.getUid())
                .andTransSerialNoEqualTo(validationLogDto.getTransSerialNo())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        ValidationLog validationLog = validationLogService.queryValidationLogByExample(validationLogExample);
        if (validationLog != null) {
            validationLogDto.setStatus(validationLog.getStatus());
            validationLogDto.setMessage(validationLog.getMessage());
            validationLogDto.setCardNo(validationLog.getCardNo());
            return validationLogDto;
        }
        validationLogDto.setStatus(StatusEnum.FAILED.toString());
        validationLogDto.setMessage("绑卡流水记录不存在");
        return validationLogDto;
    }

    /**
     * 查询信托计划
     *
     * @param queryTrustAccountReq 查询信托计划参数
     * @param assetid              资产id
     * @return 信托余额查询响应报文
     */
    public QueryTrustAccountResponse queryTrustAccount(String assetid, QueryTrustAccountRequest queryTrustAccountReq) {
        return trustPlanService.queryTrustPlan(assetid, queryTrustAccountReq);
    }

    /**
     * 查询信托资产id
     *
     * @return {@link Map }<{@link String }, {@link List }<{@link Map }<{@link String }, {@link String }>>>
     */
    public Map<String, List<Map<String, String>>> queryTrustAssetId() {
        return configs.getAssetIdTrustPlan();
    }

    @Override
    public List<GetLoanUseResp> getLoanUse(GetLoanUseReq getLoanUseReq) {
        return Optional.ofNullable(configs.getLoanUseConfig())
                .map(loanUseMap -> loanUseMap.get(getLoanUseReq.getBank())).orElse(null);
    }

    @Override
    public Object applyCreditPortrait(ApplyCreditPortraitForm params) {
        return uniteRiskControlService.applyCreditPortrait(params);
    }

    /**
     * 解析对账文件
     *
     * @param req
     * @return
     */
    @Override
    public ReconBo parseRecon(ParseReconReq req) {
        return reconFileParser.parse(req);
    }

    /**
     * TODO 未实现
     *
     * @param reexChangeReq
     */
    @Override
    public OrderReexChangeBo orderReexChangeApply(OrderReexChangeReq reexChangeReq) {

        if (BusinessTypeEnum.ORDER_FAIL.name().equals(reexChangeReq.getBusinessType())) {
            //强制订单失败
            orderStatusChangeService.compelFailOrders(reexChangeReq.getOrderNos());
            return OrderReexChangeBo.builder()
                    .bank(reexChangeReq.getBank())
                    .orderNoList(reexChangeReq.getOrderNos())
                    .msg(ResponseConstant.RespMsg.SUCCESS_MSG)
                    .batchNo(reexChangeReq.getBatchNo())
                    .reexChangeStatus(TransResultStatus.SUCCESS.name())
                    .build();
        }

        //退汇
        return applyOrderReexChange(reexChangeReq);
    }

    private OrderReexChangeBo applyOrderReexChange(OrderReexChangeReq reexChangeReq) {
        List<String> orderNos = reexChangeReq.getOrderNos();
        //优先判断该资方是否支持退汇
//        if (!bankInfoConfigs.getSupportReexChangeBank().contains(reexChangeReq.getBank())) {
//            return OrderReexChangeBo.builder()
//                    .bank(reexChangeReq.getBank())
//                    .orderNoList(orderNos)
//                    .msg("退汇处理失败，该资方不支持退汇")
//                    .batchNo(reexChangeReq.getBatchNo())
//                    .reexChangeStatus(TransResultStatus.FAILED.name())
//                    .build();
//        }

        //判断传入的订单号数量和资金查到的数量是否一致，防止订单号错误。一条不一致就直接返回失败。

        if (stageOrderService.getOrderCountByOrderNosAndFundStatus(orderNos, BankPlanStatusEnum.LENDING.name()) != orderNos.size()) {
            return OrderReexChangeBo.builder()
                    .bank(reexChangeReq.getBank())
                    .orderNoList(orderNos)
                    .msg("退汇处理失败，订单数量与资金查到的不匹配")
                    .batchNo(reexChangeReq.getBatchNo())
                    .reexChangeStatus(TransResultStatus.FAILED.name())
                    .build();
        }
        return orderReexChangeService.orderReexChangeApply(reexChangeReq);
    }

    /**
     * TODO 未实现
     *
     * @param reexChangeReq
     * @return
     */
    @Override
    public List<OrderReexChangeBo> orderReexChangeQuery(OrderReexChangeReq reexChangeReq) {
        return orderReexChangeService.orderReexChangeQuery(reexChangeReq);
    }

    /**
     * TODO 未实现
     *
     * @param getOrderInfoBo
     * @return
     */
    @Override
    public QueryOrderStatusResp getOrderInfos(GetOrderInfoBo getOrderInfoBo) {
        return orderQueryServiceFacotry.getOrderQueryService(getOrderInfoBo.getBank()).getOrderInfos(getOrderInfoBo);
    }

    @Override
    public Map<String, Object> queryTradeStatus(QueryTradeReq req) throws Exception {
        return orderQueryServiceFacotry.getOrderQueryService(req.getBank()).queryTradeStatus(new QueryTradeReqEx(req));
    }

    @Override
    public BankStageOrderBo getStageOrder(GetStageOrderReq getStageOrderReq) {
        return orderQueryServiceFacotry.getOrderQueryService(getStageOrderReq.getBank()).getStageOrder(new GetStageOrderReqEx(getStageOrderReq));
    }

    @Override
    public BankStageOrderBo getStageOrder(GetLoanReceiptReq req) {
        return orderQueryServiceFacotry.getOrderQueryService(req.getBank()).getStageOrder(req);
    }

    @Override
    public QueryAdmissionResultResp queryAdmissionResult(QueryAdmissionResultReq req) {
        return commonAdmissionServiceFactory.queryAdmissionResult(req);
    }

    @Override
    public String queryCreditAccess(String uid, String bank, String idNoMd5, String phoneNoMd5, String phoneAndIdNomd5, String accessSerialNo) {
        String accessResultStr = null;
        CreditAccessResult creditAccessResult;
        try {
            if (StringUtils.isNotBlank(idNoMd5) || StringUtils.isNotBlank(phoneNoMd5) || StringUtils.isNotBlank(phoneAndIdNomd5)) {
                creditAccessResult = fundCreditAccessService.queryCreditAccessByMd5(bank, idNoMd5, phoneNoMd5, phoneAndIdNomd5);
                if (creditAccessResult != null && creditAccessResult.getIsAlreadyCredit() != null) {
                    accessResultStr = creditAccessResult.getIsAlreadyCredit() ? AdmissionResult.UNPASS.toString() : AdmissionResult.PASS.toString();
                }
            } else {
                TransLog transLog = transLogService.selectCreditAdmissionLogRecent(uid);
                if (checkCreditAccessValid(transLog, bank)) {
                    QueryCreditAccessBo queryCreditAccessBo = QueryCreditAccessBo.build().setUid(uid).setBank(bank);
                    // 获取并设置客户等级
                    CustomerLevelDto customerLevelDto = getCustomerLevelDto(CustomerLevelBo.build().setUid(uid).setBank(bank));
                    queryCreditAccessBo.setCustomerLevel(customerLevelDto.getCustomerLevel());
                    creditAccessResult = fundCreditAccessService.queryCreditAccess(queryCreditAccessBo);
                    if (creditAccessResult == null) {
                        transLogService.insertOrUpdatedCreditAdmissionLog(uid, CreditAccessResult.builder()
                                .isTimeOut(true).accessSerialNo(accessSerialNo).isAlreadyCredit(false).build());
                    }
                    if (BankEnum.JDGOLDBAR == BankEnum.valueOf(bank)) {
                        if (creditAccessResult != null && StatusEnum.SUCCESS == creditAccessResult.getStatus()) {
                            accessResultStr = "0".equals(creditAccessResult.getAccess()) ? AdmissionResult.UNPASS.toString() : AdmissionResult.PASS.toString();
                            // 保存上游准入流水号
                            creditAccessResult.setAccessSerialNo(accessSerialNo);
                            transLogService.insertOrUpdatedCreditAdmissionLogByBank(uid, creditAccessResult, bank);
                            // 保存客户等级
                            customerLevelServiceFactory.getCustomerLevelService(bank).saveCustomerLevel(customerLevelDto);
                            creditAccessService.insertCreditAdmissonRecord(uid, bank, creditAccessResult);
                        }
                    } else {
                        if (creditAccessResult != null && creditAccessResult.getIsAlreadyCredit() != null) {
                            // 保存上游准入流水号
                            creditAccessResult.setAccessSerialNo(accessSerialNo);
                            transLogService.insertOrUpdatedCreditAdmissionLog(uid, creditAccessResult);
                            // 保存客户等级
                            customerLevelServiceFactory.getCustomerLevelService(bank).saveCustomerLevel(customerLevelDto);
                            accessResultStr = creditAccessResult.getIsAlreadyCredit() ? AdmissionResult.UNPASS.toString() : AdmissionResult.PASS.toString();
                            // 埋点数据上报
                            eventTrackingProducer.lightAssetCreditAccessTrack(LightAssetCreditAccessTrackBO.builder()
                                    .uid(uid)
                                    .creditAccessResult(JSON.toJSONString(creditAccessResult))
                                    .transType(TransType.CREDIT_ADMISSION.name())
                                    .bank(bank)
                                    .cache(false)
                                    .requestTime(new Date())
                                    .build());
                        }
                    }
                    log.info("用户uid:{}, 撞库结果查询返回结果:{}", uid, JSON.toJSONString(creditAccessResult));
                } else {
                    // 取缓存内撞库的状态 成功为可以授信 失败为不可授信
                    String result = transLog.getResult();
                    boolean isAlreadyCredit = TransResultStatus.FAILED.name().equals(result);
                    creditAccessResult = CreditAccessResult.builder()
                            .isTimeOut(false).accessSerialNo(accessSerialNo).isAlreadyCredit(isAlreadyCredit).build();
                    accessResultStr = transLog.getResult().equals(TransResultStatus.SUCCESS.name()) ? AdmissionResult.PASS.name() : AdmissionResult.UNPASS.name();
                    // 埋点数据上报
                    eventTrackingProducer.lightAssetCreditAccessTrack(LightAssetCreditAccessTrackBO.builder()
                            .uid(uid)
                            .creditAccessResult(JSON.toJSONString(creditAccessResult))
                            .transType(TransType.CREDIT_ADMISSION.name())
                            .bank(bank)
                            .requestTime(transLog.getCreatedAt())
                            .cache(true)
                            .build());
                }

            }
        } catch (Exception e) {
            log.warn("查询{}用户在{}是否授信异常", uid, bank, e);
        }
        return accessResultStr;
    }

    private CustomerLevelDto getCustomerLevelDto(CustomerLevelBo customerLevelBo) {
        String bank = customerLevelBo.getBank();
        // 获取并设置客户等级
        CustomerLevelDto customerLevelDto = customerLevelServiceFactory.getCustomerLevelService(bank)
                .getCustomerLevel(customerLevelBo);
        return Optional.ofNullable(customerLevelDto).orElse(CustomerLevelDto.build());
    }

    private Boolean checkCreditAccessValid(TransLog transLog, String bank) {
        if (transLog == null) {
            return true;
        }
        Integer validMinute = configs.getFundcoreCreditCheckValidMinute().get(bank) != null ?
                configs.getFundcoreCreditCheckValidMinute().get(bank) : configs.getFundcoreCreditCheckValidMinute().get("DEFAULT");
        //超过撞库有效时间，重新走撞库接口
        if (DateTime.now().minusMinutes(validMinute).toDate().compareTo(transLog.getCreatedAt()) > 0) {
            return true;
        }
        return false;
    }

    @Override
    public FundCanSettleResp getFundCanSettleAmount(FundCanSettleReq fundCanSettleReq) {
        return settleAmountGroup.getFundCanSettleAmount(fundCanSettleReq);
    }

    /**
     * 回购
     *
     * @param req req
     * @return boolean
     */
    public boolean buyBack(PreRepayReq req) {
        List<RepayReq.StagePlanBo> stagePlanBos = req.getStagePlans();
        Map<Integer, Boolean> flag = Maps.newHashMap();
        for (RepayReq.StagePlanBo stagePlanBo : stagePlanBos) {
            StagePlan stagePlan = stagePlanService.getStagePlan(stagePlanBo.getStageOrderNo(), stagePlanBo.getStage());
            if (stagePlan != null) {
                String fundPreStatus = stagePlan.getFundPreStatus();
                if (FUND_PRE_STATUS_FLAG.equals(fundPreStatus) ||
                        BuybackTagEnum.BUYBACK.toString().equals(fundPreStatus)) {
                    flag.put(stagePlanBo.getStage(), true);
                } else {
                    flag.put(stagePlanBo.getStage(), false);
                }
            }
        }
        long count = flag.values().stream().filter(Boolean::new).count();
        if (count == flag.size()) {
            return true;
        } else if (count == 0) {
            return false;
        } else {
            throw new cn.caijiajia.framework.exceptions.CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }
    }

    @Override
    public ContractParamsResp getContractParams(ContractReq contractReq) {
        Map<String, String> paramsMap = contractReq.getParams();
        String uid = StringUtils.isNotBlank(contractReq.getKey()) ? contractReq.getKey() : ParameterThreadLocal.getUid();
        if (StringUtils.isNotBlank(contractReq.getContractType()) && StringUtils.isNotBlank(uid) && StringUtils.isNotBlank(contractReq.getBankEnum())) {
            ContractBuilder contractBuilder = contractEsignSelector.selectBuilder(contractReq.getContractType());
            log.info("contractReq请求，找到实现类：{}", contractBuilder.getClass().getSimpleName());
            paramsMap = contractBuilder.build(contractReq);
        }
        return ContractParamsResp.builder().params(paramsMap).build();
    }

    @Override
    public String geThirdSerial(String stageOrderNo, Integer stageNo) {
        return transLogService.getThirdSerial(stageOrderNo, stageNo);
    }

    @Override
    public String buildContractUrl(ContractReq contractReq) {
        return contractUrlServiceFactory.getService(contractReq.getBankEnum()).buildContractUrl(contractReq);
    }

    /**
     * 入账通知
     *
     * @param incomeNotify 入账通知
     */
    @FlowNode(nodeId = DynamicFlowTraceConstant.REPAY_INCOME_FUND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void incomeNotify(@FlowNodeBizData(type = ContextBizDataType.PROXY) IncomeNotify incomeNotify) {
        incomeNotifyServiceFactory.incomeNotify(incomeNotify);
    }

    @Override
    public OrderSettleCertApplyResp applySettleCert(OrderSettleCertApplyReq req) {
        try {
            OrderSettleCertApplyResp resp = settleCertServiceFactory.applySettleCert(req);
            return resp;
        } catch (Exception e) {
            log.warn("结清申请失败{}", e.getMessage(), e);
            if (e instanceof CjjServerException) {
                return OrderSettleCertApplyResp.builder().retMsg(e.getMessage()).result(StatusEnum.FAIL.name()).build();
            }
            return OrderSettleCertApplyResp.builder().retMsg("申请成功").result(StatusEnum.SUCCESS.name()).build();
        }
    }

    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {
        return settleCertServiceFactory.querySettleCert(req);
    }

    @Override
    public CardResp setDefaultCard(CardReq cardReq) {
        return setDefaultCardFactory.setDefaultCard(cardReq);
    }


    /**
     * 生成多合同url
     *
     * @param listContractUrlReq 列出合同url req
     * @return {@link ListContractUrlResp }
     */
    public ListContractUrlResp buildMultiContractUrl(ListContractUrlReq listContractUrlReq) {
        if (StringUtils.isNotEmpty(listContractUrlReq.getOrderNo())) {
            return multiContractUrlServiceFactory.getService(listContractUrlReq.getBankEnum()).buildMultiContractUrl(listContractUrlReq);
        }
        return multiContractUrlServiceFactory.getService(listContractUrlReq.getBankEnum()).buildMultiProtocolTemp(listContractUrlReq);

    }

    /**
     * 获取用户id 利率信息
     *
     * @param lightAssetRateReq
     * @return
     */
    @Override
    public GetLightAssetRateResp getLightAssetRate(GetLightAssetRateReq lightAssetRateReq) {
        LightAssetRateVo lightAssetRateVo = lightAssetCreditService.getLightAssetRate(lightAssetRateReq.getUid(), lightAssetRateReq.getBank());
        GetLightAssetRateResp resp = new GetLightAssetRateResp();
        resp.setCurrentRate(lightAssetRateVo.getCurrentRate());
        resp.setPreviousRate(lightAssetRateVo.getPreviousRate());
        return resp;
    }

    /**
     * 获取轻资产额度
     *
     * @param lightAssetLimitReq
     * @return
     */
    @Override
    public GetLightAssetLimitResp getLightAssetLimit(GetLightAssetLimitReq lightAssetLimitReq) {
        LightAssetLimitVo lightAssetLimit = lightAssetCreditService.getLightAssetLimit(lightAssetLimitReq.getUid(), lightAssetLimitReq.getBank());
        GetLightAssetLimitResp resp = new GetLightAssetLimitResp();
        resp.setCurrentLimit(Optional.ofNullable(lightAssetLimit.getCurrentLimit()).orElse("0"));
        resp.setPreviousLimit(Optional.ofNullable(lightAssetLimit.getPreviousLimit()).orElse(resp.getCurrentLimit()));
        resp.setChangeLimit(String.valueOf(Integer.parseInt(resp.getCurrentLimit()) - Integer.parseInt(resp.getPreviousLimit())));
        return resp;
    }

    @Override
    public Boolean isFundSigned(CardIsSignedReq req) {
        //初步只对极融特殊处理
        if (BankEnum.JRFUND.getBankName().equals(req.getBank())) {
            try {
                //查询极融卡绑定情况的时候先去查询资方
                CreditInfo creditInfo = creditInfoService.queryCreditInfo(req.getUid(), req.getBank());
                JSONObject dataJson = new JSONObject();
                dataJson.put(GwParamKeyConstant.CREDIT_APPLY_NO, creditInfo.getRsv1());
                QueryBindCardResp queryBindCardResp = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.BOUND_CARDLIST_QUERY, JSONObject.toJSONString(dataJson), QueryBindCardResp.class);
                if (queryBindCardResp != null && CollectionUtils.isNotEmpty(queryBindCardResp.getEnableCardList())) {
                    //判断当前的卡号在极融返回卡列表中存在,则返回上游true,不存在则返回fasle
                    return !queryBindCardResp.getEnableCardList().stream().filter(e -> req.getCardNo().equals(e.getCardNo())).collect(Collectors.toList()).isEmpty();
                }
            } catch (Exception e) {
                log.warn("极融协议结果查询异常" + req.getUid() + req.getBank(), e);
            }
        }
        ValidationLog validationLog = validationLogService.querySuccessValidationLog(req.getUid(), req.getCardNo());
        return validationLog != null;
    }


    /**
     * 接收调整信用额度
     *
     * @param req req
     */
    public void receiveAdjustCreditLimit(AdjustCreditLimitReq req) {
        creditLimitChangesService.handAdjustCreditLimit(req);
    }

    /**
     * 目前用于信托同步核心的还款计划
     * 西藏：repayPlanSyncProcess、repayPlanPushMqProcess增加判断，不落还款计划，还款计划通过第二天文件上传,查本地数据
     * 国投：repayPlanSyncProcess、repayPlanPushMqProcess增加判断，不落还款计划，syncRepaymentPlanProcess用于上传还款计划
     * 上海信托：shtrustLoanRepayPlanProcess增加判断，repayPlanPushBankProcess上传资方
     *
     * @param loanCoreRepayPlan
     * @return
     */
    @Override
    public Boolean loanRepayPlanNotify(LoanCoreRepayPlan loanCoreRepayPlan) {
        boolean useLoanCorePlan = configsService.useLoanCorePlan(loanCoreRepayPlan.getBank(), loanCoreRepayPlan.getAssetId());
        if (!useLoanCorePlan) {
            return true;
        }

        String repaySyncConfig = configsService.getRepayPlanSource(loanCoreRepayPlan.getBank(), loanCoreRepayPlan.getAssetId());
        try {
            String stageOrderNo = loanCoreRepayPlan.getStageOrderNo();
            List<StagePlan> localPlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(loanCoreRepayPlan.getStageOrderNo());
            if (order == null
                    || !StagePlanStatusEnum.LENDING.name().equals(order.getHbStatus())) {
                log.warn("订单状态错误，忽略本次操作");
                return true;
            }
            if (!Strings.isNullOrEmpty(repaySyncConfig) && CommonConstant.REPAY_SYNC_BANK.equals(repaySyncConfig)) {
                //资金配置中心获取还款计划配置
                LendRule lendRuleConfig = fundConfigService.getLendRuleConfig(loanCoreRepayPlan.getBank(), loanCoreRepayPlan.getAssetId());
                RechargeTypeEnum rechargeType = lendRuleConfig.getRepayPlanConfig().getRechargeType();
                if (RechargeTypeEnum.PRINCIPAL_INTEREST_RECHARGE == rechargeType) {
                    BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(loanCoreRepayPlan.getBank());
                    int repayDtNm = bankInfoConfig != null ? bankInfoConfig.getRepayDtDelay() : 0;
                    List<RepayPlanStoreResult.RepayPlan> repayPlans = loanCoreRepayPlan.getLoanList().stream().map(loanPlan -> {
                        Integer stageNo = loanPlan.getStageNo();
                        Integer shdPrincipal = loanPlan.getLoanCoreBnpItemList().get(BnpTypeEnum.PRINCIPAL).getShdAmount();
                        Integer shdInterest = loanPlan.getLoanCoreBnpItemList().get(BnpTypeEnum.INTEREST).getShdAmount();
                        Integer penalty = loanPlan.getLoanCoreBnpItemList().get(BnpTypeEnum.PENALTY).getShdAmount();
                        Integer guaranteeFee = loanPlan.getLoanCoreBnpItemList().get(BnpTypeEnum.GUARANTEE_FEE).getShdAmount();
                        Date repayDt = loanPlan.getRepayDate();

                        return RepayPlanStoreResult.RepayPlan.builder()
                                .fund(loanCoreRepayPlan.getBank())
                                .interest(shdInterest)
                                .principal(shdPrincipal)
                                .damageFee(penalty)
                                .warrantyFee(guaranteeFee)
                                .repayDate(repayDt)
                                .extParam(JSONObject.parseObject(JSONObject.toJSONString(loanPlan)))
                                .totalStage(loanCoreRepayPlan.getTotalStage()).stageNo(stageNo)
                                .build();
                    }).collect(Collectors.toList());
                    //推送核心还款计划给资方
                    if (commonConfigs.getSyncBizFlowKeyConfig().containsKey(BizFlowFactsConstants.SYNC_PLAN_TO_FUND)) {
                        synPlanToFundService.synPlanToFund(order, repayPlans, commonConfigs.getSyncBizFlowKeyConfig().get(BizFlowFactsConstants.SYNC_PLAN_TO_FUND));
                    }
                }
            } else if (!Strings.isNullOrEmpty(repaySyncConfig)
                    && CommonConstant.REPAY_SYNC_LOANCORE.equals(repaySyncConfig)) {
                if (CollectionUtils.isNotEmpty(localPlans) && localPlans.size() == loanCoreRepayPlan.getLoanList().size()) {
                    log.warn("还款计划已同步，无需处理");
                    return true;
                }
                // 优先删除
                stageService.deleteStagePlansByStageOrderNo(stageOrderNo);

                BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(loanCoreRepayPlan.getBank());
                int repayDtNm = bankInfoConfig != null ? bankInfoConfig.getRepayDtDelay() : 0;
                List<RepayPlanStoreResult.RepayPlan> repayPlans = loanCoreRepayPlan.getLoanList().stream().map(loanPlan -> {
                    Integer stageNo = loanPlan.getStageNo();
                    Integer shdPrincipal = loanPlan.getLoanCoreBnpItemList().get(BnpTypeEnum.PRINCIPAL).getShdAmount();
                    Integer shdInterest = loanPlan.getLoanCoreBnpItemList().get(BnpTypeEnum.INTEREST).getShdAmount();
                    Date repayDt = new DateTime(order.getBizDate()).plusMonths(stageNo).plusDays(repayDtNm).toDate();

                    return RepayPlanStoreResult.RepayPlan.builder()
                            .fund(loanCoreRepayPlan.getBank())
                            .totalAmount(shdInterest + shdPrincipal)
                            .interest(shdInterest)
                            .principal(shdPrincipal)
                            .repayDate(repayDt)
                            .extParam(JSONObject.parseObject(JSONObject.toJSONString(loanPlan)))
                            .totalStage(loanCoreRepayPlan.getTotalStage()).stageNo(stageNo)
                            .build();

                }).collect(Collectors.toList());

                LendForm lendForm = new LendForm();
                lendForm.setBank(loanCoreRepayPlan.getBank());
                lendForm.setStageOrderNo(stageOrderNo);
                stagePlanService.batchInsertPlan(repayPlans, lendForm);
            }
        } catch (Exception e) {
            log.warn("核心还款计划通知异常:{}", loanCoreRepayPlan.getStageOrderNo(), e);
            return false;
        }
        return true;
    }

    @Override
    public ContractUrlResp creditSubmit(CreditSubmitReq creditSubmitReq) {
        return commonCreditSubmitService.creditFlow(creditSubmitReq);
    }

    /**
     * 借款前查询准入结果
     *
     * @param uid  uid
     * @param bank 资方
     * @return String
     */
    public String queryLendAccess(String uid, String bank) {
        QueryCreditAccessBo queryCreditAccessBo = QueryCreditAccessBo.build().setUid(uid).setBank(bank);
        CreditAccessResult result = fundCreditAccessService.queryCreditAccess(queryCreditAccessBo);
        String res = "";
        if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
            if ("1".equals(result.getAccess()) && "1".equals(result.getAccountBind())
                    && "1".equals(result.getUserStu())) {
                res = AdmissionResult.PASS.name();
            } else {
                res = AdmissionResult.UNPASS.name();
            }
        } else {
            res = AdmissionResult.UNPASS.name();
        }
        if (result != null) {
            transLogService.insertOrUpdatedLendAdmissionLogByBank(uid, result, bank);
            creditAccessService.insertLendAdmissonRecord(uid, bank, result);
        }

        return res;
    }

    /**
     * 清除数据同步
     *
     * @param clearingHistoryDataSyncReq 清除历史数据同步请求
     */
    public void clearingDataSync(ClearingHistoryDataSyncReq clearingHistoryDataSyncReq) {
        clearingDataSyncService.clearingDataSync(clearingHistoryDataSyncReq);
    }

    /**
     * 按uid查询trans日志
     *
     * @param uid uid
     * @return {@link DeductDetailResp }
     */
    public DeductDetailResp queryTransLogByUid(String uid) {
        List<TransLog> transLogs = transLogService.queryTransLogByUid(uid);
        List<DeductDetail> DeductDetailList = new ArrayList<>();
        for (TransLog transLog : transLogs) {
            DeductDetailList.add(DeductDetailResp.DeductDetail.builder().repayAmount(transLog.getAmount()).repayApplyDate(transLog.getCreatedAt()).repayStatus(transLog.getResult()).repaySuccessAmount(transLog.getAmount()).repayWay(transLog.getTransType()).updateDate(transLog.getUpdatedAt()).bizSerial(transLog.getBizSerial()).build());
        }
        return DeductDetailResp.builder().deductDetailList(DeductDetailList).build();
    }

    @Override
    public SupportAddressResp getFundSupportAddress(String uid, String bank) {
        LendTrialResult lendTrialResult = lendTrialCacheService.getCachedTrialResult(bank, uid);
        if (lendTrialResult == null) {
            return null;
        }
        return SupportAddressResp.builder()
                .supplyAddressList(lendTrialResult.getSupplyAddressList())
                .build();
    }

    @Override
    public SupplementItemsResp querySupplementItems(SupplementItemsReq supplementItemsReq) {
        return supplementQueryServiceFactory.getSupplementQueryService(supplementItemsReq.getBank()).querySupplementItems(supplementItemsReq);
    }

    @Override
    public FindRepayPlanResp findRepayPlan(FindRepayPlanReq req) {
        return clearingRepayQueryService.findRepayPlan(req);
    }

    @Override
    public void syncLabelOrderInfo(LabelOrderInfoReq labelOrderInfoReq) {
        buyBackService.handleBuyBackByLabel(labelOrderInfoReq);
    }

    /**
     * 修复还款计划
     *
     * @param req req
     * @return {@link FixRepayPlanResp }
     */
    public FixRepayPlanResp fixRepayPlan(FixRepayPlanReq req) {
        return clearingDataFixService.fixRepayPlan(req);
    }

    @Override
    public FundLprInfoResp queryFundLprInfo(String bank) {
        LprQueryResult lprInfoDefault = defaultLprInfoResolveService.getLprInfoDefault(bank, BankEnum.AIBANK.name());
        if (lprInfoDefault != null) {
            FundLprInfoResp fundLprInfoResp = new FundLprInfoResp();
            fundLprInfoResp.setOneBaseRate(lprInfoDefault.getBaseRate());
            fundLprInfoResp.setOnePublishDate(lprInfoDefault.getPublishDate());
            fundLprInfoResp.setFiveBaseRate(lprInfoDefault.getFiveBaseRate());
            fundLprInfoResp.setFivePublishDate(lprInfoDefault.getFivePublishDate());
            return fundLprInfoResp;
        }
        return null;
    }


    /**
     * 已绑卡列表查询
     *
     * @param uid     用户id
     * @param bank    银行
     * @param assetId assetId
     * @return 卡列表详情
     */
    @Transactional(rollbackFor = Exception.class)
    public QueryCardDetailResp queryBindBank(String uid, String bank, String assetId) {
        //查询授信申请号
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        String creditApplyNo = null;
        try {
            if (creditInfo != null) {
                creditApplyNo = creditInfo.getRsv1();
            } else {
                return QueryCardDetailResp.getResp(String.valueOf(ErrorResponse.QUERY_CREDITAPPLYNO_ERROR_CODE), ErrorResponse.QUERY_CREDITAPPLYNO_ERROR_MSG, uid, BankEnum.valueOf(bank));
            }
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.CREDIT_APPLY_NO, creditApplyNo);
            dataJson.put(GwParamKeyConstant.CREDIT_NO, creditInfo.getCreditNo());
            QueryBindCardResp queryBindCardResp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.BOUND_CARDLIST_QUERY, JSONObject.toJSONString(dataJson), QueryBindCardResp.class);
            log.info("资方:" + bank + "返回的绑卡信息数据为:" + JSONObject.toJSONString(queryBindCardResp));
            List<ValidationLog> validationSuccessLogs = validationLogService.queryValidationLogList(uid, bank);
            //接口返回空
            if (queryBindCardResp == null || CollectionUtils.isEmpty(queryBindCardResp.getEnableCardList())) {
                if (queryBindCardResp != null && CollectionUtils.isEmpty(queryBindCardResp.getEnableCardList())) {
                    //本地绑卡有记录
                    if (CollectionUtils.isNotEmpty(validationSuccessLogs)) {
                        //更新本地成功的卡记录为失败
                        validationLogService.updateOtherCardFailed(validationSuccessLogs);
                    }
                }
                return QueryCardDetailResp.getResp(String.valueOf(ErrorResponse.QUERY_BIND_CARD_NULL_CODE), ErrorResponse.QUERY_BIND_CARD_NULL_MSG, uid, BankEnum.valueOf(bank));
            }
            //接口有返回
            //本地无绑卡记录,将银行卡绑卡记录到本地
            if (CollectionUtils.isEmpty(validationSuccessLogs)) {
                queryBindCardResp.getEnableCardList().stream().forEach(e -> {
                    insertValidationLogSelective(e, uid, bank);
                });
            } else {
                //更新本地成功的卡记录为失败
                validationSuccessLogs.stream().forEach(e -> {
                    //本地成功的卡记录和返回的卡记录不同,将本地绑卡成功记录为失败
                    if (queryBindCardResp.getEnableCardList().stream().filter(bankCardDto -> e.getCardNo().equals(bankCardDto.getCardNo())).collect(Collectors.toList()).isEmpty()) {
                        ValidationLogExample example = new ValidationLogExample();
                        example.createCriteria().andIdEqualTo(e.getId());
                        ValidationLog validationLog = new ValidationLog();
                        validationLog.setStatus(ValidationLogStatus.FAILED.toString());
                        validationLogService.updateValidationByExample(validationLog, example);
                    }
                });
                queryBindCardResp.getEnableCardList().stream().forEach(e -> {
                    if (validationSuccessLogs.stream().filter(v -> e.getCardNo().equals(v.getCardNo())).collect(Collectors.toList()).isEmpty()) {
                        insertValidationLogSelective(e, uid, bank);
                    }
                });
            }
            return convertQueryBindCareResp(queryBindCardResp, uid, bank, assetId);
        } catch (Exception e) {
            log.warn("资方:" + bank + "查询已绑定卡异常,授信申请号为:" + creditApplyNo, e);
            return QueryCardDetailResp.getResp(String.valueOf(ErrorResponse.QUERY_BIND_CARD_ERROR_CODE), ErrorResponse.QUERY_BIND_CARD_ERROR_MSG, uid, BankEnum.valueOf(bank));
        }
    }

    /**
     * 将调用资方获取的结果转换为卡系统所需结果
     *
     * @param queryBindCardResp
     * @return
     */
    private QueryCardDetailResp convertQueryBindCareResp(QueryBindCardResp queryBindCardResp, String uid, String bank, String assetId) {
        QueryCardDetailResp queryCardDetailResp = QueryCardDetailResp.builder().uid(uid)
                //传固定身份证类型枚举
                .certificateType(CommonConstant.IDENTITY_CARD)
                .certificateNo(queryBindCardResp.getEnableCardList().get(0).getIdNo())
                .bankEnum(BankEnum.valueOf(bank))
                .assetId(assetId)
                .cardList(convertCardList(queryBindCardResp.getEnableCardList()))
                .build();
        //lombok低版本不支持build父类属性
        queryCardDetailResp.setCode(String.valueOf(CommonConstant.QUERY_BIND_CARD_SUCCESS_CODE));
        queryCardDetailResp.setMsg(CommonConstant.QUERY_BIND_CARD_SUCCESS_MSG);
        return queryCardDetailResp;
    }

    private List<QueryCard> convertCardList(List<BankCardDto> list) {
        List<QueryCard> queryCardList = new ArrayList<>();
        list.forEach(e -> {
            QueryCard queryCard = new QueryCard();
            queryCard.setBankCardNo(e.getCardNo());
            queryCard.setBankPhoneNo(e.getPhone());
            queryCard.setBankCardType(e.getType());//DEBIT 借记卡 CREDIT信用卡
            queryCard.setIssueBank(e.getBankCode());
            queryCard.setBankName(e.getBankName());
            queryCard.setCardName(e.getRealName());
            queryCardList.add(queryCard);
        });
        return queryCardList;
    }

    /**
     * 保存资方返回卡数据
     *
     * @param bankCardDto
     * @param uid
     * @return
     */
    private void insertValidationLogSelective(BankCardDto bankCardDto, String uid, String fund) {
        ValidationLog validationLog = new ValidationLog();
        validationLog.setStatus(ValidationLogStatus.SUCCESS.toString());
        validationLog.setBankName(bankCardDto.getBankName());
        validationLog.setCardNo(bankCardDto.getCardNo());
        validationLog.setCardType(bankCardDto.getType());
        validationLog.setCertificateNo(bankCardDto.getIdNo());
        validationLog.setBankInfo(bankCardDto.getBankCode());
        validationLog.setMobile(bankCardDto.getPhone());
        validationLog.setName(bankCardDto.getCardHolderName());
        validationLog.setFund(fund);
        validationLog.setUid(uid);
        validationLog.setMessage("资方返回绑卡数据成功");
        validationLogService.insertSelective(validationLog);

    }

    /**
     * 银企直联打款
     *
     * @param depositReq 银企直连打款参数
     * @return 银企直连打款响应
     */
    public DepositResp submitDeposit(DepositReq depositReq) {
        return depositTradeFeignClient.submitDeposit(depositReq);
    }

    /**
     * 资方H5绑卡跳转查询
     *
     * @param bindCardViewDto 绑卡跳转查询参数
     * @return 绑卡跳转查询响应
     */
    public BindCardViewDto queryBindCardViewDto(BindCardViewDto bindCardViewDto) {
        try {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(bindCardViewDto.getUid()).bank(bindCardViewDto.getBank())
                    .assetId(bindCardViewDto.getBank()).build());

            // 绑卡申请取数
            Map<String, Object> params = new HashMap<>();
            params.put("uid", bindCardViewDto.getUid());

            JSONObject data = obtainDataService.obtainData(bindCardViewDto.getBank(), ObtainTypeEnum.TRY_BIND_CARD, params);
            JSONObject selfData = obtainDataService.obtainDate(bindCardViewDto.getBank(), ObtainTypeEnum.TRY_BIND_CARD, bindCardViewDto);
            Optional.ofNullable(selfData).ifPresent(selfJson -> data.putAll(selfJson));
            // 脚本所需参数
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.TRY_BIND_CARD_REQ, JSONObject.toJSONString(bindCardViewDto));
            dataJson.put(GwParamKeyConstant.UID, bindCardViewDto.getUid());
            dataJson.put(GwParamKeyConstant.DATA, data);
            dataJson.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);
            QueryBindCardResp bindCardViewDtoResp = fundGatewayAdaptor.sendMsg(bindCardViewDto.getBank(), TransCodeEnum.H5_BIND_CARD_VIEW, JSONObject.toJSONString(dataJson), QueryBindCardResp.class);
            if (bindCardViewDtoResp != null) {
                bindCardViewDto.setBindCardUrl(bindCardViewDtoResp.getBindCardUrl());
                bindCardViewDto.setStatus(bindCardViewDtoResp.getStatus().toString());
                bindCardViewDto.setStatus(bindCardViewDtoResp.getRetMsg());
                return bindCardViewDto;
            }
        } catch (Exception e) {
            log.warn("资方H5绑卡跳转查询异常" + bindCardViewDto.getUid() + bindCardViewDto.getBank(), e);
        }
        return BindCardViewDto.builder().uid(bindCardViewDto.getUid()).status(StatusEnum.FAILED.toString()).message("资方H5绑卡接口返回异常").build();
    }

    /**
     * 共同修复还款计划
     *
     * @param commFixRepayPlanReq comm fix偿还计划req
     */
    public void commonFixRepayPlan(CommFixRepayPlanReq commFixRepayPlanReq) {

        fixRepayPlanService.commonFixRepayPlan(commFixRepayPlanReq);
    }


    /**
     * 获取收入通知详细信息resp
     *
     * @param bank      银行
     * @param bizSerial biz串行
     * @return {@link List }<{@link IncomeNotifyDetailResp }>
     */
    public List<IncomeNotifyDetailResp> getIncomeNotifyDetailResp(String bank, String bizSerial) {
        try {
            BankEnum bankEnum = BankEnum.valueOf(bank);
            IncomeDetailService incomeDetailService = incomeDetailFactory.findIncomeDetailService(bankEnum);
            return incomeDetailService.getIncomeNotifyDetailResp(bank, bizSerial);
        } catch (Exception e) {
            log.warn("获取入账明细异常-{}", e.getMessage());
        }
        return Arrays.asList(IncomeNotifyDetailResp.builder().incomeStatus(IncomeNotifyDetailResp.IncomeStatus.UNKNOWN).build());

    }

    /**
     * 补充文件
     *
     * @param supplementaryFileReq 补充文件要求
     */
    public void supplementaryFile(SupplementaryFileReq supplementaryFileReq) {
        operationFileService.supplementaryFile(supplementaryFileReq);
    }

    /**
     *
     * @param uid     uid
     * @param bank    bank
     * @param assetId assetId
     * @return CreditInfoMsg
     */
    public CreditInfoMsg getCreditInfoFromDb(String uid, String bank, String assetId) {
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder().
                uid(uid).bank(bank).assetId(assetId).build());
        if (creditInfo == null) {
            return CreditInfoMsg.builder().uid(uid).channel(bank).creditStatus(UNCREATED.name()).build();
        }
        Date endAt = StringUtils.isBlank(creditInfo.getRsv2()) ? null : DateUtils.stringToDate(creditInfo.getRsv2());
        return CreditInfoMsg.builder().uid(uid).channel(creditInfo.getChannel())
                .creditStatus(creditInfo.getCreditStatus()).accountStatus(creditInfo.getAccountStatus())
                .creditAt(creditInfo.getCreditAt()).creditEndAt(endAt)
                .fundInterestRate(creditInfo.getFundInterestRate()).userType(creditInfo.getUserType())
                .creditAvailableLimit(creditInfo.getCreditLimit()).creditLimit(creditInfo.getCreditAvailableLimit())
                .build();
    }


    /**
     * 优先从快照表取，快照表取不到,再从授信表取
     *
     * @param uid     uid
     * @param bank    bank
     * @param assetId assetId
     * @return CreditInfoMsg
     */
    public CreditInfoMsg getCreditInfoSnapShotFromDb(String uid, String bank, String assetId) {
        CreditInfoSnapshotWithBLOBs creditInfoSnapshot = creditInfoSnapshotService.queryCreditInfoSnapshotByUidAndChannel(uid, bank);
        //优先从快照表取,快照表取不到,再从授信表取
        if (creditInfoSnapshot == null) {
            return getCreditInfoFromDb(uid, bank, assetId);
        }
        return CreditInfoMsg.builder().uid(uid).channel(creditInfoSnapshot.getChannel())
                .creditStatus(creditInfoSnapshot.getCreditStatus()).accountStatus(creditInfoSnapshot.getAccountStatus())
                .creditAt(creditInfoSnapshot.getCreditBeginDate()).creditEndAt(creditInfoSnapshot.getCreditEndDate())
                .fundInterestRate(creditInfoSnapshot.getFundInterestRate()).userType(creditInfoSnapshot.getUserType())
                .creditAvailableLimit(creditInfoSnapshot.getCreditLimit()).creditLimit(creditInfoSnapshot.getCreditAvailableLimit())
                .build();
    }

    /**
     * 按用户id和资方进行订单列表查询，用于判断轻资产用户能否注销
     * 资方从DbKeyThreadlocalStore获取
     * 避免订单数量异常多的情况，返回的在途订单和在贷订单数量上限分别为50个
     * 1. 按uid和bank进行订单列表查询
     * 2. 在途订单直接加入阻碍注销订单列表
     * 3. 在贷订单查询分期计划，计算剩余待还金额总和后加入阻碍注销订单列表
     *
     * @param uid 用户id
     * @return StageOrderListForDeregisterCheckResp
     */
    public StageOrderListForDeregisterCheckResp getUserBankStageOrderListForDeregisterCheck(String uid) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StageOrderListForDeregisterCheckResp response = new StageOrderListForDeregisterCheckResp();
        response.setUid(uid);
        response.setBlockingStageOrders(new ArrayList<>());

        Set<String> inTransitStatusSet = new HashSet<>(Arrays.asList(StageOrderStatus.CREATED.name(), StageOrderStatus.UNKNOWN.name()));
        Set<String> lendingStatusSet = new HashSet<>(Collections.singletonList(StageOrderStatus.LENDING.name()));
        // 1.1. 按uid、bank查询订单
        List<StageOrder> stageOrderList = stageOrderService.queryStageOrderByUid(uid);
        // 1.2. 避免订单数量异常多，限制订单数量
        List<StageOrder> filteredStageOrderList = stageOrderList.stream()
                .filter(order -> inTransitStatusSet.contains(order.getHbStatus()) || lendingStatusSet.contains(order.getHbStatus()))
                .sorted(Comparator.comparing(StageOrder::getId).reversed())
                .collect(Collectors.toList());
        filteredStageOrderList = this.limitStageOrders(filteredStageOrderList, uid, bank);

        // 2. 筛选在途订单
        List<StageOrderListForDeregisterCheckResp.BlockingStageOrder> inTransitStageOrderList = this.filterByHbStatusAndBuildBlockingStageOrderList(filteredStageOrderList, inTransitStatusSet);
        response.getBlockingStageOrders().addAll(inTransitStageOrderList);

        // 3. 筛选在贷订单
        List<StageOrderListForDeregisterCheckResp.BlockingStageOrder> lendingStageOrderList = this.filterByHbStatusAndBuildBlockingStageOrderList(filteredStageOrderList, lendingStatusSet);
        // 3.1. 计算在贷订单的剩余待还金额总和
        List<String> stageOrderNoList = lendingStageOrderList.stream().map(StageOrderListForDeregisterCheckResp.BlockingStageOrder::getStageOrderNo).collect(Collectors.toList());
        if (!stageOrderNoList.isEmpty()) {
            Map<String, Integer> lendingOrderRemainAmountMap = new HashMap<>(stageOrderNoList.size());

            List<RepayPlan> repayPlanList = repayPlanService.listRepayPlanByStageOrderNoList(stageOrderNoList);
            for (RepayPlan repayPlan : repayPlanList) {
                String stageOrderNo = repayPlan.getStageOrderNo();
                Integer remainAmount = this.calculateRepayPlanRemainAmount(repayPlan);
                lendingOrderRemainAmountMap.put(stageOrderNo, lendingOrderRemainAmountMap.getOrDefault(stageOrderNo, 0) + remainAmount);
            }
            for (StageOrderListForDeregisterCheckResp.BlockingStageOrder blockingStageOrder : lendingStageOrderList) {
                blockingStageOrder.setRemainAmount(lendingOrderRemainAmountMap.getOrDefault(blockingStageOrder.getStageOrderNo(), 0));
            }
        }
        response.getBlockingStageOrders().addAll(lendingStageOrderList);

        return response;
    }

    /**
     * 根据还呗订单状态筛选，并构建BlockingStageOrder列表
     *
     * @param stageOrderList 订单列表
     * @param hbStatusSet    筛选条件：订单状态集合
     * @return List<StageOrderListForDeregisterCheckResp.BlockingStageOrder>
     */
    public List<StageOrderListForDeregisterCheckResp.BlockingStageOrder> filterByHbStatusAndBuildBlockingStageOrderList(List<StageOrder> stageOrderList, Set<String> hbStatusSet) {
        List<StageOrderListForDeregisterCheckResp.BlockingStageOrder> result = new ArrayList<>();
        for (StageOrder stageOrder : stageOrderList) {
            String hbStatus = stageOrder.getHbStatus();
            if (hbStatusSet.contains(hbStatus)) {
                StageOrderListForDeregisterCheckResp.BlockingStageOrder blockingStageOrder = new StageOrderListForDeregisterCheckResp.BlockingStageOrder();
                blockingStageOrder.setStageOrderNo(stageOrder.getStageOrderNo());
                blockingStageOrder.setFund(stageOrder.getFund());
                blockingStageOrder.setAssetId(stageOrder.getAssetId());
                blockingStageOrder.setHbStatus(stageOrder.getHbStatus());
                blockingStageOrder.setRemainAmount(null);
                result.add(blockingStageOrder);
            }
        }
        return result;
    }

    /**
     * 计算还款计划剩余待还金额
     *
     * @param repayPlan 还款计划
     * @return 剩余待还金额
     */
    public Integer calculateRepayPlanRemainAmount(RepayPlan repayPlan) {
        if (Objects.equals(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode(), repayPlan.getHbStatus())) {
            // 已结清的期次无需计算待还金额
            return 0;
        }
        return repayPlan.getUnpaidTotalAmount();
    }

    /**
     * 限制返回的订单数量
     *
     * @param blockingStageOrders 阻碍注销的订单列表
     * @param uid                 用户id
     * @param bank                资方code
     * @return 限制后的订单列表
     */
    public List<StageOrder> limitStageOrders(List<StageOrder> blockingStageOrders, String uid, String bank) {
        int maxStageOrderNum = this.getMaxStageOrderNumberForLightAssetUserDeregisterCheck();
        int originSize = blockingStageOrders.size();
        if (originSize <= maxStageOrderNum) {
            return blockingStageOrders;
        }
        log.warn("用户注销检查订单状态，订单数量过多，数量上限为{}，实际数量为{}，uid={}，bank={}", maxStageOrderNum, originSize, uid, bank);
        return blockingStageOrders.subList(0, maxStageOrderNum);
    }

    /**
     * 轻资产用户注销检查，订单数量上限
     * 默认值50
     *
     * @return int 订单数量上限
     */
    public int getMaxStageOrderNumberForLightAssetUserDeregisterCheck() {
        return (Integer) configs.getLightAssetUserDeregisterCheckConfig().getOrDefault("maxStageOrderNum", 50);
    }

    /**
     * 目前只有小贷无担保资金包使用
     *
     * @param entryNotifyDto 入账通知
     * @return 结果
     */
    public CommonResult entryNotify(EntryNotifyDto entryNotifyDto) {
        CommonResult commonResult = new CommonResult();
        commonResult.setStatus(StatusEnum.FAIL);
        try {
            TransLog syncResult = transLogService.findTransLogByBizSerial(entryNotifyDto.getBizSerial(), TransType.SYNC_REPAY.name());
            if (syncResult != null && StatusEnum.SUCCESS.name().equals(syncResult.getResult())) {
                commonResult.setStatus(StatusEnum.SUCCESS);
                commonResult.setRetMsg(StringUtils.isBlank(syncResult.getMessage()) ? "已同步成功" : syncResult.getMessage());
                return commonResult;
            }
            // 这边只需要获取uid即可
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(entryNotifyDto.getUid(), entryNotifyDto.getBank(), null, null);
            if (creditInfo == null) {
                throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, entryNotifyDto.getUid() + "授信不存在");
            }
            Map<String, List<EntryNotifyDto.StagePlanItem>> reqOrderParamMap = new HashMap<>();
            Map<String, List<EntryNotifyDto.StagePlanItem>> orderMap = entryNotifyDto.getStagePlanItemList().stream().collect(Collectors.groupingBy(EntryNotifyDto.StagePlanItem::getStageOrderNo));
            for (Map.Entry<String, List<EntryNotifyDto.StagePlanItem>> entry : orderMap.entrySet()) {
                String stageOrderNo = entry.getKey();
                List<EntryNotifyDto.StagePlanItem> stagePlanItemList = entry.getValue();
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
                if (order == null) {
                    throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, stageOrderNo + "订单不存在");
                }
                if (!configsService.xdLoanUnsecuredAsset(order.getAssetId())) {
                    commonResult.setStatus(StatusEnum.SUCCESS);
                    commonResult.setRetMsg("非小贷无担保订单");
                    return commonResult;
                }
                reqOrderParamMap.put(order.getLoanReceiptNo(), stagePlanItemList);
            }

            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);
            dataJson.put(GwParamKeyConstant.DATA, reqOrderParamMap);
            dataJson.put("entryNotify", entryNotifyDto);
            commonResult = fundGatewayAdaptor.sendMsg(entryNotifyDto.getBank(), TransCodeEnum.REPAY_NOTIFY, dataJson.toJSONString(), CommonResult.class);
            if (commonResult == null) {
                throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, entryNotifyDto.getBizSerial() + "同步还款记录失败");
            }
            if (StatusEnum.SUCCESS == commonResult.getStatus()) {
                transLogService.insertEntryNotify(entryNotifyDto, commonResult);
            }
        } catch (Exception e) {
            log.warn("流水号:{}同步还款记录失败", entryNotifyDto.getBizSerial(), e);
            throw e;
        }
        // 如果本次处理未成功，抛异常处理
        if (StatusEnum.SUCCESS != commonResult.getStatus()) {
            throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, entryNotifyDto.getBizSerial() + " " + commonResult.getRetMsg());
        }
        return commonResult;
    }

    /**
     * 动码验证
     * <p>
     * 流程：查询暂停的业务流 → 还原还款参数 → 填充验证码 → 发起还款申请 → 清除hold单标识
     *
     * @param req 验证码请求参数
     * @return 动码验证结果
     */
    public VerifyCodeResp verifySmsCode(VerifyCodeReq req) {
        // 1.查询暂停态的业务流，获取原始还款参数
        BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(req.getBizSerial(), BizFlowStatus.PAUSED);
        if (Objects.isNull(bfFlowInfo) || StringUtils.isBlank(bfFlowInfo.getRequestParam())) {
            return buildVerifyFailResp("流程参数获取失败");
        }

        // 2.从业务流中还原还款参数，并填充本次验证码
        RepayTransBo repayTransBo = extractRepayTransBo(bfFlowInfo);
        if (repayTransBo == null) {
            return buildVerifyFailResp("验码参数解析失败");
        }
        repayTransBo.getRepayReq().setSmsCode(req.getVCode());

        // 3.携带验证码发起还款申请
        RepayResult repayResult = repayService.repayApply(repayTransBo);
        if (repayResult != null && StatusEnum.FAIL == repayResult.getStatus()) {
            return buildVerifyFailResp("验码失败");
        }

        // 4.验码成功，清除hold单标识
        String holdKey = String.format(CommonConstant.REPAY_VCODE_HOLD_KEY, repayTransBo.getBank(), repayTransBo.getBizSerial());
        redisSerivce.delete(holdKey);

        return VerifyCodeResp.builder()
                .verifyResult(StatusEnum.SUCCESS.name())
                .build();
    }

    /**
     * 从业务流信息中提取还款参数
     *
     * @return RepayTransBo，解析失败返回null
     */
    private RepayTransBo extractRepayTransBo(BfFlowInfo bfFlowInfo) {
        Map<String, String> reqParams = JSON.parseObject(bfFlowInfo.getRequestParam(), Map.class);
        String value = reqParams.get("value");
        if (StringUtils.isBlank(value)) {
            return null;
        }
        return JSON.parseObject(value, RepayTransBo.class);
    }

    private VerifyCodeResp buildVerifyFailResp(String failReason) {
        return VerifyCodeResp.builder()
                .verifyResult(StatusEnum.FAIL.name())
                .failReason(failReason)
                .build();
    }

    /**
     * 还款取消
     *
     * @param req 还款取消请求参数
     * @return 还款取消结果
     */
    public RepayCancelResp cancelRepay(RepayCancelReq req) {
        // 还款取消，清除hold单标识
        String holdKey = String.format(CommonConstant.REPAY_VCODE_HOLD_KEY, req.getBank(), req.getBizSerial());
        redisSerivce.delete(holdKey);
        return RepayCancelResp.builder()
                .cancelResult(StatusEnum.SUCCESS.name())
                .build();
    }
}
