package cn.caijiajia.accountingoperation.service.pipeline.offlinerepay;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ErrorResponseConstants;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author LiLinZhi
 * @date 2018-05-23 下午12:10
 */
@Slf4j
@Service
public class PipelineService {

    @Autowired
    private Configs configs;

    public void checkFoticOfflineRepayExp(ProcessParameter parameterMap) {
        Integer order = parameterMap.getOrder();
        if (order != null && order > configs.getOfflineRepayProcessPausedLimit()) {
            String taskSerial = parameterMap.getPipelineTask().getSerial();
            log.error("信托线下还款分期扣款失败.taskSerial:{}, pipelineInfo:{}", taskSerial, JSON.toJSONString(parameterMap));

            throw new CjjServerException(ErrorResponseConstants.FOTIC_OFFLINE_REPAY_EXCEPTION_CODE,
                    ErrorResponseConstants.FOTIC_OFFLINE_REPAY_EXCEPTION_MSG, "taskSerial" + taskSerial);
        }

    }

}
