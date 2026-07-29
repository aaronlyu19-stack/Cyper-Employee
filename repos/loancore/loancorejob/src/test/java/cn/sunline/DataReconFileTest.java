package cn.sunline;

import cn.sunline.cls.own.batch.tools.PrepareContext;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.service.SystemStatusService;
import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.MDC;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import java.util.Date;
import java.util.UUID;

/**
 * @program: cls-parent
 * @description: 分润对账job测试
 * @author: moruihai
 * @create: 2022-02-25 14:41
 **/

@Ignore
public class DataReconFileTest extends BaseTest{
    @Autowired
    private SystemStatusService systemStatusService;

    @Autowired
    private PrepareContext prepareContext;

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private JobRegistry jobRegistry;

    @Test
    public void testZYXFJob() throws Exception {
        String externalData = "20220324";

        try {
            MDC.put("traceId", UUID.randomUUID().toString());
            KC.threadLocal.setCurrentOrg(Constants.ORG);

            Date date = systemStatusService.getSystemStatus().getBizDate();
            if (!StringUtils.isEmpty(externalData)) {
                date = DateUtils.parse(externalData, DateUtils.YYYYMMDD);
            }
            prepareContext.prepare(date);

            Job job = jobRegistry.getJob("zyxfbankv5Job");
            Date bizDate = date;//systemStatusService.getSystemStatus().getBizDateTime();
            JobParameters jpb = new JobParametersBuilder().addDate("batch.date", bizDate).addString("org", Constants.ORG)
                    .addString("batch.isEndDateBatch", "N").addLong("batch.seq.id", System.currentTimeMillis()).toJobParameters();
            jobLauncher.run(job, jpb);

        } catch (Exception e) {
            throw new Exception(e);
        } finally {
            prepareContext.clear();
        }
    }
}
