package cn.caijiajia.user.zhx.job;

import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.zhx.bo.ZhxUserInfoCsvDto;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.zhx.dao.ZhxUserDao;
import cn.caijiajia.user.zhx.dao.ZhxUserRegistryDao;
import cn.caijiajia.user.zhx.domain.ZhxUser;
import cn.caijiajia.user.zhx.domain.ZhxUserRegistry;
import cn.caijiajia.user.job.base.AbstractJobExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.zhx.service.ZhxUserOssService;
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
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 中禾信用户信息同步任务类，继承自 AbstractJobExecutor。
 * 该任务从OSS获取用户信息CSV文件，并同步到数据库中。
 */
@JobInfo
@Slf4j
@RequiredArgsConstructor
public class ZhxUserInfoSyncJob extends AbstractJobExecutor<OSSObjectSummary, ZhxUserInfoSyncJob.UserInfoSyncJobConfig> {
    /**
     * 用户OSS服务，用于与OSS交互。
     */
    private final ZhxUserOssService zhxUserOssService;

    /**
     * 用户DAO，用于操作用户表。
     */
    private final ZhxUserDao userDao;

    /**
     * 用户注册DAO，用于操作用户注册表。
     */
    private final ZhxUserRegistryDao userRegistryDao;

    /**
     * 配置类，包含系统配置信息。
     */
    private final Configs configs;

    /**
     * 获取任务列表。
     *
     * @param jobConfig 任务配置信息
     * @return OSS对象摘要列表
     */
    @Override
    protected List<OSSObjectSummary> getTasks(UserInfoSyncJobConfig jobConfig) {
        Map<String, String> config = configs.getOssConfig();
        String bucketName = config.get("bucketName");
        String ds = StringUtils.defaultIfBlank(jobConfig.getDs(), DateFormatUtils.format(DateTime.now().minusDays(1).toDate(), "yyyyMMdd"));
        String filePath = config.get("path_userinfo_sync") + "/ds=" + ds + "/";
        String account = config.get("account");
        if (StringUtils.isBlank(bucketName)) {
            log.warn("[中禾信用户信息同步] 存储桶未配置 {}", JSON.toJSONString(config));
            return new ArrayList<>();
        }
        List<OSSObjectSummary> summaries = zhxUserOssService.listObjects(bucketName, filePath, account);
        if (CollectionUtils.isEmpty(summaries)) {
            log.warn("[中禾信用户信息同步] 找不到指定数据文件，分区：{}", ds);
            return new ArrayList<>();
        }
        return summaries;
    }

    /**
     * 任务分片处理。
     * @param summaries 文件列表
     * @param jobConfig 任务配置信息
     * @return 分片文件
     */
    @Override
    protected List<OSSObjectSummary> getShardingTasks(List<OSSObjectSummary> summaries, UserInfoSyncJobConfig jobConfig) {
        if (jobConfig.getShardingTotal() <= 1){
            return summaries;
        }
        return summaries.stream().filter(summary -> Math.abs(summary.getKey().hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem()).collect(Collectors.toList());
    }

    /**
     * 处理单个任务。
     *
     * @param summary OSS对象摘要
     * @return 处理结果，true表示成功，false表示失败
     */
    @Override
    protected boolean handleTask(OSSObjectSummary summary) {
        Map<String, String> config = configs.getOssConfig();
        String bucketName = config.get("bucketName");
        String account = config.get("account");
        try {
            List<ZhxUserInfoCsvDto> infoCsvDtos = zhxUserOssService.bufferedReader(bucketName, summary.getKey(), account, ZhxUserInfoCsvDto.class);
            if (CollectionUtils.isNotEmpty(infoCsvDtos)) {
                infoCsvDtos.forEach(this::syncUserInfo);
            }
        } catch (Exception e) {
            log.error("[中禾信用户信息同步] 文件处理异常: {}", summary.getKey(), e);
        }
        return true;
    }

    /**
     * 同步用户信息。
     *
     * @param infoCsvDto 用户信息CSV数据传输对象
     */
    public void syncUserInfo(ZhxUserInfoCsvDto infoCsvDto) {
        try {
            String uid = infoCsvDto.getUid();
            ZhxUserRegistry registry = userRegistryDao.findByUid(uid);
            if (registry == null) {
                log.warn("[中禾信用户信息同步] 用户注册信息不存在，uid：{}", uid);
                return;
            }

            if (Objects.nonNull(infoCsvDto.getCreatedAt())) {
                registry.setCreatedAt(infoCsvDto.getCreatedAt());
                userRegistryDao.updateByPrimaryKey(registry);
            }

            ZhxUser user = userDao.findByUid(uid);
            if (user == null) {
                createUserInfo(infoCsvDto, registry);
                return;
            }
            updateUserInfo(user, registry, infoCsvDto);
            log.debug("[中禾信用户信息同步] 同步用户信息成功，uid：{}", infoCsvDto.getUid());
        } catch (Exception e) {
            log.error("[中禾信用户信息同步] 同步用户信息失败，uid：{}", infoCsvDto.getUid(), e);
        }
    }

    /**
     * 创建用户信息。
     *
     * @param infoCsvDto 用户信息CSV数据传输对象
     * @param registry   用户注册信息
     */
    private void createUserInfo(ZhxUserInfoCsvDto infoCsvDto, ZhxUserRegistry registry) {
        ZhxUser user = new ZhxUser();
        user.setUid(registry.getUid());
        user.setMobile(registry.getMobile());
        user.setMobileMd5(registry.getMobileMd5());
        user.setRegisteredAt(infoCsvDto.getRegisteredAt());
        user.setClosedAt(infoCsvDto.getClosedAt());
        user.setCreatedAt(infoCsvDto.getCreatedAt());
        user.setUpdatedAt(infoCsvDto.getUpdatedAt());
        userDao.save(user);
    }

    /**
     * 更新用户信息。
     *
     * @param user       用户信息
     * @param registry   用户注册信息
     * @param infoCsvDto 用户信息CSV数据传输对象
     */
    private void updateUserInfo(ZhxUser user, ZhxUserRegistry registry, ZhxUserInfoCsvDto infoCsvDto) {
        user.setUid(registry.getUid());
        user.setMobile(registry.getMobile());
        user.setMobileMd5(registry.getMobileMd5());
        user.setRegisteredAt(infoCsvDto.getRegisteredAt());
        user.setClosedAt(infoCsvDto.getClosedAt());
        user.setCreatedAt(infoCsvDto.getCreatedAt());
        user.setUpdatedAt(infoCsvDto.getUpdatedAt());

        Hints<ZhxUser> hints = new Hints();
        hints.ignoreNullValue(false);
        userDao.updateByPrimaryKeyHints(user, hints);
    }

    /**
     * 用户信息同步任务配置类。
     */
    @EqualsAndHashCode(callSuper = true)
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    static class UserInfoSyncJobConfig extends JobConfig {
        /**
         * 数据分区日期，格式为yyyyMMdd。
         */
        private String ds;
    }
}
