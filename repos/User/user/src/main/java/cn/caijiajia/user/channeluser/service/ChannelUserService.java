package cn.caijiajia.user.channeluser.service;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.channeluser.dao.ChannelUserDao;
import cn.caijiajia.user.channeluser.domain.ChannelUser;
import cn.caijiajia.user.common.channeluser.req.ChannelChangeMobileReq;
import cn.caijiajia.user.common.channeluser.req.ChannelCloseReq;
import cn.caijiajia.user.common.channeluser.req.ChannelUserRegistryReq;
import cn.caijiajia.user.common.channeluser.resp.ChannelUserResp;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.domain.UserRegistry;
import cn.caijiajia.user.service.UserRegistryService;
import cn.caijiajia.user.utils.StatusAvailableUtil;
import cn.caijiajia.user.utils.StringConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 渠道用户Service
 * @author : claude
 * @date : 2025/10/29
 */
@Service
@Slf4j
public class ChannelUserService {

    @Autowired
    private ChannelUserDao channelUserDao;

    @Autowired
    private UserRegistryService userRegistryService;

    @Autowired
    private SwitchConfig switchConfig;

    @Autowired
    private DistributedLock distributedLock;

    private static final String CHANNEL_USER_REGISTRY_LOCK = "channel_user_registry:";

    /**
     * 渠道用户注册
     * @param req req
     * @return ChannelUserResp
     */
    public ChannelUserResp userRegistry(ChannelUserRegistryReq req) {
        String channel = req.getChannel();
        String mobile = req.getMobile();
        String uid = req.getUid();

        Integer doubleWriter = switchConfig.getZhxuserUserRegisterDoubleWriter();

        if (doubleWriter == 0) {
            // 仅走老逻辑
            log.info("[渠道用户注册]走老逻辑, channel={}, mobile={}, uid={}", channel, mobile, uid);
            UserRegistryResp oldResp;
            if(StringUtils.isBlank(uid)){
                oldResp = userRegistryService.userRegistry(mobile, null, null, null);
            }else{
                oldResp = userRegistryService.userRegistryForXD(mobile, uid, new Date());
            }
            return convertToChannelUserResp(oldResp, channel);
        } else if (doubleWriter == 1) {
            // 仅走新逻辑
            log.info("[渠道用户注册]走新逻辑, channel={}, mobile={}, uid={}", channel, mobile, uid);
            return doUserRegistryNew(channel, mobile, uid, new Date());
        } else {
            // 双写逻辑
            log.info("[渠道用户注册]走双写逻辑, channel={}, mobile={}, uid={}", channel, mobile, uid);
            return doUserRegistryDoubleWrite(channel, mobile, uid);
        }
    }

    /**
     * 根据UID和渠道查询用户
     * @param uid uid
     * @param channel channel
     * @return ChannelUserResp
     */
    public ChannelUserResp getUserByUidAndChannel(String uid, String channel) {
        Integer querySwitch = switchConfig.getZhxuserUserRegisterQuery();

        if (querySwitch == 0) {
            // 仅走老逻辑
            log.info("[查询用户ByUid]走老逻辑, uid={}, channel={}", uid, channel);
            UserRegistryResp oldResp = userRegistryService.getUserRegistry(uid);
            return convertToChannelUserResp(oldResp, channel);
        } else if (querySwitch == 1) {
            // 仅走新逻辑
            log.info("[查询用户ByUid]走新逻辑, uid={}, channel={}", uid, channel);
            ChannelUser user = channelUserDao.getOneByChannelAndUid(channel, uid);
            return convertToChannelUserResp(user);
        } else {
            // 空跑逻辑
            log.info("[查询用户ByUid]走空跑逻辑, uid={}, channel={}", uid, channel);
            return doGetUserCheckData(channel, uid, "byUid");
        }
    }

    /**
     * 根据手机号和渠道查询用户
     * @param mobile mobile
     * @param channel channel
     * @return ChannelUserResp
     */
    public ChannelUserResp getUserByMobileAndChannel(String mobile, String channel) {
        Integer querySwitch = switchConfig.getZhxuserUserRegisterQuery();

        if (querySwitch == 0) {
            // 仅走老逻辑
            log.info("[查询用户ByMobile]走老逻辑, mobile={}, channel={}", mobile, channel);
            UserRegistryResp oldResp = userRegistryService.getUserRegistryByMobile(mobile);
            return convertToChannelUserResp(oldResp, channel);
        } else if (querySwitch == 1) {
            // 仅走新逻辑
            log.info("[查询用户ByMobile]走新逻辑, mobile={}, channel={}", mobile, channel);
            ChannelUser user = channelUserDao.getOneNormalByChannelAndMobile(channel, mobile);
            return convertToChannelUserResp(user);
        } else {
            // 空跑逻辑
            log.info("[查询用户ByMobile]走空跑逻辑, mobile={}, channel={}", mobile, channel);
            return doGetUserByMobileCheckData(channel, mobile);
        }
    }

