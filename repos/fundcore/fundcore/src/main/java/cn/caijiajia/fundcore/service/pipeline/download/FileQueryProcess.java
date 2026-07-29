package cn.caijiajia.fundcore.service.pipeline.download;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.download.DownFileResult;
import cn.caijiajia.fundcore.bo.download.DownFileTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class FileQueryProcess extends AutoNameProcess<DownFileTransBo>{
    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<DownFileTransBo> processContext, DownFileTransBo downFileTransBo) {
        DownFileResult downFileResult = fundGatewayAdaptor.sendMsg(downFileTransBo.getBank(), TransCodeEnum.FILE_QUERY, JSONObject.toJSONString(downFileTransBo), DownFileResult.class);
        if (downFileResult != null && StatusEnum.SUCCESS == downFileResult.getStatus()) {
            downFileTransBo.setFileNames(downFileResult.getFileNames());
            List<String> downFileNames = new ArrayList<>();
            downFileTransBo.setDownFileNames(downFileNames);
            processContext.addFact(DecisionInputConstant.FACT_EXIST_FILE, StatusEnum.SUCCESS);
            return next();
        }
        if (downFileResult != null && StatusEnum.NOT_EXIST == downFileResult.getStatus()) {
            boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(processContext.getBizSerial(), getName(), processContext.getFacts(), null);
            if (isOverTimeLimit) {
                processContext.addFact(DecisionInputConstant.FACT_EXIST_FILE, StatusEnum.FAIL);
                return next();
            }
        }
        return pause(Optional.ofNullable(downFileResult).map(DownFileResult::getRetMsg).orElse("返回异常"));
    }
}
