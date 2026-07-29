package cn.caijiajia.user.channeluser.migration.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.channeluser.dao.ChannelUserDao;
import cn.caijiajia.user.channeluser.domain.ChannelUser;
import cn.caijiajia.user.channeluser.migration.dto.UserMigrationCsvDto;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.domain.UserRegistry;
import cn.caijiajia.user.mapper.UserRegistryMapper;
import cn.caijiajia.user.zhx.dao.ZhxUserDao;
import cn.caijiajia.user.zhx.domain.ZhxUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 渠道用户数据迁移服务
 * <p>
 * 负责将user_registry表中的用户数据迁移到channel_user表。
 * <p>
 * 主要功能：
 * <ul>
 *   <li>解析CSV行数据，提取uid和channel信息</li>
 *   <li>从user_registry和zhx_user表读取原始用户数据</li>
 *   <li>使用分布式锁保证同一用户(channel+mobile)的并发安全</li>
 *   <li>检查目标表是否已存在数据，避免重复插入</li>
 *   <li>比对已存在数据的一致性，记录不一致情况</li>
 *   <li>使用线程池异步处理，提高处理效率</li>
 * </ul>
 *
 * @author : claude
 * @date : 2025/10/29
 */
@Slf4j
@Service
public class ChannelUserMigrationService {

    @Autowired
    private ChannelUserDao channelUserDao;

    @Autowired
    private UserRegistryMapper userRegistryMapper;

    @Autowired
    private ZhxUserDao zhxUserDao;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private SwitchConfig switchConfig;
    /**
     * 注入Spring管理的线程池
     */
    @Autowired
    private AsyncTaskExecutor migrationThreadPoolExecutor;

    /**
     * Redis key前缀
     */
    private static final String LOCK_KEY_PREFIX = "channel_user_registry:";



    /**
     * 检查开关是否开启
     *
     * @return true=开启, false=关闭
     */
    public boolean isSwitchOn() {
        return Objects.equals(switchConfig.getChannelUserMigrationSwitch(), 1);
    }

    /**
     * 处理单行CSV数据
     * <p>
     * 解析CSV行内容(格式: uid,channel)，并提交到线程池异步处理迁移任务。
     * 如果CSV格式错误，会记录警告日志并跳过该行，不会中断整个处理流程。
     * <p>
     * 注意：使用CallerRunsPolicy策略，当线程池满时会在调用线程执行，确保任务不会丢失。
     *
     * @param line     CSV行内容，格式: uid,channel
     * @param fileName 文件名，用于日志记录
     */
    public void processLine(String line, String fileName) {
        log.info("[迁移] 处理行: fileName={}, line={}", fileName, line);
        // 1. 解析CSV行
        UserMigrationCsvDto csvDto = UserMigrationCsvDto.parseLine(line);
        if (csvDto == null) {
            log.warn("[迁移] CSV格式错误: fileName={}, line={}", fileName, line);
            return; // 跳过该行,继续处理下一行
        }
        // 2. 提交到线程池处理 (CallerRunsPolicy会在调用线程执行,不会抛异常)
        migrationThreadPoolExecutor.submit(() -> migrateUser(csvDto.getUid(), csvDto.getChannel()));
    }

    /**
     * 迁移单个用户数据
     * <p>
     * 核心迁移流程：
     * <ol>
     *   <li>从user_registry和zhx_user表查询用户原始数据</li>
     *   <li>使用分布式锁锁定(channel+mobile)，保证并发安全</li>
     *   <li>检查channel_user表中是否已存在该用户</li>
     *   <li>如果不存在则插入新数据</li>
     *   <li>如果已存在则比对关键字段(uid、mobile、status)，记录不一致情况</li>
     * </ol>
     * <p>
     * 注意：
     * <ul>
     *   <li>使用与注册接口相同的锁策略(channel+mobile)，避免与注册冲突</li>
     *   <li>遇到异常会记录日志但不重试，继续处理下一条</li>
     *   <li>状态字段如果为空字符串，会转换为NORMAL</li>
     * </ul>
     *
     * @param uid     用户ID
     * @param channel 渠道标识
     */
    public void migrateUser(String uid, String channel) {
        try {
            // 1. 从user_registry读取用户数据
            List<UserRegistry> userList = userRegistryMapper.selectByUid(uid);
            if (userList == null || userList.isEmpty()) {
                log.warn("[迁移] 用户不存在: uid={}", uid);
                return;
            }

            UserRegistry oldUser = userList.get(0);
            ZhxUser byUid = zhxUserDao.findByUid(uid);

            // 2. 获取分布式锁 (使用channel+mobile,与注册接口保持一致)
            String lockKey = LOCK_KEY_PREFIX + channel + ":" + oldUser.getMobile();

            try {
                distributedLock.lock(lockKey);
                // 3. 检查channel_user是否已存在
                ChannelUser existUser = channelUserDao.getOneByChannelAndUid(channel, uid);

                if (existUser == null) {
                    // 3.1 不存在,直接插入
                    ChannelUser newUser = buildChannelUser(oldUser, byUid, channel);
                    channelUserDao.save(newUser);
                    log.info("[迁移] 新增成功: channel={}, uid={}, mobile={}",
                            channel, uid, oldUser.getMobile());
                } else {
                    // 3.2 已存在,比对关键字段
                    boolean consistent = compareUser(existUser, oldUser);
                    if (!consistent) {
                        log.error("[迁移] 数据不一致: channel={}, uid={}, mobile={}, " +
                                        "existMobile={}, oldMobile={}, " +
                                        "existStatus={}, oldStatus={}",
                                channel, uid, oldUser.getMobile(),
                                existUser.getMobile(), oldUser.getMobile(),
                                existUser.getStatus(), oldUser.getStatus());
                    } else {
                        log.debug("[迁移] 数据已存在且一致: channel={}, uid={}, mobile={}",
                                channel, uid, oldUser.getMobile());
                    }
                }
            } finally {
                distributedLock.unlock(lockKey);
            }
        } catch (Exception e) {
            // 遇到异常直接记录日志,不重试
            log.error("[迁移] 处理失败: uid={}, channel={}", uid, channel, e);
        }
    }

