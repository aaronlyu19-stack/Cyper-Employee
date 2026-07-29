package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 文件存储
 *
 * @Author wangjingyuan
 * @Date 2019-06-12 14:31
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileStoreProcess extends AutoNameProcess<FileTransferBo> {


    /**
     * 文件存储
     *
     * @param context
     * @param param
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo param) {
//        try {
//            // 上传文件流
//            boolean isUploadSuccess = s3FileTransferService.uploadStrings(param.getFileName(),
//                    param.getContentType(), param.getFileContent());
//            if (!isUploadSuccess) {
//                log.warn("上传S3失败");
//                return createPausedProcessResult("上传S3失败");
//            }
//            return createSuccessProcessResult();
//        } catch (Exception e) {
//            log.warn("文件写入失败", e);
//            return createPausedProcessResult("文件写入失败");
//        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
