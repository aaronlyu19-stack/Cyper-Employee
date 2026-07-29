package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.cloud.service.oss.api.model.ListObjectsRequest;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonContractAndImageBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.contract.scene.ContractSceneService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SparklingStrategyService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.job.ISupplementalProtocolUploadService;
import cn.caijiajia.fundcore.service.job.SupplementalProtocolUploadServiceFactory;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;
import static cn.caijiajia.fundcore.service.fundcore.contract.fix.FixContractByDpService.BIGDATA_FLAG;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.UPLOAD_INFO;

@Slf4j
@JobInfo(jobName = "commonContractAndImageUploadJob")
public class CommonContractAndImageUploadJob extends JobExecutor {


    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private ObtainDataService obtainDataService;

    @Resource(name = "commonCreditApplyService")
    private ICreditApplyService creditApplyService;

    @Resource(name = "commonQuotaHandleService")
    private IQuotaHandleService quotaHandleService;

    @Autowired
    private SparklingStrategyService sparklingStrategyService;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private ContractSceneService contractSceneService;

    @Autowired
    private ContractTransitService contractTransitService;

    @Autowired
    private Configs configs;

    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;

    @Autowired
    private JointLoanService jointLoanService;

    @Autowired
    private SupplementalProtocolUploadServiceFactory serviceFactory;

