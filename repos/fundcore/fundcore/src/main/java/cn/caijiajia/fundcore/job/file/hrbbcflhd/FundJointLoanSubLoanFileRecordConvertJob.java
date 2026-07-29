package cn.caijiajia.fundcore.job.file.hrbbcflhd;

import cn.caijiajia.fundcore.bo.job.SubLoanFileRecordConvertBO;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.job.recon.SubLoanFileRecordConvertService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 资方联合贷对账文件转换
 *
 * @author huchen
 * @date 2025/09/10
 */
@JobInfo(jobName = "fundJointLoanSubLoanFileRecordConvertJob")
@Slf4j
public class FundJointLoanSubLoanFileRecordConvertJob extends JobExecutor {

    @Autowired
    private SubLoanFileRecordConvertService service;

    /**
     * 1、获取文件信息 (子借据的对账文件)
     * 2、读取文件按照文件的子资方查询对应的资金
     * 3、把数据重新组装然后上传到oss
     *
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        if (Strings.isNullOrEmpty(externalData)) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数不能为空");
        }
        SubLoanFileRecordConvertBO convertBO = JSON.parseObject(externalData, SubLoanFileRecordConvertBO.class);
        DbKeyThreadlocalStore.setBankThreadLocal(convertBO.getBank());
        log.info("开始执行标准对账文件转换");
        if (StringUtils.isBlank(convertBO.getExecuteDate())) {
            convertBO.setExecuteDate(DateUtils.getYesterDayByStyle(DateStyle.YYYYMMDD));
        }

        // 批量处理
        if (CollectionUtils.isNotEmpty(convertBO.getTypeList())) {
            convertBO.getTypeList().forEach(type -> {
                convertBO.setType(type);
                service.executeTask(convertBO);
            });
            return JobResult.success();
        }

        service.executeTask(convertBO);
        return JobResult.success();
    }
}
