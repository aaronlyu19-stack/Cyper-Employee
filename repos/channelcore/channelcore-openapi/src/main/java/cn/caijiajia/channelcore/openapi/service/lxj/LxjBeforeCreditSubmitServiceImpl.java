package cn.caijiajia.channelcore.openapi.service.lxj;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Maps;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * 进件上传文件
 */
@Slf4j
@Service
public class LxjBeforeCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private FileService fileService;

    /**
     * 获取信用渠道名称
     *
     * 此方法用于返回系统中配置的信用渠道名称，该渠道名称是与系统常量LXJ_ROUTENAME对应的
     * 通过覆盖此方法，可以确保在需要时正确返回渠道名称，从而避免硬编码和提高代码的可维护性
     *
     * @return 返回信用渠道名称，即LXJ_ROUTENAME的值
     */
    @Override
    public String getCreditChannel() {
        return SystemConstant.LXJ_ROUTENAME;
    }

    /**
     * 在提交信用申请前执行的前置检查和处理流程。
     *
     * @param applyRequest 包含信用申请详细信息的请求对象，例如用户申请信用时提供的各种数据。
     * @return 前置检查是否通过的标志。当前实现中，只要流程执行不出现异常，总是返回true。
     * 如果检查失败（例如缺少必要的人脸照片或身份证照片），会抛出异常。
     */
    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        try {
            // 处理人脸照片
            Map<String, String> faceImages = Maps.newHashMap();

            if (Objects.nonNull(applyRequest.getFaceInfoBO()) &&
                    Objects.nonNull(applyRequest.getFaceInfoBO().getFacePhoto()) &&
                    StringUtils.isNotBlank(applyRequest.getFaceInfoBO().getFacePhoto().getFilePath())) {
                ImageInfoReq imageInfoReq = this.conventPhoto(applyRequest.getFaceInfoBO().getFacePhoto().getFilePath());
                // 将人脸照片转换为Base64格式，并存储到faceImages Map中
                faceImages.put(ImageTypeEnum.FACE_PHOTO.name(), imageInfoReq.getImgBase64());
                faceImages.put(ImageTypeEnum.FACE01.name(), imageInfoReq.getImgBase64());
                faceImages.put(ImageTypeEnum.FACE02.name(), imageInfoReq.getImgBase64());
                faceImages.put(ImageTypeEnum.FACE03.name(), imageInfoReq.getImgBase64());
                faceImages.put(ImageTypeEnum.FACE04.name(), imageInfoReq.getImgBase64());
            }

            // 处理身份证正反面照片
            Map<String, String> idCardImages = Maps.newHashMap();
            // 身份证正面
            if (Objects.nonNull(applyRequest.getIdentificationInfoBO()) &&
                    Objects.nonNull(applyRequest.getIdentificationInfoBO().getIdCardFront()) &&
                    StringUtils.isNotBlank(applyRequest.getIdentificationInfoBO().getIdCardFront().getFilePath())) {
                ImageInfoReq idCardFront = this.conventPhoto(applyRequest.getIdentificationInfoBO().getIdCardFront().getFilePath());
                idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFront.getImgBase64());
            }

            // 身份证反面
            if (Objects.nonNull(applyRequest.getIdentificationInfoBO()) &&
                    Objects.nonNull(applyRequest.getIdentificationInfoBO().getIdCardBack()) &&
                    StringUtils.isNotBlank(applyRequest.getIdentificationInfoBO().getIdCardBack().getFilePath())) {
                ImageInfoReq idCardBack = this.conventPhoto(applyRequest.getIdentificationInfoBO().getIdCardBack().getFilePath());
                idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBack.getImgBase64());
            }

            // 保存用户照片到图像服务，并记录日志
            log.info("调用影像件服务...");
            List<ImgInfoResp> userImages = imageDataService.saveBatchImg(applyRequest.getUid(), applyRequest.getChannel(), faceImages, idCardImages);
            log.info("{} 转换用户图片 = {}", SystemConstant.LXJ_ROUTENAME, JSON.toJSONString(userImages));
            // 置空，不需要传给AC
            applyRequest.getIdentificationInfoBO().setIdCardFront(null);
            applyRequest.getIdentificationInfoBO().setIdCardBack(null);
            applyRequest.setFaceInfoBO(null);
            return true;
        } catch (Exception e) {
            // 记录转换图片过程中的异常，并抛出服务错误异常
            log.error("转换图片异常.", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }
    }

    private ImageInfoReq conventPhoto(String imgId) {
        InputStream is = null;
        ImageInfoReq imageInfoReq;
        try {
            // 下载文件
            is = fileService.downThirdFile(imgId);
            String imgBase64 = Base64Utils.inputStream2Base64(is);
            imageInfoReq = new ImageInfoReq();
            imageInfoReq.setImgBase64(imgBase64);
        } catch (Exception e) {
            log.error(StrUtil.format("{} 无法下载 url:{}", SystemConstant.LXJ_ROUTENAME, imgId), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
        }
        return imageInfoReq;
    }

    /**
     * 在所有属性设置完成后执行的方法
     *
     * 此方法主要用于在属性设置完成后进行一些初始化或检查操作
     * 它是Spring框架的InitializingBean接口的一部分，允许对象在所有必需的属性被设置后执行初始化逻辑
     *
     * @throws Exception 如果初始化过程中发生错误，则抛出异常
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("{} beforeCreditSubmitServiceImpl start", SystemConstant.LXJ_ROUTENAME);
    }


}