    @Override
    public JobResult execute(String externalData) {
        try {
            if (StringUtils.isBlank(externalData)) {
                log.warn("commonContractAndImageUploadJob-param参数为空");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }

            CommonContractAndImageBo commonContractAndImageBo = JSONObject.toJavaObject(JSONObject.parseObject(externalData), CommonContractAndImageBo.class);

            log.info("CommonContractAndImageUploadJob-externalData={}", JSONObject.toJSON(commonContractAndImageBo));
            if (StringUtils.isBlank(commonContractAndImageBo.getBank())) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }

            DbKeyThreadlocalStore.setBankThreadLocal(commonContractAndImageBo.getBank());


            if (CollectionUtils.isNotEmpty(commonContractAndImageBo.getOrderList())) {
                createFixFlowByOrderNo(commonContractAndImageBo, commonContractAndImageBo.getOrderList());
            }
            /**
             * {"bank":"HAMIBANK","bizSupport":"CREDIT","timePhase":"AFTER","notGenerateContract":true,"isUploadContract":"false","isUploadImage":"true","orderList":["CH202311271000009"]}
             */
            if (StringUtils.isNotBlank(commonContractAndImageBo.getOssPath())) {
                createFixFlowByOssPath(commonContractAndImageBo);
            }

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private void createFixFlowByOssPath(CommonContractAndImageBo commonContractAndImageBo) {
        readOssData(commonContractAndImageBo, (line) -> {
            String[] split = line.split(",");
            createFixFlow(commonContractAndImageBo, split[0]);
        });
    }

    private void createFixFlowByOrderNo(CommonContractAndImageBo commonContractAndImageBo, List<String> orderList) {
        for (String orderNo : orderList) {
            createFixFlow(commonContractAndImageBo, orderNo);
        }
    }

    private void createFixFlow(CommonContractAndImageBo commonContractAndImageBo, String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(stageOrderNo);
        log.warn("CommonContractAndImageUploadJob-param订单号获取失败,{}", stageOrder.getLoanReceiptNo());

        try {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId()).build());
            List<StagePlanBo> stagePlan = convertStagePlanBo(stageOrder);
            LendForm lendForm = new LendForm();
            lendForm.setBank(stageOrder.getFund());
            lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
            lendForm.setAnnualFeeRate(stageOrder.getInterestRate());
            lendForm.setAssetId(stageOrder.getAssetId());
            lendForm.setDebitCardNo(stageOrder.getLendCardNo());
            lendForm.setCreditCardNo(stageOrder.getLendCardNo());
            lendForm.setUid(stageOrder.getUid());
            lendForm.setBizSerial(stageOrder.getBizSerial());
            lendForm.setPlanList(stagePlan);
            lendForm.setAmount(stageOrder.getAmount());

            OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
            // 联合贷判断
            boolean jointLoan = jointLoanService.isJointLoan(orderExtendBo);
            // 权益订单判断
            lendForm.setHasUsedEquity(orderExtendBo != null ? orderExtendBo.isHasUsedEquity() : false);

            UserApplyInfoResp userApplyInfoResp = obtainDataService.getUserInfo(lendForm.getUid());
            if (userApplyInfoResp != null) {
                lendForm.setIdNo(userApplyInfoResp.getIdentificationNo());
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userApplyInfoResp", JSONObject.toJSONString(userApplyInfoResp));
            String creditApplyNo = StringUtils.isNotBlank(stageOrder.getCreditApplyNo()) ? stageOrder.getCreditApplyNo() :  Optional.ofNullable(creditInfo).map(CreditInfo::getRsv1).orElse(null);
            jsonObject.put("creditApplyNo", creditApplyNo);

            if (BankEnum.ZJRCBANK.name().equals(stageOrder.getFund())) {
                jsonObject.put("zjrcApplyDate", DateUtils.dateToString(stageOrder.getCreatedAt(), DateStyle.YYYY_MM_DD));
            }

            LendProcessParam lendProcess = LendProcessParam.builder()
                    .stageOrder(lendForm.getStageOrderNo())
                    .applyNo(stageOrder.getTransSerial())
                    .creditApplyNo(creditApplyNo)
                    .amount(stageOrder.getAmount()) //笔笔授信调sparkling取数需要传借款金额
                    .docTime(creditInfo == null ? null : creditInfo.getCreditAt())
                    .loanNo(stageOrder.getLoanReceiptNo())
                    .lendResult(QuotaHandleResult.builder().status(StatusEnum.SUCCESS)
                            .loanNo(stageOrder.getLoanReceiptNo())
                            .applyNo(stageOrder.getTransSerial())
                            .actualLendDt(stageOrder.getBizDate()).contractNo(stageOrder.getStageOrderNo()).build())
                    .entrustDt(stageOrder.getCreatedAt())
                    // 联合贷
                    .jointLoan(jointLoan)
                    .build();

            // 联合贷从这里获取lendParam
            if (jointLoan) {
                lendProcess = stageOrderService.parseRespInfoToObject(stageOrder.getId(), stageOrder.getRespInfo());
            }

            //标准参数
            if (StringUtils.isNotBlank(stageOrder.getFundAccountNo())) {
                lendProcess.getLendResult().setContractNo(stageOrder.getFundAccountNo());
            }

            // 资方个性化参数填充
            serviceFactory.getService(stageOrder.getFund()).processParam(lendProcess, stageOrder, commonContractAndImageBo);

            LendTransBo lendTransBo = LendTransBo.builder()
                    .lendForm(lendForm)
                    .lendProcess(lendProcess)
                    .bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId())
                    .dataJson(jsonObject)
                    .bizSupport(BizSupportEnum.valueOf(commonContractAndImageBo.getBizSupport()))// LEND/CREDIT
                    .fixEsignFlag(true)
                    .build();
            if (StringUtils.isNotBlank(commonContractAndImageBo.getExcludeScene())) {//排除无需上传协议的场景
                lendTransBo.setExcludeScene(commonContractAndImageBo.getExcludeScene());
            }

            //补协议无需生成协议（默认：生成）
            if (commonContractAndImageBo.isNotGenerateContract()) {
                lendTransBo.setNotGenerateContract(true);
            }

            //是否需要上传协议（不生成协议，但需要上传协议）
            if (commonContractAndImageBo.isUploadContract()) {
                lendTransBo.setUploadContract(true);
            }

            //是否需要上传影像件（默认：上传）
            if (commonContractAndImageBo.isUploadImage()) {
                lendTransBo.setUploadImage(true);
            }

            Map<String, Object> facts = convertFactMap(lendTransBo, commonContractAndImageBo.getBizSupport(), commonContractAndImageBo.getTimePhase());
            JSONObject dataJson = obtainDataByStrategy(lendTransBo, commonContractAndImageBo.getBizSupport(), facts);
            if (dataJson == null) {
                log.warn("commonContractAndImageUploadJob-param订单号{}调用sparkling策略取数失败", stageOrder.getStageOrderNo());
                return;
            } else {
                lendTransBo.getDataJson().putAll(dataJson);
            }

            log.info("CommonContractAndImageUploadJob,创建资料上传业务流{}", JSONObject.toJSONString(lendTransBo));
            String bizSerial = Strings.concat(stageOrder.getBizSerial(), "_", System.currentTimeMillis());
            String bsKey = commonConfigs.getSyncBizFlowKeyConfig().get(BizFlowFactsConstants.UPLOAD_INFO_KEY);
            log.info("CommonContractAndImageUploadJob,创建资料上传业务流bskey:{},bizSerial:{},facts:{}", bsKey, bizSerial, facts);
            bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, lendTransBo);
        } catch (Exception e) {
            log.warn("commonContractAndImageUploadJob-协议补传异常,{},{}", stageOrder.getStageOrderNo(), e);
        }
    }

    /**
     * 用于填充合同模板的金额元素
     *
     * @param stageOrder
     * @return
     */
    private List<StagePlanBo> convertStagePlanBo(StageOrder stageOrder) {
        //补传【放款失败的授信协议】不需要保费信息
        List<StagePlanBo> planBoList = new ArrayList<>();
        try {
            List<StagePlan> stagePlans = stagePlanService.listStagePlanByStageNoAsc(stageOrder.getStageOrderNo());
            List<LoanTermNewItemFeignV2> termList = resourceMappingTool.getTermList(stageOrder.getUid(), stageOrder.getStageOrderNo());
            for (int i = 0; i < stagePlans.size(); i++) {
                StagePlanBo stagePlanBo = new StagePlanBo();
                stagePlanBo.setStage(stagePlans.get(i).getStageNo());
                stagePlanBo.setTotalStage(stagePlans.get(i).getTotalStage());
                stagePlanBo.setOrderNo(stagePlans.get(i).getStageOrderNo());
                stagePlanBo.setWarrentyFee(getBnpOriSchAmt(BnpTypeEnum.GUARANTEE_FEE, termList.get(i)));//保费
                stagePlanBo.setOrigSchdGuarFeeIn(getBnpOriSchAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_IN, termList.get(i)));
                stagePlanBo.setOrigSchdGuarFeeOut(getBnpOriSchAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_OUT, termList.get(i)));
                stagePlanBo.setPrincipal(stagePlans.get(i).getPrincipal());//原始应还本金
                stagePlanBo.setInterest(stagePlans.get(i).getInterest());//原始应还利息
                stagePlanBo.setRepayDate(stagePlans.get(i).getRepayDate());//约定还款日
                stagePlanBo.setTotalAmount(stagePlans.get(i).getTotalAmount());//原始应还本金
                planBoList.add(stagePlanBo);
            }
            return planBoList;
        } catch (Exception e) {
            log.warn("commonContractAndImageUploadJob-convertStagePlanBo异常,{},{}", stageOrder.getStageOrderNo(), e);
        }
        return planBoList;
    }


    /**
     * 获取loancore 双保费原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private Integer getBnpOriSchAmt_D(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp_D(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getOrigSchdAmt)
                .orElse(0);
    }

    /**
     * 获取loancore 原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private LoanSubBnpNewItemFeign getBnp_D(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getSubBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }

    /**
     * 获取loancore 原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private Integer getBnpOriSchAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getOrigSchdAmt)
                .orElse(0);
    }

    /**
     * 获取loancore 原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private LoanBnpNewItemFeignV2 getBnp(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }


    /**
     * @param lendTransBo
     * @param bizSupport  CREDIT/LEND
     * @param timePhase   动作执行时间前后（BEFORE、AFTER）
     * @return
     */
    private Map<String, Object> convertFactMap(LendTransBo lendTransBo, String bizSupport, String timePhase) {
        Map<String, Object> factsMap = new HashMap<>();
        factsMap.put("bank", lendTransBo.getBank());
        factsMap.put("assetId", lendTransBo.getLendForm().getAssetId());
        factsMap.put("uid", Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getUid).orElse(null));
        if (BizSupportEnum.CREDIT.name().equals(bizSupport)) {
            factsMap.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT);
            factsMap.put(BizFlowFactsConstants.TIME_PHASE_KEY, timePhase);
        } else if (BizSupportEnum.LEND.name().equals(bizSupport)) {
            factsMap.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.LEND);
            factsMap.put(BizFlowFactsConstants.TIME_PHASE_KEY, timePhase);
        }
        return factsMap;
    }

    private JSONObject obtainDataByStrategy(LendTransBo lendTransBo, String bizSupport, Map<String, Object> facts) {
        // 从fact参数中取出策略返回值，并封装到上下文
        SparklingStrategyOutBo sparklingStrategyOutBo = new SparklingStrategyOutBo();
        //非标准流程取confplus配置
        if (contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank())) {
            Map<String, Object> fileGenerateConfg = getFileGenerateConfig(lendTransBo.getBank());
            //协议、影像信息配置从confplus获取
            List<SparklingStrategyOutBo.FileGenerateConfig> confFileGenerateConfigList =
                    JSONObject.parseArray(fileGenerateConfg.get("fileGenerateConfigs").toString(), SparklingStrategyOutBo.FileGenerateConfig.class);

            sparklingStrategyOutBo.setFileGenerateConfigs(confFileGenerateConfigList);
        } else {
            sparklingStrategyOutBo = sparklingStrategyService.obtainSparklingStrategy(
                    SparklingStrategyTransBo.build().
                            setBank(lendTransBo.getBank())
                            .setBizSupport(BizSupportEnum.LEND)
                            .setFacts(facts));
        }
        lendTransBo.setSparklingStrategyOutBo(sparklingStrategyOutBo);
        buildUploadFacts(facts, sparklingStrategyOutBo, lendTransBo, lendTransBo.getGuaranteeModel());
        JSONObject dataJson = new JSONObject();
        //非标准流程协议取数(1.3)
        if (contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank())) {
            if (BizSupportEnum.CREDIT.name().equals(bizSupport)) {
                dataJson = creditApplyService.obtainData(lendTransBo);//调用授信取数
            } else if (BizSupportEnum.LEND.name().equals(bizSupport)) {
                dataJson = quotaHandleService.obtainData(lendTransBo);//调用放款取数
            }
            //获取影像信息 【海尔消金、华通 影像件上传在放款阶段；其他1.3资方影像件上传在授信阶段】
            LendForm lendForm = lendTransBo.getLendForm();
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", lendForm.getUid());
            JSONObject jsonObject = obtainDataFlowService.obtainData(lendForm.getBank(), ObtainTypeEnum.UPDATE, params);
            if (jsonObject != null) {
                dataJson.putAll(jsonObject);
            }
        } else {
            if (BizSupportEnum.CREDIT.name().equals(bizSupport)) {
                dataJson = creditApplyService.obtainDataByStrategy(lendTransBo);//调用授信取数
            } else if (BizSupportEnum.LEND.name().equals(bizSupport)) {
                dataJson = quotaHandleService.obtainDataByStrategy(lendTransBo);//调用放款取数
            }
        }
        return dataJson;
    }

    private Map<String, Object> getFileGenerateConfig(String bank) {
        Map<String, Object> fileGenerateConfg = new HashMap<>();
        if (configs.getContractFileGenerateConfigs().containsKey(bank)) {
            fileGenerateConfg = configs.getContractFileGenerateConfigs().get(bank);
        }
        return fileGenerateConfg;
    }

    /**
     * 根据策略文件上传配置，设置文件上传节点 和 上传的资料内容
     *
     * @param facts
     * @param sparklingStrategyOutBo
     */
    public void buildUploadFacts(Map<String, Object> facts, SparklingStrategyOutBo sparklingStrategyOutBo,
                                 LendTransBo lendTransBo, String guaranteeModel) {
        List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigList = contractSceneService
                .assembleContractScene(lendTransBo, guaranteeModel, sparklingStrategyOutBo.getFileGenerateConfigs());
        //SYXJ的影像信息和授信协议是HTTP，借款协议是SFTP
        if (BankEnum.SYXJ.name().equals(lendTransBo.getBank())) {
            fileGenerateConfigList.stream().forEach(v -> {
                if (v.getActionPhase().equals(BizSupportEnum.CREDIT.name()) && Objects.equals(v.getFileType(), "contract")) {
                    v.setTransferType("http");
                }
            });
        }
        Map<String, List<SparklingStrategyOutBo.FileGenerateConfig>> fileUploadConfig = fileGenerateConfigList.stream()
                .collect(Collectors.groupingBy(fileGenerateConfig -> fileGenerateConfig.getActionPhase() + STRING_CONNECTOR_UNDERLINE + fileGenerateConfig.getTimePhase()));

        // 授信前输入项设置
        if (fileUploadConfig.containsKey(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE)) {
            facts.put(CREDIT_BEFORE_UPLOAD_INFO_FLAG, YesNoEnum.YES.name());
            facts.put(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE + STRING_CONNECTOR_UNDERLINE + UPLOAD_INFO,
                    fileUploadConfig.get(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE));
        }
        // 授信后输入项设置
        if (fileUploadConfig.containsKey(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER)) {
            facts.put(CREDIT_AFTER_UPLOAD_INFO_FLAG, YesNoEnum.YES.name());
            facts.put(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER + STRING_CONNECTOR_UNDERLINE + UPLOAD_INFO,
                    fileUploadConfig.get(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER));
        }
        // 放款前输入项设置
        if (fileUploadConfig.containsKey(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE)) {
            facts.put(LEND_BEFORE_UPLOAD_INFO_FLAG, YesNoEnum.YES.name());
            facts.put(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE + STRING_CONNECTOR_UNDERLINE + UPLOAD_INFO,
                    fileUploadConfig.get(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE));
        }
        // 放款后输入项设置
        if (fileUploadConfig.containsKey(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER)) {
            facts.put(LEND_AFTER_UPLOAD_INFO_FLAG, YesNoEnum.YES.name());
            facts.put(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER + STRING_CONNECTOR_UNDERLINE + UPLOAD_INFO,
                    fileUploadConfig.get(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER));
        }

    }

    private void readOssData(CommonContractAndImageBo commonContractAndImageBo, Consumer<String> consumer) {
        String ossBucket = StringUtils.isBlank(commonContractAndImageBo.getOssBucket()) ? bucketName : commonContractAndImageBo.getOssBucket();
        String ossPath = commonContractAndImageBo.getOssPath();

        // 可能会存在多个文件
        try {
            if (ossBucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.setAccount(BIGDATA_FLAG);
            }
            log.info("CommonContractAndImageUploadJob,开始处理修复协议,{} ", commonContractAndImageBo);
            ListObjectsRequest objectsRequest = new ListObjectsRequest();
            objectsRequest.setBucketName(ossBucket);
            objectsRequest.setMaxKeys(1000);
            objectsRequest.setPrefix(ossPath);
            ObjectListing listing = s3Service.listObjects(objectsRequest);
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn("CommonContractAndImageUploadJob,处理修复协议为空，bucketName {},ossPatch {} ", ossBucket, ossPath);
                return;
            }
            AtomicInteger atomicInteger = new AtomicInteger();
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try {
                    log.info("CommonContractAndImageUploadJob,bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    try (InputStream in = s3Service.downloadFile(ossBucket, ossObjectSummary.getKey());
                         BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            consumer.accept(line);
                            atomicInteger.incrementAndGet();

                        }
                    } catch (Exception e) {
                        log.warn("CommonContractAndImageUploadJob,下载文件异常,{},{}", ossBucket, ossObjectSummary.getKey(), e);
                        throw new RuntimeException("CommonContractAndImageUploadJob，读取异常");
                    }

                } catch (Exception e) {
                    log.warn("CommonContractAndImageUploadJob.通过桶下载解析文件异常", e);
                }
            }
            log.info("已读取的总数,{}", atomicInteger.get());
        } catch (Exception e) {
            log.warn("CommonContractAndImageUploadJob,通过桶下载解析文件异常", e);
        } finally {
            if (ossBucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.removeAccount();
            }
        }
    }
}