    /**
     * 根据UID查询用户列表(所有渠道)
     * @param uid uid
     * @return List<ChannelUserResp>
     */
    public List<ChannelUserResp> getUserByUid(String uid) {
        log.info("根据UID查询用户列表: uid={}", uid);
        List<ChannelUser> users = channelUserDao.getByUid(uid);
        if (users == null || users.isEmpty()) {
            return Collections.emptyList();
        }
        return users.stream()
                .map(this::convertToChannelUserResp)
                .collect(Collectors.toList());
    }

    /**
     * 修改手机号
     * @param req req
     */
    public void changeMobile(ChannelChangeMobileReq req) {
        String channel = req.getChannel();
        String uid = req.getUid();
        String newMobile = req.getNewMobile();

        Integer doubleWriter = switchConfig.getZhxuserUserRegisterDoubleWriter();

        if (doubleWriter == 0) {
            // 仅走老逻辑
            log.info("[修改手机号]走老逻辑, channel={}, uid={}, newMobile={}", channel, uid, newMobile);
            userRegistryService.changeMobileForXd(uid, newMobile);
        } else if (doubleWriter == 1) {
            // 仅走新逻辑
            log.info("[修改手机号]走新逻辑, channel={}, uid={}, newMobile={}", channel, uid, newMobile);
            doChangeMobileNew(uid, channel, newMobile);
        } else {
            // 双写逻辑
            log.info("[修改手机号]走双写逻辑, channel={}, uid={}, newMobile={}", channel, uid, newMobile);
            doChangeMobileDoubleWrite(uid, channel, newMobile);
        }
    }

    /**
     * 注销用户
     * @param req req
     */
    public void close(ChannelCloseReq req) {
        String channel = req.getChannel();
        String uid = req.getUid();

        Integer doubleWriter = switchConfig.getZhxuserUserRegisterDoubleWriter();

        if (doubleWriter == 0) {
            // 仅走老逻辑
            log.info("[注销用户]走老逻辑, channel={}, uid={}", channel, uid);
            userRegistryService.closeUserByUids(uid);
        } else if (doubleWriter == 1) {
            // 仅走新逻辑
            log.info("[注销用户]走新逻辑, channel={}, uid={}", channel, uid);
            channelUserDao.updateStatusByChannelAndUidWithCloseAt(channel, uid, ChannelUserDao.UserStatus.CLOSED, new Date());
        } else {
            // 双写逻辑
            log.info("[注销用户]走双写逻辑, channel={}, uid={}", channel, uid);
            doCloseDoubleWrite(uid, channel);
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 新逻辑:用户注册(完全参照userRegistryForXD的逻辑)
     * @param channel channel
     * @param mobile mobile
     * @param uid uid
     * @param createdAt createdAt
     * @return ChannelUserResp
     */
    private ChannelUserResp doUserRegistryNew(String channel, String mobile, String uid, Date createdAt) {
        boolean lock = false;
        String lockKey = CHANNEL_USER_REGISTRY_LOCK + channel + ":" + mobile;
        try {
            lock = distributedLock.tryLock(lockKey);
            if (!lock) {
                throw new CjjServerException(422, "访问太频繁了,请稍后再试!");
            }

            ChannelUserResp resp = new ChannelUserResp();

            // 1. 先根据手机号和渠道查询
            ChannelUser getOne = channelUserDao.getOneNormalByChannelAndMobile(channel, mobile);
            if (getOne != null) {
                // 修正老逻辑的bug: 当传入的uid为空时,说明是首次注册,直接返回查询到的用户
                if (StringUtils.isBlank(uid)) {
                    log.info("手机号已注册,uid为空,直接返回: mobile={}, existUid={}",
                        StringConvertUtils.antiDesensitization(mobile), getOne.getUid());
                    BeanUtils.copyProperties(getOne, resp);
                    resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(getOne.getStatus()));
                    return resp;
                }
                // 如果传入的uid不为空,则检查是否匹配
                if (!Objects.equals(uid, getOne.getUid())) {
                    log.info("手机号和uid不匹配：{} {} {} {}",
                        StringConvertUtils.antiDesensitization(mobile), uid,
                        StringConvertUtils.antiDesensitization(getOne.getMobile()), getOne.getUid());
                    throw new CjjServerException(422, "手机号和uid不匹配");
                }
                BeanUtils.copyProperties(getOne, resp);
                resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(getOne.getStatus()));
                return resp;
            }

            // 2. 再根据uid和渠道查询(修正: uid为空时不查询)
            if (StringUtils.isNotBlank(uid)) {
                getOne = channelUserDao.getOneByChannelAndUid(channel, uid);
                if (getOne != null) {

                    // 如果是正常状态
                    if(Objects.equals(getOne.getStatus(),Meta.Status.NORMAL.name())){
                        // 如果存在,检查手机号是否匹配
                        if (!Objects.equals(mobile, getOne.getMobile())) {
                            log.info("手机号和uid不匹配：{} {} {} {}",
                                    StringConvertUtils.antiDesensitization(mobile), uid,
                                    StringConvertUtils.antiDesensitization(getOne.getMobile()), getOne.getUid());
                            throw new CjjServerException(422, "手机号和uid不匹配");
                        }
                        BeanUtils.copyProperties(getOne, resp);
                        resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(getOne.getStatus()));
                        return resp;
                    }else{
                        // 如果是非正常状态。
                        // 更新手机号、状态、注册时间、注销时间。
                        getOne.setMobile(mobile);
                        getOne.setStatus(Meta.Status.NORMAL.name());
                        getOne.setRegisterAt(new Date());
                        getOne.setCloseAt(null);
                        getOne.setUpdatedAt(new Date());
                        channelUserDao.updateByPrimaryKey(getOne);
                        // 返回
                        BeanUtils.copyProperties(getOne, resp);
                        resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(getOne.getStatus()));
                        return resp;
                    }
                }
            }

