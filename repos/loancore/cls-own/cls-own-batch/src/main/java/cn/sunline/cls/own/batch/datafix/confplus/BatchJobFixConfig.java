package cn.sunline.cls.own.batch.datafix.confplus;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;

@AppConf
public class BatchJobFixConfig {
    // 修复 Job 实例 ID
    @ConfElement(name = "batch_job_fix_instance_id")
    private String batchJobFixInstanceId = "3";
    // 超时时间（毫秒）
    @ConfElement(name = "batch_job_fix_timeout_millis")
    private Long batchJobFixTimeoutMillis = 1000L * 60 * 60;

    public String getBatchJobFixInstanceId (){
        return batchJobFixInstanceId;
    }
    public Long getBatchJobFixTimeoutMillis (){
        return batchJobFixTimeoutMillis;
    }
}
