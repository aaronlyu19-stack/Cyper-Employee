package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.own.batch.tools.DdbxClaimTestProcessService;
import cn.sunline.cls.own.batch.tools.DdbxNoClaimTestProcessService;
import cn.sunline.cls.own.batch.tools.PrepareContext;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

/**
 * <pre>
 * 大地保险测试
 * </pre>
 * Created by wangtaotao on 2021/3/24.
 */
@JobInfo(jobName = "ddbxTestJob")
public class DdbxTestJob extends JobExecutor {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private DdbxClaimTestProcessService ddbxClaimTestProcessService;
    @Autowired
    private DdbxNoClaimTestProcessService ddbxNoClaimTestProcessService;
    @Autowired
    private PrepareContext prepareContext;

    @Override
    public JobResult execute(String externalData) {
        try {
            MDC.put("traceId", UUID.randomUUID().toString());
            logger.info("ddbxTestJob:{}", externalData);
            DdbxTestBo testBo = JSONObject.parseObject(externalData, DdbxTestBo.class);
            prepareContext.prepare(Optional.ofNullable(testBo.getDay()).orElse(new Date()));
            String ddbxBillNo = testBo.getDdbxBillNo();
            if (StringUtils.isNotBlank(ddbxBillNo)) {
                if (Boolean.TRUE.equals(testBo.getIsClaim())) {
                    ddbxClaimTestProcessService.doProcess(ddbxBillNo);
                } else {
                    ddbxNoClaimTestProcessService.doProcess(ddbxBillNo);
                }
            }
        } catch (Exception e) {
            logger.error("ddbxTestJob", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            prepareContext.clear();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public static class DdbxTestBo {
        private Date day = new Date();

        private Boolean isClaim;

        private String ddbxBillNo;

        public Date getDay() {
            return day;
        }

        public void setDay(Date day) {
            this.day = day;
        }

        public Boolean getIsClaim() {
            return isClaim;
        }

        public void setIsClaim(Boolean isClaim) {
            this.isClaim = isClaim;
        }

        public String getDdbxBillNo() {
            return ddbxBillNo;
        }

        public void setDdbxBillNo(String ddbxBillNo) {
            this.ddbxBillNo = ddbxBillNo;
        }
    }

}
