package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2020-02-11.
 */
@Slf4j
@Service
public class HamibankCollectionFileBuilderService implements ICollectionFileBuilderService {

    private static final List<String> CREDIT_FILE = Lists.newArrayList("hmyh_zxsqs");

    private static final List<String> LEND_FILE = Lists.newArrayList("hmyh_bzjzyht","hmyh_jkht","hmyh_wthksqs");

    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public List<SubFileTransferReq> builder(LendTransBo lendTransBo, JSONObject extraParam) {

        BizSupportEnum bizSupport = lendTransBo.getBizSupport();

        List<SubFileTransferReq> subFileTransferReqs = new ArrayList<>();
        switch (bizSupport) {
            case UPLOAD_IMAGES_FILE:
                subFileTransferReqs = buildImagesParam(lendTransBo, extraParam);
                break;
            case UPLOAD_CREDIT_FILE:
            case UPLOAD_LEND_FILE:
            case LEND:
                subFileTransferReqs = buildContract(lendTransBo, extraParam);
                break;
            default:
        }

        return subFileTransferReqs;
    }

    private List<SubFileTransferReq> buildContract(LendTransBo lendTransBo, JSONObject extraParam) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        BizSupportEnum bizSupport = lendTransBo.getBizSupport();
        StringBuilder tempKey = new StringBuilder(lendTransBo.getBank());

        List<String> contractTypes;
        String contractSerial;
        String esignKey = tempKey.append(".").append(bizSupport.name()).toString();
        String applyDay;
        String applyNo;
        if (BizSupportEnum.UPLOAD_CREDIT_FILE.equals(bizSupport)) {
            contractTypes = CREDIT_FILE;
            contractSerial = uid;
            CreditInfo info = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            applyDay = DateUtils.dateToString(info.getCreditAt(), DateStyle.YYYYMMDD);
            applyNo = info.getRsv1();
        } else {
            String stageOrderNo = lendForm.getStageOrderNo();
            contractTypes = LEND_FILE;
            contractSerial = stageOrderNo;
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
            applyDay = DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD);
            applyNo = order.getTransSerial();
        }

        List<ContractLog> contractLogs = contractLogService.queryContractLogs(contractSerial, contractTypes);
        Map<String, EsignConfig.BankEsignMapping> eSignMappings = eSignConfigs.getESignMappings();
        EsignConfig.BankEsignMapping bankEsignMapping = eSignMappings.get(esignKey);
        List<String> zjBankId = bankEsignMapping.getInterfaceId();
        Map<String,EsignConfig.BankEsignInfo> templateInfo= Maps.newHashMap();
        List<String> templateCode= Lists.newArrayList();
        eSignConfigs.getESignInfos().forEach((key,value) -> {
            if (zjBankId.contains(key)) {
                templateInfo.put(value.getTemplateCode(),value);
                templateCode.add(value.getTemplateCode());
            }
        });

        //处理合同
        List<SubFileTransferReq> subFileTransferReqs = contractLogs.stream().filter(contractLog -> templateCode.contains(contractLog.getContractName())).map(log ->
                SubFileTransferReq.builder()
                        .s3Bucket(log.getS3Bucket())
                        .srcFileId(log.getS3Path())
                        .dstFileName(String.format(templateInfo.get(log.getContractName()).getExactData(), applyNo))
                        .srcFileExt(applyDay)
                        .build()
        ).collect(Collectors.toList());
        return subFileTransferReqs;
    }

    private List<SubFileTransferReq> buildImagesParam(LendTransBo lendTransBo, JSONObject extraParam) {
        CreditInfo info = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        String applyDay = DateUtils.dateToString(info.getCreditAt(), DateStyle.YYYYMMDD);
        List<SubFileTransferReq> subFileTransferReqs = new ArrayList<>();
        String imageBucket = lendTransBo.getImageBucket();
        Map<String, String> imagesFile = lendTransBo.getImagesFile();
        for (String key : extraParam.keySet()) {
            if (!key.equals("fileName") && imagesFile.containsKey(key)) {
                subFileTransferReqs.add(SubFileTransferReq.builder()
                        .s3Bucket(imageBucket)
                        .srcFileId(imagesFile.get(key))
                        .dstFileName(String.format(extraParam.getString(key), info.getRsv1()))
                        .srcFileExt(applyDay)
                        .build());
            }
        }

        return subFileTransferReqs;
    }
}
