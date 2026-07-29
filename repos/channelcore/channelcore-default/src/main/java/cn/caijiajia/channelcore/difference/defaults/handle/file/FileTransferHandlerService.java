package cn.caijiajia.channelcore.difference.defaults.handle.file;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.file.FileTransferResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/*
 * 文件推送接口
 * */
@RestFulHandler(name = "fileTransfer", describe = "【接口】文件推送接口")
public class FileTransferHandlerService extends AbsRestFulHandlerService<FileTransferRequest, FileTransferResponse> {

    @Resource
    private UserInfoLocalService userInfoLocalService;
    @Resource
    private IFileTransferService fileTransferService;
    @Resource
    private FileService fileService;

    @Override
    public void verifyParameter(FileTransferRequest request) throws BizException {

    }

    @Override
    public FileTransferResponse handle(FileTransferRequest fileTransferRequest) throws ServiceException {
        String cuid = fileTransferRequest.getCuid();
        String channel = HttpReqContextLocal.getChannel();
        UserInfo userInfo = userInfoLocalService.getUserByCuidAndChannelNoError(cuid, channel);
        FileTransferResponse fileTransferResponse = new FileTransferResponse();
        List<ImageInfoReq> fileList = new ArrayList<>();
        fileTransferResponse.setFileList(fileList);
        List<FileTransferReq> fileTransfers = fileTransferRequest.getFiles();
        if (!CollectionUtils.isEmpty(fileTransfers)) {
            for (FileTransferReq transferReq : fileTransfers) {
                try {
                    byte[] img = org.apache.commons.codec.binary.Base64.decodeBase64(transferReq.getContent());
                    ByteArrayInputStream byteArray = new ByteArrayInputStream(img);
                    //上传文件
                    ImageInfoReq imageInfoReq = fileService.uploadTransferFile(byteArray, channel, UUID.randomUUID().toString(), "/transfer");
                    imageInfoReq.setTag(transferReq.getType().name());
                    fileList.add(imageInfoReq);
                    //保存文件记录
                    UserApplyFile userApplyFile = new UserApplyFile();
                    userApplyFile.setSerial(fileTransferRequest.getSerial());
                    userApplyFile.setCuid(fileTransferRequest.getCuid());
                    userApplyFile.setUid(userInfo != null ? userInfo.getUid() : null);
                    userApplyFile.setChannel(channel);
                    userApplyFile.setType(transferReq.getType().name());
                    userApplyFile.setAddress(imageInfoReq.getFilePath() + "/" + imageInfoReq.getFileName());
                    userApplyFile.setExtInfo(JSON.toJSONString(imageInfoReq));
                    fileTransferService.saveFile(userApplyFile);
                } catch (Exception e) {
                    logger.error("上传传输文件错误，cuid：{},fileType：{}", cuid, transferReq.getType(), e);
                }
            }
        }
        fileTransferResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        return fileTransferResponse;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
