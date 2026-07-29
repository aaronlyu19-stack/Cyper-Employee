package cn.caijiajia.fundcore.service.pipeline.download;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.download.DownFileResult;
import cn.caijiajia.fundcore.bo.download.DownFileTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PsbcContractDownProcess extends AutoNameProcess<DownFileTransBo> {
    @Override
    protected ProcessResult doProcess(ProcessContext<DownFileTransBo> processContext, DownFileTransBo downFileTransBo) {
        if (StringUtils.isNotEmpty(downFileTransBo.getPrepareFileName())) {
            DownFileResult downFileResult = fundGatewayAdaptor.sendMsg(downFileTransBo.getBank(), TransCodeEnum.CONTRACT_DOWN, JSONObject.toJSONString(downFileTransBo), DownFileResult.class);
            if (downFileResult != null && downFileResult.getStatus() == StatusEnum.SUCCESS || downFileResult.getStatus() == StatusEnum.FAIL) {
                return next();
            }
        }
        return pause("合同下载处理中..");
    }
}
