package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.filetransform.FileReTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.service.fundcore.filetransform.parser.FileReTransParser;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件传输实现类
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 17:41
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileTransferService implements IFileTransferService {

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Autowired
    private FileReTransParser fileReTransParser;
    @Autowired
    private DefaultFileReqBuilder defaultFileReqBuilder;
    @Autowired
    private List<IFileReqBuilder> fileReqBuilders;


    /**
     * 执行合同上传
     *
     * @param bo
     */
    @Override
    public FileTransferResultBo executeFileTransfer(FileTransferNode bo) {
        return executeFileTransfer(bo, null);
    }

    /**
     * 执行合同上传
     *
     * @param bo
     * @param bank
     * @return
     */
    @Override
    public FileTransferResultBo executeFileTransfer(FileTransferNode bo, BankEnum bank) {
        FileGwTransferReq req = bank == null ?
                defaultFileReqBuilder.build(bo) :
                ServiceSupportUtils.getAnalysisService(fileReqBuilders, bank, defaultFileReqBuilder).build(bo);
        log.info("文件网关请求内容：{}", JSONObject.toJSONString(req));
        FileGwTransferResp response = fileGwTransferAdapter.transfer(req);
        log.info("文件网关返回内容：{}", JSONObject.toJSONString(response));
        if (response != null
                && response.isAccept()
                && "2000".equals(response.getCode())) {
            return FileTransferResultBo.builder().status(StatusEnum.SUCCESS).bizSerial(req.getBizSerial()).dstPath(response.getDstPath()).build();
        } else {
            // 目前只对身份证、活体取值埋点
            LogMonitorUtil.log(LogMonitorUtil.getBizKey(req.getSrcPath()), () -> {
                Map<String, Object> jsonMap = new HashMap<>(8);
                jsonMap.put(LogMonitorUtil.MONITOR_KEY_UID, bo.getUid());
                jsonMap.put(LogMonitorUtil.MONITOR_KEY_BANK, bo.getBank());
                jsonMap.put(LogMonitorUtil.MONITOR_KEY_FILE_PATH, req.getSrcPath());
                jsonMap.put(LogMonitorUtil.MONITOR_KEY_TIMES, 1);
                return jsonMap;
            });
            return FileTransferResultBo.builder().status(StatusEnum.FAIL).bizSerial(req.getBizSerial()).build();
        }
    }

    public void reTransResultBo(FileReTransBo fileReTransBo) {
        fileReTransParser.parserAll(fileReTransBo).exec();
    }
}
