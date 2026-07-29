package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.bankgateway.common.req.CipherRequest;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.lendengine.bo.PayBo;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.constant.FundGuaranteeModel;
import cn.caijiajia.lendengine.common.constant.FundLendModeEnum;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.bizflow.util.LeBizFlowBizContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.loancore.loantrial.LoanCoreTrialBfService;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.DockingNotifyResultMsgResp;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.service.querycard.CardQueryOutput;
import cn.caijiajia.lendengine.service.querycard.ICardQueryHBCardService;
import cn.caijiajia.lendengine.util.CryptoUtils;
import cn.caijiajia.lendengine.util.NumberArithmeticUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.constant.BankGatewayRespKey;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DO_LEND_SUBMIT)
public class BfLendApplyBaseDoLendSubmitModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private CryptoUtils cryptoUtils;

    @Autowired
    private LendengineFunctions functions;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private FundConfigUtilService fundConfigUtilService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private ILendBizCacheOperation lendBizCacheOperation;

    @Autowired
    private ICardQueryHBCardService cardQueryHbCardService;

    @Autowired
    private LoanCoreTrialBfService loanCoreTrialBfService;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private FacadeLendApplyRepository facadeLendApplyRepository;


    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_CALL_SUCCESS, Boolean.TRUE);
        LeBizFlowBizContextUtils.resetTimeContextBeforeDoLend(lendApplyBo.fetchTime());
        sendMonitorMsg(input, lendApplyBo);
        flowTraceProxyUtil.getBean(this.getClass()).lend(input, lendApplyBo, processContext);
        lendApplyBo.updateLendResultReason("放款中");
        facadeLendApplySpecialRepository.updateLendDataForLendingSubmit(input, lendRecordDataBo, lendApplyBo.getLendResultReason());
        return createSuccessProcessResult();
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_BANK_FUND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void lend(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitInput input, LendApplyBo lendApplyBo, ProcessContext<LendApplyCommitContext> processContext) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        Map<String, Object> lendParam = getLendParam(input, lendApplyBo, processContext);
        Map<String, Object> encryptedContext = cryptoUtils.encryptBody(lendParam, lendRecordDataBo.getBank());
        CipherRequest cipherRequest = new CipherRequest();
        cipherRequest.setBizCode(lendRecordDataBo.getBank());
        cipherRequest.setVersion(String.valueOf(encryptedContext.get("version")));
        cipherRequest.setContext(String.valueOf(encryptedContext.get("context")));
        try {
            LELog.info(log, () -> LogPayLoad.of("向docking发送放款请求入参", lendParam));
            if (configs.getBankProxyConf().containsKey(lendRecordDataBo.getBank())) {
                bankGatewayProxyService.lend(cipherRequest);
            } else {
                if (BfLendApplyFlowEntranceEnum.HEAVY_ASSET.equals(input.getBfLendApplyFlowEntranceEnum())) {
                    loanMapService.fundPathFocusLoan(() -> bankGatewayProxyService.lend(cipherRequest), input.getUid(), input.getBizSerial());
                } else {
                    bankGatewayProxyService.lend(cipherRequest);
                }
            }

            updateCacheForResult(input, lendRecordDataBo);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("docking接口调用异常", lendApplyBo.getStageOrderNo()));
        }
    }

    private void updateCacheForResult(LendApplyCommitInput input, LendApplyBo.LendRecordDataBo lendRecordDataBo) {
        Map<String, Object> result = Maps.newHashMap();
        result.put(BankGatewayRespKey.ORDER_STATUS_KEY, TransResultStatus.UNKNOWN);
        result.put("result", TransResultStatus.UNKNOWN);
        result.put("reason", "放款中");

        DockingNotifyResultMsgResp lendAuditResultMsgResp = DockingNotifyResultMsgResp.builder()
                .bizSerial(input.getBizSerial())
                .lendRecordBizSerial(lendRecordDataBo.getBizSerial())
                .receivedMsg(result)
                .resolved(Boolean.FALSE)
                .build();

        lendBizCacheOperation.save(input.getBizSerial(), LendBizCacheEnum.DOCKING_NOTIFY_RESULT, lendRecordDataBo.getBizSerial(), lendAuditResultMsgResp);
    }

    /**
     * {@link LendengineFunctions#getLendParam(cn.caijiajia.lendengine.bo.PayBo)}
     */
    @SuppressWarnings("JavadocReference")
    private Map<String, Object> getLendParam(LendApplyCommitInput input, LendApplyBo lendApplyBo, ProcessContext<LendApplyCommitContext> processContext) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        Optional<CardBo> lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo);
        Optional<CardBo> repayCard = bizFlowBizPojoGetter.repayCard(input, lendApplyBo);
        CustomerInfoRes customerInfoRes = lendBizCacheProxyService.safetyCustomerInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        UserLimitAccount userLimitAccount = lendBizCacheProxyService.safetyUserLimitAccount(input.getBizSerial(), UserAccountGatherReq.builder()
                .uid(input.getUid())
                .accountType(account.getAccountType())
                .userAccType(lendRecordDataBo.getUserAccType())
                .productCd(account.getProductCd())
                .lendSource(input.getLendSource())
                .build(), null);

        Map<String, Object> requestParam = Maps.newHashMap();
        requestParam.put("amount", BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        requestParam.put("stageOrderNo", lendApplyBo.getStageOrderNo());
        if (BizTypeCode.isFLASH_PAY(account.getBizType()) || BizTypeCode.isFLASH_PAY_EMPLOYEE(account.getBizType())) {
            requestParam.put("remark", lendApplyBo.getStageOrderNo());
        }
        requestParam.put("loanFundMode",input.getLoanFundMode());//资金放款模式
        requestParam.put("purpose", "merchPay");
        requestParam.put("totalStage", BizFlowFieldGetter.stage(input, lendApplyBo));
        requestParam.put("uid", input.getUid());
        requestParam.put("creditCardNo", lendCard.map(CardBo::getCardNo).orElse(null));
        requestParam.put("supernetBankNo", lendCard.map(CardBo::getSuperNetBankNo).orElse(null));
        requestParam.put("bizSerial", lendRecordDataBo.getBizSerial());
        requestParam.put("debitCardNo", repayCard.map(CardBo::getCardNo).orElse(null));
        requestParam.put("debitCardReservedPhone", repayCard.map(CardBo::getMobile).orElse(null));
        requestParam.put("limit", functions.getLimitForBosc(account.getPreLimit()));
        requestParam.put("creditTime", userLimitAccount.getCreatedAt());

        requestParam.put("accountNo", customerInfoRes.getCustomerNo());

        requestParam.put("custName", customerInfoRes.getName());
        requestParam.put("idNo", customerInfoRes.getIdentificationNo());
        requestParam.put("lnRate", FeeRateAdaptorUtils.calcFeeRate(lendRecordDataBo.getAnnualFeeRate()));
        requestParam.put("phoneNo", customerInfoRes.getMobile());
        requestParam.put("workAddr", userInfo.getAddress());
        requestParam.put("workName", userInfo.getCompanyName());
        if (StringUtils.isNotBlank(input.getMerchantNo())) {
            requestParam.put("product", input.getMerchantNo());
        }
        requestParam.put("fundLendMode", lendApplyBo.getFundLendMode());
        if (EquitySystemRpcService.isFeePackageProduct(lendApplyBo.fetchEquityInfo().getExposeEquityProductClass())) {
            requestParam.put("hasUsedEquity", lendApplyBo.fetchEquityInfo().isHasUsedEquity());
            requestParam.put("equityOrderNo", lendApplyBo.fetchEquityInfo().getEquityOrderNo());
        }


        if ((account.getBizType() == BizTypeCode.FLASH_PAY || account.getBizType() == BizTypeCode.FLASH_PAY_EMPLOYEE)
                && (BankEnum.AIBANKDCP.name().equals(lendRecordDataBo.getBank()) || BankEnum.FOCUS_LOAN_XD.name().equals(lendRecordDataBo.getBank()))
        ) {
            Optional.ofNullable(lendApplyBo.getExtField().get("bindCardNo")).ifPresent(value -> requestParam.put("creditCardNo", value));
            Optional.ofNullable(lendApplyBo.getExtField().get("job")).ifPresent(value -> requestParam.put("job", value));

            CardQueryOutput hbCards = cardQueryHbCardService.getHBCards(input.getUid());
            // 还享花传入储蓄卡
            if (hbCards != null && CollectionUtils.isNotEmpty(hbCards.getDebitCards())) {
                requestParam.put("debitCardNo", hbCards.getDebitCards().get(0).getCardNo());
            }

            requestParam.put("payMethod", "商城支付");
            requestParam.put("bizType", BizTypeCode.ENJOY_PAY);

        } else {
            requestParam.put("bizType", account.getBizType());
        }

        List<StagePlanBo> stagePlan = trialAndAssembleContextAndGetStagePlan(input, lendApplyBo);
        requestParam.put("planList", stagePlan);

        requestParam.put("assetId", lendRecordDataBo.getAssetId());
        requestParam.put("annualFeeRate", lendRecordDataBo.getActualAnnualFeeRate());

        requestParam.put("comUseType", input.getLendPurpose());
        requestParam.put("bank", lendRecordDataBo.getBank());

        requestParam.put("agrSignTime", MapUtils.getString(lendApplyBo.getExtField(), "agrSignTime"));
        Map<String, Object> extFieldNew = new HashMap<>(lendApplyBo.getExtField());
        extFieldNew.put("lendType", BizFlowFieldGetter.lendType(input));
        extFieldNew.put("productCd", input.getProductCd());

        // 数极主体新增合作主体
        buildGuaranteeEntity(extFieldNew, lendRecordDataBo, lendApplyBo);

        requestParam.put("lendSource", LendSourceService.transferToAlias(input.getLendSource()));
        requestParam.put("loanLifeToken", lendApplyBo.getParentBizSerial());
        requestParam.put("extField", extFieldNew);

        // 重转轻流程： 原重资产失败原因=重转轻标识
        buildH2LFailReason(processContext, requestParam);
        return requestParam;
    }

    /**
     * 构建资金担保模式
     *
     * @param fundLendMode 资金借贷模式
     * @param basicConfig  基金基本配置
     * @return 返回对应的担保模式名称
     */
    private String buildFundGuaranteeMode(String fundLendMode, FundConfigBasicConfig basicConfig) {
        // 检查是否为联线模式联合借贷
        if (!StringUtils.equals(FundLendModeEnum.CUT_LINE_MODE_UNION.name(), fundLendMode)) {
            // 获取合作伙伴基础配置模块
            PartnerBasicConfigModule partnerBasicConfigModule = basicConfig.getPartnerBasicConfigModule();
            // 判断是否开启担保
            if (Boolean.TRUE.equals(partnerBasicConfigModule.getGuarantee())) {
                // 如果开启担保，返回独立担保模式
                return FundGuaranteeModel.INDEPENDENT.name();
            } else {
                // 如果未开启担保，返回无担保模式
                return FundGuaranteeModel.UNSECURED.name();
            }
        } else {
            // 2：上游传的联保，联合担保
            return FundGuaranteeModel.UNION.name();
        }
    }

    /**
     * 根据借贷记录数据构建担保实体信息
     * 本方法从基金配置中提取与借贷记录相关的担保实体信息，并将其添加到地图中
     *
     * @param map              存储担保实体信息的地图
     * @param lendRecordDataBo 借贷记录数据对象，包含银行和资产ID信息
     */
    private void buildGuaranteeEntity(Map<String, Object> map, LendApplyBo.LendRecordDataBo lendRecordDataBo, LendApplyBo lendApplyBo) {
        try {
            // 根据借贷记录中的银行和资产ID获取基本配置信息
            FundConfigBasicConfig basicConfig = fundWorkshopConfigClient.getBasicConfig(lendRecordDataBo.getBank(),
                    lendRecordDataBo.getAssetId());
            // 如果基本配置信息为空，则直接返回
            if (null == basicConfig) {
                return;
            }
            // 获取合作伙伴基本配置模块
            PartnerBasicConfigModule configModule = basicConfig.getPartnerBasicConfigModule();
            // 如果合作伙伴基本配置模块为空，则直接返回
            if (null == configModule) {
                return;
            }
            // 合作实体信息
            map.put("collaborativeEntity", configModule.getCollaborativeEntity());
            lendApplyBo.setCollaborativeEntity(configModule.getCollaborativeEntity());

            // 构建担保模式
            String fundGuaranteeMode = buildFundGuaranteeMode(lendApplyBo.getFundLendMode(), basicConfig);
            // 是否是独立担保
            if (FundGuaranteeModel.INDEPENDENT.name().equals(fundGuaranteeMode)) {
                // 是否是反担保
                if (BooleanUtils.isTrue(configModule.getReverseGuarantee())) {
                    // 反担保实体信息
                    map.put("reverseGuaranteeEntity", configModule.getReverseGuaranteeEntity());
                    lendApplyBo.setReverseGuaranteeEntity(configModule.getReverseGuaranteeEntity());
                }
            }
            // 是否是联合担保
            if (FundGuaranteeModel.UNION.name().equals(fundGuaranteeMode)) {
                if (BooleanUtils.isTrue(configModule.getUnionMasterReverseGuarantee())) {
                    // 联合主反担保实体信息
                    map.put("unionMasterReverseGuaranteeEntity", configModule.getUnionMasterReverseGuaranteeEntity());
                    lendApplyBo.setUnionMasterReverseGuaranteeEntity(configModule.getUnionMasterReverseGuaranteeEntity());
                }
                if (BooleanUtils.isTrue(configModule.getUnionUnionReverseGuarantee())) {
                    // 联合联合反担保实体信息
                    map.put("unionUnionReverseGuaranteeEntity", configModule.getUnionUnionReverseGuaranteeEntity());
                    lendApplyBo.setUnionUnionReverseGuaranteeEntity(configModule.getUnionUnionReverseGuaranteeEntity());
                }
            }
            // 实例化
            facadeLendApplyRepository.updateLendRecord(lendRecordDataBo.getBizSerial(),
                    LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        } catch (Exception e) {
            log.error("放款前构建guaranteeEntity error: bizSerial-{}", lendRecordDataBo.getBizSerial(), e);
        }
    }

    /**
     * 构建从重到轻的失败原因参数
     * 该方法会尝试从流程上下文中获取特定的失败原因事实，并将其添加到请求参数中。
     * 如果获取失败原因时发生异常，将会记录警告日志。
     *
     * @param processContext 流程上下文，包含业务流程中的事实数据。
     * @param requestParam   请求参数映射，用于收集和存储需要被进一步处理或发送的参数。
     */
    private void buildH2LFailReason(ProcessContext<LendApplyCommitContext> processContext, Map<String, Object> requestParam) {
        if (Objects.isNull(processContext)) {
            return;
        }
        Map<String, Object> facts = processContext.getFacts(); // 从流程上下文中获取事实数据
        try {
            // 尝试从事实数据中获取特定的重到轻失败原因，并将其转换为字符串类型后放入请求参数中
            Object obj = facts.get(BizFlowFactEnum.HEAVY_TO_LIGHT_F_REASON.getKey());
            if (obj != null) {
                requestParam.put("HEAVY_TO_LIGHT_HEAVY_F_REASON", String.valueOf(obj));
            }
        } catch (Exception e) {
            // 如果在处理过程中发生异常，则记录警告日志
            log.warn("放款流程-buildH2LFailReason error: facts-{}", JSON.toJSONString(facts));
        }
    }

    /**
     * 具体实现参考原代码：
     * {@linkplain LendengineFunctions#getStagePlan(PayBo)}
     */
    List<StagePlanBo> trialAndAssembleContextAndGetStagePlan(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        if (fundConfigUtilService.isLightAssetBank(lendRecordDataBo.getBank()) || configFunctions.isSpecialLightAsset(lendRecordDataBo.getBank())) {
            LELog.info(log, () -> "轻资产走bankgateway试算: " + lendApplyBo.getStageOrderNo());
            return Lists.newArrayList();
        }

        return flowTraceProxyUtil.getBean(this.getClass()).trialAndAssembleContextAndGetHeavyAssetStagePlanBos(input, lendApplyBo);
    }

    /**
     * getRepayDay  --  getRepaymentDate  --  getRepaymentDate
     * getInterest  -- getFee  -- (NumberArithmeticUtils.safeAdd(trialPlan.getAdjustInterest(), trialPlan.getInterest()));
     * getFee -- getFee  --  (NumberArithmeticUtils.safeAdd(trialPlan.getAdjustInterest(), trialPlan.getInterest()));
     * getWarrantyFee  -- getWarrantyFee  --  (NumberArithmeticUtils.safeAdd(trialPlan.getWarrantyFee(), trialPlan.getAdjustWarrantyFee()));
     * getTotalAmt  -- getTotalAmount  --  (NumberArithmeticUtils.safeAdd(lendPlanTrial.getPrincipal(), lendPlanTrial.getFee(), lendPlanTrial.getWarrantyFee()));
     * getPrincipal  -- getPrincipal  --  (NumberArithmeticUtils.safeAdd(trialPlan.getAdjustPrincipal(), trialPlan.getPrincipal()));
     * getStage  --  getStageNo  --  getStageNo
     * getMonthFeeRate -- getMonthFeeRate -- (NumberArithmeticUtils.safeMultiply(loanTrialResp.getActualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED))
     */

    public List<StagePlanBo> trialAndAssembleContextAndGetHeavyAssetStagePlanBos(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LeLoanTrialResp loanTrialResp = loanCoreTrialBfService.trialBeforeLend(lendApplyBo, input, bizFlowBizPojoGetter.notSpecialCoupon(input, lendApplyBo).orElse(null), LoanServiceMapLeSceneEnum.HEAVY_FUND_TRIAL.getCode());
        BigDecimal monthFeeRate = NumberArithmeticUtils.safeMultiply(loanTrialResp.getActualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED);

        lendApplyBo.getExtField().put("applyTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(lendApplyBo.fetchTime().getApplyTime()));
        lendApplyBo.getExtField().put("discountedFeeRate", monthFeeRate);

        List<TrialStagePlanForTrialResp> trialPlans = loanTrialResp.getTrialStagePlanForTrialRespList();
        return buildStagePlanFromTrialResult(lendApplyBo, trialPlans);
    }

    private List<StagePlanBo> buildStagePlanFromTrialResult(LendApplyBo lendApplyBo, List<TrialStagePlanForTrialResp> trialPlans) {
        List<StagePlanBo> stagePlanBos = Lists.newArrayList();

        for (TrialStagePlanForTrialResp entry : trialPlans) {
            StagePlanBo stagePlanBo = new StagePlanBo();

            stagePlanBo.setOrderNo(lendApplyBo.getStageOrderNo());
            stagePlanBo.setStage(entry.getStageNo());
            stagePlanBo.setTotalStage(trialPlans.size());

            stagePlanBo.setPrincipal(NumberArithmeticUtils.safeAdd(entry.getAdjustPrincipal(), entry.getPrincipal()));
            stagePlanBo.setFee(NumberArithmeticUtils.safeAdd(entry.getAdjustInterest(), entry.getInterest()));
            stagePlanBo.setInterest(stagePlanBo.getFee());
            stagePlanBo.setWarrentyFee(entry.getOriginalWarrantyFee());
            stagePlanBo.setOrigAmcFee(entry.getOriginalAmcFee());
            // 本期还款的金额
            stagePlanBo.setTotalAmount((NumberArithmeticUtils.safeAdd(stagePlanBo.getPrincipal(), stagePlanBo.getFee(), stagePlanBo.getWarrentyFee())));

            stagePlanBo.setRepayDate(entry.getRepaymentDate());
            stagePlanBo.setRepaymentDate(entry.getRepaymentDate());
            stagePlanBo.setCreatedAt(new Date());

            // 双保费
            stagePlanBo.setOrigSchdGuarFeeIn(entry.getOrigSchdGuarFeeIn());
            stagePlanBo.setOrigSchdGuarFeeOut(entry.getOrigSchdGuarFeeOut());

            stagePlanBos.add(stagePlanBo);
        }
        return stagePlanBos;
    }

    public void sendMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        try {
            Map<String, Object> notifyLendMonitor = Maps.newHashMap();
            notifyLendMonitor.put("uid", input.getUid());
            notifyLendMonitor.put("orderNo", lendApplyBo.getStageOrderNo());
            notifyLendMonitor.put("accountType", account.getAccountType());
            notifyLendMonitor.put("annualFeeRate", FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getActualAnnualFeeRate()));
            notifyLendMonitor.put("assetBank", lendRecordDataBo.getBank());
            notifyLendMonitor.put("assetProductId", lendRecordDataBo.getAssetId());
            notifyLendMonitor.put("bizSerial", lendRecordDataBo.getBizSerial());
            notifyLendMonitor.put("bizType", account.getBizType());
            notifyLendMonitor.put("feeRate", FeeRateAdaptorUtils.calcFeeRate(lendRecordDataBo.getAnnualFeeRate()));
            notifyLendMonitor.put("firstBizSerial", input.getBizSerial());
            notifyLendMonitor.put("isFirstLend", BizFlowFieldGetter.firstLend(lendApplyBo));
            notifyLendMonitor.put("lendAmount", BizFlowFieldGetter.lendAmount(input, lendApplyBo));
            notifyLendMonitor.put("lendPurpose", input.getLendPurpose());
            notifyLendMonitor.put("lendSourc", lendApplyBo.getLendSource());
            notifyLendMonitor.put("lendTransId", lendApplyBo.getLendApplyNo());
            notifyLendMonitor.put("lendType", BizFlowFieldGetter.lendType(input));
            notifyLendMonitor.put("limit", account.getPreLimit());
            notifyLendMonitor.put("stage", BizFlowFieldGetter.stage(input, lendApplyBo));
            notifyLendMonitor.put("groupId", null);
            notifyLendMonitor.put("productId", null);
            notifyLendMonitor.put("sendMsg", false);
            notifyLendMonitor.put("lendSource", lendApplyBo.getLendSource());
            //勾选协议时间
            notifyLendMonitor.put("agrSignTime", MapUtils.isNotEmpty(lendApplyBo.getExtField()) ? lendApplyBo.getExtField().get("agrSignTime") : null);

            notifyLendMonitor.put("parentBizSerial", BizFlowFieldGetter.parentBizSerial(input, lendApplyBo));
            notifyLendMonitor.put("createAt", System.currentTimeMillis());
            facadeMonitorProducer.sendLendStepMonitorMsg(MonitorStepEnum.NOTIFY_LEND, notifyLendMonitor);
        } catch (Exception e) {
            log.warn("发送通知放款监控消息异常", e);
        }
    }
}
