package cn.caijiajia.fundcore.service.jointloan;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import cn.caijiajia.esign.common.bo.StaticMappingRuleResp;
import cn.caijiajia.esign.common.bo.TemplateByStaticMappingRuleForm;
import cn.caijiajia.esign.common.enums.EquityModelEnum;
import cn.caijiajia.esign.common.enums.JointModelEnum;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.ClearingSubPlanLendSuccessContext;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.CustomerLimitGroupLevelInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.fundgw.CreditLimitAdjustReq;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.focusloan.FocusLoanXdCreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.clearing.jointloan.ClearingSubRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderExtendInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptRepository;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.standard.esign.FundStandardContractObtainDataService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.bo.subloan.SubLoanOrderBo;
import cn.caijiajia.loanutil.bo.subloan.SubLoanPlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.loanutil.enums.Indicator;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

import static cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum.FUND_JOINT_LOAN;
import static java.util.stream.Collectors.toMap;

/**
 * 联合贷处理类
 *
 * @author 黄士民
 * @date 2025/5/9 18:17
 */
@Slf4j
@Service
public class JointLoanService {

    public static final String XD_BALANCE_EXCEED_RET_CODE = "XD_BALANCE_EXCEED_001";

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private Configs configs;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SubLoanReceiptService subLoanReceiptService;

    @Autowired
    private AccountLimitQueryService accountLimitQueryService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FocusLoanXdCreditLimitService focusLoanXdCreditLimitService;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private ClearingSubRepayPlanService clearingSubRepayPlanService;

    @Autowired
    private SubLoanReceiptRepository subLoanReceiptRepository;

    @Autowired
    private SubRepayPlanService subRepayPlanService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private FundStandardContractObtainDataService fundStandardContractObtainDataService;

    @Autowired
    private StageOrderExtendInfoService stageOrderExtendInfoService;
    @Autowired
    private EsignFeignDelegator esignFeignDelegator;
    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;



    /**
     * 联合贷放款后通知业务流key
     */
    private static final String JOINT_LOAN_LEND_AFTER_FLOW_KEY = "PF-fundaccount-fundcore_joint_fund_lend_notify";
    /**
     * 联合贷放款成功后通知业务流key后缀
     */
    private static final String LOAN_NOTIFY_SUFFIX = "LOAN_NOTIFY";