    /**
     * 构建ChannelUser对象
     * <p>
     * 从user_registry和zhx_user表的数据构建channel_user记录。
     * <p>
     * 字段映射规则：
     * <ul>
     *   <li>uid、mobile、mobileMd5：直接从oldUser复制</li>
     *   <li>status：空字符串转换为NORMAL</li>
     *   <li>channelMobileMd5：重新计算(channel+mobile的MD5)</li>
     *   <li>时间字段：优先使用zhxUser的时间，不存在则使用oldUser的时间</li>
     *   <li>closeAt：仅当status=CLOSED时设置，优先使用zhxUser.closedAt，否则使用updatedAt</li>
     * </ul>
     *
     * @param oldUser user_registry表的用户数据
     * @param zhxUser zhx_user表的用户数据(可能为null)
     * @param channel 渠道标识
     * @return 构建好的ChannelUser对象
     */
    private ChannelUser buildChannelUser(UserRegistry oldUser, ZhxUser zhxUser, String channel) {
        ChannelUser user = new ChannelUser();
        user.setUid(oldUser.getUid());
        user.setChannel(channel);
        user.setMobile(oldUser.getMobile());
        user.setMobileMd5(oldUser.getMobileMd5());
        user.setChannelMobileMd5(ChannelUserDao.calculateChannelMobileMd5(channel, oldUser.getMobile()));
        user.setStatus(StringUtils.isBlank(oldUser.getStatus()) ? Meta.Status.NORMAL.name() : oldUser.getStatus());
        if (zhxUser != null) {
            user.setRegisterAt(zhxUser.getRegisteredAt() == null ? zhxUser.getCreatedAt() : zhxUser.getRegisteredAt());
            user.setCreatedAt(zhxUser.getCreatedAt());
            user.setUpdatedAt(zhxUser.getUpdatedAt());
            if(Objects.equals(oldUser.getStatus(),"CLOSED")){
                if (zhxUser.getClosedAt() != null) {
                    user.setCloseAt(zhxUser.getClosedAt());
                }else{
                    user.setCloseAt(zhxUser.getUpdatedAt());
                }
            }
        }else{
            user.setRegisterAt(oldUser.getCreatedAt());
            user.setCreatedAt(oldUser.getCreatedAt());
            user.setUpdatedAt(oldUser.getUpdatedAt());
            if(Objects.equals(oldUser.getStatus(),"CLOSED")){
                user.setCloseAt(oldUser.getUpdatedAt());
            }
        }
        return user;
    }

    /**
     * 比对用户数据一致性
     * <p>
     * 比对channel_user表中已存在的数据与user_registry表中的数据是否一致。
     * 比对的关键字段包括：uid、mobile、mobileMd5、status。
     * <p>
     * 注意：status字段需要特殊处理，空字符串视为NORMAL状态。
     *
     * @param existUser 已存在的channel_user表数据
     * @param oldUser   user_registry表的原始数据
     * @return true=数据一致, false=数据不一致
     */
    private boolean compareUser(ChannelUser existUser, UserRegistry oldUser) {
        return Objects.equals(existUser.getUid(), oldUser.getUid())
                && Objects.equals(existUser.getMobile(), oldUser.getMobile())
                && Objects.equals(existUser.getMobileMd5(), oldUser.getMobileMd5())
                && Objects.equals(existUser.getStatus(), (StringUtils.isBlank(oldUser.getStatus()) ? Meta.Status.NORMAL.name() : oldUser.getStatus()));
    }

}
