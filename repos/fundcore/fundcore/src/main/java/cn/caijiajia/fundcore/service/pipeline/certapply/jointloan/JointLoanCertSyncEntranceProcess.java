package cn.caijiajia.fundcore.service.pipeline.certapply.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractInfoQueryReq;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.contract.common.resp.ContractCreatedQueryResp;
import cn.caijiajia.contract.common.resp.ContractCreatedResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.service.certdeal.data.CertDataInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standcert.repository.CertDataRepository;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

import static java.util.stream.Collectors.toList;

/**
 * 这是业务流的第一个节点
 *
 * 联合贷拉取资方签章完成的凭证，已经拉取回来，
 * 1.需要将凭证回灌到协议系统，根据contractSignLog判断，是否有待回灌的凭证
 * 2.将回灌成功的凭证或无需回灌的凭证，同步到小贷系统
 *
 * 下一步：JointLoanCertSecondReChargeProcess
 *
 * @author 黄士民
 * @date 2025/9/24 17:38
 */
@Slf4j
@Component
public class JointLoanCertSyncEntranceProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucketName;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private ContractFeignClient contractFeignClient;
    @Autowired
    private CertDataInfoService certDataInfoService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    protected CertDataRepository certDataRepository;

    private static final String INTERFACE_ID = "u.focusloanxd.cert.file";
    private static final String AUTH_DATE = "authDate";
    private static final String SIGN_DATE = "signDate";
    private static final String TEMPLATE_CODE = "templateCode";
    private static final String CREATE_DATE = "createdAt";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 从协议系统获取凭证code
        SceneTemplateResp sceneTemplateResp = jointLoanService.getJointLoanCertStaticMappingRule(lendTransBo, processContext.getFacts());
        if (sceneTemplateResp == null) {
            return createPausedProcessResult("查询协议系统模版code异常");
        }
        // 查询凭证信息
        CertDataInfo certDataInfo = certDataInfoService.queryOneCertDataInfo(lendTransBo.getCertTypeEnum().name(), lendTransBo.getStageOrderNo());
        if (certDataInfo == null || StringUtils.isBlank(certDataInfo.getTargetOssIndex())) {
            return createPausedProcessResult("回灌凭证到数禾未成功！");
        }
        // 从回灌表判断是否需要回灌系统
        ContractSignLog contractSignLog = contractSignLogService.queryContractSignLogByStatusAndType(lendTransBo.getStageOrderNo(),
                ESignStateEnum.INIT.name(), sceneTemplateResp.getTemplateCode());
        // 存在待回灌的凭证
        try {
            if (contractSignLog != null) {
                // 执行合同回灌
                doContractRecharge(lendTransBo, sceneTemplateResp.getTemplateCode(), certDataInfo.getTargetOssIndex());
            }
        } catch (Exception e) {
            return createPausedProcessResult("回灌凭证到协议系统异常！");
        }
        // 协议系统是否签章完成
        try {
            checkContractState(lendTransBo, sceneTemplateResp.getTemplateCode(), certDataInfo);
        } catch (Exception e) {
            return createPausedProcessResult("协议系统签章未完成！");
        }
        // 上传协议至小贷sftp
        try {
            doUploadContractToSftp(lendTransBo, sceneTemplateResp.getTemplateCode());
        } catch (Exception e) {
            return createPausedProcessResult("上传凭证文件至小贷SFTP异常！");
        }
        return createSuccessProcessResult();
    }

    private void checkContractState(LendTransBo lendTransBo, String templateCode, CertDataInfo certDataInfo) {
        ContractInfoQueryReq contractInfoQueryReq = ContractInfoQueryReq.builder()
                .uid(lendTransBo.getUid())
                .templateCodeList(Lists.newArrayList(templateCode))
                .bizSerial(lendTransBo.getStageOrderNo()).build();
        ContractCreatedQueryResp contractCreatedQueryResp = contractFeignClient.queryContractInfo(contractInfoQueryReq);
        if (contractCreatedQueryResp == null || CollectionUtils.isEmpty(contractCreatedQueryResp.getContractInfoList())
                || contractCreatedQueryResp.getContractInfoList().stream().anyMatch(c -> !"2".equals(c.getRechargeStatus()))) {
            {
                throw new RuntimeException("协议系统签章未完成！");
            }
        }

        // 把协议系统签章后的地址更新到表里
        ContractCreatedQueryResp.ContractInfo contractInfo = contractCreatedQueryResp.getContractInfoList().get(0);
        CertDataInfoBo updateBo = CertDataInfoBo.builder()
                .bucketName(contractBucketName)
                .targetOssIndex(contractInfo.getContractPath())
                .build();
        certDataRepository.updateCertData(updateBo, certDataInfo.getId());
        // 参数填充到dataJson中
        JSONObject contractParam = new JSONObject();
        contractParam.put(SIGN_DATE, contractInfo.getSignDate());
        contractParam.put(AUTH_DATE, contractInfo.getAuthDate());
        contractParam.put(CREATE_DATE, new Date());
        contractParam.put(TEMPLATE_CODE, contractInfo.getTemplateCode());
        // key为上传给资方的sftp的文件名，value是具体的参数
        lendTransBo.getDataJson().put(templateCode + ".pdf", contractParam);

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 将合同上传到sftp
     *
     * @param lendTransBo lendTransBo
     * @param templateCode templateCode
     */
    private void doUploadContractToSftp(LendTransBo lendTransBo, String templateCode) {
        CertDataInfo certDataInfo = certDataInfoService.queryOneCertDataInfo(lendTransBo.getCertTypeEnum().name(), lendTransBo.getStageOrderNo());
        Map<String, Object> extField = new HashMap<>();
        extField.put("lendApplyNo", lendTransBo.getLendApplyNo());
        extField.put("bizDate", new Date());
        extField.put("certType", lendTransBo.getCertTypeEnum().name());
        List<SubFileTransferReq> subFileTransferReqList = new ArrayList<>();
        // 创建子文件传输请求并添加到列表中
        subFileTransferReqList.add(fileGwTransferAdapter.subFileTransferReq(contractBucketName, certDataInfo.getTargetOssIndex(), templateCode + ".pdf"
                , templateCode));
        FileGwTransferReq req = FileGwTransferReq.builder()
                .bizSerial(UUID.randomUUID().toString())
                .interfaceId(INTERFACE_ID)
                .extField(extField)
                .srcPath(certDataInfo.getTargetOssIndex())
                .subFileTransferReqs(subFileTransferReqList)
                .build();

        // 记录文件网关请求内容
        log.info("FundFileGw2CertFileProcessor,文件网关请求内容：{}", JSON.toJSONString(req));
        // 发送文件传输请求并接收响应
        FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(req);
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
            throw new RuntimeException("请求异常网关返回为空！");
        }

    }

    /**
     * 执行合同回灌
     *
     * @param lendTransBo lendTransBo bo
     * @param templateCode templateCode
     * @param filePath filePath
     */
    private void doContractRecharge(LendTransBo lendTransBo, String templateCode, String filePath) {
        ContractCreatedResp contractCreatedResp = contractFeignClient.contractRecharge(
                ContractRechargeReq.builder().orderNo(lendTransBo.getStageOrderNo())
                        .uid(lendTransBo.getUid())
                        .bucketName(bucketName)
                        .contractInfoList(buildContractInfoList(templateCode, filePath)).build());
        if (contractCreatedResp != null) {
            //更新回灌协议状态
            ContractSignLog contractSignLog = new ContractSignLog();
            contractSignLog.setContractStatus(ESignStateEnum.SUCCESS.name());
            contractSignLog.setContractPath(filePath);
            contractSignLogService.updateContractSignLogByOrderNo(lendTransBo.getStageOrderNo(), templateCode, contractSignLog);
            return;
        }
        throw new RuntimeException("回灌凭证到协议系统异常！");
    }

    /**
     * 建立合同信息列表
     *
     * @param templateCode templateCode
     * @param filePath filePath
     * @return {@link List }<{@link ContractRechargeReq.ContractInfo }>
     */
    private List<ContractRechargeReq.ContractInfo> buildContractInfoList(String templateCode, String filePath) {
        List<ContractRechargeReq.ContractInfo> contractInfoList = Lists.newArrayList();
        ContractRechargeReq.ContractInfo contractInfo = ContractRechargeReq.ContractInfo.builder()
                .templateCode(templateCode)
                .filePath(filePath)
                .build();
        contractInfoList.add(contractInfo);
        return contractInfoList;
    }

}