    /**
     * 联合贷还款后通知业务流key
     */
    private static final String JOINT_LOAN_REPAY_AFTER_FLOW_KEY = "PF-fundaccount-fundcore_joint_fund_income_notify";
    /**
     * 联合贷还款成功后通知业务流key后缀
     */
    private static final String INCOME_NOTIFY_SUFFIX = "INCOME_NOTIFY";
    private static final List<StatusEnum> LOAN_RESULT_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);

    private static final String JOINT_LOAN_STAGE_ORDER = "jointLoanStageOrder";

    private static final String VOUCHER_STEP = "VOUCHER_STEP";

    /**
     * 小贷授信数据不存在，走异步业务流进行授信
     *
     * @param lendForm 放款请求参数，包含银行、业务流水号、用户ID、业务类型等信息
     */
    public CreditInfo leadBankCreditProcess(LendForm lendForm, LendProcessParam lendParam) {
        SubLoanReceiptBo leadBankBo = lendParam.getLeadBankBo();
        // 从放款请求参数中获取主银行信息
        String masterBank = lendForm.getBank();
        // 从放款请求参数中获取业务流水号
        String bizSerial = lendForm.getBizSerial();
        // 从放款请求参数中获取用户ID
        String uid = lendForm.getUid();

        // 小贷授信流程，生成授信协议需要订单信息
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(lendForm.getStageOrderNo());

        // 执行小贷逻辑，切换数据源并调用Supplier获取结果, 用于查询牵头行的授信信息，若授信信息不存在则触发授信业务流
        return executeLeadBankLogic(masterBank, () -> {
            // 使用牵头行bank
            String leadBank = leadBankBo.getSubFund();
            // 查询用户在牵头行的授信信息
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(uid, leadBank, null, leadBankBo.getShareGroup());
            if (creditInfo != null && CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
                return creditInfo;
            }

            // 若授信信息不存在或者授信状态为失败，则触发授信业务流
            // 从配置中获取牵头行对应的授信业务键
            String creditBizKey = configs.getCreaditProcessBsKey().get(leadBank);
            // 生成授信业务流水号
            String creditBizSerial = bizSerial + "_" + leadBank;
            // 构建小贷授信业务流上下文
            LendTransBo xdlendTransBo = buildXdCreditTransBo(leadBank, lendForm, lendParam);
            xdlendTransBo.setDataJson(buildXdCreditDataJson(order));
            // 运行异步业务流进行授信操作, 这边只创建，不运行由job拉起
            Map<String, Object> flowData = Maps.newHashMap();
            // 添加联合贷授信业务流标识
            flowData.put("jointLoan", YesNoEnum.YES.name());
            bizFlowFactory.createBizFlow(creditBizKey, creditBizSerial, flowData, xdlendTransBo);
            // 未授信，返回空
            return null;
        });
    }

    /**
     * 小贷授信扩展字段
     *
     * @param order 订单信息
     * @return
     */
    private JSONObject buildXdCreditDataJson(StageOrder order) {
        JSONObject dataJson = new JSONObject();
        dataJson.put(JOINT_LOAN_STAGE_ORDER, order);
        return dataJson;
    }

    public StageOrder queryJointLoanOrderFromJson(JSONObject dataJson) {
        return dataJson.getObject(JOINT_LOAN_STAGE_ORDER, StageOrder.class);
    }

    /**
     * 小贷授信业务流上下文
     *
     * @param leadBank 牵头行bank
     * @param lendForm 放款请求参数
     * @return 小贷授信业务流上下文
     */
    private LendTransBo buildXdCreditTransBo(String leadBank, LendForm lendForm, LendProcessParam lendParam) {
        // 请求参数及处理过程中获取的参数
        LendForm xdForm = new LendForm();
        BeanUtils.copyProperties(lendForm, xdForm);
        xdForm.setBank(leadBank);
        // 资金包从配置中获取
        xdForm.setAssetId(configs.getFundAssetId().get(leadBank));
        LendProcessParam xdlendParam = new LendProcessParam();
        BeanUtils.copyProperties(lendParam, xdlendParam);
        xdlendParam.setJointLoanCurBank(leadBank);
        return LendTransBo.builder()
                .bank(leadBank)
                .assetId(xdForm.getAssetId())
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(xdForm)
                .lendProcess(xdlendParam)
                .shareGroup(standardGrayChecker.queryShareGroup(xdForm.getBank(), lendForm.getBizType()))
                .build();
    }

    /**
     * 切换数据源查询小贷授信数据
     * 在联合贷放款的时候，需要查询小贷的授信记录
     * 在联合贷还款的时候，需要小贷的授信记录
     *
     * @param masterBank 主bank
     * @param uid        用户uid
     * @param shareGroup 额度类型
     * @return
     */
    public CreditInfo queryXdCreditInfo(String masterBank, String uid, String shareGroup) {
        Supplier<CreditInfo> creditInfoSupplier = () -> creditInfoService.queryCreditInfo(uid, BankEnum.FOCUS_LOAN_XD.name(), null, shareGroup);
        return executeLeadBankLogic(masterBank, creditInfoSupplier);
    }


    /**
     * 校验资金配置中心，联合贷配置是否为空
     * <p>
     * 更新到订单表的扩展字段
     *
     * @param lendForm 放款请求参数
     * @return 返回结果
     */
    public StatusEnum jointLoanConfig(LendForm lendForm, FundConfigBasicConfig lendConfig, LendProcessParam lendProcess) {
        // 1.校验联合贷信息不能为空
        if (!checkJointLoanConfig(lendConfig, lendForm.getBank())) {
            return StatusEnum.FAIL;
        }

        // 如果上下文没有联合贷信息，重新构建
        if (isJointLoan(lendProcess, lendForm)) {
            buildJointLoanParam(lendProcess, lendConfig.getPartnerBasicConfigModule(), lendForm);
        }

        return StatusEnum.SUCCESS;
    }

    /**
     * 获取联合贷基础配置
     *
     * @return 联合贷基础配置信息
     */
    public FundConfigBasicConfig getJointLoanBasicConfig(String bank, String assetId) {
        return configurationService.getBasicConfig(bank, assetId);
    }

    /**
     * 获取联合贷放款配置
     *
     * @return 放款配置信息
     */
    public FundConfigLendConfig getJointLoanLendConfig(String bank, String assetId) {
        return configurationService.getLendConfig(bank, assetId);
    }

    /**
     * 校验联合贷配置中心，联合贷配置是否为空
     *
     * @param lendConfig 合作方基础信息配置
     * @return 结果
     */
    private boolean checkJointLoanConfig(FundConfigBasicConfig lendConfig, String bank) {
        PartnerBasicConfigModule partnerBasicConfigModule = lendConfig.getPartnerBasicConfigModule();
        // 联合贷配置对象不能为空
        boolean objectIsNull = ObjectUtils.anyNull(partnerBasicConfigModule, partnerBasicConfigModule.getLeadBankContributionRatio(),
                partnerBasicConfigModule.getJointBankContributionRatio());
        boolean bankAssetIdIsNull = StringUtils.isAnyBlank(partnerBasicConfigModule.getLeadBank()
                , partnerBasicConfigModule.getLeadAssetId(),
                partnerBasicConfigModule.getJointBank(),
                partnerBasicConfigModule.getJointAssetId());
        if (objectIsNull || bankAssetIdIsNull) {
            log.info("{}联合贷配置属性异常", bank);
            return false;
        }
        return true;
    }

    /**
     * 调用合作方放款试算接口
     *
     * @param lendForm  放款请求参数
     * @param lendParam 放款处理参数
     * @return 试算操作状态，成功返回 SUCCESS，失败返回 FAIL
     */
    public StatusEnum jointLoanLendTrial(LendForm lendForm, LendProcessParam lendParam, JSONObject dataJson) {
        // 创建一个 JSON 对象，用于存储发送给合作方的请求参数
        OrderExtendBo orderExtendBo = queryOrderExtendBo(lendForm.getStageOrderNo());
        JSONObject param = new JSONObject();
        param.put(GwParamKeyConstant.LEND_FORM, lendForm);
        param.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendParam);
        param.put(GwParamKeyConstant.DATA, dataJson);
        param.put("isJointLoan", true);
        // 试算客户利率从这边获取
        param.put("orderExtendBo", orderExtendBo);
        // 调用资金网关适配器，发送放款试算请求，并获取试算结果
        LendTrialResult loanLendTrialResult = fundGatewayAdaptor.sendMsg(lendParam.getLeadBankBo().getSubFund(), TransCodeEnum.LEND_TRIAL, param.toJSONString(), LendTrialResult.class);
        // 检查试算结果是否为空，空则重试
        if (loanLendTrialResult == null) {
            LogMonitorUtil.monitor(LogMonitorEnum.JOINT_LOAN_LEND_TRIAL_ERROR, lendForm.getBizSerial());
            return StatusEnum.PROCESS;
        }
        // 校验试算结果中的金额是否符合要求，若不符合则返回失败状态
        if (!checkLoanTrialAmount(lendForm, loanLendTrialResult)) {
            LogMonitorUtil.monitor(LogMonitorEnum.JOINT_LOAN_LEND_TRIAL_FAILED, lendForm.getBizSerial());
            return StatusEnum.FAIL;
        }

        // 将试算结果中的子借据信息按子资产 ID 进行分组，存储到 Map 中
        Map<String, SubLoanReceiptBo> subLoanReceiptBoMap = loanLendTrialResult.getSubLoanReceiptBoList().stream().collect(toMap(SubLoanReceiptBo::getSubAssetId, Function.identity()));
        // 遍历子借据信息 Map，根据子资产 ID 更新订单扩展信息中的牵头行和联合行金额
        for (Map.Entry<String, SubLoanReceiptBo> receiptBoEntry : subLoanReceiptBoMap.entrySet()) {
            SubLoanReceiptBo subLoanReceiptBo = receiptBoEntry.getValue();
            // 若子资产 ID 与牵头行资产 ID 相等，则更新牵头行应出资金额
            if (lendParam.getLeadBankBo().getSubAssetId().equals(receiptBoEntry.getKey())) {
                lendParam.getLeadBankBo().setSubLoanDueLoanAmount(subLoanReceiptBo.getSubLoanDueLoanAmount());
                continue;
            }

            // 否则，更新联合行应出资金额
            lendParam.getJointBankBo().setSubLoanDueLoanAmount(subLoanReceiptBo.getSubLoanDueLoanAmount());
        }

        // 若所有操作都成功，返回成功状态
        return StatusEnum.SUCCESS;
    }

    /**
     * 联合贷放款试算金额校验
     *
     * @param lendForm            放款请求参数，包含银行、业务流水号、借款金额等信息
     * @param loanLendTrialResult 联合贷放款试算结果，包含试算总金额和子借据信息列表
     * @return 校验结果，true 表示校验通过，false 表示校验不通过
     */
    private boolean checkLoanTrialAmount(LendForm lendForm, LendTrialResult loanLendTrialResult) {
        // 检查子借据信息列表是否为空，以及试算总金额是否为空
        if (CollectionUtil.isEmpty(loanLendTrialResult.getSubLoanReceiptBoList())
                || loanLendTrialResult.getLendTrialTotalPrincipal() == null) {
            // 若存在异常，记录日志并返回 false
            log.info("{}联合贷试算结果异常, 流水号:{}", lendForm.getBank(), lendForm.getBizSerial());
            return false;
        }

        // 检查试算总金额是否等于借款金额
        if (!lendForm.getAmount().equals(loanLendTrialResult.getLendTrialTotalPrincipal())) {
            // 若试算总金额不等于借款金额，记录日志并返回 false
            log.info("{}联合贷试算异常，试算总金额不等于借款金额, 流水号:{}", lendForm.getBank(), lendForm.getBizSerial());
            return false;
        }

        // 计算子借据信息列表中所有子分期金额的总和
        int subLoanAmountSum = loanLendTrialResult.getSubLoanReceiptBoList().stream().mapToInt(SubLoanReceiptBo::getSubLoanDueLoanAmount).sum();

        // 检查子分期总金额是否等于借款金额
        if (!lendForm.getAmount().equals(subLoanAmountSum)) {
            // 若子分期总金额不等于借款金额，记录日志并返回 false
            log.info("{}联合贷试算异常，子分期总金额不等于总金额, 流水号:{}", lendForm.getBank(), lendForm.getBizSerial());
            return false;
        }

        // 若以上校验都通过，返回 true
        return true;
    }

    /**
     * 保存子借据资方的放款结果，在 transLog 表新增记录
     * 若放款失败，将主借据流水状态、订单状态置为失败
     *
     * @param lendTransBo 业务流上下文，包含放款请求表单、放款处理参数等信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void subLoanFundLendResultHandler(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        LendProcessParam lendProcess = lendTransBo.getLendProcess();
        QuotaHandleResult lendResult = lendProcess.getLendResult();
        if (!LOAN_RESULT_STATUS.contains(lendResult.getStatus())) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-联合行放款非终态");
        }

        // 保存子借据放款结果，如果放款结果为失败，则更新订单状态为失败
        if (StatusEnum.FAIL == lendResult.getStatus()) {
            // 调用子借据仓库服务，将订单状态更新为失败
            subLoanReceiptRepository.jointBankUpdateOrderToFail(lendForm, lendTransBo);
            return;
        }
        // 如果放款结果为成功，记录联合行放款申请结果
        if (StatusEnum.SUCCESS == lendResult.getStatus()) {
            // 调用子借据仓库服务，将订单状态更新为成功
            subLoanReceiptRepository.insertJointBankLendTransLog(lendForm, lendTransBo.getLendProcess());
        }


    }

    /**
     * 获取订单表扩展字段
     *
     * @param stageOrderNo 订单号
     * @return 扩展字段信息
     */
    private OrderExtendBo queryOrderExtendBo(String stageOrderNo) {
        try {
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
            return JSONObject.parseObject(stageOrder.getExtend(), OrderExtendBo.class);
        } catch (Exception e) {
            log.warn("获取订单{}扩展字段异常", stageOrderNo, e);
        }
        return null;
    }

    /**
     * 处理联合贷牵头行放款结果
     *
     * @param lendTransBo 业务流上下文对象，包含放款请求表单、放款处理参数等信息
     */
    public void subLoanXdLendResultHandler(LendTransBo lendTransBo) {
        // 从业务流上下文对象中获取放款请求表单
        LendForm lendForm = lendTransBo.getLendForm();
        // 从业务流上下文对象中获取放款处理参数
        LendProcessParam lendProcess = lendTransBo.getLendProcess();
        // 从放款处理参数中获取放款结果
        QuotaHandleResult lendResult = lendProcess.getLendResult();


        // 检查放款结果状态是否为终态（成功或失败），若不是则抛出异常
        if (!LOAN_RESULT_STATUS.contains(lendResult.getStatus())) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, ErrorResponse.NOT_SUPPORTED_MSG + "-放款非终态");
        }

        // 保存子借据放款结果，如果放款结果为失败，则更新订单状态为失败
        if (StatusEnum.FAIL == lendResult.getStatus()) {
            // 调用子借据仓库服务，将订单状态更新为失败
            subLoanReceiptRepository.updateOrderToFail(lendForm, lendTransBo);
            return;
        }
        // 如果放款结果为成功，则更新订单状态为成功
        if (StatusEnum.SUCCESS == lendResult.getStatus()) {
            //保存lpr及资金成本费率（年）
            saveStageOrderExtendInfo(lendTransBo, lendResult, new HashMap(8));

            // 调用子借据仓库服务，将订单状态更新为成功
            subLoanReceiptRepository.updateOrderToSuc(lendForm, lendTransBo);
        }
    }

    /**
     * 获取贷中FBP订单结果，获取放款申请编号
     *
     * @param masterBank   主bank
     * @param stageOrderNo 订单号
     * @return 订单信息
     */
    public StageOrder queryFbpOrder(String masterBank, String stageOrderNo) {
        Supplier<StageOrder> supplier = () -> stageOrderService.getStageOrderByOrderAndFund(stageOrderNo, "FOCUS_PETTY_LOAN");
        return executeLeadBankLogic(masterBank, supplier);
    }

    /**
     * 执行小贷逻辑，切换数据源
     *
     * @param masterBank 主bank
     * @param supplier   业务逻辑
     * @param <T>
     * @return 返回结果
     */
    private <T> T executeLeadBankLogic(String masterBank, Supplier<T> supplier) {
        T info = null;
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FOCUS_LOAN_XD.name());
            info = supplier.get();
        } finally {
            // 清除数据源
            DbKeyThreadlocalStore.clearBankThreadLocal();

            // 设置回主bank数据源
            DbKeyThreadlocalStore.setBankThreadLocal(masterBank);
        }

        return info;
    }

    /**
     * 联合贷还款计划处理，事物控制
     * 1.调用小贷获取三套账务还款计划
     * 2.校验金额、期次是否和借款发起的金额、期次一致
     * 3.处理stage_plan、repay_plan、repay_plan_snapshot、sub_repay_plan、sub_repay_plan_snapshot
     *
     * @param lendTransBo 业务流上下文对象，包含还款请求表单、还款处理参数等信息
     * @return 状态枚举
     */
    @Transactional(rollbackFor = Exception.class)
    public StatusEnum jointLoanRepayPlanHandler(LendTransBo lendTransBo) {
        String creditNo = Optional.ofNullable(lendTransBo.getDataJson().getJSONObject("focusCreditInfo"))
                .orElse(new JSONObject()).getString("creditNo");
        LendProcessParam lendProcess = lendTransBo.getLendProcess();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());
        RepayPlanStoreResult jointLoanRepayPlanResult = queryJointLoanRepayPlan(lendProcess.getJointLoanCurBank(),
                creditNo, lendProcess.getLoanNo(), lendProcess.getApplyNo(), order);
        StatusEnum checkPlanResult = checkJointLoanRepayPlan(lendTransBo, jointLoanRepayPlanResult);
        if (!StatusEnum.SUCCESS.equals(checkPlanResult)) {
            LogMonitorUtil.monitor(LogMonitorEnum.JOINT_LOAN_REPAY_PLAN_ERROR, lendTransBo.getBizSerial());
            return checkPlanResult;
        }
        stageOrderService.insertLoanNoToOrder(lendTransBo.getLendForm().getBank(), lendTransBo.getLendForm().getStageOrderNo(), lendTransBo.getLendProcess().getLendResult().getLoanNo());
        // 处理stagePlan
        insertStagePlanAndRepayPlan(lendTransBo, jointLoanRepayPlanResult);
        insertSubRepayPlan(lendTransBo, jointLoanRepayPlanResult);
        // 放款查询接口未返回联合贷子借据信息，则从还款计划查询接口中获取
        QuotaHandleResult lendResult = lendProcess.getLendResult();
        if (CollectionUtils.isEmpty(lendResult.getSubLoanReceiptBoList())) {
            lendResult.setSubLoanReceiptBoList(jointLoanRepayPlanResult.getSubLoanReceiptBoList());
        }

        return StatusEnum.SUCCESS;
    }

    /**
     * 处理子分期计划表
     *
     * @param lendTransBo
     * @param jointLoanRepayPlanResult
     */
    private void insertSubRepayPlan(LendTransBo lendTransBo, RepayPlanStoreResult jointLoanRepayPlanResult) {
        ClearingSubPlanLendSuccessContext lendSuccessContext = ClearingSubPlanLendSuccessContext
                .builder()
                .stageOrderNo(lendTransBo.getLendForm().getStageOrderNo())
                .bizSerial(lendTransBo.getLendForm().getBizSerial())
                .subLoanReceiptBoList(jointLoanRepayPlanResult.getSubLoanReceiptBoList())
                .loanLifeToken(lendTransBo.getLendForm().getLoanLifeToken())
                .sceneEnum(ClearingChangeSceneEnum.LEND)
                .lendResult(lendTransBo.getLendProcess().getLendResult())
                .build();
        clearingSubRepayPlanService.clearingSubPlanLendSuccess(lendSuccessContext);

    }

    /**
     * 联合贷落stagePlan表
     *
     * @param lendTransBo
     * @param jointLoanRepayPlanResult
     */
    private void insertStagePlanAndRepayPlan(LendTransBo lendTransBo, RepayPlanStoreResult jointLoanRepayPlanResult) {
        stagePlanService.batchInsertPlan(jointLoanRepayPlanResult.getPlans(), lendTransBo.getLendForm());
    }

    /**
     * 针对联合贷的分期计划，做校验
     * 1.总分期金额、总期次、是否和借款发起的金额、期次一致
     * 2.是否需要校验出资比例是否等于子借据总金和
     *
     * @param lendTransBo              业务流上下文
     * @param jointLoanRepayPlanResult 联合贷还款计划
     * @return 校验结果
     */
    private StatusEnum checkJointLoanRepayPlan(LendTransBo lendTransBo, RepayPlanStoreResult jointLoanRepayPlanResult) {
        if (jointLoanRepayPlanResult == null || CollectionUtils.isEmpty(jointLoanRepayPlanResult.getPlans())
                || CollectionUtils.isEmpty(jointLoanRepayPlanResult.getSubLoanReceiptBoList())) {
            log.warn("联合贷还款计划为空,{}", lendTransBo.getLendForm().getStageOrderNo());
            return StatusEnum.FAIL;
        }

        List<RepayPlanStoreResult.RepayPlan> masterPlans = jointLoanRepayPlanResult.getPlans();
        List<SubLoanReceiptBo> subLoanReceiptBoList = jointLoanRepayPlanResult.getSubLoanReceiptBoList();
        // 借据主本金
        int masterPrincipal = masterPlans.stream().filter(s -> s.getPrincipal() != null).mapToInt(RepayPlanStoreResult.RepayPlan::getPrincipal).sum();
        // 比对分期数量、总本金
        if (masterPlans.size() != lendTransBo.getLendForm().getTotalStage() || masterPrincipal != lendTransBo.getLendForm().getAmount()) {
            log.warn("还款计划总分期或总本金不一致,{}", lendTransBo.getLendForm().getStageOrderNo());
            return StatusEnum.FAIL;
        }

        // 比较子分期本金和与主本金是否一致
        int subTotalPrincipal = subLoanReceiptBoList.stream().filter(s -> s.getSubLoanActualLoanAmount() != null).mapToInt(SubLoanReceiptBo::getSubLoanActualLoanAmount).sum();
        if (masterPrincipal != subTotalPrincipal) {
            log.warn("子分期总本金与主本金不一致,{}", lendTransBo.getLendForm().getStageOrderNo());
            return StatusEnum.FAIL;
        }


        return StatusEnum.SUCCESS;
    }

    /**
     * 获取联合贷还款计划
     *
     * @param jointLoanCurBank 当前联合贷银行
     * @param leadBankCreditNo 主贷授信协议号
     * @param loanNo           联合贷借款协议号
     * @param applyNo          联合贷借款申请号
     * @return
     */
    public RepayPlanStoreResult queryJointLoanRepayPlan(String jointLoanCurBank, String leadBankCreditNo, String loanNo, String applyNo,StageOrder order) {
        JSONObject reqJson = new JSONObject();
        reqJson.put(GwParamKeyConstant.CREDIT_NO, leadBankCreditNo);
        reqJson.put(GwParamKeyConstant.LOAN_NO, loanNo);
        reqJson.put(GwParamKeyConstant.APPLY_NO, applyNo);
        reqJson.put(GwParamKeyConstant.STAGE_ORDER, order);
        return fundGatewayAdaptor.sendMsg(jointLoanCurBank,
                TransCodeEnum.REPAY_PLAN_QUERY, reqJson.toJSONString(), RepayPlanStoreResult.class);
    }

    /**
     * 构建放款失败结果
     *
     * @param lendForm 放款参数
     * @return 放款失败结果
     */
    public QuotaHandleResult buildLendFailureResult(LendForm lendForm, String failReason) {
        // 授信失败则处理放款结果为失败
        return QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .orderNo(lendForm.getStageOrderNo())
                .retMsg(failReason)
                .build();
    }

    /**
     * 校验小贷额度是否足，不足需要去调额
     *
     * @param lendForm   放款参数
     * @param creditInfo 授信数据
     * @return 结果
     */
    public StatusEnum checkAvailableLimit(LendForm lendForm, CreditInfo creditInfo, LendProcessParam lendProcessParam) {
        return executeLeadBankLogic(lendForm.getBank(), () -> adjustLeadBankLimit(lendForm, creditInfo, lendProcessParam));
    }

    /**
     * 牵头行贷中调额
     *
     * @param lendForm   放款参数，包含借款金额等信息
     * @param creditInfo 授信数据，包含用户的授信相关信息
     * @return 调额操作的结果状态，成功返回 SUCCESS，失败返回 FAIL
     */
    private StatusEnum adjustLeadBankLimit(LendForm lendForm, CreditInfo creditInfo, LendProcessParam lendProcessParam) {
        // 从放款参数中获取借款金额
        Integer amount = lendProcessParam.getLeadBankBo().getSubLoanDueLoanAmount();
        // 调用账户额度查询服务，获取用户账户信息
        AccountInfoResp accountInfo = accountLimitQueryService.getAccountInfo(creditInfo);

        // 调用小贷额度服务，查询用户的额度组级别信息
        CustomerLimitGroupLevelInfo customerLimitGroupLevelInfo = focusLoanXdCreditLimitService.queryCustomerLimitGroupLevelInfo(lendForm.getUid(), lendForm.getBizType());

        // 若账户信息或额度组级别信息为空，说明无法进行调额操作，返回失败状态
        if (accountInfo == null || customerLimitGroupLevelInfo == null) {
            return StatusEnum.FAIL;
        }

        // === REQ-34370: 联合贷牵头行在贷余额超限校验（灰度开关控制） ===
        QuotaHandleResult balanceExceedResult = focusLoanXdCreditLimitService.checkXdLendBalanceExceed(
            lendProcessParam.getLeadBankBo().getSubFund(), lendForm.getUid(), lendForm.getAssetId(), accountInfo, amount);
        if (balanceExceedResult != null) {
            lendProcessParam.setLendResult(balanceExceedResult);
            return StatusEnum.FAIL;
        }
        // === END REQ-34370 ===

        // 若借款金额小于等于小贷可用额度，说明额度足够，无需调额，直接返回成功状态
        if (amount <= accountInfo.getAvailAmount()) {
            return StatusEnum.SUCCESS;
        }

        // 构建调额请求参数
        CreditLimitAdjustReq creditLimitAdjustReq = buildAdjustReq(customerLimitGroupLevelInfo, creditInfo);
        // 调用资金网关适配器，发送调额请求，并获取调额结果
        CreditCommonResult creditCommonResult = fundGatewayAdaptor.sendMsg(BankEnum.FOCUS_LOAN_XD.name(), TransCodeEnum.CREDIT_LIMIT_ADJUST, JSONObject.toJSONString(creditLimitAdjustReq), CreditCommonResult.class);

        // 若调额结果不为空，且调额成功，同时调额后的可用额度大于等于借款金额，则返回成功状态
        if (creditCommonResult != null && StatusEnum.SUCCESS.equals(creditCommonResult.getStatus())
                && creditCommonResult.getCreditAvailableLimit() >= amount) {
            return StatusEnum.SUCCESS;
        }
        // 若上述条件不满足，说明调额失败，返回失败状态
        return StatusEnum.FAIL;
    }

    /**
     * 构建调额请求参数
     *
     * @param customerLimitGroupLevelInfos
     * @param creditInfo
     * @return
     */
    private CreditLimitAdjustReq buildAdjustReq(CustomerLimitGroupLevelInfo customerLimitGroupLevelInfos, CreditInfo creditInfo) {
        JSONObject dataJson = new JSONObject();
        dataJson.put("customerLimitGroupLevel", customerLimitGroupLevelInfos);
        // 调用风险调额接口
        // 流水号生成
        String seqNo = sequenceUtil.getSeqNo(creditInfo.getChannel(), BizSupportEnum.PROMOTE_LIMIT);
        return CreditLimitAdjustReq.builder()
                .adjustCreditLimit(customerLimitGroupLevelInfos.getLimit())
                .creditInfo(creditInfo)
                .dataJson(dataJson)
                .applyNo(seqNo)
                .build();
    }

    /**
     * 判断是否为联合贷
     *
     * @param partnerBasicConfigModule 基础信息配置
     * @return true/false
     */
    public boolean isJointLoan(PartnerBasicConfigModule partnerBasicConfigModule) {
        Boolean isJointLoan = Optional.ofNullable(partnerBasicConfigModule).map(PartnerBasicConfigModule::getJointLoan).orElse(false);
        return BooleanUtils.isTrue(isJointLoan);
    }

    /**
     * 保存联合贷信息到stage_order.extend
     *
     * @param partnerBasicConfigModule 联合贷配置，肯定不会为空
     * @param orderExtendBo            订单扩展信息BO
     */
    public void buildJointLoanConfig(PartnerBasicConfigModule partnerBasicConfigModule,
                                     OrderExtendBo orderExtendBo, FundConfigLendConfig lendConfig) {
        // 联合贷标志
        orderExtendBo.setJointLoan(partnerBasicConfigModule.getJointLoan());
        // 牵头行
        orderExtendBo.setLeadBank(partnerBasicConfigModule.getLeadBank());
        // 牵头行出资比例
        orderExtendBo.setLeadBankContributionRatio(partnerBasicConfigModule.getLeadBankContributionRatio());
        // 牵头行资金成本
        orderExtendBo.setLeadBankInterestRate(lendConfig.getFundBasicConfigModule().getLeadBankRate());
        // 牵头行资产id
        orderExtendBo.setLeadAssetId(partnerBasicConfigModule.getLeadAssetId());
        // 联合行
        orderExtendBo.setJointBank(partnerBasicConfigModule.getJointBank());
        // 联合行出资比例
        orderExtendBo.setJointBankContributionRatio(partnerBasicConfigModule.getJointBankContributionRatio());
        // 联合行资金成本
        orderExtendBo.setJointBankInterestRate(lendConfig.getFundBasicConfigModule().getRate());
        // 联合行资产id
        orderExtendBo.setJointAssetId(partnerBasicConfigModule.getJointAssetId());
    }

    /**
     * 构建联合贷参数
     *
     * @param lendProcess              放款上下文参数
     * @param partnerBasicConfigModule 联合贷配置
     * @param lendForm                 放款参数
     */
    public void buildJointLoanParam(LendProcessParam lendProcess, PartnerBasicConfigModule partnerBasicConfigModule, LendForm lendForm) {
        lendProcess.setJointLoan(true);
        // 设置联合行信息
        SubLoanReceiptBo jointBankBo = new SubLoanReceiptBo();
        // 联合行bank
        jointBankBo.setSubFund(partnerBasicConfigModule.getJointBank());
        // 联合行虚拟资金包
        jointBankBo.setSubAssetId(partnerBasicConfigModule.getJointAssetId());
        // 联合行出资比例
        jointBankBo.setLoanRatio(partnerBasicConfigModule.getJointBankContributionRatio());
        lendProcess.setJointBankBo(jointBankBo);

        // 设置牵头行信息，一般都是小贷 FOCUS_LOAN_XD
        SubLoanReceiptBo leadBankBo = new SubLoanReceiptBo();
        // 牵头行bank
        leadBankBo.setSubFund(partnerBasicConfigModule.getLeadBank());
        // 牵头行虚拟资金包
        leadBankBo.setSubAssetId(partnerBasicConfigModule.getLeadAssetId());
        // 牵头行出资比例
        leadBankBo.setLoanRatio(partnerBasicConfigModule.getLeadBankContributionRatio());
        // 牵头行的额度共享组配置
        leadBankBo.setShareGroup(standardGrayChecker.queryShareGroup(partnerBasicConfigModule.getLeadBank(), lendForm.getBizType()));
        lendProcess.setLeadBankBo(leadBankBo);
    }

    /**
     * 联合贷授信放款还款，走不通的网关，需要判断是否联合贷，上下文的标志可能为空，去数据库兜底
     *
     * @param lendProcessParam
     * @param lendForm
     * @return
     */
    public boolean isJointLoan(LendProcessParam lendProcessParam, LendForm lendForm) {
        Boolean isJointLoan = Optional.ofNullable(lendProcessParam).map(LendProcessParam::getJointLoan).orElse(null);
        if (isJointLoan == null && StringUtils.isNotBlank(lendForm.getStageOrderNo())) {
            OrderExtendBo orderExtendBo = queryOrderExtendBo(lendForm.getStageOrderNo());
            isJointLoan = Optional.ofNullable(orderExtendBo).map(OrderExtendBo::getJointLoan).orElse(false);
            lendProcessParam.setJointLoan(isJointLoan);
        }

        return BooleanUtils.isTrue(isJointLoan);
    }

    /**
     * 联合贷还款，走不同的网关，需要判断是否联合贷，上下文的标志可能为空，去数据库兜底
     *
     * @param repayTransBo
     * @return
     */
    public boolean repaySceneIsJointLoan(RepayTransBo repayTransBo) {
        Boolean isJointLoan = Optional.ofNullable(repayTransBo).map(RepayTransBo::getJointLoan).orElse(null);
        if (isJointLoan == null) {
            OrderExtendBo orderExtendBo = queryOrderExtendBo(repayTransBo.getRepayReq().getOrderNo());
            isJointLoan = Optional.ofNullable(orderExtendBo).map(OrderExtendBo::getJointLoan).orElse(false);
            repayTransBo.setJointLoan(isJointLoan);
        }

        return BooleanUtils.isTrue(isJointLoan);
    }

    /**
     * 拿订单表的扩展字段判断是否联合贷
     *
     * @param orderExtendBo
     * @return
     */
    public boolean isJointLoan(OrderExtendBo orderExtendBo) {
        return orderExtendBo != null && BooleanUtils.isTrue(orderExtendBo.getJointLoan());
    }

    /**
     * 拿订单表的扩展字段判断是否联合贷
     *
     * @param orderExtendBo
     * @return
     */
    public boolean isJointLoan(String orderNo, OrderExtendBo orderExtendBo) {
        if (orderExtendBo == null) {
            orderExtendBo = queryOrderExtendBo(orderNo);
        }
        return orderExtendBo != null && BooleanUtils.isTrue(orderExtendBo.getJointLoan());
    }

    /**
     * 根据订单信息构建子借款订单信息列表
     *
     * @param stageOrder 阶段订单信息
     * @return 子借款订单信息列表
     */
    public List<SubLoanOrderBo> buildSubLoanOrderBoList(StageOrder stageOrder) {
        // 初始化子借款订单信息列表
        List<SubLoanOrderBo> subLoanOrderBoList = new ArrayList<>();
        // 根据订单ID查询子借据信息列表
        List<SubLoanReceipt> subLoanReceipts = subLoanReceiptService.querySubLoanReceiptByOrderId(stageOrder.getId());
        // 若子借据信息列表不为空，则进行处理
        if (CollectionUtils.isNotEmpty(subLoanReceipts)) {
            // 遍历子借据信息列表
            for (SubLoanReceipt subLoanReceipt : subLoanReceipts) {
                // 初始化子借款订单信息对象
                SubLoanOrderBo subLoanOrderBo = new SubLoanOrderBo();
                // 设置子订单号
                subLoanOrderBo.setSubStageOrderNo(subLoanReceipt.getSubStageOrderNo());
                // 根据是否为牵头行设置标志
                subLoanOrderBo.setLeadBank(BooleanUtils.isTrue(subLoanReceipt.getIsLeadBank()) ? Indicator.Y : Indicator.N);
                // 设置子资方信息
                subLoanOrderBo.setSubFund(subLoanReceipt.getSubFund());
                // 设置子资产ID
                subLoanOrderBo.setSubAssetId(subLoanReceipt.getSubAssetId());
                // 设置子借据编号
                subLoanOrderBo.setSubLoanReceiptNo(subLoanReceipt.getSubLoanReceiptNo());
                // 设置子实际放款金额
                subLoanOrderBo.setSubLoanActualLoanAmount(subLoanReceipt.getSubFundLoanAmount());
                // 设置子资方利率
                subLoanOrderBo.setSubFundInterestRate(subLoanReceipt.getSubFundInterestRate());
                // 设置出资比例
                subLoanOrderBo.setLoanRatio(subLoanReceipt.getLoanRatio());
                // 构建子分期计划信息列表
                subLoanOrderBo.setSubLoanPlanBoList(buildSubLoanPlanBoList(subLoanReceipt));
                // 将子借款订单信息对象添加到列表中
                subLoanOrderBoList.add(subLoanOrderBo);
            }
        }

        return subLoanOrderBoList;
    }

    /**
     * 根据子借据信息构建子分期计划信息列表
     *
     * @param subLoanReceipt 子借据信息
     * @return 子分期计划信息列表
     */
    private List<SubLoanPlanBo> buildSubLoanPlanBoList(SubLoanReceipt subLoanReceipt) {
        // 初始化子分期计划信息列表
        List<SubLoanPlanBo> subLoanPlanBoList = new ArrayList<>();
        // 根据子借据编号和子资方查询子还款计划项信息列表
        List<SubRepayPlanItemBo> subRepayPlanItemBos = subRepayPlanService.querySubRepayPlanBySubLoanNoAndSubFund(subLoanReceipt.getSubLoanReceiptNo(), subLoanReceipt.getSubFund());
        // 若子还款计划项信息列表不为空，则进行处理
        if (CollectionUtils.isNotEmpty(subRepayPlanItemBos)) {
            // 遍历子还款计划项信息列表
            for (SubRepayPlanItemBo subRepayPlanItemBo : subRepayPlanItemBos) {
                // 初始化子分期计划信息对象
                SubLoanPlanBo subLoanPlanBo = new SubLoanPlanBo();
                // 设置分期期数
                subLoanPlanBo.setStageNo(subRepayPlanItemBo.getStageNo());
                // 设置子订单分期号
                subLoanPlanBo.setSubStagePlanNo(subRepayPlanItemBo.getSubStagePlanNo());
                // 设置总分期数
                subLoanPlanBo.setTotalStage(subRepayPlanItemBo.getTotalStage());
                // 设置应还款日期
                subLoanPlanBo.setRepayDate(subRepayPlanItemBo.getAgreedRepayDate());
                // 设置荷包还款状态
                subLoanPlanBo.setHbStatus(ClearingRepayPlanStatusEnum.valueOfByCode(subRepayPlanItemBo.getHbStatus()).getPlanStatusEnum().name());
                // 设置还呗实际还款时间
                subLoanPlanBo.setHbRepaidTime(subRepayPlanItemBo.getHbRepaidTime());
                // 设置资方还款状态
                subLoanPlanBo.setFundStatus(ClearingRepayPlanStatusEnum.valueOfByCode(subRepayPlanItemBo.getFundStatus()).getPlanStatusEnum().name());
                // 设置资方实际还款时间
                subLoanPlanBo.setFundRepaidTime(subRepayPlanItemBo.getFundRepaidTime());

                // 设置本金
                subLoanPlanBo.setPrincipal(subRepayPlanItemBo.getOrigDuePrincipal());
                // 设置利息
                subLoanPlanBo.setInterest(subRepayPlanItemBo.getOrigDueInterest());
                // 设置费用
                subLoanPlanBo.setCharge(subRepayPlanItemBo.getOrigDueCharge());
                // 设置罚息
                subLoanPlanBo.setPenalty(subRepayPlanItemBo.getDuePenalty());
                // 设置逾期违约金
                subLoanPlanBo.setBreachOverdue(subRepayPlanItemBo.getDueBreachOverdue());
                // 设置提前结清违约金
                subLoanPlanBo.setBreachEarlySettle(subRepayPlanItemBo.getDueBreachEarlySettle());
                // 设置手续费
                subLoanPlanBo.setFee(subRepayPlanItemBo.getDueFee());
                // 设置减免金额
                subLoanPlanBo.setReduAmount(subRepayPlanItemBo.getDueReduAmount());

                // 计算总金额
                int totalAmount = IntegerMathUtil.add(subRepayPlanItemBo.getOrigDuePrincipal(), subRepayPlanItemBo.getOrigDueInterest(),
                        subRepayPlanItemBo.getOrigDueCharge(), subRepayPlanItemBo.getDuePenalty(),
                        subRepayPlanItemBo.getDueBreachOverdue(), subRepayPlanItemBo.getDueBreachEarlySettle(),
                        subRepayPlanItemBo.getDueFee(), subRepayPlanItemBo.getDueReduAmount());
                // 设置总金额
                subLoanPlanBo.setTotalAmount(totalAmount);
                // 将子分期计划信息对象添加到列表中
                subLoanPlanBoList.add(subLoanPlanBo);
            }
        }
        return subLoanPlanBoList;
    }

    /**
     * 执行协议通知操作，创建异步文件业务流
     *
     * @param stageOrder 阶段订单信息
     * @param bizSupport 业务支持类型
     * @param fileScene 文件场景 cert-凭证回灌(放款、代偿、结清) contract-合同回灌
     * @param certType 证书类型
     */
    public void executeContractNotify(StageOrder stageOrder, BizSupportEnum bizSupport, String fileScene, String certType) {
        // 构建协议放款业务流上下文对象
        LendTransBo lendTransBo = buildContractLendTransBo(stageOrder, bizSupport);
        // 将业务流上下文对象转换为事实映射
        Map<String, Object> facts = convertFactMap(lendTransBo);
        // 设置文件场景为协议同步
        facts.put("fileScene", fileScene);
        // 设置凭证类型
        lendTransBo.setCertTypeEnum(CertTypeEnum.getByName(certType));
        // 获取业务流水号
        String bizSerial = lendTransBo.getBizSerial();
        // 创建异步文件业务流 PF-fundaccount-fundcore_xd_asyn_file
        String bizKey = configs.getBankProperties().get("focus_loan_xd_contract_sync").get("biz_key").toString();
        bizFlowFactory.createBizFlow(bizKey, bizSerial, facts, lendTransBo);
    }

    /**
     * 构建协议放款业务流上下文对象
     *
     * @param stageOrder 阶段订单信息
     * @param bizSupport 业务支持类型
     * @return 协议放款业务流上下文对象
     */
    private LendTransBo buildContractLendTransBo(StageOrder stageOrder, BizSupportEnum bizSupport) {
        // 从订单响应信息中解析放款处理参数
        LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
        // 初始化放款请求表单对象
        LendForm lendForm = new LendForm();
        // 设置银行信息
        lendForm.setBank(stageOrder.getFund());
        // 设置阶段订单号
        lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
        // 设置资产ID
        lendForm.setAssetId(stageOrder.getAssetId());
        // 设置用户ID
        lendForm.setUid(stageOrder.getUid());
        // 生成唯一业务流水号
        lendForm.setBizSerial(stageOrder.getBizSerial() + "_" + System.currentTimeMillis());
        // 权益订单标志
        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
        lendForm.setHasUsedEquity(orderExtendBo != null && orderExtendBo.isHasUsedEquity());

        // 构建协议放款业务流上下文对象
        return LendTransBo.builder()
                .lendForm(lendForm)
                .lendProcess(lendProcessParam)
                .bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId())
                .dataJson(new JSONObject())
                .bizSupport(bizSupport)
                .build();
    }

    /**
     * 将业务流上下文对象转换为事实映射
     *
     * @param lendTransBo 业务流上下文对象
     * @return 事实映射
     */
    private Map<String, Object> convertFactMap(LendTransBo lendTransBo) {
        // 初始化事实映射
        Map<String, Object> factsMap = new HashMap<>();
        // 设置银行信息
        factsMap.put("bank", lendTransBo.getBank());
        // 设置资产ID
        factsMap.put("assetId", lendTransBo.getLendForm().getAssetId());
        // 设置用户ID，若放款请求表单为空则为null
        factsMap.put("uid", Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getUid).orElse(null));
        return factsMap;
    }


    /**
     * 查询子借据信息
     *
     * @param stageOrderNo 订单号
     * @param bank         银行
     * @return
     */
    public List<SubLoanReceipt> querySubLoanReceipt(String stageOrderNo, String bank) {
        List<SubLoanReceipt> subLoanReceiptList = subLoanReceiptService.querySubLoanReceiptByOrderNoAndBank(stageOrderNo, bank);
        if (CollectionUtils.isEmpty(subLoanReceiptList)) {
            throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "联合贷子借据信息为空");
        }
        return subLoanReceiptList;
    }

     /**
     * 创建联合贷款放款后个性化流程
     *
     * @param processContext processContext
     */
    public void createJointLoanLendAfterNotifyFlow(ProcessContext<LendTransBo> processContext) {
        LendTransBo lendTransBo = processContext.getRequestParam();
        String bizSerial = String.join(CommonConstant.KEY_JOIN, lendTransBo.getBizSerial(), LOAN_NOTIFY_SUFFIX);
        // 创建异步业务流去通知资方
        bizFlowFactory.createBizFlow(JOINT_LOAN_LEND_AFTER_FLOW_KEY, bizSerial,
                processContext.getFacts(), lendTransBo);
    }


    /**
     * 创建联合贷款还款后个性化流程
     *
     * @param processContext processContext
     */
    public void createJointLoanRepayAfterNotifyFlow(ProcessContext<RepayTransBo> processContext) {
        RepayTransBo repayTransBo = processContext.getRequestParam();
        String bizSerial = String.join(CommonConstant.KEY_JOIN, repayTransBo.getBizSerial(), INCOME_NOTIFY_SUFFIX);
        // 创建异步业务流去通知资方
        bizFlowFactory.createBizFlow(JOINT_LOAN_REPAY_AFTER_FLOW_KEY, bizSerial,
                processContext.getFacts(), repayTransBo);
    }

    /**
     * 是否为非小贷联合贷
     *
     * @param bank 银行
     * @param uid 用户账号
     * @param assetId 资产id
     * @return true/false
     */
    public boolean isOtherJointLoan(String bank, String uid, String assetId) {
        return standardGrayChecker.support(FUND_JOINT_LOAN.name(), bank, uid, assetId);
    }

    /**
     * 保存lpr订单协议相关信息进数据库
     *
     * @param lendTransBo
     * @param rsvMap
     */
    private void saveStageOrderExtendInfo(LendTransBo lendTransBo, QuotaHandleResult lendResult, Map rsvMap) {
        Map paramsMap = new HashMap(8);
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        try {
            // LPR浮动费率信息
            LprQueryResult lprResult = fundStandardContractObtainDataService.getLprInfoDefault(lendTransBo);
            if (Optional.ofNullable(lprResult).isPresent()) {
                StageOrderExtendInfo stageOrderExtendInfo = StageOrderExtendInfo.builder()
                        .baseRate(lprResult.getBaseRate())
                        .fiveBaseRate(lprResult.getFiveBaseRate())
                        .lprEndDate(lprResult.getLprEndDate())
                        .effDate(lprResult.getEffDate())
                        .fivePublishDate(lprResult.getFivePublishDate())
                        .publishDate(lprResult.getPublishDate())
                        .build();

                paramsMap.put("uid", uid);
                paramsMap.put("stage_order_no", orderNo);
                if (lendResult != null && !MapUtils.isEmpty(lendResult.getLendExtParam())) {
                    paramsMap.put("extend_info", JSONObject.toJSONString(lendResult.getLendExtParam()));
                }
                paramsMap.put("rsv1", lendForm.getBank());
                paramsMap.put("rsv2", rsvMap.get("rsv2"));
                paramsMap.put("rsv3", rsvMap.get("rsv3"));
                paramsMap.put("rsv4", rsvMap.get("rsv4"));
                paramsMap.put("rsv5", rsvMap.get("rsv5"));
                int count = stageOrderExtendInfoService.getStageOrderExtendInfoCountByOrderNo(orderNo);
                String type = count > 0 ? StageOrderExtendInfoService.OPERATE_UPDATE : StageOrderExtendInfoService.OPERATE_SAVE;
                stageOrderExtendInfoService.saveOrUpdate(paramsMap, stageOrderExtendInfo, type);
            }
        } catch (Exception e) {
            log.warn("bank={}，assetId={}，获取redis中lpr费率为异常，mssage={}", lendForm.getBank(), lendForm.getAssetId(), e.getMessage());
        }
    }

    /**
     * 构建联合贷凭证生成的LendTransBo
     * @param stageOrder 订单
     * @param transBo 凭证申请 bo
     * @return LendTransBo
     */
    public LendTransBo buildJointLoanCertBo(StageOrder stageOrder, FundCertApplyBo transBo) {
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(userApplyInfoResp));
        LendTransBo lendTransBo = buildContractLendTransBo(stageOrder, BizSupportEnum.COMM_CERT_APPLY);
        lendTransBo.getLendForm().setBizSerial(transBo.getBizSerial());
        lendTransBo.setCertTypeEnum(transBo.getCertTypeEnum());
        lendTransBo.setDataJson(jsonObject);
        return lendTransBo;
    }

    /**
     * 获取联合贷款证书静态映射规则
     *
     * @param lendTransBo lendTransBo
     * @param facts 事实
     * @return {@link List }<{@link StaticMappingRuleResp }>
     */
    public SceneTemplateResp getJointLoanCertStaticMappingRule(LendTransBo lendTransBo, Map<String, Object> facts) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder().uid(lendTransBo.getUid())
                .assetId(lendTransBo.getAssetId()).build());
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNoThrowError(lendTransBo.getStageOrderNo());
        TemplateByStaticMappingRuleForm form = new TemplateByStaticMappingRuleForm();
        form.setBanks(Lists.newArrayList(lendTransBo.getBank()));
        form.setAssetIds(Lists.newArrayList(lendTransBo.getAssetId()));
        form.setSceneCode(VOUCHER_STEP);
        form.setScenePeriods(contractEsignGenerateService.buildScenePeriods(lendTransBo, facts, creditInfo, stageOrder));
        // 联合贷模式
        form.setJointModel(isJointLoan(lendTransBo.getLendProcess(), lendTransBo.getLendForm()) ? JointModelEnum.JOINT.name() : JointModelEnum.NOT_JOINT.name());
        List<SceneTemplateResp> sceneTemplateResps = esignFeignDelegator.queryTemplatesByStaticMappingRule(form);
        return CollectionUtil.isNotEmpty(sceneTemplateResps) ? sceneTemplateResps.get(0) : null;
    }

}
