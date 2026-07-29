package cn.caijiajia.channelcore.openapi.service.lxj;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.service.CommonChannelService;
import cn.caijiajia.channelcore.openapi.service.ImgFileTransferService;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 贷中补件
 */
@Service
@Slf4j
public class LxjBeforeLendSubmitServiceImpl implements IBeforeLendSubmitService {

    @Autowired
    private ImageDataService imageDataService;

    @Autowired
    private ImgFileTransferService FileTransferService;


    @Autowired
    private CommonChannelService commonChannelService;


    @Override
    public String getCreditChannel() {
        return SystemConstant.LXJ_ROUTENAME;
    }

    /**
     * 在提交借呗申请前执行的前置检查和数据处理。
     * 这个方法主要完成以下功能：
     * 1. 从借呗申请参数中提取基本信息；
     * 2. 保存影像文件；
     * 3. 更新身份证有效期信息；
     * 4. 发送更新用户申请信息的请求。
     *
     * @param lendParams 借呗申请参数，包含原始请求信息和用户标识等。类型为LendParams。
     * @return 返回一个布尔值，如果处理成功返回true，否则返回false。
     */
    @Override
    public Boolean beforeLendSubmit(LendParams lendParams) {

        if (BooleanUtils.isNotTrue(commonChannelService.needUpdateIdCardEndDate(lendParams.getUid(), lendParams.getChannel()))) {
            return true;
        }
        try {
            if (Objects.isNull(lendParams.getIdentificationInfoBO())) {
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "ocrInfo不能为空");
            }
            // 更新身份证图片
            commonChannelService.newImgDataBeforeCreditSubmit(lendParams.getIdentificationInfoBO(), lendParams.getUid(), lendParams.getChannel());

            // 更新实名信息
            commonChannelService.updateUserApplyInfo(lendParams.getUid(), lendParams.getIdentificationInfoBO(), lendParams.getChannel());
        } catch (Exception e) {
            log.error("借款serial:{},uid:{},更新身份证失败:{}", lendParams.getSerial(), lendParams.getUid(), e.getMessage());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "身份证过期");
        }
        return true;

    }


    /**
     * 批量保存用户上传的图片资料
     *
     * @param lendParams       包含贷款相关参数的对象，其中含有用户序列号
     * @param userApplyFileMap 上传的文件
     * @throws Exception 抛出异常，用于处理图片保存过程中的任何错误
     */
    private void saveBatchImg(LendParams lendParams, Map<String, List<UserApplyFile>> userApplyFileMap) throws Exception {

        // 处理身份证正面图片，转换为Base64字符串并保存到映射中
        Map<String, String> idCardImages = Maps.newHashMap();
        // 身份证正面
        List<UserApplyFile> idCardFrontFiles = userApplyFileMap.get(FileTypeEnum.idCardFront.name());
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(idCardFrontFiles), () -> new ServiceException("身份证正面照片不能为空"));
        String idCardFront = FileTransferService.conventPhotoBase64(idCardFrontFiles.get(0));
        idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFront);

        // 身份证反面
        List<UserApplyFile> idCardBackFiles = userApplyFileMap.get(FileTypeEnum.idCardBack.name());
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(idCardBackFiles), () -> new ServiceException("身份证反面照片不能为空"));
        String idCardBack = FileTransferService.conventPhotoBase64(idCardBackFiles.get(0));
        idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBack);

        // 上传影像件服务
        final List<ImgInfoResp> imgInfoResps = imageDataService.saveBatchImg(lendParams.getUid(), getCreditChannel(), Maps.newHashMap(), idCardImages);
        log.info("{} {} 转换用户图片 = {}", getCreditChannel(), "BeforeLendSubmitService", JSON.toJSONString(imgInfoResps));
    }


}
