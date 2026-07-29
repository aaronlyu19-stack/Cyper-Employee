package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2021-04-21.
 */
@Service
public class YgxjcfcCollectionFileBuilderService implements ICollectionFileBuilderService {

    private static final List<String> CREDIT_CONTRACT_CODE = Lists.newArrayList("YGXJCFC.grzxsqs", "YGXJCFC.grxxsysqs", "YGXJCFC.mgxxclsqs");

    private static final List<String> YGXJCFC_ASSETID = Lists.newArrayList("YGXJCFC", "YGXJCFC_ZHX_FDB");

    private static final List<String> LEND_CONTRACT_CODE = Lists.newArrayList("YGXJCFC.wtdbht", "YGXJCFC.wtdbhtzsph", "YGXJCFC.wtdbhtylc", "YGXJCFC.zdhkxy", "YGXJCFC.grxfdkht", "YGXJCFC.sddzqrs");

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
        LendForm lendForm = lendTransBo.getLendForm();

        List<ContractLog> contractLogs;
        String esignKey;
        String applyDay;
        if (BizSupportEnum.CREDIT.equals(bizSupport)) {
            contractLogs = contractLogService.queryContractLogs(lendTransBo.getStageOrderNo(), CREDIT_CONTRACT_CODE);
            esignKey = lendTransBo.getBank() + "." + bizSupport.name();
            CreditInfo info = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            // 存放授信成功时间
            applyDay = DateUtils.dateToString(info.getCreditAt(), DateStyle.YYYYMMDD);

        } else {
            contractLogs = contractLogService.queryContractLogs(lendTransBo.getStageOrderNo(), LEND_CONTRACT_CODE);
            esignKey = lendTransBo.getBank() + "." + (YGXJCFC_ASSETID.contains(lendForm.getAssetId()) ? "" : lendForm.getAssetId() + ".") + bizSupport.name();
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
            applyDay = DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD);
        }

        return buildUploadFileList(lendTransBo, esignKey, contractLogs, applyDay, extraParam);
    }

    private List<SubFileTransferReq> buildUploadFileList(LendTransBo lendTransBo, String esignKey, List<ContractLog> contractLogs, String applyDay, JSONObject extraParam) {
        // 需要传输的协议code
        List<String> templateCode = Lists.newArrayList();

        // 对应阶段需要生成的协议
        List<String> interfaceIds = eSignConfigs.getESignMappings().get(esignKey).getInterfaceId();
        eSignConfigs.getESignInfos().forEach((key, value) -> {
            if (interfaceIds.contains(key)) {
                templateCode.add(value.getTemplateCode());
            }
        });

        //处理合同
        List<SubFileTransferReq> subFileTransferReqs = contractLogs.stream().filter(contractLog -> templateCode.contains(contractLog.getContractName())).map(log ->
                SubFileTransferReq.builder()
                        .s3Bucket(log.getS3Bucket())
                        .srcFileId(log.getS3Path())
                        .dstFileName(extraParam.getString(log.getContractName()))
                        .srcFileExt(applyDay)
                        .build()
        ).collect(Collectors.toList());


        if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
            buildImages(lendTransBo, extraParam, subFileTransferReqs);
        }

        return subFileTransferReqs;
    }

    private List<SubFileTransferReq> buildImages(LendTransBo lendTransBo, JSONObject extraParam, List<SubFileTransferReq> subFileTransferReqs) {
        String imageBucket = lendTransBo.getImageBucket();
        Map<String, String> imagesFile = lendTransBo.getImagesFile();
        for (String key : extraParam.keySet()) {
            if (!key.equals("fileName") && imagesFile.containsKey(key)) {
                subFileTransferReqs.add(SubFileTransferReq.builder()
                        .s3Bucket(imageBucket)
                        .srcFileId(imagesFile.get(key))
                        .dstFileName(extraParam.getString(key))
                        .build());
            }
        }
        return subFileTransferReqs;
    }
}
