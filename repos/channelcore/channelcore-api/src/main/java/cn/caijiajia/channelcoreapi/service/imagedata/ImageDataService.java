package cn.caijiajia.channelcoreapi.service.imagedata;

import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.ImageDownloadType;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageScene;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.convertor.CreditApplyMapping;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.FaceInfo;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.credit.ImageInfo;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.imagedata.IImageDataDelegator;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.repository.FileRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.filegw.FileGwService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.IoUtil;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <pre>
 * 影像件服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/1
 */
@Slf4j
@Service("apiImageDataService")
public class ImageDataService {

    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;
    @Value("${spring.application.name}")
    private String appName;
    @Autowired
    private FileRecordRepository fileRecordRepository;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private OssDelegator ossDelegator;
    @Autowired
    private ChannelGwService channelGwService;
    @Autowired
    private FileGwService fileGwService;
    @Autowired
    private ChannelConfigService channelConfigService;

    /**
     * 授信保存影像件-url下载模式
     *
     * @param creditApplyBO 进件业务对象
     * @param creditConfig  进件配置
     */
    public void saveCreditImageByUrl(CreditApplyBO creditApplyBO, CreditConfig creditConfig) {
        if (!ImageDownloadType.FILE_URL.name().equals(creditConfig.getImageDownloadType())) {
            return;
        }
        final String channel = creditApplyBO.getChannel();
        final String imageDownloadUrl = creditConfig.getImageDownloadUrl();
        final String applySerial = creditApplyBO.getApplySerial();
        final String cuid = creditApplyBO.getCuid();
        final String uid = creditApplyBO.getUid();
        final String supplier = creditConfig.getSupplier();
        final IdentificationInfo identificationInfo = creditApplyBO.getIdentificationInfo();
        final FaceInfo faceInfo = creditApplyBO.getFaceInfo();
        saveImageByUrl(identificationInfo, channel, imageDownloadUrl, applySerial, cuid, uid, supplier, faceInfo);
    }


    /**
     * 贷中保存影像件-url下载模式
     *
     * @param lendSubmitBO 进借款业务对象
     * @param lendConfig   进件配置
     * @param creditConfig
     */
    public void saveImageByUrl(LendSubmitBO lendSubmitBO, LendConfig lendConfig, CreditConfig creditConfig) {
        if (!ImageDownloadType.FILE_URL.name().equals(lendConfig.getImageDownloadType())) {
            return;
        }
        final String channel = lendSubmitBO.getChannel();
        final String imageDownloadUrl = lendConfig.getImageDownloadUrl();
        final String applySerial = lendSubmitBO.getChannelLendSerial();
        final String cuid = lendSubmitBO.getCuid();
        final String uid = lendSubmitBO.getUid();
        final String supplier = creditConfig.getSupplier();
        final IdentificationInfo identificationInfo = lendSubmitBO.getIdentificationInfo();
        final FaceInfo faceInfo = lendSubmitBO.getFaceInfo();
        saveImageByUrl(identificationInfo, channel, imageDownloadUrl, applySerial, cuid, uid, supplier, faceInfo);

    }

    private void saveImageByUrl(IdentificationInfo identificationInfo, String channel, String imageDownloadUrl, String applySerial, String cuid, String uid, String supplier, FaceInfo faceInfo) {
        if (identificationInfo != null) {
            // 上传身份证正面照片
            final String idCardFront = identificationInfo.getIdCardFront();
            if (StringUtils.isNotBlank(idCardFront)) {
                saveImageByUrl(channel, idCardFront, imageDownloadUrl, applySerial, cuid, uid, supplier, ImageType.IDCARD_FRONT, ImageScene.LOAN_SUPPLEMENT);
            }
            // 上传身份证反面照片
            final String idCardBack = identificationInfo.getIdCardBack();
            if (StringUtils.isNotBlank(idCardBack)) {
                saveImageByUrl(channel, idCardBack, imageDownloadUrl, applySerial, cuid, uid, supplier, ImageType.IDCARD_BACK, ImageScene.LOAN_SUPPLEMENT);
            }
        }
        if (faceInfo != null) {
            // 上传人脸照片
            final String facePhoto = faceInfo.getFacePhoto();
            if (StringUtils.isNotBlank(facePhoto)) {
                saveImageByUrl(channel, facePhoto, imageDownloadUrl, applySerial, cuid, uid, supplier, ImageType.FACE_PHOTO, ImageScene.LOAN_SUPPLEMENT);
            }

        }
    }

