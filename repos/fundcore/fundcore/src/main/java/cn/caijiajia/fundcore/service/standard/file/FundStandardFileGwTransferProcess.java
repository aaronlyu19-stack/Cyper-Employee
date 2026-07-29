package cn.caijiajia.fundcore.service.standard.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 标准化-文件传输
 *
 * @author liuchenglong
 * @date 2022/07/22/14:14
 */
@Slf4j
@Service
public class FundStandardFileGwTransferProcess extends AbstractStandardBizFlowProcess<FileTransferBo> {

    @Autowired
    private IFileTransferService fileTransferService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<FileTransferBo> context, FileTransferBo fileTransferBo) {
        try {
            FileTransferNode node = fileTransferBo.getFirst();
            log.info("传输节点信息：{}", JSONObject.toJSONString(node));
            if (Objects.isNull(node)) {
                return createSuccessProcessResult();
            }
            FileTransferResultBo result = fileTransferService.executeFileTransfer(node, BankEnum.valueOf(fileTransferBo.getBank()));
            if (!Objects.equals(result.getStatus(), StatusEnum.SUCCESS)) {
                return createPausedProcessResult("标准化-文件未上传成功，暂停等待上传", true);
            }
            if (fileTransferBo.getFilePath() == null) {
                fileTransferBo.setFilePath(Maps.newHashMap());
            }
            fileTransferBo.getFilePath().put(node.getFileName(), result.getDstPath());
            // 如果有下一个文件传输内容则设置输入项为YES
            FileTransferNode nextNode = node.getNext();
            if (Objects.isNull(nextNode)) {
                context.addFact(DecisionInputConstant.FILE_TRANSFER_TO_DO, YesNoEnum.NO);
            } else {
                context.addFact(DecisionInputConstant.FILE_TRANSFER_TO_DO, YesNoEnum.YES);
            }
            // 将下一个节点设置为新的首节点
            fileTransferBo.setFirst(nextNode);
            return createSuccessProcessResult();
        } catch (Exception e) {
            return createPausedProcessResult("标准化-文件传输异常，待重试", true);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
