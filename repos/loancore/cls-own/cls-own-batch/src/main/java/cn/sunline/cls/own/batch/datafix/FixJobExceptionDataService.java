package cn.sunline.cls.own.batch.datafix;

import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.cls.own.batch.datafix.confplus.BatchJobFixConfig;
import cn.sunline.cls.own.batch.logmonitor.CutDayAutoFixService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class FixJobExceptionDataService {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CutDayAutoFixService cutDayAutoFixService;

    @Autowired
    private BatchJobFixConfig batchJobFixConfig;

    public void fixLedgerJob(JobStatusDef jobStatus, Long instId, Date updateTime) {
        /**
         * 1.查询推送台账的job状态  参照 CutDayFixJob queryKbBatchInst
         * 2.检查job的状态是否可以修复，不需要修复打日志退出
         *   场景1：KbBatchInst.jobStatus= STARTING\STARTED\UNKNOWN,且【updated_at和当前时间的间隔超过1小时或者有手动标记】
         *   场景2：KbBatchInst.jobStatus= STARTFAILED\FAILED
         * 3.修复的场景，执行sql修复job 参照：CutDayAutoFixService
         * 4.写单侧 FixJobExceptionDataServiceTest 参照 DailyJobTest
         */
        if (JobStatusDef.STARTFAILED.equals(jobStatus) || JobStatusDef.FAILED.equals(jobStatus)){
            cutDayAutoFixService.fixExceptionJobStatus(instId);
            return;
        }
        if (JobStatusDef.STARTING.equals((jobStatus)) || JobStatusDef.STARTED.equals(jobStatus) || JobStatusDef.UNKNOWN.equals(jobStatus)){
            long diffMillis = new Date().getTime() - updateTime.getTime();
            if (diffMillis > batchJobFixConfig.getBatchJobFixTimeoutMillis()){
                cutDayAutoFixService.fixExceptionJobStatus(instId);
                return;
            }
        }
        logger.info("批量实例id{}当前状态不为失败", instId);
    }
}