    private void saveImageByUrl(String channel, String idCardFront, String imageDownloadUrl, String applySerial, String cuid, String uid, String supplier, ImageType imageType, ImageScene imageScene) {
        List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(channel, applySerial);
        boolean exist = fileRecordList.stream().anyMatch(fileRecord -> fileRecord.getFileType().equals(imageType));
        if (!exist) {
            final String fileBase64 = channelGwService.downloadFile(channel, idCardFront, imageDownloadUrl);
            this.saveFileRecord(channel, applySerial, cuid, uid, supplier, imageScene, imageType, fileBase64);
        }

    }

    /**
     * 保存影像件-sftp模式
     *
     * @param creditApplyBO 进件业务对象
     * @param creditConfig  进件配置
     */
    public void saveCreditImageBySftp(CreditApplyBO creditApplyBO, CreditConfig creditConfig) {
        if (!ImageDownloadType.SFTP.name().equals(creditConfig.getImageDownloadType())) {
            return;
        }
        final String supplier = creditConfig.getSupplier();
        String channel = creditApplyBO.getChannel();
        String applySerial = creditApplyBO.getApplySerial();
        String cuid = creditApplyBO.getCuid();
        String uid = creditApplyBO.getUid();
        final IdentificationInfo identificationInfo = creditApplyBO.getIdentificationInfo();
        final FaceInfo faceInfo = creditApplyBO.getFaceInfo();
        Date creditSubmitTime = cn.caijiajia.channelcoreapi.util.DateUtil.toDate(creditApplyBO.getCreditSubmitTime());
        saveImageBySftp(ImageScene.APPLY,identificationInfo, channel, applySerial, cuid, uid, supplier, faceInfo, creditSubmitTime);

    }

    /**
     * 保存影像件-sftp模式
     *
     * @param lendSubmitBO 进件业务对象
     * @param lendConfig   进件配置
     * @param creditConfig
     */
    public void saveImageBySftp(LendSubmitBO lendSubmitBO, LendConfig lendConfig, CreditConfig creditConfig) {
        if (!ImageDownloadType.SFTP.name().equals(lendConfig.getImageDownloadType())) {
            return;
        }
        final String supplier = creditConfig.getSupplier();
        String channel = lendSubmitBO.getChannel();
        String applySerial = lendSubmitBO.getChannelLendSerial();
        String cuid = lendSubmitBO.getCuid();
        String uid = lendSubmitBO.getUid();
        final IdentificationInfo identificationInfo = lendSubmitBO.getIdentificationInfo();
        final FaceInfo faceInfo = lendSubmitBO.getFaceInfo();
        saveImageBySftp(ImageScene.LOAN_SUPPLEMENT,identificationInfo, channel, applySerial, cuid, uid, supplier, faceInfo, null);
    }

    private void saveImageBySftp(ImageScene fileScene, IdentificationInfo identificationInfo, String channel, String applySerial, String cuid, String uid, String supplier, FaceInfo faceInfo, Date bizSubmmitTime) {
        if (identificationInfo != null) {
            // sftp拉取身份证正面照片
            final String idCardFront = identificationInfo.getIdCardFront();
            if (StringUtils.isNotBlank(idCardFront)) {
                saveImageBySftp(channel, applySerial, cuid, uid, idCardFront, supplier, fileScene, ImageType.IDCARD_FRONT,bizSubmmitTime);
            }
            // sftp拉取身份证反面照片
            final String idCardBack = identificationInfo.getIdCardBack();
            if (StringUtils.isNotBlank(idCardBack)) {
                saveImageBySftp(channel, applySerial, cuid, uid, idCardBack, supplier, fileScene, ImageType.IDCARD_BACK,bizSubmmitTime);
            }
        }

        if (faceInfo != null) {
            // sftp拉取人脸照片
            final String facePhoto = faceInfo.getFacePhoto();
            if (StringUtils.isNotBlank(facePhoto)) {
                saveImageBySftp(channel, applySerial, cuid, uid, facePhoto, supplier, fileScene, ImageType.FACE_PHOTO,bizSubmmitTime);
            }
        }
    }

