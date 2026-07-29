package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.own.batch.tools.*;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.UUID;

@JobInfo(jobName = "cutDayTestJob")
public class CutDayTestJob extends JobExecutor {

  Logger logger = LoggerFactory.getLogger(this.getClass());
  @Autowired
  private Daily6000ProcessService daily6000ProcessService;
  @Autowired
  private Daily6001StmtProcessService daily6001StmtProcessService;
  @Autowired
  private PrepareContext prepareContext;

  @Autowired
  private CutDddbxTestProcessService cutDddbxTestProcessService;

  @Autowired
  private CutMessageTestProcessService cutMessageTestProcessService;


  @Override
  public JobResult execute(String externalData) {
    try {
      MDC.put("traceId", UUID.randomUUID().toString());

      logger.info("cutDayTestJob:{}", externalData);
      CutDayTestBo testBo = JSONObject.parseObject(externalData, CutDayTestBo.class);
      prepareContext.prepare(testBo.getDay());
      if (!CollectionUtils.isEmpty(testBo.getLoanIds())) {
        daily6000ProcessService.process(testBo.getLoanIds());
      }
      if (!CollectionUtils.isEmpty(testBo.getStmtIds())) {
        daily6001StmtProcessService.process(testBo.getStmtIds());
      }

      if(!CollectionUtils.isEmpty(testBo.getUids())){
        cutMessageTestProcessService.process(testBo.getUids());
      }

      if(!StringUtils.isEmpty(testBo.getDdbxBillNo())){
        cutDddbxTestProcessService.ddbxProcess(testBo.getDdbxBillNo());
      }
    } catch (Exception e) {
      logger.error("cutDayTestJob", e);
      return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
    } finally {
      prepareContext.clear();
    }
    return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
  }
}