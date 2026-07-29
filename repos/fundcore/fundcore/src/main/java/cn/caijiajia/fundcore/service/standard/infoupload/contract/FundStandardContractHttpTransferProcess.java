package cn.caijiajia.fundcore.service.standard.infoupload.contract;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.constant.EquityModelEnum;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import cn.caijiajia.esign.common.bo.TemplateByStaticMappingRuleForm;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.FileTransferRecordBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.FileUploadResult;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.TRANSFER_FILE_TYPE_CONTRACT;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.UPLOAD_INFO_CONTRACT_KEY;
import static java.util.stream.Collectors.toList;

/**
 * http传输影像活体资料
 *
 * @author zengxiaojie
 */
@Slf4j
@Component
public class FundStandardContractHttpTransferProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private FileTransferRecordService fileTransferRecordService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    protected RedisSerivce redisSerivce;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private EsignFeignDelegator esignFeignDelegator;
    @Autowired
    private EquityOrderService equityOrderService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_UPLOAD, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        // 获取需要传输的的文件类型
        Map<String, Object> facts = context.getFacts();
        String fileConfigKey = getFileConfigKey(facts);

        // 获取需要上传资料信息
        if (MapUtils.getObject(facts, fileConfigKey) == null) {
            return null;
        }
        LendForm lendForm = lendTransBo.getLendForm();
        List<ContractLog> contractLogs = buildSubFileTransferReqInternal(lendTransBo, facts);
        if (CollectionUtils.isEmpty(contractLogs)) {
            return createSuccessProcessResult();
        }

        Integer handledTimes = context.getBizKey().startsWith("PF") ? bfFlowService.getExecutionHandledTimes(getName(), context.getFacts()) : context.getProcessInfo().getHandledTimes();
        FileUploadResult licenseImageResult = uploadContractFile(context, lendTransBo, lendForm, contractLogs);
        if (licenseImageResult == null) {
            return createPausedProcessResult("FundStandardContractHttpTransferProcess上传协议异常");
        }
        if (licenseImageResult != null) {
            updateFileTransferRecord(handledTimes, lendForm, licenseImageResult, Lists.newArrayList(TRANSFER_FILE_TYPE_CONTRACT));
        }

        return createSuccessProcessResult();


    }

    private void updateFileTransferRecord(Integer handledTimes, LendForm lendForm, FileUploadResult result, List<String> fileTypes) {
        fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                .bizSerial(lendForm.getBizSerial())
                .stageOrderNo(lendForm.getStageOrderNo())
                .status(result.getStatus().name())
                .fileTypes(fileTypes)
                .retryTimes(handledTimes)
                .transferTime(new Date())
                .failReason(result.getRetMsg())
                .build());
    }

    public FileUploadResult uploadContractFile(ProcessContext<LendTransBo> context, LendTransBo lendTransBo, LendForm lendForm, List<ContractLog> contractLogs) {

        //文件路径
        Map<String, String> srcPaths = new HashMap<>();
        //当前上传文件所处的阶段 授信or放款
        String phase = MapUtils.getString(context.getFacts(), BizFlowFactsConstants.ACTION_PHASE_KEY);

        try {
            JSONObject dataJson = lendTransBo.getDataJson();
            JSONObject uploadJson = new JSONObject();
            uploadJson.put(GwParamKeyConstant.BANK, lendTransBo.getBank());
            uploadJson.put(GwParamKeyConstant.DATA, dataJson);
            uploadJson.put(GwParamKeyConstant.UID, lendForm.getUid());
            uploadJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getApplyNo());
            uploadJson.put(GwParamKeyConstant.LEND_FORM, lendForm);
            uploadJson.put(GwParamKeyConstant.PHASE, phase);
            uploadJson.put(GwParamKeyConstant.TIME_PHASE, context.getFacts().get(BizFlowFactsConstants.TIME_PHASE_KEY));
            uploadJson.put(GwParamKeyConstant.UPLOAD_SCENE, UPLOAD_INFO_CONTRACT_KEY);
            uploadJson.put(GwParamKeyConstant.CONTRACT_INFO_LIST, contractLogs);
            uploadJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
            uploadJson.put("certTypeEnum", lendTransBo.getCertTypeEnum());
            FileUploadResult fileUploadResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA,
                    JSONObject.toJSONString(uploadJson), FileUploadResult.class);
            if (fileUploadResult == null) {
                return null;
            }
            if (StatusEnum.SUCCESS.equals(fileUploadResult.getStatus())) {
                if (fileUploadResult.getSrcPaths() != null) {
                    srcPaths.putAll(fileUploadResult.getSrcPaths());
                }
                return fileUploadResult;
            }
            if (StatusEnum.FAIL.equals(fileUploadResult.getStatus())) {
                return fileUploadResult;
            }
        } catch (Exception e) {
            log.warn("update licenseImage file transfer record error.", e);
        }

        return null;
    }


    private String getFileConfigKey(Map<String, Object> facts) {
        return MapUtils.getString(facts, BizFlowFactsConstants.ACTION_PHASE_KEY) + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE +
                MapUtils.getString(facts, BizFlowFactsConstants.TIME_PHASE_KEY) + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE
                + BizFlowFactsConstants.UPLOAD_INFO;
    }


    protected List<ContractLog> buildSubFileTransferReqInternal(LendTransBo lendTransBo, Map<String, Object> facts) {

        String fileConfigKey = getFileConfigKey(facts);

        // 获取需要上传协议的code
        if (MapUtils.getObject(facts, fileConfigKey) == null) {
            log.info("buildSubFileTransferReqInternal未获取到协议模版信息==,{}", fileConfigKey);
            return null;
        }
        Map<String, String> fileNameMap = null;
        // 查询待传输的合同
        List<String> templateCodes = null;
        //新流程
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(lendTransBo.getStageOrderNo());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        List<SceneTemplateResp> templateRespList = buildContractLogs(lendTransBo, facts, creditInfo, stageOrder);
        if (CollectionUtils.isEmpty(templateRespList)) {
            log.info("buildSubFileTransferReqInternal[不存在需要上传资方的协议],{}", JSONObject.toJSONString(stageOrder));
            return null;
        }
        templateCodes = templateRespList.stream().map(SceneTemplateResp::getTemplateCode).collect(toList());
        fileNameMap = templateRespList.stream().collect(Collectors.toMap(SceneTemplateResp::getTemplateCode, SceneTemplateResp::getFundFileName));
        log.info("buildSubFileTransferReqInternal[协议信息],{},{}", JSONObject.toJSONString(fileNameMap), lendTransBo.getStageOrderNo());
        List<ContractLog> contractSignLogs = contractLogService.queryContractLogs(lendTransBo.getStageOrderNo(), templateCodes);
        boolean isFlag = Optional.ofNullable(lendTransBo.getSparklingStrategyOutBo())
                .map(SparklingStrategyOutBo::getFundConfiguration)
                .map(SparklingStrategyOutBo.FundConfiguration::isLendFailedNeedUploadFile)
                .orElse(false);
        // 判断协议是否异常
        boolean contractGenIsFinish = !isFlag && contractSignLogs.size() != templateCodes.size();
        if (contractGenIsFinish || contractSignLogs.stream().anyMatch(contractSignLog -> !ESignStateEnum.SUCCESS.name().equals(contractSignLog.getState()))) {
            throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传协议异常");
        }
        return contractSignLogs;
    }

    private List<SceneTemplateResp> buildContractLogs(LendTransBo lendTransBo, Map<String, Object> facts, CreditInfo creditInfo, StageOrder stageOrder) {
        TemplateByStaticMappingRuleForm form = TemplateByStaticMappingRuleForm.builder().fromApp("hb")
                .banks(Lists.newArrayList(BankEnum.valueOf(lendTransBo.getBank()).toString()))
                .assetIds(Lists.newArrayList(lendTransBo.getAssetId()))
                .sceneCode("LOAN_STEP")
                .needGenerate(Boolean.TRUE)
                .scenePeriods(contractEsignGenerateService.buildScenePeriods(lendTransBo, facts, creditInfo, stageOrder))
                .guaranteeModels(Lists.newArrayList(stageOrder.getGuaranteeModel()))
                .build();
        form.setEquityModel(equityOrderService.ifUserEquity(lendTransBo) ? EquityModelEnum.HAS_EQUITY.name() : EquityModelEnum.NO_EQUITY.name());
        // 凭证申请环节，code变更
        if (lendTransBo.getCertTypeEnum() != null) {
            form.setSceneCode("VOUCHER_STEP");
        }
        List<SceneTemplateResp> response = esignFeignDelegator.queryTemplatesByStaticMappingRule(form);
        log.info("esign返回协议模版输出:{},{}", JSONObject.toJSONString(form), JSONObject.toJSONString(response));
        if (CollectionUtils.isNotEmpty(response)) {
            List<SceneTemplateResp> templateList = response.stream().filter(o -> o.getFundFileName() != null && !"".equals(o.getFundFileName())).collect(toList());
            return templateList;
        }
        return null;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
