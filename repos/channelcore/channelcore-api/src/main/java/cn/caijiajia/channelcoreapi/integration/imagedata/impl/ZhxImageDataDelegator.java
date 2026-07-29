package cn.caijiajia.channelcoreapi.integration.imagedata.impl;

import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageScene;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.domain.credit.ImageInfo;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.imagedata.IImageDataDelegator;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.util.IoUtil;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.imagedata.common.FacePhotoReq;
import cn.caijiajia.imagedata.common.bo.ImgInfoBO;
import cn.caijiajia.imagedata.common.constant.FacePhotoEventEnum;
import cn.caijiajia.imagedata.common.constant.FaceSupplier;
import cn.caijiajia.imagedata.common.constant.FileTypeEnum;
import cn.caijiajia.imagedata.common.constant.FunctionCodeEnum;
import cn.caijiajia.imagedata.common.constant.YesOrNoEnum;
import cn.caijiajia.imagedata.common.msg.IDCardPhotoEventMsg;
import cn.caijiajia.imagedata.common.req.CheckPhotoValidReq;
import cn.caijiajia.imagedata.common.req.SaveBatchImgReq;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

/**
 * <pre>
 * 调用CreditCore应用相关接口委托类
 * http://wiki.caijj.net/pages/viewpage.action?pageId=330403865
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Slf4j
@Component
public class ZhxImageDataDelegator extends BaseZhxDelegator implements IImageDataDelegator {

    @Autowired
    private ImagedataFeignClient imagedataFeignClient;
    @Autowired
    private OssDelegator ossDelegator;

    /**
     * 保存身份证影像件信息
     *
     * @param channel     渠道
     * @param uid         内部用户id
     * @param imageScene  影像业务场景
     * @param bizSerial   业务流水号
     * @param imageDataBO 影像件信息
     */
    @Override
    public void saveIdCardImg(String channel, String uid, ImageScene imageScene, String bizSerial, ImageDataBO imageDataBO) {
        super.apply(() -> {
            SaveBatchImgReq saveIdCardImgReq = new SaveBatchImgReq();
            saveIdCardImgReq.setUid(uid);
            saveIdCardImgReq.setSceneCode(imageScene.name());
            saveIdCardImgReq.setBatchNo(RandomUtil.uuid());
            saveIdCardImgReq.setBizSerial(StringUtils.defaultIfBlank(bizSerial, RandomUtil.uuid()));
            saveIdCardImgReq.setChannel(channel);
            //保存身份证照片
            saveIdCardImgReq.setFunctionCode(FunctionCodeEnum.exchangeSaveIdCardPhoto);
            IDCardPhotoEventMsg idCardPhotoEventMsg = IDCardPhotoEventMsg.builder()
                    .uid(uid)
                    .event("APPLY")
                    .channel(channel)
                    .uploadTime(new Date())
                    .build();
            saveIdCardImgReq.setIdCardPhotoEventMsg(idCardPhotoEventMsg);
            List<ImgInfoBO> idCardImages = Lists.newArrayList();
            // 身份证正面
            this.getImgInfoBO(imageDataBO.getIdCardFront()).ifPresent(idCardImages::add);
            // 身份证反面
            this.getImgInfoBO(imageDataBO.getIdCardBack()).ifPresent(idCardImages::add);
            saveIdCardImgReq.setImgInfoBOList(idCardImages);
            imagedataFeignClient.saveBatchImg(saveIdCardImgReq);
        });
    }

    /**
     * 保存人脸影像件信息
     *
     * @param channel     渠道
     * @param uid         内部用户id
     * @param imageScene  影像业务场景
     * @param bizSerial   业务流水号
     * @param imageDataBO 影像件信息
     */
    @Override
    public void saveFaceImg(String channel, String uid, ImageScene imageScene, String bizSerial, ImageDataBO imageDataBO) {
        super.apply(() -> {
            SaveBatchImgReq saveFaceImgReq = new SaveBatchImgReq();
            saveFaceImgReq.setUid(uid);
            saveFaceImgReq.setSceneCode(imageScene.name());
            saveFaceImgReq.setBatchNo(RandomUtil.uuid());
            saveFaceImgReq.setBizSerial(StringUtils.defaultIfBlank(bizSerial, RandomUtil.uuid()));
            saveFaceImgReq.setChannel(channel);
            //保存人脸照片
            saveFaceImgReq.setFunctionCode(FunctionCodeEnum.saveFacephoto);
            FacePhotoReq facePhotoReq = FacePhotoReq.builder()
                    .uid(uid)
                    .event(FacePhotoEventEnum.API)
                    .channel(channel)
                    .supplier(FaceSupplier.QCLOUD)
                    .uploadTime(new Date())
                    .build();
            saveFaceImgReq.setFacePhotoReq(facePhotoReq);
            List<ImgInfoBO> faceImages = Lists.newArrayList();
            // 人脸照片
            ImgInfoBO facePhoto = this.getImgInfoBO(imageDataBO.getFacePhoto()).get();
            if(Objects.nonNull(facePhoto)){
                faceImages.add(facePhoto);
                faceImages.add(copyFacePhoto(facePhoto,ImageType.FACE01.name()));
                faceImages.add(copyFacePhoto(facePhoto,ImageType.FACE02.name()));
                faceImages.add(copyFacePhoto(facePhoto,ImageType.FACE03.name()));
                faceImages.add(copyFacePhoto(facePhoto,ImageType.FACE04.name()));
            }
            saveFaceImgReq.setImgInfoBOList(faceImages);
            imagedataFeignClient.saveBatchImg(saveFaceImgReq);
        });
    }

    private ImgInfoBO copyFacePhoto(ImgInfoBO facePhoto, String imageType) {
        ImgInfoBO face01 = ImgInfoBO.builder().build();
        BeanUtils.copyProperties(facePhoto,face01);
        face01.setImgType(imageType);
        return face01;
    }


    /**
     * 照片质量检查
     *
     * @param imgBase64 图片信息
     */
    @Override
    public void checkPhotoValid(String imgBase64) {
        CheckPhotoValidReq checkPhotoValidReq = new CheckPhotoValidReq();
        checkPhotoValidReq.setBase64(imgBase64);
        final Boolean checkPhotoValid = imagedataFeignClient.checkPhotoValid(checkPhotoValidReq);
        if (!checkPhotoValid) {
            throw new ApiBizException(ResponseEnum.PARAM_ERROR, "image check error");
        }
    }

    /**
     * 转换影像件上传对象
     *
     * @param imageInfo 影像件信息
     * @return ImgInfoBO
     */
    @SneakyThrows
    private Optional<ImgInfoBO> getImgInfoBO(ImageInfo imageInfo) {
        if (imageInfo == null) {
            return Optional.empty();
        }
        try (InputStream is = ossDelegator.downloadFile(imageInfo.getBucketName(), imageInfo.getFileName())) {
            final String imgBase64 = IoUtil.inputStream2Base64(is);
            this.checkPhotoValid(imgBase64);
            return Optional.ofNullable(ImgInfoBO.builder()
                    .imgBase64(imgBase64)
                    .imgType(imageInfo.getTag().name())
                    .supplier(FaceSupplier.valueOf(imageInfo.getSupplier()).name())
                    .fileType(FileTypeEnum.IMG)
                    .encryptFlag(YesOrNoEnum.N)
                    .collectAt(new Date())
                    .build());
        }
    }

    @Override
    protected String callError() {
        return CallError.CALL_IMAGE_DATA_ERROR.getMsg();
    }
}
