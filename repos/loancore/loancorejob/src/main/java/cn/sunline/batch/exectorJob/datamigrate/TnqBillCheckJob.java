package cn.sunline.batch.exectorJob.datamigrate;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.own.facility.query.TnqBillQueryService;
import cn.sunline.common.ThreadLocalContext;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * <pre>
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/17
 */
@JobInfo(jobName = "tnqBillCheckJob")
public class TnqBillCheckJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private TnqBillQueryService tnqBillQueryService;

    @Override
    public JobResult execute(String externalData) {
        try {
            TNQBillReq tnqBillReq = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, TNQBillReq.class))
                    .orElse(new TNQBillReq());

            ThreadLocalContext.setCurrentOrg("SHUHE");
            TNQBillResp tnqBillResp = tnqBillQueryService.tnqBillQuery(tnqBillReq);
            String result = JSONObject.toJSONString(tnqBillResp);
            log.info("tnqBillResp is {}", result);
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
