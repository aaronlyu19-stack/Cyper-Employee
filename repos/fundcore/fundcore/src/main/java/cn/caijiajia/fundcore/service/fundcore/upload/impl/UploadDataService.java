package cn.caijiajia.fundcore.service.fundcore.upload.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.FenqileUploadFileResult;
import cn.caijiajia.fundcore.bo.common.SrcbUploadFileResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.upload.IUploadDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.pipeline.v2.esign.EsignHelperService;
import cn.caijiajia.fundcore.service.standard.bo.FileUploadResult;
import cn.caijiajia.fundcore.util.CompressPictureUtil;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.utils.crypto.Base64Utils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2019-05-22.
 */
@Slf4j
@Component
public class UploadDataService implements IUploadDataService {

    @Autowired
    private S3Service s3Service;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;
    @Autowired
    private ObtainImageInfoService obtainImageInfoService;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private EsignHelperService esignHelperService;
    @Autowired
    private ESignConfigs eSignConfigs;

    private static CompressPictureUtil compressPictureUtil = new CompressPictureUtil();

    @Override
    public CreditApplyResult uploadData(LendForm lendForm, JSONObject object, CreditApplyResult creditResult) {

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditResult.getApplyNo());
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, object);
        return fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA, JSONObject.toJSONString(dataJson), CreditApplyResult.class);
    }

    @Override
    public CreditApplyResult uploadData(LendForm lendForm, UploadFaceImageInfoBo uploadFaceImageInfoBo) {
        try {
            JSONObject dataJson = new JSONObject();
            String bankSupport = lendForm.getBank();
            ImageInfoResp rsp = obtainImageInfoService.getImageInfo(lendForm.getUid());
//        if(!faceFileExist(rsp)){
//            return CreditApplyResult.builder().status(StatusEnum.FAIL).retMsg("S3影像资料不存在").build();
//        }
            List<JSONObject> uploadFaceImages = getFaceFilesTest(rsp);
            if (CollectionUtils.isEmpty(uploadFaceImages)) {
                return CreditApplyResult.builder().status(StatusEnum.FAIL).retMsg("S3影像资料不存在").build();
            }
            uploadFaceImageInfoBo.setUploadFaceImages(uploadFaceImages);


            JSONObject uploadFaceImageInfoJson = JSONObject.parseObject(JSONObject.toJSONString(uploadFaceImageInfoBo));
            dataJson.put(GwParamKeyConstant.APPLY_NO, uploadFaceImageInfoBo.getApplyNo());
            dataJson.put(GwParamKeyConstant.BANK, bankSupport);
            dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
            dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
            dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSON(lendForm));
            dataJson.put(GwParamKeyConstant.DATA, uploadFaceImageInfoJson);
//            log.info("中原消金影像上传影像 applyNo={}, bank={}, imageCount={}",
//                    uploadFaceImageInfoBo.getApplyNo(), bankSupport, uploadFaceImages.size());
            return fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA, JSONObject.toJSONString(dataJson), CreditApplyResult.class);
        } catch (Exception e) {
            log.warn("中原消金影像上传异常", e);
            return CreditApplyResult.builder().status(StatusEnum.FAIL).retMsg("S3影像资料拉取异常").build();
        }
    }


    public SrcbUploadFileResult uploadDataForSRCB(LendForm lendForm, UploadFaceImageInfoBo uploadFaceImageInfoBo, CreditApplyResult creditResult) {
        JSONObject dataJson = new JSONObject();
        String bankSupport = lendForm.getBank();
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(lendForm.getUid());
        try {
            List<JSONObject> uploadFaceImages = getFaceFiles(rsp);
            if (CollectionUtils.isEmpty(uploadFaceImages)) {
                return SrcbUploadFileResult.builder().status(StatusEnum.FAIL).retMsg("S3影像资料不存在").build();
            }
            Map<String, String> token = new HashMap<>();
            for (JSONObject object : uploadFaceImages) {
                uploadFaceImageInfoBo.setUploadFaceImages(Collections.singletonList(object));
                JSONObject uploadFaceImageInfoJson = JSONObject.parseObject(JSONObject.toJSONString(uploadFaceImageInfoBo));
                dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
                dataJson.put(GwParamKeyConstant.BANK, bankSupport);
                dataJson.put(GwParamKeyConstant.TIMESTAMP, String.valueOf(DateUtils.getCurrentTimestamp()));
                dataJson.put(GwParamKeyConstant.MERCHANT_NO, configs.getBankMerchantNoConfig().get(bankSupport));
                dataJson.put(GwParamKeyConstant.DATA, uploadFaceImageInfoJson);
                dataJson.put(GwParamKeyConstant.CREDIT_RESULT, JSONObject.toJSON(creditResult));
                SrcbUploadFileResult srcbUploadFileResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA, JSONObject.toJSONString(dataJson), SrcbUploadFileResult.class);
                if (srcbUploadFileResult == null) {
                    return null;
                }
                if (StatusEnum.SUCCESS.equals(srcbUploadFileResult.getStatus())) {
                    token.putAll(srcbUploadFileResult.getToken());
                } else {
                    return srcbUploadFileResult;
                }
            }

            return SrcbUploadFileResult.builder().status(StatusEnum.SUCCESS).token(token).build();

        } catch (Exception e) {
            log.warn(lendForm.getStageOrderNo() + "订单影像上传异常", e);
            return null;
        }

    }

    public FenqileUploadFileResult uploadDataForFenqile(LendForm lendForm, UploadFaceImageInfoBo uploadFaceImageInfoBo, String type) {
        JSONObject dataJson = new JSONObject();
        String bankSupport = lendForm.getBank();
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(lendForm.getUid());
        try {
            List<JSONObject> uploadFaceImages = getFaceFilesFenqile(rsp, type);
            if (CollectionUtils.isEmpty(uploadFaceImages)) {
                return FenqileUploadFileResult.builder().status(StatusEnum.FAIL).retMsg("S3影像资料不存在").build();
            }
            //文件路径
            Map<String, String> srcPaths = new HashMap<>();
            for (JSONObject object : uploadFaceImages) {
                uploadFaceImageInfoBo.setUploadFaceImages(Collections.singletonList(object));
                JSONObject uploadFaceImageInfoJson = JSONObject.parseObject(JSONObject.toJSONString(uploadFaceImageInfoBo));
                dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
                dataJson.put(GwParamKeyConstant.BANK, bankSupport);
                dataJson.put(GwParamKeyConstant.DATA, uploadFaceImageInfoJson);
                dataJson.put(GwParamKeyConstant.UID, lendForm.getUid());
                FenqileUploadFileResult fenqileUploadFileResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_FILE,
                        JSONObject.toJSONString(dataJson), FenqileUploadFileResult.class);
                if (fenqileUploadFileResult == null) {
                    return null;
                }
                if (StatusEnum.SUCCESS.equals(fenqileUploadFileResult.getStatus())) {
                    srcPaths.putAll(fenqileUploadFileResult.getSrcPaths());
                } else {
                    return fenqileUploadFileResult;
                }
            }
            return FenqileUploadFileResult.builder().status(StatusEnum.SUCCESS).srcPaths(srcPaths).build();
        } catch (Exception e) {
            log.warn(lendForm.getStageOrderNo() + "订单影像上传异常", e);
            return null;
        }
    }

    public FileUploadResult uploadDataForSyxj(LendTransBo lendTransBo, UploadFaceImageInfoBo uploadFaceImageInfoBo) {
        JSONObject dataJson = new JSONObject();
        LendForm lendForm = lendTransBo.getLendForm();
        String bankSupport = lendForm.getBank();
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(lendForm.getUid());
        try {
            List<JSONObject> uploadFaceImages = new ArrayList<>();
            List<JSONObject> imageList = getFaceFiles(rsp);
            if (CollectionUtils.isNotEmpty(imageList)) {
                uploadFaceImages.addAll(imageList);
            }

            List<JSONObject> contractList = getContractFiles(lendTransBo);
            if (CollectionUtils.isNotEmpty(contractList)) {
                uploadFaceImages.addAll(contractList);
            }

//            log.info("syxj uploadFaceImages stageOrderNo={}, imageCount={}, contractCount={}",
//                    lendForm.getStageOrderNo(),
//                    imageList == null ? 0 : imageList.size(),
//                    contractList == null ? 0 : contractList.size());
            if (CollectionUtils.isEmpty(uploadFaceImages)) {
                return FileUploadResult.builder().status(StatusEnum.FAIL).retMsg("S3影像资料不存在").build();
            }
            //文件路径
            uploadFaceImageInfoBo.setUploadFaceImages(uploadFaceImages);
            JSONObject uploadFaceImageInfoJson = JSONObject.parseObject(JSONObject.toJSONString(uploadFaceImageInfoBo));
            dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
            dataJson.put(GwParamKeyConstant.BANK, bankSupport);
            dataJson.put(GwParamKeyConstant.DATA, uploadFaceImageInfoJson);
            dataJson.put(GwParamKeyConstant.UID, lendForm.getUid());
            dataJson.put(GwParamKeyConstant.APPLY_NO, uploadFaceImageInfoBo.getApplyNo());
            dataJson.put(GwParamKeyConstant.LEND_FORM, lendForm);
            return fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA,
                    JSONObject.toJSONString(dataJson), FileUploadResult.class);
        } catch (Exception e) {
            log.warn(lendForm.getStageOrderNo() + "订单影像上传异常", e);
            return null;
        }
    }

    /**
     * 获取合同文件
     *
     * @param lendTransBo
     * @return
     */
    private List<JSONObject> getContractFiles(LendTransBo lendTransBo) throws Exception {
        List<JSONObject> contranctFiles = new ArrayList<>();
        BizSupportEnum bankSupport = lendTransBo.getBizSupport();
        LendForm lendForm = lendTransBo.getLendForm();
        String bank = lendForm.getBank();
        // 优先读取阶段合同，不存在则读取bank合同
        EsignConfig.BankEsignMapping eSignMaps;

        if (CollectionUtils.isNotEmpty(lendTransBo.getESignInterfaceIds())) {
            eSignMaps = new EsignConfig.BankEsignMapping();
            eSignMaps.setBank(bank);
            eSignMaps.setInterfaceId(lendTransBo.getESignInterfaceIds());
        } else {
            eSignMaps = esignHelperService.get(bank, bankSupport, lendForm.getAssetId(), null);
        }

        if (eSignMaps == null) {
            return null;
        }

        List<EsignConfig.BankEsignInfo> bankESignInfosToTransfer = eSignMaps.getInterfaceId().stream()
                .map(interfaceId -> eSignConfigs.getESignInfos().get(interfaceId))
                .filter(EsignConfig.BankEsignInfo::getNeedTransfer).collect(toList());
        for (EsignConfig.BankEsignInfo eSignInfo : bankESignInfosToTransfer) {
            ContractLog contractLog = contractLogService.queryContractLogByState(lendForm.getStageOrderNo(), eSignInfo.getTemplateCode(), ESignStateEnum.SUCCESS.name());
            if (contractLog != null) {
                JSONObject contractFile = new JSONObject();
                String fileContent = Base64Utils.encodeBase64String(getFileContent(contractLog.getS3Bucket(), contractLog.getS3Path()));
                contractFile.put(contractLog.getContractName(), fileContent);
//                log.info("syxj esign name={}, fileSize={}", contractLog.getContractName(), fileContent.length());
                contranctFiles.add(contractFile);
            }
        }
        return contranctFiles;
    }


    /**
     * 获取影像
     *
     * @param rsp
     * @return
     */
    private List<JSONObject> getFaceFiles(ImageInfoResp rsp) throws Exception {
        if (rsp == null) {
            return null;
        }

        ImageInfoResp.IdCardInfo idCardInfo = rsp.getIdCardBo();
        List<String> livePhotos = rsp.getLivePhotos();
        if (idCardInfo == null || CollectionUtils.isEmpty(livePhotos)) {
            return null;
        }

        JSONObject idCardFont = new JSONObject();
        idCardFont.put("idCardBack", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardBack())));
        JSONObject idCardBack = new JSONObject();
        idCardBack.put("idCardFont", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardFont())));
        JSONObject livePhoto = new JSONObject();
        livePhoto.put("livePhoto1", getCompressPic(getFileContent(rsp.getBucketName(), livePhotos.get(0))));
        return Lists.newArrayList(idCardFont, idCardBack, livePhoto);
    }

    /**
     * 获取影像 test
     *
     * @param rsp
     * @return
     */
    private List<JSONObject> getFaceFilesTest(ImageInfoResp rsp) throws Exception {
        if (rsp == null) {
            return null;
        }

        ImageInfoResp.IdCardInfo idCardInfo = rsp.getIdCardBo();
        List<String> livePhotos = rsp.getLivePhotos();
        if (idCardInfo == null || CollectionUtils.isEmpty(livePhotos)) {
            JSONObject idCardFont = new JSONObject();
            idCardFont.put("idCardBack", "");
            JSONObject idCardBack = new JSONObject();
            idCardBack.put("idCardFont", "");
            JSONObject livePhoto = new JSONObject();
            livePhoto.put("livePhoto1", "");
            return Lists.newArrayList(idCardFont, idCardBack, livePhoto);
        }

        JSONObject idCardFont = new JSONObject();
        idCardFont.put("idCardBack", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardBack())));
        JSONObject idCardBack = new JSONObject();
        idCardBack.put("idCardFont", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardFont())));
        JSONObject livePhoto = new JSONObject();
        livePhoto.put("livePhoto1", getCompressPic(getFileContent(rsp.getBucketName(), livePhotos.get(0))));
        return Lists.newArrayList(idCardFont, idCardBack, livePhoto);
    }

    private List<JSONObject> getFaceFilesFenqile(ImageInfoResp rsp, String type) throws Exception {
        if (rsp == null || type == null) {
            return Lists.newArrayList();
        }

        ImageInfoResp.IdCardInfo idCardInfo = rsp.getIdCardBo();
        List<String> livePhotos = rsp.getLivePhotos();
        if (idCardInfo == null || CollectionUtils.isEmpty(livePhotos)) {
            return null;
        }

        if ("ocr".equals(type)) {
            JSONObject idCardFont = new JSONObject();
            idCardFont.put("idCardBack", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardBack())));
            JSONObject idCardBack = new JSONObject();
            idCardBack.put("idCardFont", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardFont())));
            return Lists.newArrayList(idCardBack, idCardFont);
        }
        if ("livePhoto1".equals(type)) {
            JSONObject livePhoto = new JSONObject();
            livePhoto.put("livePhoto1", getCompressPic(getFileContent(rsp.getBucketName(), livePhotos.get(0))));
            return Lists.newArrayList(livePhoto);
        }
        return Lists.newArrayList();
    }

    private String getCompressPic(byte[] fileByte) throws IOException {
        if (configs.getOffsetSize() > fileByte.length) {
            return Base64Utils.encodeBase64String(fileByte);
        }
        byte[] compressPicByQuality = compressPictureUtil.compressPicByQuality(fileByte, configs.getOffsetSize(), "jpg");
        return Base64Utils.encodeBase64String(compressPicByQuality);
    }

    /**
     * 获取文件流
     *
     * @param bucketName 桶
     * @param s3filePath s3路径
     * @return
     * @throws Exception
     */
    public byte[] getFileContent(String bucketName, String s3filePath) throws Exception {
        InputStream inputStream = null;
        byte[] fileByte;
        try {
            inputStream = s3Service.downloadFile(bucketName, s3filePath);
            fileByte = IOUtils.toByteArray(inputStream);
        } catch (Exception e) {
            log.warn("S3下载附件异常：" + e.getMessage(), e);
            throw new CjjServerException(e);
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
        return fileByte;
    }

    /***
     * 构建影像流
     * @param lendForm
     * @param uploadFaceImageInfoBo
     * @param
     * @return
     */
    public UploadFaceImageInfoBo uploadDataForPic(LendForm lendForm, UploadFaceImageInfoBo uploadFaceImageInfoBo) {
        try {
            ImageInfoResp rsp = obtainImageInfoService.getImageInfo(lendForm.getUid());
            List<JSONObject> uploadFaceImages = getFaceFiles(rsp);
            if (CollectionUtils.isNotEmpty(uploadFaceImages)) {
                uploadFaceImageInfoBo.setUploadFaceImages(uploadFaceImages);
                return uploadFaceImageInfoBo;
            }
        } catch (Exception e) {
            log.warn("S3下载附件异常：" + e.getMessage(), e);
        }
        return null;
    }
}
