package cn.caijiajia.fundcore.service.pipeline.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 文件传输process
 *
 * @Author wangjingyuan
 * @Date 2019-05-29 19:27
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileTransferProcess extends AutoNameProcess<FileTransferBo> {

    @Autowired
    private IFileTransferService fileTransferService;

    /**
     * 文件传输处理
     *
     * @param context
     * @param fileTransferBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo fileTransferBo) {
        try {
            FileTransferNode node = fileTransferBo.getFirst();
            log.info("传输节点信息：{}", JSONObject.toJSONString(node));
            if (node != null) {
                FileTransferResultBo result = fileTransferService.executeFileTransfer(node, BankEnum.valueOf(fileTransferBo.getBank()));
                if (result.getStatus() == StatusEnum.SUCCESS) {
                    fileTransferBo.getFilePath().put(node.getFileName(), result.getDstPath());
                    // 如果有下一个文件传输内容则设置输入项为YES
                    FileTransferNode nextNode = node.getNext();
                    if (nextNode != null) {
                        context.addFact(DecisionInputConstant.FILE_TRANSFER_TO_DO, YesNoEnum.YES);
                    } else {
                        context.addFact(DecisionInputConstant.FILE_TRANSFER_TO_DO, YesNoEnum.NO);
                    }
                    // 将下一个节点设置为新的首节点
                    fileTransferBo.setFirst(nextNode);
                } else {
                    return createPausedProcessResult("文件未上传成功，暂停等待上传");
                }
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("文件传输失败", e);
            return createPausedProcessResult("文件传输失败，待重试");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
