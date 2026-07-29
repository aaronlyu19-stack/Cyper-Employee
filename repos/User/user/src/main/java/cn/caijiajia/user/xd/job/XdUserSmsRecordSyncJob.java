package cn.caijiajia.user.xd.job;

import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.job.base.AbstractJobExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.xd.bo.XdUserSmsRecordCsvDto;
import cn.caijiajia.user.xd.dao.XdUserRegistryDao;
import cn.caijiajia.user.xd.dao.XdUserSmsRecordDao;
import cn.caijiajia.user.xd.domain.XdUserRegistry;
import cn.caijiajia.user.xd.domain.XdUserSmsRecord;
import cn.caijiajia.user.xd.service.XdUserOssService;
import com.alibaba.fastjson.JSON;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.joda.time.DateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * XdUserSmsRecordSyncJob
 */
@JobInfo
@Slf4j
@RequiredArgsConstructor
public class XdUserSmsRecordSyncJob extends AbstractJobExecutor<OSSObjectSummary, XdUserSmsRecordSyncJob.UserInfoSyncJobConfig> {
    private final XdUserOssService userOssService;
    private final XdUserRegistryDao userRegistryDao;
    private final XdUserSmsRecordDao userSmsRecordDao;
    private final Configs configs;

    @Override
    protected List<OSSObjectSummary> getTasks(UserInfoSyncJobConfig jobConfig) {
        Map<String, String> config = configs.getXdOssConfig();
        String bucketName = config.get("bucketName");
        String ds = StringUtils.defaultIfBlank(jobConfig.getDs(), DateFormatUtils.format(DateTime.now().minusDays(1).toDate(), "yyyyMMdd"));
        String filePath = config.get("path_user_sms_record_sync") + "/ds=" + ds + "/";
        String account = config.get("account");
        if (StringUtils.isBlank(bucketName)) {
            log.warn("[小贷用户短信记录同步] 存储桶未配置 {}", JSON.toJSONString(config));
            return new ArrayList<>();
        }
        List<OSSObjectSummary> summaries = userOssService.listObjects(bucketName, filePath, account);
        if (CollectionUtils.isEmpty(summaries)) {
            log.warn("[小贷用户短信记录同步] 找不到指定数据文件，分区：{}", ds);
            return new ArrayList<>();
        }
        return summaries;
    }

    @Override
    protected List<OSSObjectSummary> getShardingTasks(List<OSSObjectSummary> summaries, UserInfoSyncJobConfig jobConfig) {
        if (jobConfig.getShardingTotal() <= 1){
            return summaries;
        }
        return summaries.stream().filter(summary -> Math.abs(summary.getKey().hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem()).collect(Collectors.toList());
    }

    @Override
    protected boolean handleTask(OSSObjectSummary summary) {
        Map<String, String> config = configs.getXdOssConfig();
        String bucketName = config.get("bucketName");
        String account = config.get("account");
        try {
            List<XdUserSmsRecordCsvDto> infoCsvDtos = userOssService.bufferedReader(bucketName, summary.getKey(), account, XdUserSmsRecordCsvDto.class);
            if (CollectionUtils.isNotEmpty(infoCsvDtos)) {
                infoCsvDtos.forEach(this::syncUserSmsRecordInfo);
            }
        } catch (Exception e) {
            log.error("[小贷用户短信记录同步] 文件处理异常: {}", summary.getKey(), e);
        }
        return true;
    }

    /**
     * syncUserSmsRecordInfo
     * @param infoCsvDto infoCsvDto
     */
    public void syncUserSmsRecordInfo(XdUserSmsRecordCsvDto infoCsvDto) {
        try {
            String uid = infoCsvDto.getUid();
            XdUserRegistry registry = userRegistryDao.findByUid(uid);
            if (registry == null) {
                log.warn("[小贷用户短信记录同步] 用户注册信息不存在，uid：{}", uid);
                return;
            }
            XdUserSmsRecord smsRecord = userSmsRecordDao.findByMsgId(infoCsvDto.getMsgId());
            if (smsRecord == null) {
                createUserSmsRecord(infoCsvDto, registry);
                return;
            }
            updateUserSmsRecordInfo(smsRecord, registry, infoCsvDto);
            log.debug("[小贷用户短信记录同步] 同步短信记录成功，uid：{}", infoCsvDto.getUid());
        } catch (Exception e) {
            log.error("[小贷用户短信记录同步] 同步短信记录失败，uid：{}", infoCsvDto.getUid(), e);
        }
    }

    private void createUserSmsRecord(XdUserSmsRecordCsvDto infoCsvDto, XdUserRegistry registry) {
        XdUserSmsRecord smsRecord = new XdUserSmsRecord();
        smsRecord.setUid(registry.getUid());
        smsRecord.setMsgId(infoCsvDto.getMsgId());
        smsRecord.setMobile(registry.getMobile());
        smsRecord.setMobileMd5(registry.getMobileMd5());
        smsRecord.setSentStatus(infoCsvDto.getSendStatus());
        smsRecord.setTemplateCode(infoCsvDto.getTemplateCode());
        smsRecord.setTemplateContent(infoCsvDto.getTemplateContent());
        smsRecord.setContent(infoCsvDto.getContent());
        smsRecord.setSentAt(infoCsvDto.getSentAt());
        smsRecord.setTouchStatus(infoCsvDto.getTouchStatus());
        smsRecord.setCreatedAt(infoCsvDto.getCreatedAt());
        smsRecord.setUpdatedAt(infoCsvDto.getUpdatedAt());
        userSmsRecordDao.save(smsRecord);
    }

    private void updateUserSmsRecordInfo(XdUserSmsRecord smsRecord, XdUserRegistry registry, XdUserSmsRecordCsvDto infoCsvDto) {
        smsRecord.setUid(registry.getUid());
        smsRecord.setMsgId(infoCsvDto.getMsgId());
        smsRecord.setMobile(registry.getMobile());
        smsRecord.setMobileMd5(registry.getMobileMd5());
        smsRecord.setTemplateCode(infoCsvDto.getTemplateCode());
        smsRecord.setTemplateContent(infoCsvDto.getTemplateContent());
        smsRecord.setContent(infoCsvDto.getContent());
        smsRecord.setSentAt(infoCsvDto.getSentAt());
        smsRecord.setSentStatus(infoCsvDto.getSendStatus());
        smsRecord.setTouchStatus(infoCsvDto.getTouchStatus());
        smsRecord.setCreatedAt(infoCsvDto.getCreatedAt());
        smsRecord.setUpdatedAt(infoCsvDto.getUpdatedAt());
        userSmsRecordDao.updateByPrimaryKeyHints(smsRecord, new Hints<XdUserSmsRecord>().ignoreNullValue(false));
    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    static class UserInfoSyncJobConfig extends JobConfig {
        private String ds;
    }
}
