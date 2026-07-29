package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class UploadImageAndContractProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FileTransferService fileTransferService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {

            if (null != lendTransBo.getFileTransferBo()) {
                FileTransferNode node = lendTransBo.getFileTransferBo().getFirst();
                while (node != null) {
                    FileTransferResultBo result = fileTransferService.executeFileTransfer(node);
                    if (result.getStatus() == StatusEnum.SUCCESS) {
                        node = node.getNext();
                        lendTransBo.getFileTransferBo().setFirst(node);
                    } else {
                        log.info("文件传输失败,node:{}", JSONObject.toJSONString(node));
                        return createPausedProcessResult("文件传输失败，待重试");
                    }
                }
            }

        } catch (Exception e) {
            log.warn("文件传输失败", e);
            return createPausedProcessResult("文件传输失败，待重试");
        }
        return createSuccessProcessResult();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
