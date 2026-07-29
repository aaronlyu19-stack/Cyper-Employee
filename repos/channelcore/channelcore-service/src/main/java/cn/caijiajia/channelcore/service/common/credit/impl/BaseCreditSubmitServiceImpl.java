package cn.caijiajia.channelcore.service.common.credit.impl;

import cn.caijiajia.channelcore.constants.enums.PoUserApplyFileTypeEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.bo.file.ImagewareBO;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 授信提交前置服务基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/23
 */
@Slf4j
public abstract class BaseCreditSubmitServiceImpl implements ICreditSubmitService {

    @Autowired
    private IFileTransferService fileTransferService;

    @Override
    public Boolean beforeCreditSubmitDowloadImgagew(CreditApplyRequest applyRequest) {
        // 影像件转换
        Map<String, String> imageware = this.imageWareConvert(applyRequest);
        if (imageware.isEmpty()) {
            log.error("警告!影像件转换返回参数为空 异常场景");
            return true;
        }
        //映射BO对象
        Map<String, ImagewareBO> imagewares = imageware.entrySet().stream().collect(
                Collectors.toMap(Map.Entry::getKey, p -> ImagewareBO.builder().imgBase64(p.getValue()).build()));
        // 图片未前置保存到bus_user_apply_file时, 保存数据到bus_user_apply_file
        fileTransferService.imagewareSaveIdempotence(applyRequest.getApplyNo(), applyRequest.getCuid(), applyRequest.getChannel(), imagewares);
        applyRequest.getIdentificationInfoBO().setIdCardFront(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.IDCARD_FRONT.getImagedata())).map(p -> ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build()).orElse(applyRequest.getIdentificationInfoBO().getIdCardFront()));
        applyRequest.getIdentificationInfoBO().setIdCardBack(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.IDCARD_BACK.getImagedata())).map(p -> ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build()).orElse(applyRequest.getIdentificationInfoBO().getIdCardBack()));
        applyRequest.getFaceInfoBO().setFacePhoto(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE_PHOTO.getImagedata())).map(p -> ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build()).orElse(applyRequest.getFaceInfoBO().getFacePhoto()));
        applyRequest.getFaceInfoBO().setPhoto1(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE01.getImagedata())).map(p -> ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build()).orElse(applyRequest.getFaceInfoBO().getPhoto1()));
        applyRequest.getFaceInfoBO().setPhoto2(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE02.getImagedata())).map(p -> ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build()).orElse(applyRequest.getFaceInfoBO().getPhoto2()));
        applyRequest.getFaceInfoBO().setPhoto3(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE03.getImagedata())).map(p -> ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build()).orElse(applyRequest.getFaceInfoBO().getPhoto3()));
        applyRequest.getFaceInfoBO().setPhoto4(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE04.getImagedata())).map(p -> ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build()).orElse(applyRequest.getFaceInfoBO().getPhoto4()));
        return true;
    }

    /**
     * 影像件转换
     * 1.图片已前置保存到bus_user_apply_file时,读取进件文件中的数据
     * 2.图片未前置保存到bus_user_apply_file时,从渠道下载图片
     *
     * @param applyRequest 进件请求
     * @return 影像件
     */
    private Map<String, String> imageWareConvert(CreditApplyRequest applyRequest) {
        // 获取photoUrl
        Map<String, ImagewareBO> uaFile = fileTransferService.findImagewareConvBo(applyRequest.getApplyNo(), applyRequest.getChannel(), this.isLoadImgBase64());
        Map<String, String> imageWare = Maps.newHashMap();
        //++++++++人脸数据
        ImageInfoReq facePhotoImg = new ImageInfoReq();
        ImagewareBO imageWareFacePhoto = uaFile.get(PoUserApplyFileTypeEnum.FACE_PHOTO.name());
        // 判断是否存OSS桶
        if (imageWareFacePhoto != null) {
            //读本地OSS桶
            facePhotoImg.setImgBase64(imageWareFacePhoto.getImgBase64());
        } else {
            //下载渠道图片
            facePhotoImg = this.facePhotoDownload(applyRequest);
        }
        imageWare.put(PoUserApplyFileTypeEnum.FACE_PHOTO.name(), facePhotoImg.getImgBase64());
        imageWare.put(PoUserApplyFileTypeEnum.FACE01.name(), facePhotoImg.getImgBase64());
        imageWare.put(PoUserApplyFileTypeEnum.FACE02.name(), facePhotoImg.getImgBase64());
        imageWare.put(PoUserApplyFileTypeEnum.FACE03.name(), facePhotoImg.getImgBase64());
        imageWare.put(PoUserApplyFileTypeEnum.FACE04.name(), facePhotoImg.getImgBase64());
        //++++++++身份证正面
        ImageInfoReq idCardFrontImg = new ImageInfoReq();
        ImagewareBO imageWareIdCardFront = uaFile.get(PoUserApplyFileTypeEnum.IDCARD_FRONT.name());
        if (imageWareIdCardFront != null) {
            //读本地OSS桶
            idCardFrontImg.setImgBase64(imageWareIdCardFront.getImgBase64());
        } else {
            //下载渠道图片
            idCardFrontImg = this.idCardFrontDownload(applyRequest);
        }
        imageWare.put(PoUserApplyFileTypeEnum.IDCARD_FRONT.name(), idCardFrontImg.getImgBase64());
        //++++++++身份证反面
        ImageInfoReq idCardBackImg = new ImageInfoReq();
        ImagewareBO imageWareIdCardBack = uaFile.get(PoUserApplyFileTypeEnum.IDCARD_BACK.name());
        if (imageWareIdCardBack != null) {
            //读本地OSS桶
            idCardBackImg.setImgBase64(imageWareIdCardBack.getImgBase64());
        } else {
            //下载渠道图片
            idCardBackImg = this.idCardBackDownload(applyRequest);
        }
        imageWare.put(PoUserApplyFileTypeEnum.IDCARD_BACK.name(), idCardBackImg.getImgBase64());
        return imageWare;
    }

    /**
     * 是否加载图片
     * false :图片已前置保存到bus_user_apply_file
     *
     * @return boolean
     */
    protected abstract boolean isLoadImgBase64();

    /**
     * 身份证反面下载
     *
     * @param applyRequest 进件请求
     * @return 影像件
     */
    protected abstract ImageInfoReq idCardBackDownload(CreditApplyRequest applyRequest);

    /**
     * 身份证正面下载
     *
     * @param applyRequest 进件请求
     * @return 影像件
     */
    protected abstract ImageInfoReq idCardFrontDownload(CreditApplyRequest applyRequest);

    /**
     * 人脸照片下载
     *
     * @param applyRequest 进件请求
     * @return 影像件
     */
    protected abstract ImageInfoReq facePhotoDownload(CreditApplyRequest applyRequest);

}