    private void saveImageBySftp(String channel, String applySerial, String cuid, String uid, String idCardFront, String supplier, ImageScene fileScene, ImageType fileType, Date bizSubmmitTime) {
        List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(channel, applySerial);
        boolean exist = fileRecordList.stream().anyMatch(fileRecord -> fileRecord.getFileType().equals(fileType));
        if (!exist) {
            final FileGwTransferResponseBO idCardFrontResponse = lendTransfer(channel, applySerial, cuid, uid, idCardFront, fileType.getDesc(), bizSubmmitTime);
            this.saveFileRecordWithPath(channel, applySerial, cuid, uid, supplier, fileScene, fileType, idCardFrontResponse.getDstPath());
        }
    }


    /**
     * 进件文件传输
     *
     * @param creditApplyBO 进件业务对象
     * @param jsonParam     拓展参数json字符串
     * @param imageType     文件类型（用于拼装interfaceId后缀）
     * @return 文件传输响应
     */
    public FileGwTransferResponseBO transfer(CreditApplyBO creditApplyBO, String jsonParam, String imageType) {
        String channel = creditApplyBO.getChannel();
        String applySerial = creditApplyBO.getApplySerial();
        JSONObject imageParams = JSON.parseObject(jsonParam);
        Map<String, Object> extField = new HashMap<>(16);
        extField.put("channel", channel);
        extField.put("applySerial", creditApplyBO.getApplySerial());
        extField.put("lawId", creditApplyBO.getLawId());
        extField.put("cuid", creditApplyBO.getCuid());
        extField.put("uuid", UUID.randomUUID().toString());
        Date creditSubmitTime = cn.caijiajia.channelcoreapi.util.DateUtil.toDate(creditApplyBO.getCreditSubmitTime());
        if (creditSubmitTime != null) {
            extField.put("creditSubmitTimeYYYMMDD",cn.hutool.core.date.DateUtil.format(creditSubmitTime, DateUtil.ID_CARD_VALID_DATE_FORMAT_OCR));
        }
        extField.putAll(imageParams);
        return getFileGwTransferResponseBO(imageType, imageParams, channel, applySerial, extField);
    }


    /**
     * 贷中进件文件传输
     * @param channel 渠道
     * @param applySerial 业务流水号
     * @param cuid 客户ID
     * @param uid 用户ID
     * @param jsonParam 拓展参数json字符串
     * @param imageType 文件类型（用于拼装interfaceId后缀）
     * @param bizSubmmitTime 业务提交时间
     * @return 文件传输响应
     */
    public FileGwTransferResponseBO lendTransfer(String channel, String applySerial, String cuid, String uid, String jsonParam
            , String imageType, Date bizSubmmitTime) {
        JSONObject imageParams = JSON.parseObject(jsonParam);
        Map<String, Object> extField = new HashMap<>(16);
        extField.put("channel", channel);
        extField.put("applySerial", applySerial);
        extField.put("cuid", cuid);
        extField.put("uuid", UUID.randomUUID().toString());
        if (bizSubmmitTime != null) {
            extField.put("bizSubmitTimeYYYMMDD",cn.hutool.core.date.DateUtil.format(bizSubmmitTime, DateUtil.ID_CARD_VALID_DATE_FORMAT_OCR));
        }
        extField.putAll(imageParams);
        return getFileGwTransferResponseBO(imageType, imageParams, channel, applySerial, extField);
    }

    private FileGwTransferResponseBO getFileGwTransferResponseBO(String imageType, JSONObject imageParams, String channel, String applySerial, Map<String, Object> extField) {
        String interfaceId = imageParams.getString("interfaceId");
        String srcPath = imageParams.getString("srcPath");
        if (StringUtils.isBlank(interfaceId)) {
            interfaceId = "d."+appName+"." + channel.toLowerCase() + "." + imageType;
        }
        FileGwTransferBO fileGwTransferBO = new FileGwTransferBO();
        fileGwTransferBO.setBizSerial(applySerial);
        fileGwTransferBO.setInterfaceId(interfaceId);
        if (StringUtils.isNotBlank(srcPath)) {
            fileGwTransferBO.setSrcPath(srcPath);
        }
        fileGwTransferBO.setExtField(extField);
        fileGwTransferBO.setSubFileTransferReqs(new ArrayList<>());
        FileGwTransferResponseBO fileGwTransferResponseBO = fileGwService.transfer(fileGwTransferBO);
        ValidateUtil.checkArgument(fileGwTransferResponseBO != null
                        && Objects.equals(fileGwTransferResponseBO.getTransferSuccess(), Boolean.TRUE),
                ResponseEnum.CREDIT_APPLY_IMAGE_DATA_ERROR);
        return fileGwTransferResponseBO;
    }


