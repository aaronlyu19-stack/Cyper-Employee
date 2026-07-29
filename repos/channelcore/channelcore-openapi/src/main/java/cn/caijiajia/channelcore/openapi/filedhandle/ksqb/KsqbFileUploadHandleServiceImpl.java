package cn.caijiajia.channelcore.openapi.filedhandle.ksqb;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.FileUploadFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.req.CheckPhotoValidReq;
import com.alibaba.fastjson.JSON;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.util.UUID;

/**
 * 文件上传处理
 * @author wuxiaoxing
 * @date 2024/5/17 18:19
 */
@Service
public class KsqbFileUploadHandleServiceImpl implements IFieldHandleDifferenceService {
    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.KSQB_FILE.name();
    }
    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }

    @Resource
    private IFileTransferService fileTransferService;

    @Resource
    private FileService fileService;

    @Autowired
    private ImageDataService imageDataService;

    /**
     * 上传文件方法。
     * 该方法负责处理文件的上传逻辑，包括校验文件合法性以及保存文件信息。
     *
     * @param handleVo 包含文件上传所需信息的HandleVo对象，例如图片的Base64编码、申请编号、文件类型等。
     *                 其中，picBase64字段为图片的Base64编码字符串，applyNo为申请编号，fileType为文件类型。
     */
    public void upLoadFile(FileUploadFieldHandleVo handleVo){
        // 如果图片Base64为空，则直接返回
        if(StringUtils.isBlank(handleVo.getPicBase64())){
            return;
        }

        // 对图片进行合法性校验
        CheckPhotoValidReq checkPhotoValidReq = new CheckPhotoValidReq();
        checkPhotoValidReq.setBase64(handleVo.getPicBase64());
        final Boolean checkPhotoValid = imageDataService.checkPhotoValid(checkPhotoValidReq);
        // 如果图片校验失败，抛出业务异常
        if (!checkPhotoValid) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "image check error");
        }

        // 对Base64编码的图片进行解码，并创建输入流
        byte[] img = Base64.decodeBase64(handleVo.getPicBase64());
        ByteArrayInputStream byteArray = new ByteArrayInputStream(img);
        // 上传文件到指定路径，并获取上传后的文件信息
        ImageInfoReq imageInfoReq = fileService.uploadTransferFile(byteArray, channel(), UUID.randomUUID().toString(), "/transfer");
        // 设置文件标签为上传文件的类型
        imageInfoReq.setTag(handleVo.getFileType());

        // 创建并初始化UserApplyFile对象，用于保存文件信息
        UserApplyFile userApplyFile = new UserApplyFile();
        userApplyFile.setSerial(handleVo.getApplyNo());
        userApplyFile.setCuid(handleVo.getApplyNo());
        userApplyFile.setChannel(channel());
        userApplyFile.setType(handleVo.getFileType());
        userApplyFile.setAddress(imageInfoReq.getFilePath() + "/" + imageInfoReq.getFileName());
        // 将文件信息转换为JSON字符串，保存到扩展信息字段
        userApplyFile.setExtInfo(JSON.toJSONString(imageInfoReq));
        // 保存文件信息到数据库
        fileTransferService.saveFile(userApplyFile);

    }
}
