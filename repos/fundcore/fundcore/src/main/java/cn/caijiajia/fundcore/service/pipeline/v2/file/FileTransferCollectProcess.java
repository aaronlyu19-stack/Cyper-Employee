package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.pipeline.v2.file.builder.IFileGwTransferReqBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 文件汇总传输
 *
 * @Author wangjingyuan
 * @Date 2020/5/19 3:44 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileTransferCollectProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private IFileGwTransferReqBuilder fileGwTransferReqBuilder;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            List<FileGwTransferReq> fileGwTransferReq = fileGwTransferReqBuilder.buildFileTransferReq(lendTransBo, processContext.getFacts());
            for (FileGwTransferReq req : fileGwTransferReq) {
                FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(req);
                if (fileGwTransferResp != null
                        && fileGwTransferResp.isAccept()
                        && "2000".equals(fileGwTransferResp.getCode())) {
                    lendTransBo.getLendProcess().setDstPath(fileGwTransferResp.getDstPath());
                    List<String> fileNames = req.getSubFileTransferReqs().stream()
                            .map(subReq -> subReq.getDstFileName())
                            .collect(toList());
                    lendTransBo.setContractNames(fileNames);
                } else {
                    return pause(fileGwTransferResp != null ? fileGwTransferResp.getDesc() : "请求异常网关返回未空");
                }
            }
            return next();
        } catch (Exception e) {
            log.warn("文件传输异常", e);
            return pause("文件传输异常");
        }
    }

}
