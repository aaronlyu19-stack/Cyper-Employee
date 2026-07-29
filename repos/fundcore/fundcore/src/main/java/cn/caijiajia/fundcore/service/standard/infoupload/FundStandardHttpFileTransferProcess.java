package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.FileTransferRecordBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.constant.UploadAllFileBankConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.feign.imagedata.bo.ImageDataFacePhotoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.LastFacePhotoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.FileUploadResult;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.contract.common.constant.EquityModelEnum;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import cn.caijiajia.esign.common.bo.TemplateByStaticMappingRuleForm;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.fundcore.util.CompressPictureUtil;
import cn.caijiajia.imagedata.common.bo.ImageInfoBO;
import cn.caijiajia.imagedata.common.resp.BusinessLicenseOcrInfoResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.utils.crypto.Base64Utils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.*;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CHECK_FILE_UPLOAD_STATUS;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.UPLOAD_INFO_CONTRACT_KEY;
import static java.util.stream.Collectors.toList;

/**
 * http传输影像活体资料
 *
 * @author zengxiaojie
 */
@Slf4j
@Component
public class FundStandardHttpFileTransferProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private S3Service s3Service;

    @Autowired
    private Configs configs;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    private static CompressPictureUtil compressPictureUtil = new CompressPictureUtil();

    @Autowired
    private FileTransferRecordService fileTransferRecordService;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private UploadDataService uploadDataService;

    @Autowired
    private ContractTransitService contractTransitService;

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

    @Autowired
    private ConfigsService configsService;


    private static final String CONTRACT_TRANSFER = "fundcore:contract:migrate:%s:%s:%s:%s";

    private static String OCR = "ocr";

    private static String LIVE_PHOTO1 = "livePhoto1";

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
        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank()) && BankEnum.SYXJ.name().equals(lendTransBo.getBank())){
            try {
                JSONObject dataJson = new JSONObject();
                Optional.ofNullable(lendTransBo.getDataJson()).ifPresent(data -> dataJson.putAll(data));
                UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                        .applyNo(lendTransBo.getApplyNo())
                        .bank(lendForm.getBank())
                        .dataJson(dataJson)
                        .build();
                FileUploadResult result = uploadDataService.uploadDataForSyxj(lendTransBo, uploadFaceImageInfoBo);
                if (null == result) {
                    return createPausedProcessResult("上传失败，重新上传影像");
                }
                Integer handledTimes = context.getBizKey().startsWith("PF") ? bfFlowService.getExecutionHandledTimes(getName(), context.getFacts()) : context.getProcessInfo().getHandledTimes();
                if (StatusEnum.SUCCESS.equals(result.getStatus())) {
                    setFileUploadStatus(context,lendTransBo,YesNoEnum.YES.name());
                    updateFileTransferRecord(handledTimes,lendForm,result,Lists.newArrayList(TRANSFER_FILE_TYPE_ID_CARD_FRONT, TRANSFER_FILE_TYPE_ID_CARD_BACK, TRANSFER_FILE_TYPE_LIVE_PHOTO));
                    return createSuccessProcessResult();
                } else if (StatusEnum.FAIL.equals(result.getStatus())) {
                    updateFileTransferRecord(handledTimes,lendForm,result,Lists.newArrayList(TRANSFER_FILE_TYPE_ID_CARD_FRONT, TRANSFER_FILE_TYPE_ID_CARD_BACK, TRANSFER_FILE_TYPE_LIVE_PHOTO));
                    setFileUploadStatus(context,lendTransBo,YesNoEnum.NO.name());
                    return createSuccessProcessResult();
                } else {
                    return createPausedProcessResult(result.getRetMsg());
                }
            } catch (Exception e) {
                log.warn("资方{}上传影像异常", lendTransBo.getBank(), e);
                return createPausedProcessResult(e.getMessage());
            }
        }

        Object uploadInfo = MapUtils.getObject(facts, fileConfigKey);
        List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs = JSONArray.parseArray(JSON.toJSONString(uploadInfo), SparklingStrategyOutBo.FileGenerateConfig.class);
        List<SparklingStrategyOutBo.FileNameConfig> fileNameConfigs = fileGenerateConfigs.stream()
                .filter(fileGenerateConfig -> fileGenerateConfig.getFileType().equals("idImage"))
                .findFirst()
                .map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs())
                .orElse(null);

        //营业执照上传
        List<SparklingStrategyOutBo.FileNameConfig> licenseImageFileNameConfig = fileGenerateConfigs.stream()
                .filter(fileGenerateConfig -> fileGenerateConfig.getFileType().equals("licenseImage"))
                .findFirst()
                .map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs())
                .orElse(null);

        if (CollectionUtils.isEmpty(fileNameConfigs) && CollectionUtils.isEmpty(licenseImageFileNameConfig) && !configsService.needUploadCreditContractByHttp(lendForm.getBank())) {
            return createSuccessProcessResult();
        }

        String applyNo = Optional.ofNullable(lendTransBo.getLendProcess())
                .map(LendProcessParam::getCreditResult)
                .map(CreditApplyResult::getApplyNo)
                .orElseGet(() -> lendTransBo.getLendProcess().getApplyNo() != null ? lendTransBo.getLendProcess().getApplyNo() : lendTransBo.getApplyNo());

        JSONObject dataJson = new JSONObject();
        dataJson.put("facts", JSONObject.toJSON(context.getFacts()));
        dataJson.put("dataJson", lendTransBo.getDataJson());
        dataJson.put("lendProcess", lendTransBo.getLendProcess());

        UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                .applyNo(applyNo)
                .bank(lendForm.getBank())
                .idCard(lendTransBo.getLendProcess().getIdCard() != null ? lendTransBo.getLendProcess().getIdCard() : lendTransBo.getDataJson().getString("idCardNo"))
                .name(lendTransBo.getLendProcess().getCustName() != null ? lendTransBo.getLendProcess().getCustName() : lendTransBo.getDataJson().getString("custName"))
                .dataJson(dataJson)
                .build();

        Integer handledTimes = context.getBizKey().startsWith("PF") ? bfFlowService.getExecutionHandledTimes(getName(), context.getFacts()) : context.getProcessInfo().getHandledTimes();;
        FileUploadResult result = null;
        if(CollectionUtils.isNotEmpty(fileNameConfigs) ){
            List<String> fileNameList = fileNameConfigs.stream().map(SparklingStrategyOutBo.FileNameConfig::getFileNameKey).collect(Collectors.toList());
            List<String> types = new ArrayList<>();
            if (fileNameList.contains("idCardFont") || fileNameList.contains("idCardFont")) {
                types.add(OCR);
            }
            if (fileNameList.contains("livePhoto1")) {
                types.add(LIVE_PHOTO1);
            }
            result = uploadData(context, lendForm, uploadFaceImageInfoBo, types);

            if (null == result) {
                return createPausedProcessResult("上传失败，重新上传影像");
            }
            updateFileTransferRecord(handledTimes,lendForm,result,Lists.newArrayList(TRANSFER_FILE_TYPE_ID_CARD_FRONT, TRANSFER_FILE_TYPE_ID_CARD_BACK, TRANSFER_FILE_TYPE_LIVE_PHOTO));
        }

        if(CollectionUtils.isNotEmpty(licenseImageFileNameConfig)){//上传营业执照
            FileUploadResult licenseImageResult = uploadLicenseImage(context,lendTransBo,lendForm,uploadFaceImageInfoBo);
            if(licenseImageResult != null){
                updateFileTransferRecord(handledTimes,lendForm,licenseImageResult,Lists.newArrayList(TRANSFER_FILE_TYPE_LICENSE_IMAGE));
                if(result == null){
                    result = licenseImageResult;
                }else if(result != null && licenseImageResult.getSrcPaths() != null){
                    result.getSrcPaths().putAll(licenseImageResult.getSrcPaths());
                }
            }
        }

        // TODO: 补充是否需要上传协议的判断条件
        if (configsService.needUploadCreditContractByHttp(lendForm.getBank())) {
            FileUploadResult contractResult = uploadContractData(context, lendTransBo, lendForm);
            if (contractResult != null) {
                updateFileTransferRecord(handledTimes, lendForm, contractResult, Lists.newArrayList(TRANSFER_FILE_TYPE_CONTRACT));
                if (result == null) {
                    result = contractResult;
                } else if (contractResult.getSrcPaths() != null) {
                    result.getSrcPaths().putAll(contractResult.getSrcPaths());
                }
            }
        }

        if (StatusEnum.SUCCESS.equals(result.getStatus())) {
            setSrcPathsToDataJson(result, lendTransBo);
            return createSuccessProcessResult();
        }

        if (isExitWhenUploadFailed(lendTransBo, StatusEnum.FAIL.name(), handledTimes)) {
            facts.put(FACT_CHECK_FILE_UPLOAD_STATUS, StatusEnum.FAILED.name());
            facts.put("needSendFundUploadResult", YesNoEnum.NO.name());
            // 如果需要流程结束，让bizflow返回成功，在下一个节点，判断上传状态
            return createSuccessProcessResult();
        }
        return createPausedProcessResult(result.getRetMsg());

    }

    /**
     * 授信前、放款前需要上传文件，判断文件是否上传完成
     * @param context
     * @param lendTransBo
     * @param value
     */
    private void setFileUploadStatus(ProcessContext<LendTransBo> context, LendTransBo lendTransBo,String value){
        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank()) && !lendTransBo.isFixEsignFlag()){
            if(context.getFacts().get(BizFlowFactsConstants.TIME_PHASE_KEY).equals(BizFlowFactsConstants.BEFORE)
                    && context.getFacts().get(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG).equals(YesNoEnum.YES.name())){
                String contractMigrateSerial = String.format(CONTRACT_TRANSFER, context.getFacts().get(BizFlowFactsConstants.ACTION_PHASE_KEY),
                        context.getFacts().get(BizFlowFactsConstants.TIME_PHASE_KEY),lendTransBo.getStageOrderNo(),lendTransBo.getBank());
                redisSerivce.set(contractMigrateSerial,value,10, TimeUnit.DAYS);
            }
        }
    }

    private void updateFileTransferRecord(Integer handledTimes,LendForm lendForm,FileUploadResult result,List<String> fileTypes){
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

    public FileUploadResult uploadLicenseImage(ProcessContext<LendTransBo> context,LendTransBo lendTransBo,LendForm lendForm,UploadFaceImageInfoBo uploadFaceImageInfoBo){
        JSONObject dataJson = lendTransBo.getDataJson();
        String bankSupport = lendForm.getBank();
        BusinessLicenseOcrInfoResp ocrInfoResp = JSONObject.parseObject(dataJson.getJSONObject("licenseImageResp").toJSONString(), BusinessLicenseOcrInfoResp.class);
        ImageInfoBO licenseImageResp = ocrInfoResp.getLicenseImageInfoBO();
        if (licenseImageResp == null) {
            //如果没营业执照信息直接返回
            return FileUploadResult.builder()
                    .status(StatusEnum.SUCCESS)
                    .build();
        }
        //文件路径
        Map<String, String> srcPaths = new HashMap<>();
        //当前上传文件所处的阶段 授信or放款
        String phase = MapUtils.getString(context.getFacts(), BizFlowFactsConstants.ACTION_PHASE_KEY);

        List<JSONObject> uploadFaceImages = new ArrayList<>();
        JSONObject licenseImageJson = new JSONObject();
        try {
            String s3filePath = String.join("/", licenseImageResp.getPath(), licenseImageResp.getFileName());
            licenseImageJson.put("licenseImage",getCompressPic(getFileContent(licenseImageResp.getBucketName(),s3filePath)));
            uploadFaceImages.add(licenseImageJson);
            fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                    .bizSerial(lendForm.getBizSerial())
                    .stageOrderNo(lendForm.getStageOrderNo())
                    .fileType(TRANSFER_FILE_TYPE_LICENSE_IMAGE)
                    .filePath(s3filePath)
                    .build());
            uploadFaceImageInfoBo.setUploadFaceImages(uploadFaceImages);
            JSONObject uploadFaceImageInfoJson = JSONObject.parseObject(JSONObject.toJSONString(uploadFaceImageInfoBo));
            JSONObject uploadJson = new JSONObject();
            uploadJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
            uploadJson.put(GwParamKeyConstant.BANK, bankSupport);
            uploadJson.put(GwParamKeyConstant.DATA, uploadFaceImageInfoJson);
            uploadJson.put(GwParamKeyConstant.UID, lendForm.getUid());
            uploadJson.put(GwParamKeyConstant.APPLY_NO, uploadFaceImageInfoBo.getApplyNo());
            uploadJson.put(GwParamKeyConstant.LEND_FORM, lendForm);
            uploadJson.put(GwParamKeyConstant.PHASE, phase);
            FileUploadResult fileUploadResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA,
                    JSONObject.toJSONString(uploadJson), FileUploadResult.class);
            if (fileUploadResult == null) {
                return null;
            }
            if (StatusEnum.SUCCESS.equals(fileUploadResult.getStatus())) {
                if (fileUploadResult.getSrcPaths() != null) {
                    srcPaths.putAll(fileUploadResult.getSrcPaths());
                }
            } else {
                return fileUploadResult;
            }
        } catch (Exception e) {
            log.warn("update licenseImage file transfer record error.", e);
        }

        return FileUploadResult.builder()
                .status(StatusEnum.SUCCESS)
                .srcPaths(srcPaths)
                .build();
    }


    public FileUploadResult uploadData(ProcessContext<LendTransBo> context, LendForm lendForm, UploadFaceImageInfoBo uploadFaceImageInfoBo, List<String> types) {
        JSONObject dataJson = new JSONObject();
        String bankSupport = lendForm.getBank();
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(lendForm.getUid());
        try {
            List<JSONObject> uploadFaceImages = new ArrayList<>();
            for (String type : types) {
                List<JSONObject> imageList = getFaceFiles(lendForm, rsp, type);
                if (CollectionUtils.isNotEmpty(imageList)) {
                    uploadFaceImages.addAll(imageList);
                }
            }

            if (CollectionUtils.isEmpty(uploadFaceImages)) {
                return FileUploadResult.builder().status(StatusEnum.FAIL).retMsg("S3影像资料不存在").build();
            }
            //文件路径
            Map<String, String> srcPaths = new HashMap<>();
            if (isUploadAllImageBank(bankSupport)) {
                uploadFaceImageInfoBo.setUploadFaceImages(uploadFaceImages);
                JSONObject uploadFaceImageInfoJson = JSONObject.parseObject(JSONObject.toJSONString(uploadFaceImageInfoBo));
                dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
                dataJson.put(GwParamKeyConstant.BANK, bankSupport);
                dataJson.put(GwParamKeyConstant.DATA, uploadFaceImageInfoJson);
                dataJson.put(GwParamKeyConstant.UID, lendForm.getUid());
                dataJson.put(GwParamKeyConstant.APPLY_NO, uploadFaceImageInfoBo.getApplyNo());
                dataJson.put(GwParamKeyConstant.LEND_FORM, lendForm);
                FileUploadResult fileUploadResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA,
                        JSONObject.toJSONString(dataJson), FileUploadResult.class);
                if (fileUploadResult == null) {
                    return null;
                }
                if (StatusEnum.SUCCESS.equals(fileUploadResult.getStatus())) {
                    if (fileUploadResult.getSrcPaths() != null) {
                        srcPaths.putAll(fileUploadResult.getSrcPaths());
                    }
                } else {
                    return fileUploadResult;
                }
                return FileUploadResult.builder()
                        .status(StatusEnum.SUCCESS)
                        .srcPaths(srcPaths)
                        .build();
            }

            //当前上传文件所处的阶段 授信or放款
            String phase = MapUtils.getString(context.getFacts(), BizFlowFactsConstants.ACTION_PHASE_KEY);

            for (JSONObject object : uploadFaceImages) {
                uploadFaceImageInfoBo.setUploadFaceImages(Collections.singletonList(object));
                JSONObject uploadFaceImageInfoJson = JSONObject.parseObject(JSONObject.toJSONString(uploadFaceImageInfoBo));
                dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bankSupport));
                dataJson.put(GwParamKeyConstant.BANK, bankSupport);
                dataJson.put(GwParamKeyConstant.DATA, uploadFaceImageInfoJson);
                dataJson.put(GwParamKeyConstant.UID, lendForm.getUid());
                dataJson.put(GwParamKeyConstant.APPLY_NO, uploadFaceImageInfoBo.getApplyNo());
                dataJson.put(GwParamKeyConstant.LEND_FORM, lendForm);
                dataJson.put(GwParamKeyConstant.PHASE, phase);
                FileUploadResult fileUploadResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA,
                        JSONObject.toJSONString(dataJson), FileUploadResult.class);
                if (fileUploadResult == null) {
                    return null;
                }
                if (StatusEnum.SUCCESS.equals(fileUploadResult.getStatus())) {
                    if (fileUploadResult.getSrcPaths() != null) {
                        srcPaths.putAll(fileUploadResult.getSrcPaths());
                    }
                } else {
                    return fileUploadResult;
                }
            }
            return FileUploadResult.builder()
                    .status(StatusEnum.SUCCESS)
                    .srcPaths(srcPaths)
                    .build();
        } catch (Exception e) {
            log.warn(lendForm.getStageOrderNo() + "订单影像上传异常", e);
            return null;
        }
    }

    private List<JSONObject> getFaceFiles(LendForm lendForm, ImageInfoResp rsp, String type) throws Exception {
        if (rsp == null || type == null) {
            return Lists.newArrayList();
        }

        ImageInfoResp.IdCardInfo idCardInfo = rsp.getIdCardBo();
        List<String> livePhotos = rsp.getLivePhotos();
        if (CollectionUtils.isEmpty(livePhotos)) {
            // 如果活体不存在调用另外一个输入项获取
            ImageDataFacePhotoBo lastFacePhoto = obtainImageInfoService.getLastFacePhoto(lendForm.getUid());
            List<String> list = new ArrayList<>();
            list.add(String.join("/", lastFacePhoto.getFolderName(), lastFacePhoto.getPhoto1()));
            livePhotos = list;
        }

        if (idCardInfo == null || CollectionUtils.isEmpty(livePhotos)) {
            return null;
        }

        if (OCR.equals(type)) {
            JSONObject idCardFont = new JSONObject();
            idCardFont.put("idCardBack", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardBack())));
            JSONObject idCardBack = new JSONObject();
            idCardBack.put("idCardFont", getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardFont())));

            try {
                UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
                fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                        .bizSerial(lendForm.getBizSerial())
                        .stageOrderNo(lendForm.getStageOrderNo())
                        .fileType(TRANSFER_FILE_TYPE_ID_CARD_FRONT)
                        .filePath(idCardInfo.getIdCardFont())
                        .idCardStart(commonService.getIdCardValidTime(userInfo.getCardValidDate(), 0))
                        .idCardEnd(commonService.getIdCardValidTime(userInfo.getCardValidDate(), 1))
                        .build());

                fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                        .bizSerial(lendForm.getBizSerial())
                        .stageOrderNo(lendForm.getStageOrderNo())
                        .fileType(TRANSFER_FILE_TYPE_ID_CARD_BACK)
                        .filePath(idCardInfo.getIdCardBack())
                        .idCardStart(commonService.getIdCardValidTime(userInfo.getCardValidDate(), 0))
                        .idCardEnd(commonService.getIdCardValidTime(userInfo.getCardValidDate(), 1))
                        .build());
            } catch (Exception e) {
                log.warn("update id image file transfer record error.", e);
            }
            return Lists.newArrayList(idCardBack, idCardFont);
        }
        if (LIVE_PHOTO1.equals(type)) {
            JSONObject livePhoto = new JSONObject();
            livePhoto.put("livePhoto1", getCompressPic(getFileContent(rsp.getBucketName(), livePhotos.get(0))));

            try {
                fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                        .bizSerial(lendForm.getBizSerial())
                        .stageOrderNo(lendForm.getStageOrderNo())
                        .fileType(TRANSFER_FILE_TYPE_LIVE_PHOTO)
                        .filePath(livePhotos.get(0))
                        .build());
            } catch (Exception e) {
                log.warn("update live photo file transfer record error.", e);
            }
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

    private String getFileConfigKey(Map<String, Object> facts) {
        return MapUtils.getString(facts, BizFlowFactsConstants.ACTION_PHASE_KEY) + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE +
                MapUtils.getString(facts, BizFlowFactsConstants.TIME_PHASE_KEY) + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE
                + BizFlowFactsConstants.UPLOAD_INFO;
    }


    private void setSrcPathsToDataJson(FileUploadResult result, LendTransBo lendTransBo) {
        Optional.ofNullable(result.getSrcPaths()).ifPresent(srcPath -> {
            if (lendTransBo.getDataJson() == null) {
                JSONObject dataJson = new JSONObject();
                dataJson.put("fundFileInfo", srcPath);
                lendTransBo.setDataJson(dataJson);
            } else {
                lendTransBo.getDataJson().put("fundFileInfo", srcPath);
            }
        });
    }

    /**
     * 上传协议文件
     */
    public FileUploadResult uploadContractData(ProcessContext<LendTransBo> context, LendTransBo lendTransBo, LendForm lendForm) {
        Map<String, Object> facts = context.getFacts();
        try {
            List<ContractLog> contractLogs = buildContractLogList(lendTransBo, facts);
            if (CollectionUtils.isEmpty(contractLogs)) {
                log.info("uploadContractData[不存在需要上传的协议],bank={},stageOrderNo={}", lendTransBo.getBank(), lendTransBo.getStageOrderNo());
                return FileUploadResult.builder().status(StatusEnum.SUCCESS).build();
            }

            String phase = MapUtils.getString(facts, BizFlowFactsConstants.ACTION_PHASE_KEY);

            JSONObject uploadJson = new JSONObject();
            uploadJson.put(GwParamKeyConstant.BANK, lendTransBo.getBank());
            uploadJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            uploadJson.put(GwParamKeyConstant.UID, lendForm.getUid());
            uploadJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getApplyNo());
            uploadJson.put(GwParamKeyConstant.LEND_FORM, lendForm);
            uploadJson.put(GwParamKeyConstant.PHASE, phase);
            uploadJson.put(GwParamKeyConstant.TIME_PHASE, facts.get(BizFlowFactsConstants.TIME_PHASE_KEY));
            uploadJson.put(GwParamKeyConstant.UPLOAD_SCENE, UPLOAD_INFO_CONTRACT_KEY);
            uploadJson.put(GwParamKeyConstant.CONTRACT_INFO_LIST, contractLogs);
            uploadJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());

            FileUploadResult fileUploadResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.UPLOAD_DATA,
                    JSONObject.toJSONString(uploadJson), FileUploadResult.class);
            if (fileUploadResult == null) {
                return null;
            }
            return fileUploadResult;
        } catch (Exception e) {
            log.warn("资方{}上传协议异常,stageOrderNo={}", lendTransBo.getBank(), lendTransBo.getStageOrderNo(), e);
            return null;
        }
    }

    /**
     * 构建待上传的协议列表
     */
    private List<ContractLog> buildContractLogList(LendTransBo lendTransBo, Map<String, Object> facts) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(lendTransBo.getStageOrderNo());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        List<SceneTemplateResp> templateRespList = queryContractTemplates(lendTransBo, facts, creditInfo, stageOrder);
        if (CollectionUtils.isEmpty(templateRespList)) {
            return null;
        }
        List<String> templateCodes = templateRespList.stream().map(SceneTemplateResp::getTemplateCode).collect(toList());
        log.info("buildContractLogList[协议模板],templateCodes={},stageOrderNo={}", JSONObject.toJSONString(templateCodes), lendTransBo.getStageOrderNo());

        List<ContractLog> contractSignLogs = contractLogService.queryContractLogs(lendTransBo.getStageOrderNo(), templateCodes);
        boolean isLendFailedNeedUpload = Optional.ofNullable(lendTransBo.getSparklingStrategyOutBo())
                .map(SparklingStrategyOutBo::getFundConfiguration)
                .map(SparklingStrategyOutBo.FundConfiguration::isLendFailedNeedUploadFile)
                .orElse(false);
        boolean contractGenIsFinish = !isLendFailedNeedUpload && contractSignLogs.size() != templateCodes.size();
        if (contractGenIsFinish || contractSignLogs.stream().anyMatch(log -> !ESignStateEnum.SUCCESS.name().equals(log.getState()))) {
            throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "上传协议异常");
        }
        return contractSignLogs;
    }

    /**
     * 查询协议模板
     */
    private List<SceneTemplateResp> queryContractTemplates(LendTransBo lendTransBo, Map<String, Object> facts, CreditInfo creditInfo, StageOrder stageOrder) {
        TemplateByStaticMappingRuleForm form = TemplateByStaticMappingRuleForm.builder()
                .fromApp("hb")
                .banks(Lists.newArrayList(BankEnum.valueOf(lendTransBo.getBank()).toString()))
                .assetIds(Lists.newArrayList(lendTransBo.getAssetId()))
                .sceneCode("LOAN_STEP")
                .needGenerate(Boolean.TRUE)
                .scenePeriods(contractEsignGenerateService.buildScenePeriods(lendTransBo, facts, creditInfo, stageOrder))
                .guaranteeModels(Lists.newArrayList(stageOrder.getGuaranteeModel()))
                .build();
        form.setEquityModel(equityOrderService.ifUserEquity(lendTransBo) ? EquityModelEnum.HAS_EQUITY.name() : EquityModelEnum.NO_EQUITY.name());
        if (lendTransBo.getCertTypeEnum() != null) {
            form.setSceneCode("VOUCHER_STEP");
        }
        List<SceneTemplateResp> response = esignFeignDelegator.queryTemplatesByStaticMappingRule(form);
        log.info("uploadContractData esign返回协议模版:{},{}", JSONObject.toJSONString(form), JSONObject.toJSONString(response));
        if (CollectionUtils.isNotEmpty(response)) {
            return response.stream().filter(o -> o.getFundFileName() != null && !"".equals(o.getFundFileName())).collect(toList());
        }
        return null;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 判断该资方是否一次性上传所有影像文件
     *
     * @param bankCode 资方编码
     * @return true-一次性上传, false-逐个上传
     */
    private boolean isUploadAllImageBank(String bankCode) {
        List<String> isUploadAllImageBank = configs.getBankAssetidList().getOrDefault("uploadAllImageBank", Lists.newArrayList());
        return UploadAllFileBankConstant.YQGFUND.equals(bankCode) || isUploadAllImageBank.contains(bankCode);
    }

}
