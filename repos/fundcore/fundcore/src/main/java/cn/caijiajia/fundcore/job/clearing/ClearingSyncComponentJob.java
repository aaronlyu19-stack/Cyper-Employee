package cn.caijiajia.fundcore.job.clearing;

import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.ClearingPlanSynchronizer;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

@Slf4j
@JobInfo(jobName = "clearingSyncComponentJob")
public class ClearingSyncComponentJob extends JobExecutor {

    @Autowired
    private ClearingPlanSynchronizer clearingPlanSynchronizer;

    /**
     * 异步开启数据同步任务
     *
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        ClearingSyncComponentBo clearingSyncComponentBo = JSONObject.toJavaObject(JSONObject.parseObject(externalData),ClearingSyncComponentBo.class);
        DbKeyThreadlocalStore.setBankThreadLocal(clearingSyncComponentBo.getBank());
        try {
            if (StringUtils.isEmpty(clearingSyncComponentBo.getSyncDate())) {
                clearingSyncComponentBo.setSyncDate(LocalDateUtils.localDate2String(LocalDate.now().minusDays(1), DateStyle.YYYYMMDD));
            }
            if (clearingSyncComponentBo.getFileType() == null) {
                clearingSyncComponentBo.setFileType(SyncFileComponentType.COMMON);
            }
            clearingPlanSynchronizer.syncPlan(clearingSyncComponentBo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch(Exception e) {
            log.warn("异步数据同步异常",e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    public static void main(String[] args) {
        String a = "{\"fileType\":\"SYNC_HB_PLAN\",\"bank\":\"ZRTRUST\"}";
        ClearingSyncComponentBo clearingSyncComponentBo = JSONObject.toJavaObject(JSONObject.parseObject(a),ClearingSyncComponentBo.class);

        System.out.println(JSONObject.toJSONString(clearingSyncComponentBo));
    }

}
