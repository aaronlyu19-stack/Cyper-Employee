package cn.caijiajia.fundcore.service.standard.infoupload.build;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.contract.common.constant.EquityModelEnum;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import cn.caijiajia.esign.common.bo.TemplateByStaticMappingRuleForm;
import cn.caijiajia.esign.common.enums.JointModelEnum;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.annotation.SupportFileCollect;
import cn.caijiajia.fundcore.bo.common.FileTransferRecordBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.TRANSFER_FILE_TYPE_CONTRACT;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.UPLOAD_INFO_CONTRACT_KEY;
import static java.util.stream.Collectors.toList;

/**
 * 合同字段文件获取
 *
 * @Author wangjingyuan
 * @Date 2020/5/19 5:23 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportFileCollect(support = DecisionInputConstant.CONTRACT_INFO_NEED_FOR_UPLOAD)
public class FundStandardEsignSubTransferReqBuilder extends AbstractSubFileTransferReqBuilder {

    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;
    @Autowired
    private FileTransferRecordService fileTransferRecordService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private EsignFeignDelegator esignFeignDelegator;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private EquityOrderService equityOrderService;

    @Override
    protected List<SubFileTransferReq> buildSubFileTransferReqInternal(LendTransBo lendTransBo, Map<String, Object> facts) {

        String fileConfigKey = getFileConfigKey(facts);

        // 获取需要上传协议的code
        if (MapUtils.getObject(facts, fileConfigKey) == null) {
            log.info("buildSubFileTransferReqInternal未获取到协议模版信息==,{}", fileConfigKey);
            return null;
        }

        // 获取需要上传的资料信息
        Object uploadInfo = MapUtils.getObject(facts, fileConfigKey);
        List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs = JSONArray.parseArray(JSON.toJSONString(uploadInfo), SparklingStrategyOutBo.FileGenerateConfig.class);

        // 协议文件配置信息 fileNameKey：协议模板code fileNameValue：要传给资方定义的名称
        List<SparklingStrategyOutBo.FileNameConfig> fileNameConfigs = fileGenerateConfigs.stream()
                .filter(fileGenerateConfig -> UPLOAD_INFO_CONTRACT_KEY.equals(fileGenerateConfig.getFileType()))
                .findFirst()
                .map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs())
                .orElse(null);

        Map<String, String> fileNameMap = null;
        // 查询待传输的合同
        List<String> templateCodes = null;
        log.info("buildSubFileTransferReqInternal==,{}", JSONObject.toJSONString(fileNameConfigs));
        //新流程
        if (CollectionUtils.isEmpty(fileNameConfigs)) {
            // 兼容联合贷小贷授信订单信息为空的场景
            StageOrder stageOrder = queryStageOrder(lendTransBo.getBizSupport(), lendTransBo.getStageOrderNo(),
                    lendTransBo.getLendProcess(), lendTransBo.getLendForm(), lendTransBo.getDataJson());
            if (stageOrder == null) {
                throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "订单信息为空");
            }
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            List<SceneTemplateResp> templateRespList = buildContractLogs(lendTransBo, facts, creditInfo, stageOrder);
            if (CollectionUtils.isEmpty(templateRespList)) {
                log.info("buildSubFileTransferReqInternal[不存在需要上传资方的协议],{}", JSONObject.toJSONString(stageOrder));
                return null;
            }
            templateCodes = templateRespList.stream().map(SceneTemplateResp::getTemplateCode).collect(toList());
            fileNameMap = templateRespList.stream().collect(Collectors.toMap(SceneTemplateResp::getTemplateCode, SceneTemplateResp::getFundFileName));
            log.info("buildSubFileTransferReqInternal[协议信息],{},{}", JSONObject.toJSONString(fileNameMap), lendTransBo.getStageOrderNo());
        }
        //兼容老流程
        if (CollectionUtils.isNotEmpty(fileNameConfigs)) {
            // Map key:协议模板 value:需要定义的传输名称
            fileNameMap = fileNameConfigs.stream()
                    .collect(Collectors.toMap(SparklingStrategyOutBo.FileNameConfig::getFileNameKey, SparklingStrategyOutBo.FileNameConfig::getFileNameValue));
            // 查询待传输的合同
            templateCodes = new ArrayList<>(fileNameMap.keySet());
        }
        List<ContractLog> contractLogs = contractLogService.queryContractLogs(lendTransBo.getStageOrderNo(), templateCodes);
        boolean isFlag = Optional.ofNullable(lendTransBo.getSparklingStrategyOutBo())
                .map(SparklingStrategyOutBo::getFundConfiguration)
                .map(SparklingStrategyOutBo.FundConfiguration::isLendFailedNeedUploadFile)
                .orElse(false);
        // 判断协议是否异常
        boolean contractGenIsFinish = !isFlag && contractLogs.size() != templateCodes.size();
        if (contractGenIsFinish || contractLogs.stream().anyMatch(contractLog -> !ESignStateEnum.SUCCESS.name().equals(contractLog.getState()))) {
            throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传协议异常");
        }

        contractLogs.forEach(contractLog ->
                fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                        .bizSerial(lendTransBo.getBizSerial())
                        .stageOrderNo(lendTransBo.getStageOrderNo())
                        .fileType(TRANSFER_FILE_TYPE_CONTRACT)
                        .contractName(contractLog.getContractName())
                        .filePath(contractLog.getS3Path())
                        .build())
        );

        Map<String, String> finalFileNameMap = fileNameMap;
        return contractLogs.stream()
                .map(contractLog -> subFileTransferReq(contractLog.getS3Bucket(), contractLog.getS3Path(),
                        resolveValue(finalFileNameMap.get(contractLog.getContractName())), contractLog.getContractName()))
                .collect(toList());
    }

    public List<SceneTemplateResp> buildContractLogs(LendTransBo lendTransBo, Map<String, Object> facts, CreditInfo creditInfo, StageOrder stageOrder) {
        TemplateByStaticMappingRuleForm form = TemplateByStaticMappingRuleForm.builder().fromApp("hb")
                .banks(Lists.newArrayList(BankEnum.valueOf(lendTransBo.getBank()).toString()))
                .assetIds(Lists.newArrayList(lendTransBo.getAssetId()))
                .sceneCode("LOAN_STEP")
                .needGenerate(Boolean.TRUE)
                .scenePeriods(contractEsignGenerateService.buildScenePeriods(lendTransBo, facts, creditInfo, stageOrder))
                .guaranteeModels(Lists.newArrayList(stageOrder.getGuaranteeModel()))
                .build();

        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
        // 联合贷模式，默认非联合贷
        form.setJointModel(jointLoanService.isJointLoan(stageOrder.getStageOrderNo(), orderExtendBo) ? JointModelEnum.JOINT.name() : JointModelEnum.NOT_JOINT.name());
        // 权益模式判断
        form.setEquityModel(equityOrderService.ifUserEquity(lendTransBo) ? EquityModelEnum.HAS_EQUITY.name() : EquityModelEnum.NO_EQUITY.name());
        List<SceneTemplateResp> response = esignFeignDelegator.queryTemplatesByStaticMappingRule(form);
        if (CollectionUtils.isNotEmpty(response)) {
            List<SceneTemplateResp> templateList = response.stream().filter(o -> o.getFundFileName() != null && !"".equals(o.getFundFileName())).collect(toList());
            return templateList;
        }
        return null;
    }


    /**
     * 根据业务支持类型、订单号、放款处理参数和数据JSON对象查询分期订单信息。
     * 如果根据订单号未查询到订单，且满足联合贷授信业务条件，则尝试从数据JSON对象中获取联合贷分期订单信息。
     *
     * @param bizSupport   当前处理的业务类型，枚举类型
     * @param stageOrderNo 分期订单号
     * @param lendProcess  放款过程中的参数
     * @param dataJson     体系化取数结果，JSON对象
     * @return 分期订单信息，如果未查询到则返回null
     */
    private StageOrder queryStageOrder(BizSupportEnum bizSupport, String stageOrderNo, LendProcessParam lendProcess,
                                       LendForm lendForm, JSONObject dataJson) {
        // 根据分期订单号从服务中查询分期订单信息
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(stageOrderNo);
        // 如果未查询到订单，且当前业务为联合贷的授信业务
        if (order == null && jointLoanService.isJointLoan(lendProcess, lendForm) && BizSupportEnum.CREDIT.equals(bizSupport)) {
            // 从数据JSON对象中获取联合贷分期订单信息
            order = jointLoanService.queryJointLoanOrderFromJson(dataJson);
        }

        return order;
    }
}
