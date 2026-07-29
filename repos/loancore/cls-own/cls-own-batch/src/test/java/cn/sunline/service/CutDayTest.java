package cn.sunline.service;

import cn.sunline.BaseTest;
import cn.sunline.cls.own.batch.tools.Daily6000ProcessService;
import cn.sunline.cls.own.batch.tools.Daily6001StmtProcessService;
import cn.sunline.cls.own.batch.tools.PrepareContext;
import cn.sunline.common.DateUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.MDC;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2020/12/24 10:35
 */
@Ignore
public class CutDayTest extends BaseTest {
  @Autowired
  private Daily6000ProcessService daily6000ProcessService;
  @Autowired
  private Daily6001StmtProcessService daily6001StmtProcessService;
  @Autowired
  private PrepareContext prepareContext;
  @Autowired
  public JobLauncher jobLauncher;
  @Autowired
  @Qualifier("clsDailyJob")
  public Job dailyJob;

  @Test
  public void cutDayTest() {
    List<Long> loanIds = Arrays.asList(4L);
    List<Long> stmtIds = null;
    Date cutDay = DateUtils.parse("2020/12/24", DateUtils.YYYYMMDDSLASH);
    MDC.put("traceId", UUID.randomUUID().toString());
    prepareContext.clear();
    prepareContext.prepare(cutDay);
    if (!CollectionUtils.isEmpty(loanIds)) {
      daily6000ProcessService.process(loanIds);
    }
    if (!CollectionUtils.isEmpty(stmtIds)) {
      daily6001StmtProcessService.process(stmtIds);
    }
    prepareContext.clear();
  }

  @Test
  public void dailly() throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
    JobParameters param =    new JobParametersBuilder().addDate("batch.date", new Date())
        .addString("org","SHUHE")
        .addString("batch.isEndDateBatch","abc")
        .toJobParameters();
    JobExecution execution = jobLauncher.run(dailyJob, param);
  }
}