    /**
     * 保存影像件-base64模式
     *
     * @param creditApplyBO 进件业务对象
     * @param creditConfig  进件配置
     */
    public void saveCreditImageByBase64(CreditApplyBO creditApplyBO, CreditConfig creditConfig) {
        if (!ImageDownloadType.BASE64.name().equals(creditConfig.getImageDownloadType())) {
            return;
        }
        final String channel = creditApplyBO.getChannel();
        final String applySerial = creditApplyBO.getApplySerial();
        final String cuid = creditApplyBO.getCuid();
        final String uid = creditApplyBO.getUid();
        final String supplier = creditConfig.getSupplier();
        final IdentificationInfo identificationInfo = creditApplyBO.getIdentificationInfo();
        if (identificationInfo != null) {
            // 上传身份证正面照片
            final String idCardFrontBase64 = identificationInfo.getIdCardFrontBase64();
            if (StringUtils.isNotBlank(idCardFrontBase64)) {
                this.saveFileRecord(channel, applySerial, cuid, uid, supplier, ImageScene.APPLY, ImageType.IDCARD_FRONT, idCardFrontBase64);
                identificationInfo.setIdCardFrontBase64(null);
            }
            // 上传身份证反面照片
            final String idCardBackBase64 = identificationInfo.getIdCardBackBase64();
            if (StringUtils.isNotBlank(idCardBackBase64)) {
                this.saveFileRecord(channel, applySerial, cuid, uid, supplier, ImageScene.APPLY, ImageType.IDCARD_BACK, idCardBackBase64);
                identificationInfo.setIdCardBackBase64(null);
            }
        }
        final FaceInfo faceInfo = creditApplyBO.getFaceInfo();
        if (faceInfo != null) {
            // 上传人脸照片
            final String facePhotoBase64 = faceInfo.getFacePhotoBase64();
            if (StringUtils.isNotBlank(facePhotoBase64)) {
                this.saveFileRecord(channel, applySerial, cuid, uid, supplier, ImageScene.APPLY, ImageType.FACE_PHOTO, facePhotoBase64);
                faceInfo.setFacePhotoBase64(null);
            }
        }
    }

    /**
     * 保存影像件-base64模式
     *
     * @param lendSubmitBO 借款业务对象
     * @param lendConfig   借款配置
     */
    public void saveCreditImageByBase64(LendSubmitBO lendSubmitBO, LendConfig lendConfig) {
        if (!ImageDownloadType.BASE64.name().equals(lendConfig.getImageDownloadType())) {
            return;
        }
        final CreditConfig creditConfig = channelConfigService.getCreditConfig(lendSubmitBO.getChannel());
        final String channel = lendSubmitBO.getChannel();
        final String applySerial = lendSubmitBO.getChannelLendSerial();
        final String cuid = lendSubmitBO.getCuid();
        final String uid = lendSubmitBO.getUid();
        final String supplier = creditConfig.getSupplier();
        final IdentificationInfo identificationInfo = lendSubmitBO.getIdentificationInfo();
        if (identificationInfo != null) {
            // 上传身份证正面照片
            final String idCardFrontBase64 = identificationInfo.getIdCardFrontBase64();
            if (StringUtils.isNotBlank(idCardFrontBase64)) {
                this.saveFileRecord(channel, applySerial, cuid, uid, supplier, ImageScene.LOAN_SUPPLEMENT, ImageType.IDCARD_FRONT, idCardFrontBase64);
                identificationInfo.setIdCardFrontBase64(null);
            }
            // 上传身份证反面照片
            final String idCardBackBase64 = identificationInfo.getIdCardBackBase64();
            if (StringUtils.isNotBlank(idCardBackBase64)) {
                this.saveFileRecord(channel, applySerial, cuid, uid, supplier, ImageScene.LOAN_SUPPLEMENT, ImageType.IDCARD_BACK, idCardBackBase64);
                identificationInfo.setIdCardBackBase64(null);
            }
        }
        final FaceInfo faceInfo = lendSubmitBO.getFaceInfo();
        if (faceInfo != null) {
            // 上传人脸照片
            final String facePhotoBase64 = faceInfo.getFacePhotoBase64();
            if (StringUtils.isNotBlank(facePhotoBase64)) {
                this.saveFileRecord(channel, applySerial, cuid, uid, supplier, ImageScene.LOAN_SUPPLEMENT, ImageType.FACE_PHOTO, facePhotoBase64);
                faceInfo.setFacePhotoBase64(null);
            }
        }
    }

