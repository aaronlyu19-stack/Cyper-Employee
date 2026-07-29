package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxFaceInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxIdCardOcrInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxCreditApplyRequest;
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
 * 360数科智信授信文件保存
 *
 * @author wangtaotao
 */
@Slf4j
@Service
public class SkzxCreditImageSaveService {

    @Resource
    private FileService fileService;
    @Resource
    private IFileTransferService fileTransferService;
    @Autowired
    private ImageDataService imageDataService;

    public void saveCreditImageFile(SkzxCreditApplyRequest request) throws ServiceException {
        // 保存图像文件
        final SkzxIdCardOcrInfo idCardOcrInfo = request.getIdCardOcrInfo();
        FileTransferReq idCardFront = FileTransferReq.builder()
                .type(FileTypeEnum.idCardFront)
                .content(idCardOcrInfo.getPositive())
                .build();
        FileTransferReq idCardBack = FileTransferReq.builder()
                .type(FileTypeEnum.idCardBack)
                .content(idCardOcrInfo.getNegative())
                .build();
        final SkzxFaceInfo faceInfo = request.getFaceInfo();
        FileTransferReq facePhoto = FileTransferReq.builder()
                .type(FileTypeEnum.facePhoto)
                .content(faceInfo.getBest())
                .build();
        List<FileTransferReq> fileTransferReqs = Lists.newArrayList(idCardFront, idCardBack, facePhoto);
        this.saveFile(request.getUserId(), request.getCreditApplyNo(), fileTransferReqs);
    }

    private void saveFile(String cuid, String creditApplyNo, List<FileTransferReq> fileTransferReqs) {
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
                    ImageInfoReq imageInfoReq = fileService.uploadTransferFile(byteArray, SystemChannel.SKZX.getChannel(), UUID.randomUUID().toString(), "/transfer");
                    imageInfoReq.setTag(transferReq.getType().name());
                    //保存文件记录
                    UserApplyFile userApplyFile = new UserApplyFile();
                    userApplyFile.setSerial(creditApplyNo);
                    userApplyFile.setCuid(cuid);
                    userApplyFile.setChannel(SystemChannel.SKZX.getChannel());
                    userApplyFile.setType(transferReq.getType().name());
                    userApplyFile.setAddress(imageInfoReq.getFilePath() + "/" + imageInfoReq.getFileName());
                    userApplyFile.setExtInfo(JSON.toJSONString(imageInfoReq));
                    fileTransferService.saveFile(userApplyFile);
                } catch (Exception e) {
                    log.error("上传传输文件错误，cuid：{},fileType：{}", cuid, transferReq.getType(), e);
                    throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "image save error");
                }
            }
        }
    }

}
