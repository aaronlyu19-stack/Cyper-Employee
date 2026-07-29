package cn.caijiajia.fundcore.service.fundcore.esign.jointloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.focusloan.CreditForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.constant.ScenePeriodsEnum;
import cn.caijiajia.contract.common.resp.ContractCreatedQueryResp;
import cn.caijiajia.contract.common.resp.ContractSnapshotResponse;
import cn.caijiajia.esign.common.bo.StaticMappingRuleResp;
import cn.caijiajia.esign.common.enums.EquityModelEnum;
import cn.caijiajia.esign.common.enums.JointModelEnum;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Splitter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

/**
 * 联合贷协议，传给小贷入口
 *
 * @author 黄士民
 * @date 2025/6/13 11:02
 */
@Service
public class JointLoanContractEntranceProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private ContractSystemService contractSystemService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    // 定义场景周期的键名，用于从规则中获取场景周期信息
    private static final String SCENE_PERIOD = "scenePeriod";
    // 牵头行授信环节文件网关ID
    private static final String LEAD_BANK_CREDIT_FILE_GW_ID = "u.focusloanxd.credit.file";
    // 牵头行放款环节文件网关ID
    private static final String LEAD_BANK_LEND_FILE_GW_ID = "u.focusloanxd.lend.file";

    // 业务支持类型与场景周期枚举名称列表的映射
    private static final Map<BizSupportEnum, List<String>> bizSupportMap = new HashMap<>();

    static {
        // 初始化放款业务支持的场景周期枚举名称列表
        bizSupportMap.put(BizSupportEnum.LEND, Lists.newArrayList(ScenePeriodsEnum.LEND_BANK_AS.name(), ScenePeriodsEnum.LEND_BANK_AF.name(), ScenePeriodsEnum.LEND_BANK_B.name()));
        // 初始化授信业务支持的场景周期枚举名称列表
        bizSupportMap.put(BizSupportEnum.CREDIT, Lists.newArrayList(ScenePeriodsEnum.CREDIT_BANK_AS.name(), ScenePeriodsEnum.CREDIT_BANK_AF.name(), ScenePeriodsEnum.CREDIT_BANK_B.name()));
    }

    /**
     * 执行具体的业务流程操作
     *
     * @param processContext 流程上下文对象
     * @param lendTransBo    放款交易业务对象
     * @return 流程执行结果
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 获取当前业务支持类型
        BizSupportEnum bizSupport = lendTransBo.getBizSupport();
        LendForm lendForm = lendTransBo.getLendForm();
        // 权益
        String equityModel = lendForm.isHasUsedEquity() ? EquityModelEnum.HAS_EQUITY.name() : EquityModelEnum.NO_EQUITY.name();
        // 优先查询放款环节需要的协议规则
        List<StaticMappingRuleResp> ruleRespList = contractSystemService.queryStaticMappingRuleTemplates(Lists.newArrayList(lendTransBo.getBank()),
                Lists.newArrayList(lendTransBo.getAssetId()), "LOAN_STEP", JointModelEnum.JOINT.name(), equityModel);
        // 若未获取到协议规则，返回暂停流程结果
        if (CollectionUtils.isEmpty(ruleRespList)) {
            return createPausedProcessResult("未获取到协议");
        }

        // 根据业务支持类型获取对应的场景周期枚举名称列表
        List<String> scenePeriodsEnums = bizSupportMap.get(bizSupport);

        // 根据环节，获取对应的协议模版code，多个code以逗号分隔
        String templateCodes = ruleRespList.stream()
                .filter(v -> MapUtils.isNotEmpty(v.getRule())
                        && StringUtils.isNotBlank(v.getRule().get(SCENE_PERIOD))
                        && Objects.equals(v.getFixed(), Boolean.FALSE)
                        && scenePeriodsEnums.contains(v.getRule().get(SCENE_PERIOD)))
                .map(StaticMappingRuleResp::getTemplateCodes)
                .collect(Collectors.joining(","));

        // 若未获取到协议模版code，返回暂停流程结果
        if (StringUtils.isBlank(templateCodes)) {
            return createPausedProcessResult("未获取到协议code");
        }

        // 将逗号分隔的协议模版code字符串转换为列表
        List<String> templateCodeList = Splitter.on(",").splitToList(templateCodes);

        // 查询合同基础信息，包含了联合贷资方文件名
        ContractCreatedQueryResp contractCreatedQueryResp = contractSystemService.queryContractInfo(lendTransBo.getUid(), templateCodeList, lendTransBo.getStageOrderNo());
        // 查询合同快照信息，需要协议最新的oss地址路径
        List<ContractSnapshotResponse> contractSnapshotResponses = contractSystemService.queryContractSnapshotsInfo(lendTransBo.getUid(), lendTransBo.getStageOrderNo(), templateCodeList);
        // 若未获取到合同快照信息或合同创建信息，返回暂停流程结果
        if (CollectionUtils.isEmpty(contractSnapshotResponses) || contractCreatedQueryResp == null || CollectionUtils.isEmpty(contractCreatedQueryResp.getContractInfoList())) {
            return createPausedProcessResult("未获取到协议");
        }

        // 将合同快照信息按模版code进行映射
        Map<String, ContractSnapshotResponse> contractSnapshotResponseMap = contractSnapshotResponses.stream().collect(toMap(ContractSnapshotResponse::getTemplateCode, Function.identity()));
        // 获取合同创建信息列表
        List<ContractCreatedQueryResp.ContractInfo> contractList = contractCreatedQueryResp.getContractInfoList();

        // 过滤出联合贷资方文件名为非空的合同信息
        List<ContractCreatedQueryResp.ContractInfo> contractInfos = contractList.stream()
                .filter(c -> StringUtils.isNotBlank(c.getUnionFundFileName()))
                .toList();

        // 若为放款业务且存在协议未回灌完成的情况，返回暂停流程结果
        if (BizSupportEnum.LEND == bizSupport && contractInfos.stream().anyMatch(c -> !"2".equals(c.getRechargeStatus()))) {
            return createPausedProcessResult("协议未回灌完成");
        }

        // 创建子文件传输请求列表
        List<SubFileTransferReq> subFileTransferReqList = new ArrayList<>();
        contractInfos.forEach(c -> {
            // 获取对应模版code的合同快照信息
            ContractSnapshotResponse contractSnapshotResponse = contractSnapshotResponseMap.get(c.getTemplateCode());
            // 优先使用filePath2，若为空则使用filePath，filePath2是回灌后的文件地址，filePath是回灌前的文件地址
            String path = StringUtils.isNotBlank(contractSnapshotResponse.getFilePath2()) ? contractSnapshotResponse.getFilePath2() : contractSnapshotResponse.getFilePath();

            // 若联合贷资方文件名不为空，将合同信息放入放款交易业务对象的数据JSON中
            Optional.ofNullable(c.getUnionFundFileName()).ifPresent(fundName -> lendTransBo.getDataJson().put(fundName, c));
            // 创建子文件传输请求并添加到列表中
            subFileTransferReqList.add(fileGwTransferAdapter.subFileTransferReq(contractSnapshotResponse.getBucketName(), path,
                    c.getUnionFundFileName(), c.getTemplateCode()));
        });

        // 同步该笔订单的人行和资信协议
        List<ContractSnapshotResponse> peopleContractCodes = contractSystemService.queryContractSnapshotsInfo(lendForm.getUid(), lendForm.getStageOrderNo(), getPeopleContractTemplateCodes());
        if (CollectionUtils.isNotEmpty(peopleContractCodes)) {
            peopleContractCodes.forEach(c -> {
                String fundFileName = c.getTemplateCode() + ".pdf";
                subFileTransferReqList.add(fileGwTransferAdapter.subFileTransferReq(c.getBucketName(), c.getFilePath(),
                        fundFileName, c.getTemplateCode()));
                lendTransBo.getDataJson().put(fundFileName, c);
            });
        }

        // 设置放款交易业务对象的合同名称列表
//        lendTransBo.setContractNames(contractInfos.stream().map(ContractCreatedQueryResp.ContractInfo::getTemplateCode).collect(Collectors.toList()));

        // 根据业务支持类型选择对应的文件网关ID
        String interfaceId = BizSupportEnum.LEND == bizSupport ? LEAD_BANK_LEND_FILE_GW_ID : LEAD_BANK_CREDIT_FILE_GW_ID;
        // 创建扩展字段映射
        Map<String, Object> extField = new HashMap<>();
        extField.put("lendApplyNo", lendTransBo.getLendApplyNo());
        extField.put("bizDate", DateUtils.dateToString(lendTransBo.getBizDate() == null ? new Date() : lendTransBo.getBizDate(), DateStyle.YYYYMMDD));
        extField.put("creditApplyNo", lendTransBo.getCreditApplyNo());

        // 执行文件传输操作
        FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.fileTransfer(lendTransBo.getBizSerial(), interfaceId, subFileTransferReqList, extField);
        if (fileGwTransferResp.isAccept()) {
            // 若文件传输成功，设置放款流程的目标路径
            lendTransBo.getLendProcess().setDstPath(fileGwTransferResp.getDstPath());
            // 获取传输文件的文件名列表并设置到放款交易业务对象中
            List<String> fileNames = subFileTransferReqList.stream()
                    .map(SubFileTransferReq::getDstFileName)
                    .collect(toList());
            lendTransBo.setContractNames(fileNames);
        } else {
            // 若文件传输失败，返回暂停流程结果
            return createPausedProcessResult("请求异常网关返回未空");
        }

        // 文件传输成功，返回成功流程结果
        return createSuccessProcessResult();
    }



    /**
     * 获取订单人行和资信协议模板code
     *
     * @return
     */
    private List<String> getPeopleContractTemplateCodes() {
        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(BankEnum.FOCUS_LOAN_XD.name());
        return Splitter.on(",").splitToList(bankInfoConfig.getNeedUploadCreditContractList());
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
