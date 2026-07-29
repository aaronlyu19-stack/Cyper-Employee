package cn.caijiajia.channelcore.difference.aqy.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.aqy.constants.credit.ImgTypeEnum;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyPicQueryReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.FileService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * 文件下载-老流程
 *
 * @author wangtaotao
 */
@Service
@Slf4j
public class AqyUserImageService {

    @Resource
    private FileService fileService;
    @Resource
    private CommonService commonService;


    /**
     * 图片处理
     * 1。先调用渠道方借口获取图片base64
     * 2。再上传文件oss
     */
    public Map<String, ImageInfoReq> getUserImages(String userId, String idCardFront, String idCardBack, String facePhoto) {
        List<FileTransferReq> fileTransferReqs = Lists.newArrayList();
        // 身份证-正面照片获取base64
        if (StringUtils.isNotBlank(idCardFront)) {
            String imgBase64 = getImgBase64(idCardFront, ImgTypeEnum.ID_FRONT, userId);
            FileTransferReq fileTransferReq = FileTransferReq.builder().type(FileTypeEnum.idCardFront).content(imgBase64).build();
            fileTransferReqs.add(fileTransferReq);
        }
        // 身份证-反面照片
        if (StringUtils.isNotBlank(idCardBack)) {
            String imgBase64 = getImgBase64(idCardBack, ImgTypeEnum.ID_BACK, userId);
            FileTransferReq fileTransferReq = FileTransferReq.builder().type(FileTypeEnum.idCardBack).content(imgBase64).build();
            fileTransferReqs.add(fileTransferReq);
        }
        // 人脸识别-照片
        if (StringUtils.isNotBlank(facePhoto)) {
            String imgBase64 = getImgBase64(facePhoto, ImgTypeEnum.FACE, userId);
            FileTransferReq fileTransferReq = FileTransferReq.builder().type(FileTypeEnum.facePhoto).content(imgBase64).build();
            fileTransferReqs.add(fileTransferReq);
        }

        log.info("fileTransferReqs = {}", JSON.toJSONString(fileTransferReqs));
        // 上传文件
        if (CollectionUtils.isNotEmpty(fileTransferReqs)) {
            return uploadFile(userId, fileTransferReqs);
        }
        return null;
    }


    private String getImgBase64(String url, ImgTypeEnum imgTypeEnum, String userId) {
        AqyPicQueryReq idCardFrontReq = buildAqyPicQueryReq(url, imgTypeEnum, userId);
         // 调用渠道方获取base64
        JSONObject idCardFrontBase64 = commonService.egressPost(SystemConstant.AQY_ROUTENAME,
                "downloadImgUri", idCardFrontReq, null, JSONObject.class);
        if (Objects.isNull(idCardFrontBase64) || StringUtils.isBlank(idCardFrontBase64.getString("base64Data"))) {
            log.warn("爱奇艺，照片获取base64，返回为空， userId = {}", userId);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        }
        return idCardFrontBase64.getString("base64Data");
    }

    private AqyPicQueryReq buildAqyPicQueryReq(String url, ImgTypeEnum imgTypeEnum, String userId) {
        AqyPicQueryReq aqyPicQueryReq = new AqyPicQueryReq();
        aqyPicQueryReq.setUrl(url);
        aqyPicQueryReq.setType(imgTypeEnum.getValue());
        aqyPicQueryReq.setUserId(userId);
        return aqyPicQueryReq;
    }

    private Map<String, ImageInfoReq> uploadFile(String cuid, List<FileTransferReq> fileTransferReqs) {
        Map<String, ImageInfoReq> map = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(fileTransferReqs)) {
            for (FileTransferReq transferReq : fileTransferReqs) {
                try {
                    FileTypeEnum type = transferReq.getType();
                    byte[] img = Base64.decodeBase64(transferReq.getContent());
                    ByteArrayInputStream byteArray = new ByteArrayInputStream(img);
                    //上传文件
                    ImageInfoReq imageInfoReq = fileService.uploadTransferFile(byteArray, SystemChannel.AQY.getChannel(), UUID.randomUUID().toString(), "/transfer");
                    imageInfoReq.setTag(transferReq.getType().name());
                    if (FileTypeEnum.idCardFront.equals(type)) {
                        // 身份证正面
                        map.put("certFrontImageId", imageInfoReq);
                    } else if (FileTypeEnum.idCardBack.equals(type)) {
                        // 身份证反面
                        map.put("certBackImageId", imageInfoReq);
                    } else if (FileTypeEnum.facePhoto.equals(type)) {
                        // 活体
                        map.put("faceReconImageId", imageInfoReq);
                    }
                } catch (Exception e) {
                    log.error("上传传输文件错误，cuid：{},fileType：{}", cuid, transferReq.getType(), e);
                    throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "image save error");
                }
            }
        }
        return map;
    }


}
