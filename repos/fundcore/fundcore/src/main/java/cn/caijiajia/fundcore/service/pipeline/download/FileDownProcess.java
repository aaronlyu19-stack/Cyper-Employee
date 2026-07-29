package cn.caijiajia.fundcore.service.pipeline.download;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.download.DownFileResult;
import cn.caijiajia.fundcore.bo.download.DownFileTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

@Slf4j
public class FileDownProcess extends AutoNameProcess<DownFileTransBo> {
    @Override
    protected ProcessResult doProcess(ProcessContext<DownFileTransBo> processContext, DownFileTransBo downFileTransBo) {
        if (CollectionUtils.isNotEmpty(downFileTransBo.getFileNames())) {
            downFileTransBo.setPrepareFileName(downFileTransBo.getFileNames().get(0));
            DownFileResult downFileResult = fundGatewayAdaptor.sendMsg(downFileTransBo.getBank(), TransCodeEnum.FILE_DOWNLOAD_GW, JSONObject.toJSONString(downFileTransBo), DownFileResult.class);
            if (downFileResult != null && downFileResult.getStatus() == StatusEnum.SUCCESS) {
                downFileTransBo.getDownFileNames().add(downFileTransBo.getPrepareFileName());
                downFileTransBo.getFileNames().remove(downFileTransBo.getPrepareFileName());
                if (CollectionUtils.isNotEmpty(downFileTransBo.getFileNames())) {
                    processContext.addFact(DecisionInputConstant.FACT_FILE_DOWN_FINISH, YesNoEnum.NO);
                    return next();
                }
                processContext.addFact(DecisionInputConstant.FACT_FILE_DOWN_FINISH, YesNoEnum.YES);
                return next();
            }
            processContext.addFact(DecisionInputConstant.FACT_FILE_DOWN_FINISH, YesNoEnum.NO);
            return pause("下载文件异常");
        }
        processContext.addFact(DecisionInputConstant.FACT_FILE_DOWN_FINISH, YesNoEnum.YES);
        return next();
    }
}
