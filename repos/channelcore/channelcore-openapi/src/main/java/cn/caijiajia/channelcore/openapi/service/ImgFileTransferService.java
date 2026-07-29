package cn.caijiajia.channelcore.openapi.service;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.imagedata.common.req.CheckPhotoValidReq;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 图片服务
 * @author wuxiaoxing
 * @date 2024/5/17 19:38
 */
@Service
public class ImgFileTransferService {

    @Resource
    private FileService fileService;

    @Autowired
    private ImageDataService imageDataService;

    @Resource
    private IFileTransferService fileTransferService;

    /**
     * 根据序列号和渠道号获取用户申请文件的分类映射。
     *
     * @param serial 序列号，用于查询申请文件的关键标识。
     * @param channel 渠道号，标识申请文件来源的渠道。
     * @return 返回一个映射，其中键是文件类型，值是该类型下的用户申请文件列表，按更新时间降序排列。
     * @throws ServiceException 如果查询结果为空，则抛出异常。
     */
    public Map<String, List<UserApplyFile>> userApplyFileMap(String serial,String channel){
        // 根据序列号和渠道号查询用户申请的文件列表
        List<UserApplyFile> userApplyFiles = fileTransferService.findBySerialAndChannel(serial, channel);
        // 检查查询结果是否为空，为空则抛出异常
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(userApplyFiles), () -> new ServiceException("进件照片不能为空"));

        // 对查询结果进行过滤和排序，只保留更新时间不为空的文件，并按更新时间从新到旧排序
        // 最后按照文件类型进行分组，返回一个类型到文件列表的映射
        return userApplyFiles.stream()
                .filter(userApplyFile -> userApplyFile.getUpdatedAt() != null)
                .sorted(Comparator.comparing(UserApplyFile::getUpdatedAt).reversed())
                .collect(Collectors.groupingBy(UserApplyFile::getType));
    }

    /**
     * 将用户申请文件转换为Base64编码的字符串。
     * 此方法主要用于处理OCR和人脸照片，首先从文件服务下载照片，然后将其转换为Base64编码，
     * 并进行图片合法性校验。
     *
     * @param userApplyFile 包含文件扩展信息的用户申请文件对象。期望此对象中包含用于下载文件的扩展信息。
     * @return 转换为Base64编码的图片字符串。
     * @throws Exception 如果图片下载失败或图片校验不通过，则抛出异常。
     */
    public String conventPhotoBase64(UserApplyFile userApplyFile) throws Exception {
        InputStream is = null;
        try {
            //获取ocr和人脸的文件下载并上传
            ImageInfoReq imgInfo = JSONObject.parseObject(userApplyFile.getExtInfo(), ImageInfoReq.class);
            is = fileService.downOssFile(imgInfo);
            final String imgBase64 = Base64Utils.inputStream2Base64(is);
            // 对图片进行合法性校验
            CheckPhotoValidReq checkPhotoValidReq = new CheckPhotoValidReq();
            checkPhotoValidReq.setBase64(imgBase64);
            final Boolean checkPhotoValid = imageDataService.checkPhotoValid(checkPhotoValidReq);
            if (!checkPhotoValid) {
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO.getCode(), "image check error");
            }
            // 返回imgBase64
            return imgBase64;
        } finally {
            // 确保InputStream被关闭
            org.apache.commons.compress.utils.IOUtils.closeQuietly(is);
        }
    }
}
