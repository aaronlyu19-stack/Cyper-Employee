package cn.caijiajia.fundcore.service.standard.infoupload.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractQuerySnapshotsReq;
import cn.caijiajia.contract.common.resp.ContractSnapshotResponse;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.PropertyPlaceholderHelper;
import org.springframework.util.SystemPropertyUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author huchen
 */
@Service
@Slf4j
public class FundStandardRepayFileTransferProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private Configs configs;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private ContractFeignClient contractFeignClient;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    private static final PropertyPlaceholderHelper HELPER = new PropertyPlaceholderHelper(SystemPropertyUtils.PLACEHOLDER_PREFIX,
            SystemPropertyUtils.PLACEHOLDER_SUFFIX);
    private static final String CONTRACT_TYPES = "contractTypes";
    private static final String BANK_ENTRUST_DEDUCT = "BANK_ENTRUST_DEDUCT";

    private static final String CONTRACT_APPLY_NO = "contractApplyNo";
    private static final String REPAY_APPLY_NO = "repayApplyNo";
    private static final String APPLY_DATE = "applyDate";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            List<FileGwTransferReq> reqs = buildFileTransferReq(repayTransBo);
            if (CollectionUtils.isEmpty(reqs)) {
                return createSuccessProcessResult();
            }
            for (FileGwTransferReq req : reqs) {
                FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(req);
                if (fileGwTransferResp == null
                        || !fileGwTransferResp.isAccept()
                        || !"2000".equals(fileGwTransferResp.getCode())) {
                    return createPausedProcessResult(fileGwTransferResp != null
                            ? fileGwTransferResp.getDesc() : "请求异常网关返回为空");
                }
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款文件传输异常", e);
            return createPausedProcessResult("还款文件传输异常");
        }
    }

    private List<FileGwTransferReq> buildFileTransferReq(RepayTransBo repayTransBo) {
        List<SubFileTransferReq> totalSubReqs = buildSubFileTransferReq(repayTransBo);
        // 如果没有需要上传的文件，就返回空
        if (CollectionUtils.isEmpty(totalSubReqs)) {
            return Lists.newArrayList();
        }
        BizSupportEnum bizSupport = repayTransBo.getBizSupport();
        HashMap<String, Object> extFields = Maps.newHashMap();
        extFields.put(REPAY_APPLY_NO, repayTransBo.getRepayApplyNo());
        extFields.put(APPLY_DATE, DateUtils.dateToString(repayTransBo.getRepayStartTime(), DateStyle.YYYY_MM_DD));
        extFields.put(CONTRACT_APPLY_NO, repayTransBo.getSyncContractNoApplyNo());
        List<FileGwTransferReq> transferReqs = new ArrayList<>();
        for (SubFileTransferReq req : totalSubReqs) {
            String outputKey = req.getSrcFileExt();
            String subInterfaceId = configs.getLendFileTranserConfig().get(repayTransBo.getBank() + "." + bizSupport.name() + "." + outputKey);
            FileGwTransferReq fileGwTransferReq = FileGwTransferReq.builder()
                    .bizSerial(repayTransBo.getBizSerial())
                    .interfaceId(subInterfaceId)
                    .srcPath(req.getSrcFileId())
                    .subFileTransferReqs(Lists.newArrayList(req))
                    .extField(extFields)
                    .build();
            log.info("多interfaceId--transfer interfaceId = {},fileGwTransferReq = {}", subInterfaceId, JSON.toJSONString(fileGwTransferReq));
            transferReqs.add(fileGwTransferReq);
        }
        return transferReqs;
    }

    @SuppressWarnings("unchecked")
    private List<SubFileTransferReq> buildSubFileTransferReq(RepayTransBo repayTransBo) {
        Properties properties = new Properties();
        properties.setProperty(CONTRACT_APPLY_NO, repayTransBo.getSyncContractNoApplyNo());
        properties.setProperty(REPAY_APPLY_NO, repayTransBo.getRepayApplyNo());
        JSONObject dataJson = obtainDataFlowService.obtainDate(repayTransBo.getBank() + "/" + repayTransBo.getBizSupport().name(),
                ObtainTypeEnum.COLLECTION_FILE_UPLOAD, repayTransBo);
        boolean haveContractTypes = configs.getBankProperties().containsKey(CONTRACT_TYPES);
        ContractQuerySnapshotsReq req = new ContractQuerySnapshotsReq();
        req.setUid(repayTransBo.getUid());
        req.setBizSerial(repayTransBo.getOrderNo());
        if (haveContractTypes) {
            req.setContractTypes(configs.getBankProperties().get(CONTRACT_TYPES).containsKey(repayTransBo.getBank())
                    ? (List<String>) configs.getBankProperties().get(CONTRACT_TYPES).get(repayTransBo.getBank())
                    : (List<String>) configs.getBankProperties().get(CONTRACT_TYPES).get("default"));
        } else {
            req.setContractTypes(Lists.newArrayList(BANK_ENTRUST_DEDUCT));
        }
        List<ContractSnapshotResponse> contractSnapshotResponses = contractFeignClient.querySnapshotsInfoByRule(req);
        contractSnapshotResponses = contractSnapshotResponses.stream()
                .filter(contract -> Objects.equals(contract.getBank(), repayTransBo.getBank()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(contractSnapshotResponses)) {
            return Lists.newArrayList();
        }
        return contractSnapshotResponses.stream()
                .map(contractLog -> subFileTransferReq(contractLog.getBucketName(), contractLog.getFilePath(),
                        resolveValue(dataJson.getString(contractLog.getTemplateCode()), properties), contractLog.getTemplateCode()))
                .collect(Collectors.toList());
    }

    protected String resolveValue(String rawString, Properties properties) {
        return HELPER.replacePlaceholders(rawString, properties);
    }

    protected SubFileTransferReq subFileTransferReq(String imageBucket, String fileId, String detFileName, String srcFileExt) {
        return SubFileTransferReq.builder()
                .s3Bucket(imageBucket)
                .srcFileId(fileId)
                .dstFileName(detFileName)
                .srcFileExt(srcFileExt)
                .build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
