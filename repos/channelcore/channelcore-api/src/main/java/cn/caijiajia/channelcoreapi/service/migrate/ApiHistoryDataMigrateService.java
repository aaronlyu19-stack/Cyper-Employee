package cn.caijiajia.channelcoreapi.service.migrate;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.MigrateUserWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.MigrateUser;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.MigrateStatus;
import cn.caijiajia.channelcore.enums.MigrateType;
import cn.caijiajia.channelcoreapi.config.SpringContextHelper;
import cn.caijiajia.channelcoreapi.domain.migrate.ApiHistoryDataMigrateBO;
import cn.caijiajia.channelcoreapi.service.user.MigrateUserService;
import cn.caijiajia.channelcoreapi.util.ThreadLocalMapUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * Api历史数据迁移
 *
 * @author liuchenglong
 * @date 2025-08-20 11:08
 */
@Slf4j
@Service
public class ApiHistoryDataMigrateService {

    @Autowired
    private MigrateUserService migrateUserService;

    /**
     * 迁移用户数据
     * <p>
     * 该方法用于迁移用户数据，
     * 1. 首先校验并初始化迁移记录，若不可迁移则直接返回。
     * 2. 通过线程变量标识为API迁移。
     * 3. 调用服务执行实际迁移操作。
     * 4. 若迁移过程中发生异常，则更新用户迁移状态为失败，并记录错误日志。
     * 5. finally 块清理线程变量：使用 ThreadLocalMapUtil.clear()。
     * </p>
     *
     * @param channel              渠道
     * @param uid                  用户 uid
     * @param historyDataMigrateBO Api历史数据迁移任务 业务对象
     */
    public void migrateUser(String channel, String uid, ApiHistoryDataMigrateBO historyDataMigrateBO) {
        MigrateUserWrapMapper migrateUserMapper = SpringContextHelper.getBean("migrateUserWrapMapper");
        try {
            // 校验渠道用户是否可以迁移，可以迁移的初始化迁移记录
            boolean checkAndInitSuccess = checkAndInitMigrateUser(channel, uid, historyDataMigrateBO);
            if (!checkAndInitSuccess) {
                // 不可以迁移，退出
                return;
            }
            // 设置api迁移数据标识
            ThreadLocalMapUtil.put(ThreadLocalMapUtil.API_MIGRATE, Indicator.Y.name());
            // 迁移用户数据
            migrateUserService.migrateUserData(channel, uid);
        } catch (Exception e) {
            // 更新迁移中的migrate_user数据为迁移失败
            int updateNum = migrateUserMapper.updateMigrateStatus(channel, uid, MigrateStatus.MIGRATING.name(), MigrateStatus.MIGRATE_FAILED.name());
            if (updateNum < 1) {
                log.error("api 渠道迁移，更新迁移状态失败，channel={}, uid={}", channel, uid);
            }
            log.error("api 渠道迁移 migrateUserData error, channel={}, uid={}", channel, uid, e);
        } finally {
            // 清理线程变量
            ThreadLocalMapUtil.remove(ThreadLocalMapUtil.API_MIGRATE);
        }
    }


    private boolean checkAndInitMigrateUser(String channel, String uid, ApiHistoryDataMigrateBO historyDataMigrateBO) {
        String migratingStatus = MigrateStatus.MIGRATING.name();
        String migratedStatus = MigrateStatus.MIGRATED.name();
        String migrateFailedStatus = MigrateStatus.MIGRATE_FAILED.name();

        MigrateUserWrapMapper migrateUserMapper = SpringContextHelper.getBean("migrateUserWrapMapper");
        MigrateUser migrateUser = migrateUserMapper.queryByChannelAndUid(channel, uid);
        if (migrateUser == null) {
            // 插入迁移用户
            MigrateUser insertMigrateUser = new MigrateUser();
            insertMigrateUser.setChannel(channel);
            insertMigrateUser.setUid(uid);
            insertMigrateUser.setMigrateStatus(migratingStatus);
            insertMigrateUser.setMigrateType(MigrateType.HISTORY_USER.name());
            migrateUserMapper.insertSelective(insertMigrateUser);
            return true;
        }
        // 跳过已迁移、迁移中
        if (Objects.equals(migrateUser.getMigrateStatus(), migratedStatus)
                || Objects.equals(migrateUser.getMigrateStatus(), migratingStatus)) {
            log.info("api 渠道迁移，用户已迁移或迁移中，不处理，channel:{}，uid:{}", channel, uid);
            return false;
        }
        // 是否允许重新执行迁移失败的
        boolean rerunMigrateFailed = Optional.ofNullable(historyDataMigrateBO).map(ApiHistoryDataMigrateBO::getRerunMigrateFailed).orElse(false);
        if (rerunMigrateFailed && Objects.equals(migrateUser.getMigrateStatus(), migrateFailedStatus)) {
            // 迁移失败，可以置为迁移中
            int updateCount = migrateUserMapper.updateMigrateStatusByIdAndStatus(migrateUser.getId(), migrateFailedStatus, migratingStatus);
            if (updateCount < 1) {
                log.warn("api 渠道迁移，更新迁移失败的migrate_user数据为迁移中，操作失败，channel:{}，uid:{}", channel, uid);
                return false;
            }
            return true;
        }
        return false;
    }

}
