package cn.caijiajia.channelcore.components.service.file;


import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoExtBo;
import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.FileHandleStatus;
import cn.caijiajia.channelcore.repository.entity.FileLog;
import cn.caijiajia.channelcore.repository.entity.FileSyncRequest;
import cn.caijiajia.channelcore.req.FileSyncReq;
import cn.caijiajia.channelcore.resp.BaseResp;
import cn.hutool.core.util.EnumUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.util.Optional;

/**
 * @author xiayu
 */
@Service
public class FileConverter {

    /**
     * 转换文件信息对象
     * @param channel channel
     * @param uid uid
     * @param openId openId
     * @param lawId lawId
     * @return FileInfoExtBo
     */
    public FileInfoExtBo convertFileInfoExtBo(String channel, String uid, String openId, String lawId) {
        FileInfoExtBo fileInfoExtBo = new FileInfoExtBo();
        fileInfoExtBo.setChannel(channel);
        fileInfoExtBo.setOpenId(openId);
        fileInfoExtBo.setUid(uid);
        fileInfoExtBo.setLawId(lawId);
        return fileInfoExtBo;
    }

    public FileLog convertBusFileLog(FileInfoExtBo fileInfoExtBo, FileInfoBo fileInfoBo) {
        FileLog busFileLog = new FileLog();
        busFileLog.setSerial(fileInfoExtBo.getLawId());
        busFileLog.setOpenId(fileInfoExtBo.getOpenId());
        busFileLog.setUid(fileInfoExtBo.getUid());
        busFileLog.setChannel(fileInfoExtBo.getChannel());
        busFileLog.setType(fileInfoBo.getFileTypeEnum().name());
        busFileLog.setOriginFilePath(fileInfoBo.getOriginalFilePath());
        busFileLog.setFilePath(fileInfoBo.getFilePath());
        busFileLog.setHandleStatus(FileHandleStatus.SUCCESS.name());
        return busFileLog;
    }

    /**
     * 转换请求体到业务对象
     * @param bizRequest 请求
     * @return bo
     */
    public FileSyncBO convertReq(FileSyncReq bizRequest) {
        return FileMapper.INSTANCE.map(bizRequest);
    }

    /**
     * 转换业务对象
     * @param infoInBo 请求
     * @return BaseResp
     */
    public BaseResp convertRes(FileSyncBO infoInBo) {
        return new BaseResp();
    }

    public FileSyncRequest convertFileSyncRequest(FileSyncBO bizBo) {
        FileSyncRequest fileSyncRequest = new FileSyncRequest();
        fileSyncRequest.setBizSerial(bizBo.getBizSerialNo());
        fileSyncRequest.setChannel(bizBo.getChannel());
        fileSyncRequest.setEntryScene(bizBo.getScene().name());
        fileSyncRequest.setStatus(FileHandleStatus.INIT.name());
        fileSyncRequest.setFileInfo(JSON.toJSONString(bizBo));
        return fileSyncRequest;
    }

    /**
     * 转换文件同步请求
     * @param fileSyncRequest 文件请求对象
     * @return FileSyncBO
     */
    public FileSyncBO convertToBo(FileSyncRequest fileSyncRequest) {
        FileSyncBO fileSyncBO = Optional.ofNullable(fileSyncRequest)
                .map(FileSyncRequest::getFileInfo)
                .map(e -> JSON.parseObject(e, FileSyncBO.class))
                .orElse(null);
        if (fileSyncBO != null) {
            fileSyncBO.setId(fileSyncRequest.getId());
        }
        return fileSyncBO;
    }
}