    /**
     * 保存文件记录
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param cuid          渠道用户id
     * @param uid           用户id
     * @param supplier      供应商
     * @param fileScene     文件场景
     * @param fileType      文件类型
     * @param fileBase64    文件base64
     */
    public void saveFileRecord(String channel, String requestSerial, String cuid, String uid, String supplier, ImageScene fileScene, ImageType fileType, String fileBase64) {
        // 校验文件
        final IImageDataDelegator imageDataDelegator = delegatorFactory.getDelegator(IImageDataDelegator.class);
        imageDataDelegator.checkPhotoValid(fileBase64);
        //上传文件
        String fileName = RandomUtil.uuid();
        String filePath = "channelcore/" + channel + "/transfer";
        ossDelegator.uploadFile(bucketName, fileName, filePath, fileBase64);
        FileRecord fileRecord = new FileRecord();
        fileRecord.setRequestSerial(requestSerial);
        fileRecord.setChannel(channel);
        fileRecord.setCuid(cuid);
        fileRecord.setUid(uid);
        fileRecord.setFileScene(fileScene);
        fileRecord.setFileType(fileType);
        fileRecord.setSupplier(supplier);
        fileRecord.setFilePath(filePath + "/" + fileName);
        fileRecord.setFileBucketName(bucketName);
        fileRecordRepository.save(fileRecord);
    }

    /**
     * 保存文件记录
     *
     * @param creditApplyBO 进件业务对象
     * @param supplier      供应商
     * @param fileScene     文件场景
     * @param fileType      文件类型
     * @param filePath      文件路径
     */
    public void saveFileRecord(CreditApplyBO creditApplyBO, String supplier,
                               ImageScene fileScene, ImageType fileType, String filePath) {
        FileRecord fileRecord = new FileRecord();
        fileRecord.setRequestSerial(creditApplyBO.getApplySerial());
        fileRecord.setChannel(creditApplyBO.getChannel());
        fileRecord.setCuid(creditApplyBO.getCuid());
        fileRecord.setUid(creditApplyBO.getUid());
        fileRecord.setFileScene(fileScene);
        fileRecord.setFileType(fileType);
        fileRecord.setSupplier(supplier);
        fileRecord.setFilePath(filePath);
        fileRecord.setFileBucketName(bucketName);
        fileRecordRepository.save(fileRecord);
    }

    /**
     * 保存文件记录
     * @param channel 渠道
     * @param applySerial 流水号
     * @param cuid 渠道uid
     * @param uid uid
     * @param supplier 供应商
     * @param fileScene 文件场景
     * @param fileType 文件类型
     * @param filePath 文件路径
     */
    public void saveFileRecordWithPath(String channel, String applySerial, String cuid, String uid, String supplier,
                               ImageScene fileScene, ImageType fileType, String filePath) {
        FileRecord fileRecord = new FileRecord();
        fileRecord.setRequestSerial(applySerial);
        fileRecord.setChannel(channel);
        fileRecord.setCuid(cuid);
        fileRecord.setUid(uid);
        fileRecord.setFileScene(fileScene);
        fileRecord.setFileType(fileType);
        fileRecord.setSupplier(supplier);
        fileRecord.setFilePath(filePath);
        fileRecord.setFileBucketName(bucketName);
        fileRecordRepository.save(fileRecord);
    }


    /**
     * 上传身份证照片和人脸照片
     * 不同类型的照片不能一起上传
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param uid           用户id
     * @param imageScene    场景
     */
    public void uploadIdCardAndFaceImage(String channel, String requestSerial, String uid, ImageScene imageScene) {
        this.uploadIdCardImage(channel, requestSerial, uid, imageScene);
        this.uploadFaceImage(channel, requestSerial, uid, imageScene);
    }

