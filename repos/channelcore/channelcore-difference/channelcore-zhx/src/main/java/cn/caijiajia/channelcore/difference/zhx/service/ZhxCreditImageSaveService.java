package cn.caijiajia.channelcore.difference.zhx.service;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.req.CheckPhotoValidReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.UUID;


/**
 * zhx授信文件保存
 *
 * @author wangtaotao
 */
@Slf4j
@Service
public class ZhxCreditImageSaveService {

    @Resource
    private FileService fileService;
    @Resource
    private IFileTransferService fileTransferService;
    @Autowired
    private ImageDataService imageDataService;

    public void saveCreditImageFile(String channel,CreditApplyRequest request) throws ServiceException {
        // 保存图像文件
        IdentificationInfoReq idCardOcrInfo = request.getIdentificationInfoBO();
        if(idCardOcrInfo==null){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "身份证信息不为空");
        }
        if(idCardOcrInfo.getIdCardFront()==null || idCardOcrInfo.getIdCardFront().getImgBase64()==null){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "身份证-正面照片不为空");
        }
        if(idCardOcrInfo.getIdCardBack()==null || idCardOcrInfo.getIdCardBack().getImgBase64()==null){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "身份证-反面照片不为空");
        }

        FaceInfoReq faceInfo = request.getFaceInfoBO();
        if(faceInfo==null || faceInfo.getFacePhoto()==null
                ||faceInfo.getFacePhoto().getImgBase64()==null){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "人脸信息-大头照照片-不为空");
        }

        FileTransferReq idCardFront = FileTransferReq.builder()
                .type(FileTypeEnum.idCardFront)
                .content(idCardOcrInfo.getIdCardFront().getImgBase64())
                .build();
        FileTransferReq idCardBack = FileTransferReq.builder()
                .type(FileTypeEnum.idCardBack)
                .content(idCardOcrInfo.getIdCardBack().getImgBase64())
                .build();

        FileTransferReq facePhoto = FileTransferReq.builder()
                .type(FileTypeEnum.facePhoto)
                .content(faceInfo.getFacePhoto().getImgBase64())
                .build();
        List<FileTransferReq> fileTransferReqs = Lists.newArrayList(idCardFront, idCardBack, facePhoto);
        this.saveFile(channel,request.getCuid(), request.getApplyNo(), fileTransferReqs);
    }

    private void saveFile(String channel,String cuid, String creditApplyNo, List<FileTransferReq> fileTransferReqs) {
        if (CollectionUtils.isNotEmpty(fileTransferReqs)) {
            for (FileTransferReq transferReq : fileTransferReqs) {
                try {
                    // 文件校验
                    CheckPhotoValidReq checkPhotoValidReq = new CheckPhotoValidReq();
                    checkPhotoValidReq.setBase64(transferReq.getContent());
                    final Boolean checkPhotoValid = imageDataService.checkPhotoValid(checkPhotoValidReq);
                    if (!checkPhotoValid) {
                        throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "image check error");
                    }
                    byte[] img = Base64.decodeBase64(transferReq.getContent());
                    ByteArrayInputStream byteArray = new ByteArrayInputStream(img);
                    //上传文件
                    ImageInfoReq imageInfoReq = fileService.uploadTransferFile(byteArray, channel, UUID.randomUUID().toString(), "/transfer");
                    imageInfoReq.setTag(transferReq.getType().name());
                    //保存文件记录
                    UserApplyFile userApplyFile = new UserApplyFile();
                    userApplyFile.setSerial(creditApplyNo);
                    userApplyFile.setCuid(cuid);
                    userApplyFile.setChannel(channel);
                    userApplyFile.setType(transferReq.getType().name());
                    userApplyFile.setAddress(imageInfoReq.getFilePath() + "/" + imageInfoReq.getFileName());
                    userApplyFile.setExtInfo(JSON.toJSONString(imageInfoReq));
                    fileTransferService.saveFile(userApplyFile);
                } catch (Exception e) {
                    log.error("{}上传传输文件错误，cuid：{},fileType：{}", channel,cuid, transferReq.getType(), e);
                    throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "image save error");
                }
            }
        }
    }

}
