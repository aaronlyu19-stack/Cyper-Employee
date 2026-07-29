package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class XzTrustUploadFileProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private FileTransferService fileTransferService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            String bizSerial = UUID.randomUUID().toString().replaceAll("-", "");
            String fileType = FileGenTypeEnum.LOANCONTRACTUPLOAD.name();
            String fileName = new StringBuilder().append(lendTransBo.getBank()).append("/").append(fileType).append("/")
                    .append(bizSerial).append(".txt").toString().toLowerCase();
            FileTransferBo fileGenBo = FileTransferBo.builder()
                    .fileName(fileName).contentType("txt").bank(lendTransBo.getBank())
                    .fileGenType(FileGenTypeEnum.LOANCONTRACTUPLOAD).execDate(new Date()).build();
            // 上传文件流
            if (!s3FileTransferService.uploadStrings(fileGenBo.getFileName(),
                    fileGenBo.getContentType(), "")) {
                log.warn("上传S3失败");
                return createPausedProcessResult("上传S3失败");
            }

            String interfaceId = new StringBuilder().append("u.").append(lendTransBo.getBank()).append(".").append(fileType).toString().toLowerCase();
            Map<String, Object> ext = Maps.newHashMap();
            ext.put("fileNo", lendTransBo.getLendProcess().getCreditApplyNo());
            FileTransferNode node = FileTransferNode.builder()
                    .bizSerial(bizSerial)
                    .fileName(fileName).interfaceId(interfaceId)
                    .ext(ext)
                    .build();

            FileTransferResultBo result = fileTransferService.executeFileTransfer(node);
            if (result.getStatus() != StatusEnum.SUCCESS) {
                log.info("文件传输失败,node:{}", JSONObject.toJSONString(node));
                return createPausedProcessResult("文件传输失败，待重试");
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("文件传输失败", e);
            return createPausedProcessResult("文件传输失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