            // 3. 不存在,创建
            // 与老逻辑保持一致,uid可能为空,为空时在这里生成
            if (StringUtils.isBlank(uid)) {
                uid = UUID.randomUUID().toString();
            }

            ChannelUser newUser = new ChannelUser();
            newUser.setUid(uid);
            newUser.setChannel(channel);
            newUser.setMobile(mobile);
            newUser.setMobileMd5(DigestUtils.md5Hex(mobile));
            newUser.setChannelMobileMd5(ChannelUserDao.calculateChannelMobileMd5(channel, mobile));
            newUser.setRegisterAt(createdAt == null ? new Date() : createdAt);
            newUser.setCreatedAt(new Date());
            newUser.setUpdatedAt(new Date());
            newUser.setStatus(Meta.Status.NORMAL.name());
            channelUserDao.save(newUser);
            BeanUtils.copyProperties(newUser, resp);
            resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(newUser.getStatus()));
            return resp;
        } finally {
            if (lock) {
                distributedLock.unlock(lockKey);
            }
        }
    }

    /**
     * 双写逻辑:用户注册
     * @param channel channel
     * @param mobile mobile
     * @param uid uid
     * @return ChannelUserResp
     */
    private ChannelUserResp doUserRegistryDoubleWrite(String channel, String mobile, String uid) {
        // 先调用老接口
        UserRegistryResp oldResp;
        try {
            if(StringUtils.isBlank(uid)){
                oldResp = userRegistryService.userRegistry(mobile, null, null, null);
            }else{
                oldResp = userRegistryService.userRegistryForXD(mobile, uid, new Date());
            }
            log.info("[双写-注册]老接口成功, channel={}, mobile={}, oldUid={}", channel, mobile, oldResp.getUid());
        } catch (Exception e) {
            log.error("[双写-注册]老接口失败, channel={}, mobile={}, uid={}", channel, mobile, uid, e);
            throw e;
        }

        // 使用老接口返回的uid和createdAt写新表
        String finalUid = oldResp.getUid();
        Date createdAt = oldResp.getCreatedAt();

        try {
            // 调用相同的新逻辑方法
            doUserRegistryNew(channel, mobile, finalUid, createdAt);
            log.info("[双写-注册]新表写入成功, channel={}, uid={}", channel, finalUid);
        } catch (Exception e) {
            log.error("[双写-注册]新表写入失败, channel={}, uid={}", channel, finalUid, e);
            // 新表失败不影响返回
        }

        return convertToChannelUserResp(oldResp, channel);
    }

    /**
     * 空跑逻辑:查询用户并比对数据(by uid)
     * @param channel channel
     * @param uid uid
     * @param queryType queryType
     * @return ChannelUserResp
     */
    private ChannelUserResp doGetUserCheckData(String channel, String uid, String queryType) {
        // 查询新表
        ChannelUser newData = channelUserDao.getOneByChannelAndUid(channel, uid);

        // 查询老表
        UserRegistryResp oldResp = userRegistryService.getUserRegistry(uid);
        UserRegistry oldData = oldResp != null ? convertToUserRegistry(oldResp) : null;

        // 比对数据
        compareData(newData, oldData, queryType + ",uid=" + uid + ",channel=" + channel);

        // 返回老表数据
        return convertToChannelUserResp(oldResp, channel);
    }

    /**
     * 空跑逻辑:查询用户并比对数据(by mobile)
     * @param channel channel
     * @param mobile mobile
     * @return ChannelUserResp
     */
    private ChannelUserResp doGetUserByMobileCheckData(String channel, String mobile) {
        // 查询新表
        ChannelUser newData = channelUserDao.getOneNormalByChannelAndMobile(channel, mobile);

        // 查询老表
        UserRegistryResp oldResp = userRegistryService.getUserRegistryByMobile(mobile);
        UserRegistry oldData = oldResp != null ? convertToUserRegistry(oldResp) : null;

        // 比对数据
        compareData(newData, oldData, "byMobile,mobile=" + mobile + ",channel=" + channel);

        // 返回老表数据
        return convertToChannelUserResp(oldResp, channel);
    }

    /**
     * 新逻辑:修改手机号(完全参照changeMobileForXd的逻辑)
     * @param uid uid
     * @param channel channel
     * @param newMobile newMobile
     */
    private void doChangeMobileNew(String uid, String channel, String newMobile) {

        List<String> channelList = new ArrayList<>();

        if (StringUtils.isBlank(channel)) {
            // 应该用uid查询该用户的所有渠道
            List<ChannelUser> userChannels = channelUserDao.getByUid(uid);
            channelList.addAll(userChannels.stream().map(ChannelUser::getChannel).distinct().toList());
        }else{
            channelList.add(channel);
        }

        for (String channel1 : channelList) {

            // 查询新手机号在当前渠道是否已被其他用户占用
            List<ChannelUser> normalByMobile = channelUserDao.getNormalByChannelAndMobile(channel1, newMobile);

            if (!normalByMobile.isEmpty()) {
                // 排除自己
                normalByMobile.removeIf(user -> Objects.equals(user.getUid(), uid));

                if (!normalByMobile.isEmpty()) {
                    log.info("新手机号已被占用：channel={}, mobile={}, uid={}, existUid={}",
                            channel1, StringConvertUtils.antiDesensitization(newMobile), uid, normalByMobile.get(0).getUid());
                    throw new CjjServerException(422, "新手机号已被占用");
                }
            }

            // 直接更新当前用户的手机号
            channelUserDao.updateMobileByChannelAndUid(channel1, uid, newMobile);
        }

    }

    /**
     *  双写逻辑:修改手机号
     * @param uid uid
     * @param channel channel
     * @param newMobile newMobile
     */
    private void doChangeMobileDoubleWrite(String uid, String channel, String newMobile) {
        // 先调用老接口
        try {
            userRegistryService.changeMobileForXd(uid, newMobile);
            log.info("[双写-修改手机号]老接口成功, uid={}, channel={}, newMobile={}", uid, channel, newMobile);
        } catch (Exception e) {
            log.error("[双写-修改手机号]老接口失败, uid={}, channel={}, newMobile={}", uid, channel, newMobile, e);
            throw e;
        }

        // 调用相同的新逻辑方法
        try {
            // 双写的过程中，修改手机号，如果存在多渠道，都要修改
            doChangeMobileNew(uid, null, newMobile);
            log.info("[双写-修改手机号]新表更新成功, uid={}, channel={}, newMobile={}", uid, channel, newMobile);
        } catch (Exception e) {
            log.error("[双写-修改手机号]新表更新失败, uid={}, channel={}, newMobile={}", uid, channel, newMobile, e);
            // 新表失败不影响返回
        }
    }

    /**
     * 双写逻辑:注销用户
     * @param uid uid
     * @param channel channel
     */
    private void doCloseDoubleWrite(String uid, String channel) {
        // 先调用老接口
        try {
            userRegistryService.closeUserByUids(uid);
            log.info("[双写-注销]老接口成功, uid={}, channel={}", uid, channel);
        } catch (Exception e) {
            log.error("[双写-注销]老接口失败, uid={}, channel={}", uid, channel, e);
            throw e;
        }

        // 更新新表
        try {
            channelUserDao.updateStatusByChannelAndUidWithCloseAt(null, uid, ChannelUserDao.UserStatus.CLOSED, new Date());
            log.info("[双写-注销]新表更新成功, uid={}, channel={}", uid, channel);
        } catch (Exception e) {
            log.error("[双写-注销]新表更新失败, uid={}, channel={}", uid, channel, e);
            // 新表失败不影响返回
        }
    }

    /**
     * 数据一致性比对
     * @param newData newData
     * @param oldData oldData
     * @param queryType queryType
     */
    private void compareData(ChannelUser newData, UserRegistry oldData, String queryType) {
        if (newData == null && oldData == null) {
            log.info("[空跑]数据一致: 均为空, queryType={}", queryType);
            return;
        }

        if (newData == null || oldData == null) {
            log.error("[空跑]数据不一致: 一个为空, queryType={}, newData={}, oldData={}",
                queryType, newData, oldData);
            return;
        }

        boolean consistent = Objects.equals(newData.getUid(), oldData.getUid())
                && Objects.equals(newData.getMobile(), oldData.getMobile())
                && Objects.equals(newData.getMobileMd5(), oldData.getMobileMd5())
                && Objects.equals(newData.getStatus(), (StringUtils.isBlank(oldData.getStatus()) ? Meta.Status.NORMAL.name() : oldData.getStatus()));

        if (!consistent) {
            log.error("[空跑]数据不一致, queryType={}, newData=[uid={}, mobile={}, mobileMd5={}, status={}], oldData=[uid={}, mobile={}, mobileMd5={}, status={}]",
                queryType,
                newData.getUid(), newData.getMobile(), newData.getMobileMd5(), newData.getStatus(),
                oldData.getUid(), oldData.getMobile(), oldData.getMobileMd5(), oldData.getStatus());
        } else {
            log.info("[空跑]数据一致, queryType={}, uid={}", queryType, newData.getUid());
        }
    }

    /**
     * 转换: ChannelUser -> ChannelUserResp
     * @param user user
     * @return ChannelUserResp
     */
    private ChannelUserResp convertToChannelUserResp(ChannelUser user) {
        if (user == null) {
            return null;
        }
        ChannelUserResp resp = new ChannelUserResp();
        BeanUtils.copyProperties(user, resp);
        resp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(user.getStatus()));
        return resp;
    }

    /**
     * 转换: UserRegistryResp -> ChannelUserResp
     * @param oldResp oldResp
     * @param channel channel
     * @return ChannelUserResp
     */
    private ChannelUserResp convertToChannelUserResp(UserRegistryResp oldResp, String channel) {
        if (oldResp == null) {
            return null;
        }
        ChannelUserResp resp = new ChannelUserResp();
        resp.setUid(oldResp.getUid());
        resp.setChannel(channel);
        resp.setMobile(oldResp.getMobile());
        resp.setMobileMd5(oldResp.getMobileMd5());
        resp.setStatus(oldResp.getStatus());
        // 个别oldResp的UserAvailable 没有值，需要处理
        resp.setUserAvailable(oldResp.getUserAvailable() != null ? oldResp.getUserAvailable() :
            StatusAvailableUtil.userStatusIsAvailable(oldResp.getStatus()));
        resp.setRegisterAt(oldResp.getCreatedAt()); // 老表的createdAt对应新表的registerAt
        resp.setCreatedAt(oldResp.getCreatedAt());
        resp.setUpdatedAt(oldResp.getUpdatedAt());
        return resp;
    }

    /**
     * 转换: UserRegistryResp -> UserRegistry
     * @param resp resp
     * @return UserRegistry
     */
    private UserRegistry convertToUserRegistry(UserRegistryResp resp) {
        if (resp == null) {
            return null;
        }
        UserRegistry user = new UserRegistry();
        user.setUid(resp.getUid());
        user.setMobile(resp.getMobile());
        user.setMobileMd5(resp.getMobileMd5());
        user.setStatus(resp.getStatus());
        user.setCreatedAt(resp.getCreatedAt());
        user.setUpdatedAt(resp.getUpdatedAt());
        return user;
    }
}
