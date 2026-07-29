package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.contract.scene.ContractSceneService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.*;

/**
 * 协议切换成标准流程过渡
 * @author chenghong
 * @date 2023/11/16/10:30
 */
@Slf4j
@Service
public class FundStandardContractTransitProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ObtainDataService obtainDataService;
    @Autowired
    private ContractSceneService contractSceneService;
    @Autowired
    private Configs configs;
    @Resource(name = "commonCreditApplyService")
    private ICreditApplyService creditApplyService;
    @Resource(name = "commonQuotaHandleService")
    private IQuotaHandleService quotaHandleService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private ContractTransitService contractTransitService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try{
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());
            if(stageOrder == null){
                log.warn("FundStandardContractTransitProcess[协议生成申请订单信息缺失],{}", lendTransBo);
                return createPausedProcessResult("FundStandardContractTransitProcess协议生成申请订单信息缺失",true);
            }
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
            lendForm.setComUseType(lendTransBo.getLendForm().getComUseType());//贷款用途

            UserApplyInfoResp userApplyInfoResp = obtainDataService.getUserInfo(lendForm.getUid());
            if (userApplyInfoResp != null) {
                lendForm.setIdNo(userApplyInfoResp.getIdentificationNo());
            }
            JSONObject jsonObject = lendTransBo.getDataJson() != null ? lendTransBo.getDataJson() : new JSONObject();
            jsonObject.put("userApplyInfoResp", JSONObject.toJSONString(userApplyInfoResp));
            String creditApplyNo = Optional.ofNullable(lendTransBo).map(LendTransBo::getCreditApplyNo).orElse(null);
            if (StringUtils.isBlank(creditApplyNo)) {
                creditApplyNo = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getCreditApplyNo).orElse(null);
            }
            if(creditInfo != null && StringUtils.isBlank(creditApplyNo)){//兼容华通无授信记录
                creditApplyNo = creditInfo.getRsv1();
            }
            jsonObject.put("creditApplyNo", creditApplyNo);

            //紫金的协议上传日期与授信/支用申请的日期为同一天
            if(BankEnum.ZJRCBANK.name().equals(lendTransBo.getBank()) && Objects.isNull(jsonObject.get("zjrcApplyDate"))){
                Date applyDate = new Date();
                jsonObject.put("zjrcApplyDate", DateUtils.dateToString(applyDate, DateStyle.YYYY_MM_DD));
            }
            //协议回灌Map
            Map<String,Object> contractSignLogMap = Objects.nonNull(lendTransBo.getContractSignLogMap()) ? lendTransBo.getContractSignLogMap() : new HashMap<>();

            LendProcessParam lendProcess = LendProcessParam.builder()
                    .stageOrder(lendForm.getStageOrderNo())
                    .applyNo(lendTransBo.getLendProcess().getApplyNo() != null ? lendTransBo.getLendProcess().getApplyNo() : stageOrder.getTransSerial())
                    .creditResult(lendTransBo.getLendProcess().getCreditResult() != null ? lendTransBo.getLendProcess().getCreditResult() : null)
                    .creditApplyNo(creditApplyNo)
                    .amount(stageOrder.getAmount()) //笔笔授信调sparkling取数需要传借款金额
                    .docTime(creditInfo == null ? null : creditInfo.getCreditAt())
                    .lendResult(QuotaHandleResult.builder().loanNo(stageOrder.getLoanReceiptNo())
                            .actualLendDt(stageOrder.getBizDate())
                            .applyNo(lendTransBo.getLendProcess().getApplyNo() != null ? lendTransBo.getLendProcess().getApplyNo() : stageOrder.getTransSerial())
                            .contractNo(stageOrder.getStageOrderNo())
                            .lendExtParam(setLendExtParam(lendTransBo)).build())
                    .entrustDt(stageOrder.getCreatedAt())//中信消金-文件上传通知
                    .build();

            //上海农商合同编号contractNoNew为资方返回的，取值为【stage_order.fund_account_no】
            resetContractNo(lendTransBo, lendProcess,stageOrder);

            lendTransBo = LendTransBo.builder()
                    .lendForm(lendForm)
                    .lendProcess(lendProcess)
                    .bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId())
                    .dataJson(jsonObject)
                    // LEND/CREDIT
                    .bizSupport(BizSupportEnum.valueOf(processContext.getFacts().get(ACTION_PHASE_KEY).toString()))
                    .guaranteeModel(stageOrder.getGuaranteeModel())
                    .standFlowContractElementBo(lendTransBo.getStandFlowContractElementBo())
                    .contractSignLogMap(contractSignLogMap)
                    .build();

            JSONObject dataJson = obtainDataByStrategy(lendTransBo,processContext.getFacts().get(ACTION_PHASE_KEY).toString(),processContext.getFacts());
            if(dataJson != null){
                lendTransBo.getDataJson().putAll(dataJson);
            }
            if (BankEnum.AIBANKDCP.name().equals(lendTransBo.getBank()) &&
                    Objects.equals(processContext.getFacts().get(ACTION_PHASE_KEY), BizSupportEnum.CREDIT.name()) &&
                    Objects.equals(processContext.getFacts().get(TIME_PHASE_KEY), BEFORE)) {
                return createSuccessProcessResult();
            }
            log.info("FundStandardContractTransitProcess创建资料上传业务流{}", JSONObject.toJSONString(lendTransBo));
            if(!contractTransitService.bizFlowGrayContract(stageOrder.getFund())){
                String bizSerial = Strings.concat(stageOrder.getBizSerial(), "_", System.currentTimeMillis());
                String bsKey = commonConfigs.getSyncBizFlowKeyConfig().get(UPLOAD_INFO_KEY);
                log.info("FundStandardContractTransitProcess创建资料上传业务流bskey:{},bizSerial:{},facts:{}",bsKey, bizSerial, processContext.getFacts());
                bizFlowFactory.runBizFlow(lendTransBo.getBank(),bsKey,bizSerial,processContext.getFacts(), lendTransBo);
            }
            return createSuccessProcessResult();
        }catch(Exception e){
            log.warn("FundStandardContractTransitProcess-创建资料上传业务流,{},{}",new Object[]{lendTransBo.getStageOrderNo(),e});
        }
        return createPausedProcessResult("FundStandardContractTransitProcess创建资料上传业务流异常",true);
    }

    private static void resetContractNo(LendTransBo lendTransBo, LendProcessParam lendProcess, StageOrder stageOrder) {
        List<String> banks = Arrays.asList(BankEnum.SRCBANK.name(), BankEnum.YGXJCFC.name(),BankEnum.SYXJ.name(),BankEnum.QINNOBANK.name());
        if(banks.contains(lendTransBo.getBank()) && BizSupportEnum.LEND == lendTransBo.getBizSupport()){
            lendProcess.getLendResult().setContractNo(Optional.ofNullable(lendTransBo.getLendProcess().getLendResult()).map(QuotaHandleResult::getContractNo).orElse(stageOrder.getStageOrderNo()));
        }
    }

    private Map<String, String> setLendExtParam(LendTransBo lendTransBo) {
        try {
            return lendTransBo.getLendProcess().getLendResult() == null ? null : lendTransBo.getLendProcess().getLendResult().getLendExtParam();
        } catch (Exception e) {
            log.warn("setLendExtParam,异常,{}", JSON.toJSONString(lendTransBo), e);
        }
        return null;
    }

    /**
     * 调用授信、放款取数
     * @param lendTransBo
     * @param bizSupport
     * @param facts
     * @return
     */
    private JSONObject obtainDataByStrategy(LendTransBo lendTransBo, String bizSupport, Map<String,Object> facts){
        SparklingStrategyOutBo sparklingStrategyOutBo = new SparklingStrategyOutBo();
        Map<String,Object> fileGenerateConfg = getFileGenerateConfig(lendTransBo.getBank());
        //协议、影像信息配置从confplus获取
        List<SparklingStrategyOutBo.FileGenerateConfig> confFileGenerateConfigList =
                JSONObject.parseArray(fileGenerateConfg.get("fileGenerateConfigs").toString(),SparklingStrategyOutBo.FileGenerateConfig.class);

        sparklingStrategyOutBo.setFileGenerateConfigs(confFileGenerateConfigList);
        buildUploadFacts(facts,sparklingStrategyOutBo, lendTransBo, lendTransBo.getGuaranteeModel());

        JSONObject dataJson = new JSONObject();
        if(BizSupportEnum.CREDIT.name().equals(bizSupport)){
            dataJson = creditApplyService.obtainData(lendTransBo);//调用授信取数
        }else if(BizSupportEnum.LEND.name().equals(bizSupport)){
            dataJson = quotaHandleService.obtainData(lendTransBo);//调用放款取数
        }
        //获取影像信息
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", lendForm.getUid());
        JSONObject jsonObject = obtainDataFlowService.obtainData(lendForm.getBank(), ObtainTypeEnum.UPDATE, params);
        if(jsonObject != null){
            dataJson.putAll(jsonObject);
        }
        return dataJson;

    }

    /**
     * 根据策略文件上传配置，设置文件上传节点 和 上传的资料内容
     *
     * @param facts 上下文facts
     * @param sparklingStrategyOutBo 策略取数
     */
    public void buildUploadFacts(Map<String,Object> facts, SparklingStrategyOutBo sparklingStrategyOutBo,
                                 LendTransBo lendTransBo, String guaranteeModel) {
        List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigList = contractSceneService
                .assembleContractScene(lendTransBo, guaranteeModel, sparklingStrategyOutBo.getFileGenerateConfigs());

        //SYXJ的影像信息和授信协议是HTTP，借款协议是SFTP
        if(BankEnum.SYXJ.name().equals(lendTransBo.getBank())){
            fileGenerateConfigList.stream().forEach(v->{
                if(v.getActionPhase().equals(BizSupportEnum.CREDIT.name()) && Objects.equals(v.getFileType(), "contract")){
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

    private Map<String,Object> getFileGenerateConfig(String bank){
        Map<String,Object>  fileGenerateConfg = new HashMap<>();
        if(configs.getContractFileGenerateConfigs().containsKey(bank)){
            fileGenerateConfg = configs.getContractFileGenerateConfigs().get(bank);
        }
        return fileGenerateConfg;
    }

    /**
     * 用于填充合同模板的金额元素
     * @param stageOrder
     * @return
     */
    private List<StagePlanBo> convertStagePlanBo(StageOrder stageOrder){
        //补传【放款失败的授信协议】不需要保费信息
        List<StagePlanBo> planBoList = new ArrayList<>();
        try{
            List<StagePlan> stagePlans = stagePlanService.listStagePlanByStageNoAsc(stageOrder.getStageOrderNo());
            List<LoanTermNewItemFeignV2> termList = resourceMappingTool.getTermList(stageOrder.getUid(),stageOrder.getStageOrderNo());
            for(int i = 0;i<stagePlans.size();i++){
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
        }catch (Exception e){
            log.warn("FundStandardContractTransitProcess-convertStagePlanBo异常,{},{}",stageOrder.getStageOrderNo(),e);
        }
        return planBoList;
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

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
