package cn.caijiajia.fundcore.service.standard.infoupload.customized;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.FileTransferRecordBo;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.feign.imagedata.bo.ImageDataFacePhotoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.FileTransferRecordService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.LastFacePhotoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.FileUploadResult;
import cn.caijiajia.fundcore.util.CompressPictureUtil;
import cn.caijiajia.utils.crypto.Base64Utils;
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

import static cn.caijiajia.fundcore.constant.CommonConstant.*;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS;

/**
 * 哈尔滨银行授信前个性化流程
 * http传输影像活体资料
 *
 * @author liangboran
 */
@Slf4j
@Component
public class HarbinBankHttpFileUploadProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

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
    protected RedisSerivce redisSerivce;

    private static String OCR = "ocr";

    private static String LIVE_PHOTO1 = "livePhoto1";

    private static final String ID_CARD_FONT = "idCardFont";
    private static final String ID_CARD_BACK = "idCardBack";
    private static final String TRANSFER_TYPE_HTTP = "http";
    private static final String HARBINBANK_CREDIT_BEFORE_CUSTOMIZED_INIT_FILE_TRANSFER_RECORD_RESULT = "harbinBankCreditBeforeCustomizedInitFileTransferRecordResult";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        //初始化 file_transfer_record 表
        try {
            if (Objects.isNull(lendTransBo.getDataJson().get(HARBINBANK_CREDIT_BEFORE_CUSTOMIZED_INIT_FILE_TRANSFER_RECORD_RESULT))) {
                this.initFileTransferRecord(lendTransBo.getUid(), lendTransBo.getBizSerial(), lendTransBo.getStageOrderNo());
                lendTransBo.getDataJson().put(HARBINBANK_CREDIT_BEFORE_CUSTOMIZED_INIT_FILE_TRANSFER_RECORD_RESULT, "SUCCESS");
            }
        } catch (Exception e) {
            log.warn("哈尔滨银行授信前个性化流程上传影像件异常，file_transfer_record初始化异常。订单号：" + lendTransBo.getStageOrderNo() + "；异常信息：", e);
            return createPausedProcessResult("file_transfer_record初始化异常");
        }

        Map<String, Object> facts = context.getFacts();
        LendForm lendForm = lendTransBo.getLendForm();
        // 组装入参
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
        Integer handledTimes = context.getBizKey().startsWith("PF") ? bfFlowService.getExecutionHandledTimes(getName(), context.getFacts()) : context.getProcessInfo().getHandledTimes();
        FileUploadResult result = null;

        // 要上传的文件类型
        Set<String> types = new HashSet<>();
        types.add(OCR);
        types.add(LIVE_PHOTO1);
        result = this.uploadData(context, lendForm, uploadFaceImageInfoBo, types);

        if (null == result) {
            return createPausedProcessResult("上传失败，重新上传影像");
        }

        this.updateFileTransferRecord(
                handledTimes,
                lendForm,
                result,
                Lists.newArrayList(TRANSFER_FILE_TYPE_ID_CARD_FRONT, TRANSFER_FILE_TYPE_ID_CARD_BACK, TRANSFER_FILE_TYPE_LIVE_PHOTO)
        );

        // 上传文件成功
        if (StatusEnum.SUCCESS.equals(result.getStatus())) {
            this.setSrcPathsToDataJson(result, lendTransBo);
            return createSuccessProcessResult();
        }

        if (isExitWhenUploadFailed(lendTransBo, StatusEnum.FAIL.name(), handledTimes)) {
            facts.put(FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS, StatusEnum.FAILED.name());
            facts.put("needSendFundUploadResult", YesNoEnum.NO.name());
            // 让授信前个性化流程结束，当前节点返回成功，在下一个节点，判断上传状态
            return createSuccessProcessResult();
        }
        return createPausedProcessResult(result.getRetMsg());
    }

    /**
     * 更新 file_transfer_record
     * @param handledTimes
     * @param lendForm
     * @param result
     * @param fileTypes
     */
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

    /**
     * 上传影像件
     * @param context 节点上下文
     * @param lendForm 放款申请数据
     * @param uploadFaceImageInfoBo 上传影像件入参
     * @param types 影像件类型
     * @return FileUploadResult
     */
    public FileUploadResult uploadData(ProcessContext<LendTransBo> context, LendForm lendForm, UploadFaceImageInfoBo uploadFaceImageInfoBo, Set<String> types) {
        JSONObject dataJson = new JSONObject();
        String bankSupport = lendForm.getBank();
        // 调服务获取影像件
        ImageInfoResp rsp = obtainImageInfoService.getImageInfo(lendForm.getUid());
        try {
            List<JSONObject> uploadFaceImages = new ArrayList<>();
            for (String type : types) {
                List<JSONObject> imageList = this.getFaceFilesAndUpdateFileTransferRecord(lendForm, rsp, type);
                if (CollectionUtils.isNotEmpty(imageList)) {
                    uploadFaceImages.addAll(imageList);
                }
            }

            if (CollectionUtils.isEmpty(uploadFaceImages)) {
                return FileUploadResult.builder().status(StatusEnum.FAIL).retMsg("S3影像资料不存在").build();
            }
            //文件路径
            Map<String, String> srcPaths = new HashMap<>();

            //当前上传文件所处的阶段 授信or放款
            String phase = MapUtils.getString(context.getFacts(), BizFlowFactsConstants.ACTION_PHASE_KEY);

            for (JSONObject object : uploadFaceImages) {
                // 逐个影像件，调用fundGateway上传到资方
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

    /**
     * 根据type获取对应类型的影像件并且更新文件传输记录
     * @param lendForm 放款申请数据
     * @param rsp 影像资料响应数据，如果rsp中没有livePhoto则会调用另外一个输入项获取
     * @param type 影像件类型，身份证或者活体影像
     * @return List<JSONObject>
     */
    private List<JSONObject> getFaceFilesAndUpdateFileTransferRecord(LendForm lendForm, ImageInfoResp rsp, String type) throws Exception {
        if (rsp == null || type == null) {
            return Collections.emptyList();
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
            return Collections.emptyList();
        }

        if (OCR.equals(type)) {
            // 身份证影像件
            JSONObject idCardFont = new JSONObject();
            idCardFont.put(ID_CARD_FONT, getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardFont())));
            JSONObject idCardBack = new JSONObject();
            idCardBack.put(ID_CARD_BACK, getCompressPic(getFileContent(rsp.getBucketName(), idCardInfo.getIdCardBack())));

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
            return Lists.newArrayList(idCardFont, idCardBack);
        }
        if (LIVE_PHOTO1.equals(type)) {
            // 活体影像
            JSONObject livePhoto = new JSONObject();
            livePhoto.put(LIVE_PHOTO1, getCompressPic(getFileContent(rsp.getBucketName(), livePhotos.get(0))));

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

    /**
     * 初始化影像件上传记录 file_transfer_record 表
     * @param uid 用户id
     * @param bizSerial 业务流序号
     * @param stageOrderNo 订单号
     */
    private void initFileTransferRecord(String uid, String bizSerial, String stageOrderNo) {
        List<FileTransferRecordBo> fileTransferRecordBos = new ArrayList<>(3);
        String[] fileTypes = new String[]{TRANSFER_FILE_TYPE_ID_CARD_FRONT, TRANSFER_FILE_TYPE_ID_CARD_BACK, TRANSFER_FILE_TYPE_LIVE_PHOTO};
        for (String fileType : fileTypes) {
            fileTransferRecordBos.add(buildFileTransferRecordBo(uid, bizSerial, stageOrderNo, fileType));
        }
        fileTransferRecordService.batchSaveFileTransferRecord(fileTransferRecordBos);
    }

    private FileTransferRecordBo buildFileTransferRecordBo(String uid, String bizSerial, String stageOrderNo, String fileType) {
        return FileTransferRecordBo.builder()
                .uid(uid)
                .bizSerial(bizSerial)
                .stageOrderNo(stageOrderNo)
                .fileType(fileType)
                .status(StatusEnum.INIT.name())
                .transferType(TRANSFER_TYPE_HTTP)
                .build();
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

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
