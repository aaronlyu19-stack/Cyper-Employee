package cn.sunline.batch.exectorJob.datamigrate;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.base.facility.hbase.HbaseService;
import cn.sunline.cls.base.facility.hbase.table.ClsLoanSnapshotArchInfo;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * <pre>
 * 订单快照查询检查
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/17
 */
@JobInfo(jobName = "tnqSnapshotCheckJob")
public class TnqSnapshotCheckJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private HbaseService hbaseService;

    @Override
    public JobResult execute(String externalData) {
        try {
            if (StringUtils.isNotBlank(externalData)) {
                ClsLoanSnapshotArchInfo loanSnapshotArchInfo = hbaseService.getByRowKey(externalData, ClsLoanSnapshotArchInfo.class);
                String result = JSONObject.toJSONString(loanSnapshotArchInfo);
                log.info("loanSnapshotArchInfo is {}", result);
            }
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
