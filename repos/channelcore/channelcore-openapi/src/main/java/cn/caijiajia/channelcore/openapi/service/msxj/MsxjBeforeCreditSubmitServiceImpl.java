package cn.caijiajia.channelcore.openapi.service.msxj;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.service.ImgFileTransferService;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * 进件上传文件
 *
 */
@Slf4j
@Service
@Profile(value = {"prod", "pre", "sit"})
public class MsxjBeforeCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private ImageDataService imageDataService;

    @Autowired
    private ImgFileTransferService fileTransferService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }

    /**
     * 在提交信用申请前执行的前置检查和处理流程。
     *
     * @param applyRequest 包含信用申请详细信息的请求对象，例如用户申请信用时提供的各种数据。
     * @return 前置检查是否通过的标志。当前实现中，只要流程执行不出现异常，总是返回true。
     *         如果检查失败（例如缺少必要的人脸照片或身份证照片），会抛出异常。
     */
    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {

        try {
            // 获取用户申请信用时上传的文件（如人脸照片和身份证照片）
            Map<String, List<UserApplyFile>> userApplyFileMap = fileTransferService.userApplyFileMap(applyRequest.getApplyNo(), SystemConstant.MSXJ_ROUTENAME);

            // 处理人脸照片
            Map<String, String> faceImages = Maps.newHashMap();
            List<UserApplyFile> faceImagesFiles = userApplyFileMap.get(FileTypeEnum.facePhoto.name());
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(faceImagesFiles), () -> new ServiceException("人脸照片不能为空"));
            String facePhoto = fileTransferService.conventPhotoBase64(faceImagesFiles.get(0));
            // 将人脸照片转换为Base64格式，并存储到faceImages Map中
            faceImages.put(ImageTypeEnum.FACE_PHOTO.name(), facePhoto);
            faceImages.put(ImageTypeEnum.FACE01.name(), facePhoto);
            faceImages.put(ImageTypeEnum.FACE02.name(), facePhoto);
            faceImages.put(ImageTypeEnum.FACE03.name(), facePhoto);
            faceImages.put(ImageTypeEnum.FACE04.name(), facePhoto);

            // 处理身份证正反面照片
            Map<String, String> idCardImages = Maps.newHashMap();
            // 身份证正面
            List<UserApplyFile> idCardFrontFiles = userApplyFileMap.get(FileTypeEnum.idCardFront.name());
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(idCardFrontFiles), () -> new ServiceException("身份证正面照片不能为空"));
            final String idCardFront = fileTransferService.conventPhotoBase64(idCardFrontFiles.get(0));
            idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFront);
            // 身份证反面
            List<UserApplyFile> idCardBackFiles = userApplyFileMap.get(FileTypeEnum.idCardBack.name());
            PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(idCardBackFiles), () -> new ServiceException("身份证反面照片不能为空"));
            final String idCardBack = fileTransferService.conventPhotoBase64(idCardBackFiles.get(0));
            idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBack);
            // 保存用户照片到图像服务，并记录日志
            log.info("调用影像件服务...");
            List<ImgInfoResp> userImages = imageDataService.saveBatchImg(applyRequest.getUid(), applyRequest.getChannel(), faceImages, idCardImages);
            log.info("{} {} 转换用户图片 = {}",SystemConstant.MSXJ_ROUTENAME,"MsxjBeforeCreditSubmitService", JSON.toJSONString(userImages));
            // 置空，不需要传给AC
            applyRequest.getIdentificationInfoBO().setIdCardFront(null);
            applyRequest.getIdentificationInfoBO().setIdCardBack(null);
            applyRequest.setFaceInfoBO(null);
            return true;
        } catch (Exception e) {
            // 记录转换图片过程中的异常，并抛出服务错误异常
            log.error("转换MSXJ图片异常.", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }

    }


    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("MsxjBeforeCreditSubmitServiceImpl start");
    }


}