    /**
     * 上传身份证照片
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param uid           用户id
     * @param imageScene    场景
     */
    public void uploadIdCardImage(String channel, String requestSerial, String uid, ImageScene imageScene) {
        final List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(channel, requestSerial);
        boolean exist = fileRecordList.stream().anyMatch(fileRecord -> fileRecord.getFileType().equals(ImageType.IDCARD_FRONT));
        if (exist) {
            ImageDataBO imageDataBO = new ImageDataBO();
            // 身份证正面(人像)
            this.addIdCardFront(fileRecordList, imageDataBO);
            // 身份证反面(国徽)
            this.addIdCardBack(fileRecordList, imageDataBO);
            final IImageDataDelegator imageDataDelegator = delegatorFactory.getDelegator(IImageDataDelegator.class);
            imageDataDelegator.saveIdCardImg(channel, uid, imageScene, requestSerial, imageDataBO);
        }
    }

    /**
     * 上传人脸照片
     *
     * @param channel       渠道
     * @param requestSerial 请求流水号
     * @param uid           用户id
     * @param imageScene    场景
     */
    public void uploadFaceImage(String channel, String requestSerial, String uid, ImageScene imageScene) {
        final List<FileRecord> fileRecordList = fileRecordRepository.findByChannelAndRequestSerial(channel, requestSerial);
        boolean exist = fileRecordList.stream().anyMatch(fileRecord -> fileRecord.getFileType().equals(ImageType.FACE_PHOTO));
        if (exist) {
            ImageDataBO imageDataBO = new ImageDataBO();
            // 人脸照片
            this.addFace(fileRecordList, imageDataBO);
            final IImageDataDelegator imageDataDelegator = delegatorFactory.getDelegator(IImageDataDelegator.class);
            imageDataDelegator.saveFaceImg(channel, uid, imageScene, requestSerial, imageDataBO);
        }
    }

    /**
     * 保存人脸照片
     *
     * @param fileRecordList 文件记录
     * @param imageDataBO    影像件业务对象
     */
    public void addFace(List<FileRecord> fileRecordList, ImageDataBO imageDataBO) {
        final ImageInfo imageInfo = fileRecordList.stream()
                .filter(e -> ImageType.FACE_PHOTO.equals(e.getFileType()))
                .findFirst().map(CreditApplyMapping.INSTANCE::convertImageInfo)
                .orElseThrow(() -> new ApiBizException(ResponseEnum.PARAM_ERROR, "人脸照片文件不存在"));
        imageDataBO.setFacePhoto(imageInfo);
    }

    /**
     * 保存身份证反面-国徽照片
     *
     * @param fileRecordList 文件记录
     * @param imageDataBO    影像件业务对象
     */
    public void addIdCardBack(List<FileRecord> fileRecordList, ImageDataBO imageDataBO) {
        final ImageInfo imageInfo = fileRecordList.stream()
                .filter(e -> ImageType.IDCARD_BACK.equals(e.getFileType()))
                .findFirst().map(CreditApplyMapping.INSTANCE::convertImageInfo)
                .orElseThrow(() -> new ApiBizException(ResponseEnum.PARAM_ERROR, "身份证反面(国徽)文件不存在"));
        imageDataBO.setIdCardBack(imageInfo);
    }

    /**
     * 保存身份证正面-人像照片
     *
     * @param fileRecordList 文件记录
     * @param imageDataBO    影像件业务对象
     */
    public void addIdCardFront(List<FileRecord> fileRecordList, ImageDataBO imageDataBO) {
        final ImageInfo imageInfo = fileRecordList.stream()
                .filter(e -> ImageType.IDCARD_FRONT.equals(e.getFileType()))
                .findFirst().map(CreditApplyMapping.INSTANCE::convertImageInfo)
                .orElseThrow(() -> new ApiBizException(ResponseEnum.PARAM_ERROR, "身份证正面(人像)文件不存在"));
        imageDataBO.setIdCardFront(imageInfo);
    }
    
    /**
     * <strong> 获取Base64字符串 </strong>
     * 
     * @param imageInfo
     * @return
     */
    public String getImageBase64(ImageInfo imageInfo) {
        if (imageInfo == null) {
            return null;
        }
        try {
        	return IoUtil.inputStream2Base64(ossDelegator
        			.downloadFile(imageInfo.getBucketName(), imageInfo.getFileName()));
		} catch (Exception e) {
			log.warn("下载OSS图片异常",e);
			return null;
		}
    }
}
