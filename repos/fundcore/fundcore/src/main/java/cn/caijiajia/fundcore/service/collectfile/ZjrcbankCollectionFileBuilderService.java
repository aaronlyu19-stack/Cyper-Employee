package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.FUND_CORE;

/**
 * Created by huangshimin on 2019-10-17.
 */
@Service
public class ZjrcbankCollectionFileBuilderService implements ICollectionFileBuilderService {

    private static final List<BizSupportEnum> CREDIT_IMAGE = Lists.newArrayList(BizSupportEnum.CREDIT, BizSupportEnum.CREDIT_PORTRAIT, BizSupportEnum.ID_CARD_CHANGE_NOTIFY);

    //    private static final List<StatusEnum> UNITE_STATUS = Lists.newArrayList(StatusEnum.FAIL, StatusEnum.SUCCESS);
    private static final Map<String, String> contractTypeMap;

    static {
        contractTypeMap = new HashMap<>();
        contractTypeMap.put("ZJRCBANK", "zjnsyh_wtdbht");
        contractTypeMap.put("ZJRCBANK_ZHX_FDB", "zjnsyh_wtdbht");
        contractTypeMap.put("ZJRCBANK_ZSPH", "ZJRCBANK.wtdbhtzsph");
        contractTypeMap.put("ZJRCBANK_XAHF", "ZJRCBANK.wtdbhtxahf");
        contractTypeMap.put("ZJRCBANK_XAHF_UNION", "ZJRCBANK.wtdbhtxahflhdb");
        contractTypeMap.put("ZJRCBANK_YLC_UNION", "ZJRCBANK.wtdbhtylc");
    }
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ESignConfigs eSignConfigs;

    @Override
    public List<SubFileTransferReq> builder(LendTransBo lendTransBo, JSONObject extraParam) {

        StringBuilder esignKey = new StringBuilder(lendTransBo.getBank());
        BizSupportEnum bizSupport = lendTransBo.getBizSupport();
        if (bizSupport != null) {
            esignKey.append(".").append(bizSupport.name());
        }

        /**
         * 身份证影像更新只需要身份证正反面
         */
        if (BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(bizSupport)) {
            List<SubFileTransferReq> subFileTransferReqs = new ArrayList<>();
            buildImageFile(lendTransBo, extraParam, subFileTransferReqs, lendTransBo.getLendProcess().getApplyNo());
            return subFileTransferReqs;
        }

        String contractSerial;
        List<String> contractTypeList = new ArrayList<>();
        //根据业务区分取那份协议
        if (BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
            contractSerial = lendTransBo.getLendForm().getStageOrderNo();
            contractTypeList.add("zjnsyh_grjkxy");
            contractTypeList.add("zjnsyh_wtkksqs");
        }else if(BizSupportEnum.LEND_END.equals(lendTransBo.getBizSupport())){
            if ("ZJRCBANK_ZSPH".equals(lendTransBo.getAssetId()) || "ZJRCBANK_XAHF".equals(lendTransBo.getAssetId())
                    || Objects.equals(lendTransBo.getAssetId(), "ZJRCBANK_YLC")) {
                String assetId = lendTransBo.getAssetId();
                if (Objects.equals(CutLineModelEnum.CUT_LINE_MODE_UNION.getModel(), lendTransBo.getGuaranteeModel())) {
                    assetId = assetId + ".UNION";
                }
                esignKey = new StringBuilder(lendTransBo.getBank()).append(".").append(assetId).append(".").append(bizSupport.name());
            }
            contractSerial = lendTransBo.getLendForm().getStageOrderNo();
            contractTypeList.add(contractTypeMap.get(Objects.equals(CutLineModelEnum.CUT_LINE_MODE_UNION.getModel(), lendTransBo.getGuaranteeModel()) ? lendTransBo.getAssetId() + "_UNION" : lendTransBo.getAssetId()));
        }else {
            contractSerial = lendTransBo.getLendForm().getUid();
            contractTypeList.add("zjnsyh_zxsqs");
        }
        List<ContractLog> uploadLogs = contractLogService.queryContractLogs(contractSerial, contractTypeList);

        if (lendTransBo.getLendProcess().getUserRegisterResult() != null
                && FUND_CORE.equals(lendTransBo.getLendProcess().getUserRegisterResult().getRefuseSource())) {
            return null;
        }

        if (BizSupportEnum.CREDIT_PORTRAIT.equals(bizSupport)
                && lendTransBo.getLendProcess().getUserRegisterResult() == null) {
            uploadLogs = new ArrayList<>();
        }
        List <ContractLog> contractSignLogs = Lists.newArrayList(uploadLogs);
        Map<String, EsignConfig.BankEsignMapping> eSignMappings = eSignConfigs.getESignMappings();
        EsignConfig.BankEsignMapping bankEsignMapping = eSignMappings.get(esignKey.toString());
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
        List<SubFileTransferReq> subFileTransferReqs = contractSignLogs.stream().filter(contractLog -> templateCode.contains(contractLog.getContractName())).map(log ->
                SubFileTransferReq.builder()
                        .s3Bucket(log.getS3Bucket())
                        .srcFileId(log.getS3Path())
                        //区分授信和借款的申请号
                        .dstFileName(String.format(templateInfo.get(log.getContractName()).getExactData(), CREDIT_IMAGE.contains(lendTransBo.getBizSupport()) ? lendTransBo.getLendProcess().getCreditApplyNo() : lendTransBo.getLendProcess().getApplyNo()))
                        .build()
        ).collect(Collectors.toList());

        //人行二次上传文件的时候，只需要上传协议。
        if (BizSupportEnum.CREDIT_PORTRAIT.equals(bizSupport) && CollectionUtils.isNotEmpty(subFileTransferReqs)) {
            return subFileTransferReqs;
        }
        buildImageFile(lendTransBo, extraParam, subFileTransferReqs, lendTransBo.getLendProcess().getCreditApplyNo());

        return subFileTransferReqs;

    }

    private void buildImageFile(LendTransBo lendTransBo, JSONObject extraParam, List<SubFileTransferReq> subFileTransferReqs, String applyNo) {
        //处理影像资料
        if (CREDIT_IMAGE.contains(lendTransBo.getBizSupport())) {
            String imageBucket = lendTransBo.getImageBucket();
            Map<String, String> imagesFile = lendTransBo.getImagesFile();
            for (String key : extraParam.keySet()) {
                if (!key.equals("fileName") && imagesFile.containsKey(key)) {

                    if (BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport())  && key.startsWith("live")) continue;

                    subFileTransferReqs.add(SubFileTransferReq.builder()
                            .s3Bucket(imageBucket)
                            .srcFileId(imagesFile.get(key))
                            .dstFileName(String.format(extraParam.getString(key), applyNo))
                            .build());
                }
            }
        }
    }
}
