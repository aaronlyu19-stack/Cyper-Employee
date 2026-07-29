package cn.caijiajia.user.dao;

import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 去除手机号唯一键userDao代理
 */
@Service
@Slf4j
public class UserDaoMobileProxy {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserNewLogicConvert userNewLogicConvert;

    @Autowired
    private SwitchConfig switchConfig;

    /**
     * 根据手机号查询用户信息
     * @param mobile 手机号
     * @return User 用户信息
     */
    public User findOneByMobile(String mobile) {
        // 检查手机号是否包含后缀，记录日志
        if (StringUtils.isNotBlank(mobile) && mobile.contains("_")) {
            log.info("mobile带后缀：{}", mobile);
        }

        // 根据开关配置选择逻辑路径
        if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 0)) {
            log.info("findOneByMobile空跑走老逻辑");
            return userMapper.findOneByMobile(mobile);
        } else if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 1)) {
            log.info("findOneByMobile空跑走空跑逻辑");
            User oneByMobile = userMapper.findOneByMobile(mobile);
            try {
                // 调用新逻辑查询用户信息，并与老逻辑结果对比
                User oneByMobileNewLogic = userNewLogicConvert.findByMobileAndStatusIsNull(mobile, userMapper.findOneByMobileNewLogic(mobile));
                if (!Objects.equals(oneByMobile == null ? null : oneByMobile.getUid(), oneByMobileNewLogic == null ? null : oneByMobileNewLogic.getUid())) {
                    log.info("mobile去除唯一键线上流量空跑失败：findOneByMobile : o1:{},o2:{}", oneByMobile, oneByMobileNewLogic);
                }
            } catch (Exception e) {
                log.info("空跑异常", e);
            }
            return oneByMobile;
        } else {
            log.info("findOneByMobile空跑走新逻辑");
            return userNewLogicConvert.findByMobileAndStatusIsNull(mobile, userMapper.findOneByMobileNewLogic(mobile));
        }
    }

    /**
     * 根据手机号查询用户信息（通用查询）
     * @param mobile 手机号
     * @return User 用户信息
     */
    public User findOne(String mobile) {
        // 检查手机号是否包含后缀，记录日志
        if (StringUtils.isNotBlank(mobile) && mobile.contains("_")) {
            log.info("mobile带后缀：{}", mobile);
        }

        // 根据开关配置选择逻辑路径
        if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 0)) {
            log.info("findOne空跑走老逻辑");
            return userMapper.findOne(mobile);
        } else if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 1)) {
            log.info("findOne空跑走空跑逻辑");
            User one = userMapper.findOne(mobile);

            try {
                // 调用新逻辑查询用户信息，并与老逻辑结果对比
                User byMobile = userNewLogicConvert.findByMobile(mobile, userMapper.findOneNewLogic(mobile));
                if (!Objects.equals(one == null ? null : one.getUid(), byMobile == null ? null : byMobile.getUid())) {
                    log.info("mobile去除唯一键线上流量空跑失败：findOne : o1:{},o2:{}", one, byMobile);
                }
            } catch (Exception e) {
                log.info("空跑异常", e);
            }

            return one;
        } else {
            log.info("findOne空跑走新逻辑");
            return userNewLogicConvert.findByMobile(mobile, userMapper.findOneNewLogic(mobile));
        }
    }

    /**
     * 根据用户列表提取用户ID列表
     *
     * @param mobiles 手机号列表
     * @param byMobilesNewLogic 用户列表
     * @return List<String> 用户ID列表
     */
    private List<String> findUdsByUserList(List<String> mobiles, List<User> byMobilesNewLogic) {

        // 按手机号分组，提取符合条件的用户ID
        Map<String, List<User>> groupByMobile = byMobilesNewLogic.stream().collect(Collectors.groupingBy(user -> {
            String mobile = user.getMobile();
            if (mobile.contains("_")) {
                return mobile.split("_")[0];
            }else{
                return mobile;
            }
        }));

        List<String> result = new ArrayList<>();
        for (String mobile : mobiles) {
            List<User> users = groupByMobile.get(mobile);
            User byMobile = userNewLogicConvert.findByMobile(mobile, users);
            if (byMobile != null) {
                result.add(byMobile.getUid());
            }
        }
        return result;
    }

    /**
     * 根据手机号列表查询用户ID列表
     * @param mobiles 手机号列表
     * @return List<String> 用户ID列表
     */
    public List<String> findUidsByMobiles(List<String> mobiles) {
        // 检查手机号是否包含后缀，记录日志
        if (mobiles != null) {
            for (String mobile : mobiles) {
                if (mobile.contains("_")) {
                    log.info("mobile带后缀：{}", mobile);
                }
            }
        }else{
            return new ArrayList<>();
        }

        // 根据开关配置选择逻辑路径
        if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 0)) {
            log.info("findUidsByMobiles空跑走老逻辑");
            return userMapper.findUidsByMobiles(mobiles);
        } else if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 1)) {
            log.info("findUidsByMobiles空跑走空跑逻辑");
            List<String> uidsByMobiles = userMapper.findUidsByMobiles(mobiles);

            try {
                // 调用新逻辑查询用户ID列表，并与老逻辑结果对比
                List<String> uidsByMobilesNewLogic = findUdsByUserList(mobiles, userMapper.findByMobilesNewLogic(mobiles));

                uidsByMobiles.sort(String::compareTo);
                uidsByMobilesNewLogic.sort(String::compareTo);

                if (uidsByMobiles.hashCode() != uidsByMobilesNewLogic.hashCode()) {
                    log.info("mobile去除唯一键线上流量空跑失败：findUidsByMobiles : o1:{},o2:{}", uidsByMobiles, uidsByMobilesNewLogic);
                }

            } catch (Exception e) {
                log.info("空跑异常", e);
            }

            return uidsByMobiles;
        } else {
            log.info("findUidsByMobiles空跑走新逻辑");
            return findUdsByUserList(mobiles, userMapper.findByMobilesNewLogic(mobiles));
        }
    }

    /**
     * 更新已关闭用户的手机号
     * @param mobile 原手机号
     * @param newMobile 新手机号
     * @return int 更新结果
     */
    public int updateClosedUserMobile(String mobile, String newMobile) {
        // 检查手机号是否包含后缀，记录日志
        if (StringUtils.isNotBlank(mobile) && mobile.contains("_")) {
            log.info("mobile带后缀：{}", mobile);
        }

        // 根据开关配置选择逻辑路径
        if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 0)) {
            log.info("updateClosedUserMobile空跑走老逻辑");
            return userMapper.updateClosedUserMobile(mobile, newMobile);
        } else if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 1)) {
            log.info("updateClosedUserMobile空跑走空跑逻辑");

            try {
                // 调用新逻辑查询用户信息，并与老逻辑结果对比
                User user = userMapper.findOne(mobile);
                User byMobile = userNewLogicConvert.findByMobile(mobile, userMapper.findOneNewLogic(mobile));

                if (!Objects.equals(user == null ? null : user.getUid(), byMobile == null ? null : byMobile.getUid())) {
                    log.info("mobile去除唯一键线上流量空跑失败：updateClosedUserMobile : o1:{},o2:{}", user, byMobile);
                }

            } catch (Exception e) {
                log.info("空跑异常", e);
            }

            return userMapper.updateClosedUserMobile(mobile, newMobile);
        } else {
            log.info("updateClosedUserMobile空跑走新逻辑");
            User byMobile = userNewLogicConvert.findByMobile(mobile, userMapper.findOneNewLogic(mobile));
            if (byMobile != null) {
                return userMapper.updateClosedUserMobileNewLogic(byMobile.getUid(), newMobile);
            } else {
                return 0;
            }
        }
    }

    /**
     * 根据手机号查询所有状态的用户信息
     * @param mobile 手机号
     * @return User 用户信息
     */
    public User findOneByMobileWithAllStatus(String mobile) {
        // 检查手机号是否包含后缀，记录日志
        if (StringUtils.isNotBlank(mobile) && mobile.contains("_")) {
            log.info("mobile带后缀：{}", mobile);
        }

        // 根据开关配置选择逻辑路径
        if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 0)) {
            log.info("findOneByMobileWithAllStatus空跑走老逻辑");
            return userMapper.findOneByMobileWithAllStatus(mobile);
        } else if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 1)) {
            log.info("findOneByMobileWithAllStatus空跑走空跑逻辑");
            User oneByMobileWithAllStatus = userMapper.findOneByMobileWithAllStatus(mobile);
            try {
                // 调用新逻辑查询用户信息，并与老逻辑结果对比
                User byMobile = userNewLogicConvert.findByMobile(mobile, userMapper.findOneByMobileWithAllStatusNewLogic(mobile));
                if (!Objects.equals(oneByMobileWithAllStatus == null ? null : oneByMobileWithAllStatus.getUid(), byMobile == null ? null : byMobile.getUid())) {
                    log.info("mobile去除唯一键线上流量空跑失败：findOneByMobileWithAllStatus : o1:{},o2:{}", oneByMobileWithAllStatus, byMobile);
                }

            } catch (Exception e) {
                log.info("空跑异常", e);
            }
            return oneByMobileWithAllStatus;
        } else {
            log.info("findOneByMobileWithAllStatus空跑走新逻辑");
            return userNewLogicConvert.findByMobile(mobile, userMapper.findOneByMobileWithAllStatusNewLogic(mobile));
        }
    }

    /**
     * 批量关闭账户
     * @param mobiles 手机号列表
     * @return int 更新结果
     */
    public int closeAccountByMobileBatch(List<String> mobiles) {
        // 检查手机号是否包含后缀，记录日志
        if (mobiles != null) {
            for (String mobile : mobiles) {
                if (mobile.contains("_")) {
                    log.info("mobile带后缀：{}", mobile);
                }
            }
        }
        return userMapper.closeAccountByMobileBatch(mobiles);
    }

    /**
     * 根据手机号查询已关闭的用户信息
     * @param mobile 手机号
     * @return List<User> 用户信息列表
     */
    public List<User> findClosedUserByMobile(String mobile) {
        // 检查手机号是否包含后缀，记录日志
        if (StringUtils.isNotBlank(mobile) && mobile.contains("_")) {
            log.info("mobile带后缀：{}", mobile);
        }

        // 根据开关配置选择逻辑路径
        if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 0)) {
            log.info("findClosedUserByMobile空跑走老逻辑");
            return userMapper.findClosedUserByMobile(mobile);
        } else if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 1)) {
            log.info("findClosedUserByMobile空跑走空跑逻辑");
            List<User> closedUserByMobile = userMapper.findClosedUserByMobile(mobile);
            try {
                // 调用新逻辑查询用户信息，并与老逻辑结果对比
                List<User> byMobileAndStatusClosed = userNewLogicConvert.findByMobileAndStatusClosed(mobile, userMapper.findClosedUserByMobileNewLogic(mobile));

                List<String> closedUidByMobile = closedUserByMobile.stream().map(User::getUid).collect(Collectors.toList());
                List<String> closedUidByMobileNewLogic = byMobileAndStatusClosed.stream().map(User::getUid).collect(Collectors.toList());

                if (closedUidByMobile.hashCode() != closedUidByMobileNewLogic.hashCode()) {
                    log.info("mobile去除唯一键线上流量空跑失败：findClosedUserByMobile : o1:{},o2:{}", closedUidByMobile, closedUidByMobileNewLogic);
                }

            } catch (Exception e) {
                log.info("空跑异常", e);
            }
            return closedUserByMobile;
        } else {
            log.info("findClosedUserByMobile空跑走新逻辑");
            return userNewLogicConvert.findByMobileAndStatusClosed(mobile, userMapper.findClosedUserByMobileNewLogic(mobile));
        }
    }

    /**
     * 更新注册用户手机号
     * @param fromMobile 原手机号
     * @param toMobile 新手机号
     * @return int 更新结果
     */
    public int updateRegistedUserChangeMobile(String fromMobile, String toMobile) {
        // 检查手机号是否包含后缀，记录日志
        if (StringUtils.isNotBlank(fromMobile) && fromMobile.contains("_")) {
            log.info("mobile带后缀：{}", fromMobile);
        }

        // 根据开关配置选择逻辑路径
        if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 0)) {
            log.info("updateRegistedUserChangeMobile空跑走老逻辑");
            return userMapper.updateRegistedUserChangeMobile(fromMobile, toMobile);
        } else if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 1)) {
            log.info("updateRegistedUserChangeMobile空跑走空跑逻辑");
            try {
                // 调用新逻辑查询用户信息，并与老逻辑结果对比
                User user = userMapper.findOne(fromMobile);
                User byMobile = userNewLogicConvert.findByMobile(fromMobile, userMapper.findOneNewLogic(fromMobile));

                if (!Objects.equals(user == null ? null : user.getUid(), byMobile == null ? null : byMobile.getUid())) {
                    log.info("mobile去除唯一键线上流量空跑失败：updateRegistedUserChangeMobile : o1:{},o2:{}", user, byMobile);
                }

            } catch (Exception e) {
                log.info("空跑异常", e);
            }
            return userMapper.updateRegistedUserChangeMobile(fromMobile, toMobile);
        } else {
            log.info("updateRegistedUserChangeMobile空跑走新逻辑");
            User byMobile = userNewLogicConvert.findByMobile(fromMobile, userMapper.findOneNewLogic(fromMobile));
            if (byMobile != null) {
                return userMapper.updateRegistedUserChangeMobileNewLogic(byMobile.getUid(), toMobile);
            } else {
                return 0;
            }
        }
    }

    /**
     * 替换注册用户手机号
     * @param fromMobile 原手机号
     * @param toMobile 新手机号
     * @return int 更新结果
     */
    public int updateRegistedUserApiReplace(String fromMobile, String toMobile) {
        // 检查手机号是否包含后缀，记录日志
        if (StringUtils.isNotBlank(fromMobile) && fromMobile.contains("_")) {
            log.info("mobile带后缀：{}", fromMobile);
        }
        // 根据开关配置选择逻辑路径
        if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 0)) {
            log.info("updateRegistedUserApiReplace空跑走老逻辑");
            return userMapper.updateRegistedUserApiReplace(fromMobile, toMobile);
        } else if (Objects.equals(switchConfig.getMobileRemoveSuffixCheckSwitch(), 1)) {
            log.info("updateRegistedUserApiReplace空跑走空跑逻辑");
            try {
                // 调用新逻辑查询用户信息，并与老逻辑结果对比
                User user = userMapper.findOne(fromMobile);
                User byMobile = userNewLogicConvert.findByMobile(fromMobile, userMapper.findOneNewLogic(fromMobile));

                if (!Objects.equals(user == null ? null : user.getUid(), byMobile == null ? null : byMobile.getUid())) {
                    log.info("mobile去除唯一键线上流量空跑失败：updateRegistedUserApiReplace : o1:{},o2:{}", user, byMobile);
                }

            } catch (Exception e) {
                log.info("空跑异常", e);
            }
            return userMapper.updateRegistedUserApiReplace(fromMobile, toMobile);
        } else {
            log.info("updateRegistedUserApiReplace空跑走新逻辑");
            User byMobile = userNewLogicConvert.findByMobile(fromMobile, userMapper.findOneNewLogic(fromMobile));
            if (byMobile != null) {
                return userMapper.updateRegistedUserApiReplaceNewLogic(byMobile.getUid(), toMobile);
            } else {
                return 0;
            }
        }
    }

    /**
     * 查询最后更改的手机号
     * @param mobile 手机号
     * @return String 最后更改的手机号
     */
    public String findLastChangeMobile(String mobile) {
        // 检查手机号是否包含后缀，记录日志
        if (StringUtils.isNotBlank(mobile) && mobile.contains("_")) {
            log.info("mobile带后缀：{}", mobile);
        }
        return userMapper.findLastChangeMobile(mobile);
    }

    /**
     * 根据手机号模糊查询用户信息
     * @param likeMobile 模糊手机号
     * @return List<User> 用户信息列表
     */
    public List<User> findByMobileLike(String likeMobile) {
        // 检查手机号是否包含后缀，记录日志
        if (StringUtils.isNotBlank(likeMobile) && likeMobile.contains("_")) {
            log.info("mobile带后缀：{}", likeMobile);
        }
        return userMapper.findByMobileLike(likeMobile);
    }

    /**
     * findALLByMobileLike
     * @param mobile mobile
     * @return List<User>
     */
    public List<User> findALLByMobileLike(String mobile) {
        return userMapper.findALLByMobileLike(mobile);
    }

    /**
     * findByStatusAndMobileLike
     * @param status status
     * @param likeMobile likeMobile
     * @return List<User>
     */
    public List<User> findByStatusAndMobileLike(String status, String likeMobile) {
        return userMapper.findByStatusAndMobileLike(status, likeMobile);
    }

    /**
     * deleteByUid
     * @param uid uid
     * @return int
     */
    public int deleteByUid(String uid) {
        return userMapper.deleteByUid(uid);
    }

    /**
     * selectUserByBatch
     * @param uid uid
     * @param limitSize limitSize
     * @return List<User>
     */
    public List<User> selectUserByBatch(String uid, Integer limitSize) {
        return userMapper.selectUserByBatch(uid, limitSize);
    }

    /**
     * selectUidsByPage
     * @param date date
     * @param start start
     * @param limitSize limitSize
     * @return List<String>
     */
    public List<String> selectUidsByPage(Date date, Integer start, Integer limitSize) {
        return userMapper.selectUidsByPage(date, start, limitSize);
    }

    /**
     * closeAccountByUidsBatch
     * @param uids uids
     * @return int
     */
    public int closeAccountByUidsBatch(Collection<String> uids) {
        return userMapper.closeAccountByUidsBatch(uids);
    }

    /**
     * updateUserStatusClosedByMobileBatch
     * @param mobiles mobiles
     * @return int
     */
    public int updateUserStatusClosedByMobileBatch(List<String> mobiles) {
        return userMapper.updateUserStatusClosedByMobileBatch(mobiles);
    }

    /**
     * updateUserStatusClosedByUidBatch
     * @param uids uids
     * @return int
     */
    public int updateUserStatusClosedByUidBatch(List<String> uids) {
        return userMapper.updateUserStatusClosedByUidBatch(uids);
    }

    /**
     * updateUserStatusNull
     * @param uid uid
     */
    public void updateUserStatusNull(String uid) {
        userMapper.updateUserStatusNull(uid);
    }

    /**
     * 只获取基本的用户信息，目前包括昵称和头像
     *
     * @param uid uid
     * @return User
     */
    public User getUserBasic(String uid) {
        return userMapper.getUserBasic(uid);
    }

    /**
     * 暂时限制只支持更新头像链接，昵称和签名。其他非空字段会被过滤
     *
     * @param user user
     * @return 更新的数量
     */
    public int updateUserProfile(User user) {
        return userMapper.updateUserProfile(user);
    }

    /**
     * saveFirstCjjIdIfNotYet
     * @param uid uid
     * @param firstCjjId firstCjjId
     * @return int
     */
    public int saveFirstCjjIdIfNotYet(String uid, String firstCjjId) {
        return userMapper.saveFirstCjjIdIfNotYet(uid, firstCjjId);
    }

    /**
     * updateMobile
     * @param uid uid
     * @param mobile mobile
     * @return int
     */
    public int updateMobile(String uid, String mobile) {
        return userMapper.updateMobile(uid, mobile);
    }

    /**
     * countUserExtendInfo
     * @param uid uid
     * @return int
     */
    public int countUserExtendInfo(String uid) {
        return userMapper.countUserExtendInfo(uid);
    }

    /**
     * updateUserExtendInfo
     * @param user user
     * @return int
     */
    public int updateUserExtendInfo(User user) {
        return userMapper.updateUserExtendInfo(user);
    }

    /**
     * saveUserExtendInfo
     * @param user user
     * @return int
     */
    public int saveUserExtendInfo(User user) {
        return userMapper.saveUserExtendInfo(user);
    }

    /**
     * save
     * @param user user
     * @return int
     */
    public int save(User user) {
        return userMapper.save(user);
    }

    /**
     * findOneByUid
     * @param uid uid
     * @return User
     */
    public User findOneByUid(String uid) {
        return userMapper.findOneByUid(uid);
    }

    /**
     * 修改用户的状态
     *
     * @param uid    uid
     * @param status status
     * @return 数量
     */
    public int updateStatusByUid(String uid, String status) {
        return userMapper.updateStatusByUid(uid, status);
    }


    /**
     * saveFirstLoginAtIfNotYet
     * @param uid uid
     * @param firstLoginAt firstLoginAt
     * @return int
     */
    public int saveFirstLoginAtIfNotYet(String uid, Date firstLoginAt){
        return userMapper.saveFirstLoginAtIfNotYet(uid, firstLoginAt);
    }

    /**
     * 查询首登时间为空的用户
     *
     * @param limitCount 查询数量
     * @param startDate  创建时间起始时间
     * @param endDate    创建时间结束时间
     * @return List<User>
     */
    public List<User> findAllNonFirstLoginAtBeforeAt(int limitCount, Date startDate, Date endDate){
        return userMapper.findAllNonFirstLoginAtBeforeAt(limitCount, startDate, endDate);
    }

    /**
     * 根据uid列表查询用户信息
     * @param uids uids列表
     * @return List<User>
     */
    public List<User> findListByUids(Collection<String> uids){
        return userMapper.findListByUids(uids);
    }

    /**
     * 通过uid更新手机号、状态
     * @param uid uid
     * @param mobile mobile
     * @param status status
     * @return Integer Integer
     */
    public Integer updateUserMobileAndStatusByUid(String uid, String mobile, String status) {
        return userMapper.updateUserMobileAndStatusByUid(uid, mobile, status);
    }

}