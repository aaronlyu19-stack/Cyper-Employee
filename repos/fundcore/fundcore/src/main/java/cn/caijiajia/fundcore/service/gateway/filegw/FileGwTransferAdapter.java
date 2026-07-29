package cn.caijiajia.fundcore.service.gateway.filegw;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.filegw.feignclient.FilegwFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 文件网关传输适配器
 *
 * @Author wangjingyuan
 * @Date 2019-05-29 19:08
 * @Version 1.0
 **/
@Slf4j
@Component
public class FileGwTransferAdapter {

    @Autowired
    private FilegwFeignClient filegwFeignClient;

    /**
     * 文件网关传输接口
     *
     * @param req
     * @return
     */
    public FileGwTransferResp transfer(FileGwTransferReq req) {
        return filegwFeignClient.transfer(req);
    }


    /**
     * 构建文件网关请求参数
     *
     * @param bizSerial           流水号
     * @param interfaceId         文件网关接口id
     * @param subFileTransferReqs 多文件上传需要给
     * @param extField            扩展参数，用户文件网关占位替换
     * @return
     */
    public FileGwTransferResp fileTransfer(String bizSerial, String interfaceId, List<SubFileTransferReq> subFileTransferReqs, Map<String, Object> extField) {
        FileGwTransferReq fileGwTransferReq = FileGwTransferReq.builder()
                .bizSerial(bizSerial)
                .interfaceId(interfaceId)
                .subFileTransferReqs(subFileTransferReqs)
                .extField(extField)
                .build();

        FileGwTransferResp fileGwTransferResp = null;
        try {
            fileGwTransferResp = transfer(fileGwTransferReq);
            if (fileGwTransferResp != null
                    && fileGwTransferResp.isAccept()
                    && "2000".equals(fileGwTransferResp.getCode())) {
                return fileGwTransferResp;
            }
        } catch (Exception e) {
            log.warn("{}文件网关上传文件异常", bizSerial);
        }

        return FileGwTransferResp.builder()
                .accept(false)
                .desc(fileGwTransferResp != null ? fileGwTransferResp.getDesc() : "请求网关异常")
                .build();
    }

    /**
     * 统一封装文件网关请求内容
     *
     * @param imageBucket 桶名
     * @param srcFileId   源路径
     * @param detFileName 目的路径
     * @return
     */
    public SubFileTransferReq subFileTransferReq(String imageBucket, String srcFileId, String detFileName, String srcFileExt) {
        return SubFileTransferReq.builder()
                .s3Bucket(imageBucket)
                .srcFileId(srcFileId)
                .dstFileName(detFileName)
                .srcFileExt(srcFileExt)
                .build();
    }


}
