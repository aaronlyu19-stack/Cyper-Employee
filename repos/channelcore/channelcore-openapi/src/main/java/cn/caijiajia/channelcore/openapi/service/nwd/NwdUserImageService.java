package cn.caijiajia.channelcore.openapi.service.nwd;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.imagedata.IdCardOcrCommonBO;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import cn.caijiajia.imagedata.common.req.CheckPhotoValidReq;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 你我贷用户影像件上传imageData
 */
@Service
@Slf4j
public class NwdUserImageService {

    @Resource
    private IFileTransferService fileTransferService;
    @Autowired
    private FileService fileService;
    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private CreditCoreService creditCoreService;

    /**
     * 获取用户图片
     * @param applyRequest 授信请求
     * @param applyNo 进件编号
     * @param channel 进件渠道
     * @param uid 用户编号
     * @return 用户图片
     */
    public List<ImgInfoResp> getUserImages(CreditApplyRequest applyRequest, String applyNo, String channel, String uid) {
        try {
            List<UserApplyFile> userApplyFiles = fileTransferService.findBySerialAndChannel(applyNo, channel);
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(userApplyFiles), () -> new ServiceException("进件照片不能为空"));
            final Map<String, List<UserApplyFile>> userApplyFileMap = userApplyFiles.stream()
                    .filter(userApplyFile -> userApplyFile.getUpdatedAt() != null)
                    .sorted(Comparator.comparing(UserApplyFile::getUpdatedAt).reversed())
                    .collect(Collectors.groupingBy(UserApplyFile::getType));

            // 人脸数据
            Map<String, String> faceImages = Maps.newHashMap();
            final List<UserApplyFile> faceImagesFiles = userApplyFileMap.get(FileTypeEnum.facePhoto.name());
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(faceImagesFiles), () -> new ServiceException("人脸照片不能为空"));
            final String facePhoto = this.conventPhotoBase64(faceImagesFiles.get(0));
            faceImages.put(ImageTypeEnum.FACE_PHOTO.name(), facePhoto);
            faceImages.put(ImageTypeEnum.FACE01.name(), facePhoto);
            faceImages.put(ImageTypeEnum.FACE02.name(), facePhoto);
            faceImages.put(ImageTypeEnum.FACE03.name(), facePhoto);
            faceImages.put(ImageTypeEnum.FACE04.name(), facePhoto);

            // 身份证正面
            Map<String, String> idCardImages = Maps.newHashMap();
            final List<UserApplyFile> idCardFrontFiles = userApplyFileMap.get(FileTypeEnum.idCardFront.name());
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(idCardFrontFiles), () -> new ServiceException("身份证正面照片不能为空"));
            final String idCardFront = this.conventPhotoBase64(idCardFrontFiles.get(0));
            idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFront);
            // 身份证反面
            final List<UserApplyFile> idCardBackFiles = userApplyFileMap.get(FileTypeEnum.idCardBack.name());
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(idCardBackFiles), () -> new ServiceException("身份证反面照片不能为空"));
            final String idCardBack = this.conventPhotoBase64(idCardBackFiles.get(0));
            idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBack);
            handleOcrIdentificationInfo(applyRequest, idCardFront, idCardBack);
            log.info("调用影像件服务...");
            List<ImgInfoResp> userImages = imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
            log.info("NWD转换用户图片 = {}", JSON.toJSONString(userImages));
            return userImages;
        } catch (TerminationException e) {
            throw e;
        } catch (Exception e) {
            log.error("转换你我贷图片异常.", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }

    }
    private IdentificationInfo handleOcrIdentificationInfo(CreditApplyRequest applyRequest, String idCardFrontImg, String idCardBackImg) {
        try {
            IdCardOcrCommonBO idCardOcrCommonBO = buildIdCardOcrCommonBO(applyRequest, idCardFrontImg, idCardBackImg);
            creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);
            IdentificationInfo ocrIdentificationInfo = Optional.ofNullable(idCardOcrCommonBO).map(IdCardOcrCommonBO::getIdentificationInfo).orElse(null);
            log.info("cuid[{}],NWD ocr success, ocr info [{}]", applyRequest.getCuid(), JSON.toJSONString(ocrIdentificationInfo));
            return ocrIdentificationInfo;

        } catch (Exception e) {
            log.error("cuid[{}],NWD ocr error", applyRequest.getCuid(), e);
            throw new TerminationException(e, e.getMessage());
        }
    }

    private IdCardOcrCommonBO buildIdCardOcrCommonBO(CreditApplyRequest applyRequest, String idCardFrontImg, String idCardBackImg) {
        if(StringUtils.isBlank(idCardFrontImg) || StringUtils.isBlank(idCardBackImg)){
            return new IdCardOcrCommonBO();
        }
        IdCardOcrCommonBO idCardOcrCommonBO = new IdCardOcrCommonBO();
        idCardOcrCommonBO.setChannel(SystemConstant.NWD_ROUTENAME);
        idCardOcrCommonBO.setSerial(applyRequest.getApplyNo());
        idCardOcrCommonBO.setUid(applyRequest.getUid());
        idCardOcrCommonBO.setCuid(applyRequest.getCuid());
        idCardOcrCommonBO.setOcrSceneType(OcrSceneType.APPLY);
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdentificationNo(applyRequest.getIdentificationInfoBO().getIdentificationNo());
        identificationInfo.setIdCardFrontBase64(idCardFrontImg);
        identificationInfo.setIdCardBackBase64(idCardBackImg);
        idCardOcrCommonBO.setIdentificationInfo(identificationInfo);
        return idCardOcrCommonBO;
    }
    /**
     * 转换图片Base64
     *
     * @param userApplyFile
     * @return
     * @throws Exception
     */
    private String conventPhotoBase64(UserApplyFile userApplyFile) throws Exception {
        InputStream is = null;
        try {
            //获取ocr和人脸的文件下载并上传
            ImageInfoReq imgInfo = JSONObject.parseObject(userApplyFile.getExtInfo(), ImageInfoReq.class);
            is = fileService.downOssFile(imgInfo);
            final String imgBase64 = Base64Utils.inputStream2Base64(is);
            // 文件校验
            CheckPhotoValidReq checkPhotoValidReq = new CheckPhotoValidReq();
            checkPhotoValidReq.setBase64(imgBase64);
            final Boolean checkPhotoValid = imageDataService.checkPhotoValid(checkPhotoValidReq);
            if (!checkPhotoValid) {
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO.getCode(), "image check error");
            }
            return imgBase64;
        } finally {
            IOUtils.closeQuietly(is);
        }
    }

}
