package cn.caijiajia.channelcoreapi.service.user;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.*;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.config.ChannelMigrateInterfaceGrayConfig;
import cn.caijiajia.channelcore.enums.MigrateStatus;
import cn.caijiajia.channelcore.enums.MigrateType;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.SpringContextHelper;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.CreditApplyRecordMapper;
import cn.caijiajia.channelcoreapi.convertor.LendRecordMapper;
import cn.caijiajia.channelcoreapi.convertor.RepayRecordMapper;
import cn.caijiajia.channelcoreapi.convertor.UserInfoMapper;
import cn.caijiajia.channelcoreapi.domain.migrate.UserMigrateDataBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcoreapi.util.FunctionUtil.buildMap;

/**
 * 迁移用户服务
 *
 * @author liuchenglong
 * @date 2025-06-27 14:47
 */
@Slf4j
@Service
public class MigrateUserService {

    @Autowired
    private ChannelApiConfigs channelApiConfigs;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CreditApplyRepository creditApplyRepository;
    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private RepayRecordRepository repayRecordRepository;

    /**
     * bus_user_apply_log `status` 状态
     */
    private static final String SUBMIT_SUCCESS = "SUBMIT_SUCCESS";
    private static final String SUBMIT_FAIL = "SUBMIT_FAIL";
    private static final String SUBMITING = "SUBMITING";
    private static final String INIT = "INIT";

    /**
     * bus_user_apply `status` 状态
     */
    private static final String AUDITING = "AUDITING";

    /**
     * bus_lend_order `loan_status` 状态
     */
    private static final String LEND_SUCCESS = "LEND_SUCCESS";
    private static final String LEND_FAIL = "LEND_FAIL";
    private static final String PAY_OFF = "PAY_OFF";
    private static final String LEND_SUBMIT_FAIL = "SUBMIT_FAIL";
    private static final String LEND_PROCESSING = "PROCESSING";
    private static final String LEND_CREATED = "CREATED";

    /**
     * bus_lend_order_ext `status` 状态
     */
    private static final String LEND_EXT_SUCCESS = "SUCCESS";
    private static final String LEND_EXT_FAIL = "FAIL";
    private static final String LEND_EXT_PROCESSING = "PROCESSING";
    private static final String LEND_EXT_INIT = "INIT";

    /**
     * bus_repay_order `status` 状态
     */
    private static final String REPAY_SUCCESS = "REPAY_SUCCESS";
    private static final String REPAY_FAIL = "REPAY_FAIL";
    private static final String REPAY_SUBMIT_FAIL = "SUBMIT_FAIL";
    private static final String REPAY_PROCESSING = "PROCESSING";
    private static final String REPAY_CREATED = "CREATED";

    /**
     * 保存迁移用户
     *
     * @param channel 渠道
     * @param uid     用户ID
     */
    public void saveMigrateUser(String channel, String uid) {
        Map<String, ChannelMigrateInterfaceGrayConfig> migrateInterfaceGrayMap = channelApiConfigs.getMigrateInterfaceGrayMap();
        // 灰度配置为空
        if (MapUtils.isEmpty(migrateInterfaceGrayMap)) {
            log.info("渠道灰度配置为空，channel:{}", channel);
            return;
        }
        ChannelMigrateInterfaceGrayConfig migrateInterfaceGrayConfig = migrateInterfaceGrayMap.get(channel);
        // 渠道配置不存在 or 灰度开关未开启
        if (migrateInterfaceGrayConfig == null || !Objects.equals(migrateInterfaceGrayConfig.getGraySwitch(), Boolean.TRUE)) {
            log.info("渠道灰度开关未开启，channel:{}", channel);
            return;
        }
        try {
            MigrateUserWrapMapper migrateUserMapper = SpringContextHelper.getBean("migrateUserWrapMapper");
            MigrateUser migrateUser = new MigrateUser();
            migrateUser.setUid(uid);
            migrateUser.setChannel(channel);
            migrateUser.setMigrateStatus(MigrateStatus.MIGRATED.name());
            migrateUser.setMigrateType(MigrateType.NEW_USER.name());
            migrateUserMapper.insertSelective(migrateUser);
        } catch (Exception e) {
            log.warn("保存迁移用户失败，channel:{},uid:{}", channel, uid);
        }
    }

    /**
     * 迁移用户数据
     * <p>
     * 负责迁移用户数据。其主要流程如下：
     * 1. 获取用户迁移数据：通过 getUserMigrateDataBO 方法查询用户相关的映射、进件、借款、还款记录。
     * 2. 保存到新表：调用 saveToApiTable 方法将老表数据映射并插入到新表中。
     * 3. 检查数据变更：调用 isMigrateDataChanged 方法判断在迁移过程中数据是否发生变更，如果变更则抛出异常。
     * 4. 更新迁移状态：调用 updateMigrateStatus 方法将迁移状态从 MIGRATING 更新为 MIGRATED，如果更新失败则抛出异常。
     * </p>
     *
     * @param channel 渠道
     * @param uid     用户 uid
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public void migrateUserData(String channel, String uid) {
        // 查询对应用户映射、进件、借款、还款记录
        UserMigrateDataBO userMigrateDataBO = getUserMigrateDataBO(channel, uid);

        // 将老表中用户映射、进件、借款、还款记录，映射为对应新表的数据; 并将对应新表数据插入新表
        saveToApiTable(userMigrateDataBO);

        // 再次查询用户迁移数据，对比数据是否未曾变更，变更则回滚删除已插入新表的用户映射、进件、绑卡、借款、还款记录
        if (isMigrateDataChanged(userMigrateDataBO)) {
            log.error("api 渠道迁移 migrateUserData error: migrate data changed");
            throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "迁移数据发生变更");
        }

        // 更新迁移中的migrate_user数据为已迁移；如果更新失败，回滚删除已插入新表的用户映射、进件、绑卡、借款、还款记录
        MigrateUserWrapMapper migrateUserMapper = SpringContextHelper.getBean("migrateUserWrapMapper");
        int updateNum = migrateUserMapper.updateMigrateStatus(channel, uid, MigrateStatus.MIGRATING.name(), MigrateStatus.MIGRATED.name());
        if (updateNum < 1) {
            // 更新失败，抛出异常回滚删除已插入新表的用户映射、进件、借款、还款记录
            log.error("api 渠道迁移，更新迁移中的migrate_user数据为已迁移，操作失败，channel:{}，uid:{}", channel, uid);
            throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "更新迁移中的migrate_user数据为已迁移操作失败");
        }
    }

    /**
     * 获取对应用户映射、进件、借款、还款记录；并判断是否有处理中的数据，存在处理中的数据则抛出异常
     *
     * @param channel 渠道
     * @param uid     用户uid
     * @return 用户映射、进件、借款、还款记录
     */
    private UserMigrateDataBO getUserMigrateDataBO(String channel, String uid) {
        // 查询对应用户映射、进件、借款、还款记录
        UserInfoWrapMapper userInfoWrapMapper = SpringContextHelper.getBean("userInfoWrapMapper");
        UserInfo userInfo = userInfoWrapMapper.queryByUidAndChannel(uid, channel);
        if (userInfo == null) {
            log.warn("api 渠道迁移，用户bus_user_info数据不存在，无法操作，channel:{}，uid:{}", channel, uid);
            throw new ApiBizException(ResponseEnum.USER_NOT_EXIST, "用户bus_user_info数据不存在");
        }
        UserMigrateDataBO userMigrateDataBO = new UserMigrateDataBO()
                .setChannel(channel)
                .setUid(uid)
                .setUserInfo(userInfo);

        // 判断是否有处理中的授信，存在则抛出异常结束
        UserApplyLogWrapMapper userApplyLogWrapMapper = SpringContextHelper.getBean("userApplyLogWrapMapper");
        List<UserApplyLog> userApplyLogList = userApplyLogWrapMapper.getUserApplyLogByChannelAndUid(channel, uid);
        if (hasProcessingStatus(userApplyLogList, UserApplyLog::getStatus, SUBMITING, INIT)) {
            throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "当前用户有正在处理的bus_user_apply_log记录");
        }
        userMigrateDataBO.setUserApplyLogList(userApplyLogList);

        UserApplyWrapMapper userApplyWrapMapper = SpringContextHelper.getBean("userApplyWrapMapper");
        List<UserApply> userApplyList = userApplyWrapMapper.getUserApplyByChannelAndUid(channel, uid);
        if (hasProcessingStatus(userApplyList, UserApply::getStatus, AUDITING)) {
            throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "当前用户有正在处理的bus_user_apply记录");
        }
        userMigrateDataBO.setUserApplyList(userApplyList);

        // 判断是否有处理中的借款，存在则抛出异常结束
        LendOrderWrapMapper lendOrderWrapMapper = SpringContextHelper.getBean("lendOrderWrapMapper");
        List<LendOrder> lendOrderList = lendOrderWrapMapper.queryByChannelAndUid(channel, uid);
        if (hasProcessingStatus(lendOrderList, LendOrder::getLoanStatus, LEND_PROCESSING, LEND_CREATED)) {
            throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "当前用户有正在处理bus_lend_order记录");
        }
        userMigrateDataBO.setLendOrderList(lendOrderList);

        List<String> lendSerialList = lendOrderList.stream().map(LendOrder::getSerial).collect(Collectors.toList());
        List<LendOrderExt> lendOrderExtList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lendSerialList)) {
            LendOrderExtWrapMapper lendOrderExtWrapMapper = SpringContextHelper.getBean("lendOrderExtWrapMapper");
            lendOrderExtList = lendOrderExtWrapMapper.selectByChannelAndSerials(channel, lendSerialList);
        }
        if (hasProcessingStatus(lendOrderExtList, LendOrderExt::getStatus, LEND_EXT_PROCESSING, LEND_EXT_INIT)) {
            throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "当前用户有正在处理bus_lend_order_ext记录");
        }
        userMigrateDataBO.setLendOrderExtList(lendOrderExtList);

        // 判断是否有处理中的还款款，存在则抛出异常结束
        List<String> orderNoList = lendOrderList.stream()
                .filter(lendOrder
                        -> Objects.equals(lendOrder.getLoanStatus(), LEND_SUCCESS)
                        || Objects.equals(lendOrder.getLoanStatus(), PAY_OFF))
                .map(LendOrder::getOrderNo)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        List<RepayOrder> repayOrderList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(orderNoList)) {
            RepayOrderWrapMapper repayOrderWrapMapper = SpringContextHelper.getBean("repayOrderWrapMapper");
            repayOrderList = repayOrderWrapMapper.queryByChannelAndOrderNos(channel, orderNoList);
        }
        if (hasProcessingStatus(repayOrderList, RepayOrder::getStatus, REPAY_CREATED, REPAY_PROCESSING)) {
            throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "当前用户有正在处理bus_repay_order记录");
        }
        userMigrateDataBO.setRepayOrderList(repayOrderList);

        return userMigrateDataBO;
    }

    /**
     * 判断列表中是否存在指定状态的元素
     */
    private <T> boolean hasProcessingStatus(List<T> list, Function<T, Object> statusGetter, Object... statuses) {
        if (CollectionUtils.isEmpty(list)) {
            return false;
        }
        Set<Object> statusSet = Arrays.stream(statuses).collect(Collectors.toSet());
        return list.stream().anyMatch(item -> statusSet.contains(statusGetter.apply(item)));
    }

    private void saveToApiTable(@NonNull UserMigrateDataBO userMigrateDataBO) {
        // 将老表中用户映射、进件、借款、还款记录，映射为对应新表的数据
        UserMapping userMapping = UserInfoMapper.INSTANCE.userInfoToUserMapping(userMigrateDataBO.getUserInfo());
        List<CreditApplyRecord> creditApplyRecordList = buildCreditApplyRecordList(userMigrateDataBO);
        List<LendRecord> lendRecordList = buildLendRecordList(userMigrateDataBO);
        List<RepayRecord> repayRecordList = buildRepayRecordList(userMigrateDataBO);

        // 将用户映射，进件、绑卡、借款、还款对应新表数据插入新表
        if (userMapping != null) {
            userRepository.saveIfAbsent(userMapping);
        }
        if (CollectionUtils.isNotEmpty(creditApplyRecordList)) {
            creditApplyRecordList.forEach(creditApplyRecord -> creditApplyRepository.saveIfAbsent(creditApplyRecord));
        }
        if (CollectionUtils.isNotEmpty(lendRecordList)) {
            lendRecordList.forEach(lendRecord -> lendRecordRepository.saveIfAbsent(lendRecord));
        }
        if (CollectionUtils.isNotEmpty(repayRecordList)) {
            repayRecordList.forEach(repayRecord -> repayRecordRepository.saveIfAbsent(repayRecord));
        }
    }

    private List<CreditApplyRecord> buildCreditApplyRecordList(@NonNull UserMigrateDataBO userMigrateDataBO) {
        List<UserApplyLog> userApplyLogList = userMigrateDataBO.getUserApplyLogList();
        List<UserApply> userApplyList = Optional.ofNullable(userMigrateDataBO.getUserApplyList()).orElse(new ArrayList<>());

        // 授信申请存在时，授信申请日志不能为空
        if (CollectionUtils.isNotEmpty(userApplyList) && CollectionUtils.isEmpty(userApplyLogList)) {
            log.error("授信记录迁移构建userApplyLogList is empty，channel:{}，uid:{}", userMigrateDataBO.getChannel(), userMigrateDataBO.getUid());
            throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "userApplyLogList is empty");
        }

        if (CollectionUtils.isEmpty(userApplyLogList) && CollectionUtils.isEmpty(userApplyList)) {
            return Collections.emptyList();
        }

        Map<String, List<UserApply>> userApplyMap = userApplyList.stream().collect(Collectors.groupingBy(UserApply::getSerial));

        List<CreditApplyRecord> creditApplyRecordList = new ArrayList<>();
        // 以授信申请日志为基础，构建授信申请记录
        for (UserApplyLog userApplyLog : userApplyLogList) {
            String serial = userApplyLog.getSerial();
            List<UserApply> userApplies = userApplyMap.get(serial);
            UserApply userApply = CollectionUtils.isNotEmpty(userApplies) ? userApplies.get(0) : null;

            CreditApplyRecord creditApplyRecord = CreditApplyRecordMapper.INSTANCE.userApplyToCreditApplyRecord(userApply, userApplyLog);
            if (creditApplyRecord == null) {
                continue;
            }
            creditApplyRecordList.add(creditApplyRecord);
        }
        return creditApplyRecordList;
    }

    private List<LendRecord> buildLendRecordList(@NonNull UserMigrateDataBO userMigrateDataBO) {
        List<LendOrder> lendOrderList = userMigrateDataBO.getLendOrderList();
        List<LendOrderExt> lendOrderExtList = Optional.ofNullable(userMigrateDataBO.getLendOrderExtList()).orElse(new ArrayList<>());

        if (CollectionUtils.isEmpty(lendOrderList)) {
            return Collections.emptyList();
        }

        // 构建 Map<String, LendOrderExt>，只保留每组第一个元素
        Map<String, LendOrderExt> lendOrderExtMap = lendOrderExtList.stream()
                .collect(Collectors.toMap(
                        LendOrderExt::getSerial,
                        Function.identity(),
                        // 保留第一个
                        (existing, replacement) -> existing
                ));

        List<LendRecord> lendRecordList = new ArrayList<>();
        // 以借款订单为基础，构建借款纪录
        for (LendOrder lendOrder : lendOrderList) {
            String serial = lendOrder.getSerial();
            LendOrderExt lendOrderExt = lendOrderExtMap.get(serial);
            LendRecord lendRecord = LendRecordMapper.INSTANCE.lendOrderToLendRecord(lendOrder, lendOrderExt);
            if (lendRecord == null) {
                continue;
            }
            if (StringUtils.isBlank(lendRecord.getLendSerial())) {
                log.warn("借款记录迁移构建，lendSerial缺失，channel:{}，uid:{}，serial:{}", userMigrateDataBO.getChannel(), userMigrateDataBO.getUid(), lendOrder.getSerial());
                // lendSerial缺失，暂时使用 serial
                lendRecord.setLendSerial(lendOrder.getSerial());
            }
            lendRecordList.add(lendRecord);
        }
        return lendRecordList;
    }

    private List<RepayRecord> buildRepayRecordList(@NonNull UserMigrateDataBO userMigrateDataBO) {
        List<LendOrder> lendOrderList = userMigrateDataBO.getLendOrderList();
        List<RepayOrder> repayOrderList = userMigrateDataBO.getRepayOrderList();

        if (CollectionUtils.isEmpty(repayOrderList)) {
            return Collections.emptyList();
        }

        if (CollectionUtils.isEmpty(lendOrderList)) {
            throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "还款记录迁移构建失败：订单数据缺失");
        }

        String channel = userMigrateDataBO.getChannel();
        String uid = userMigrateDataBO.getUid();
        // 构建 Map<String, LendOrder>，只保留每组第一个元素
        Map<String, LendOrder> lendOrderMap = lendOrderList.stream()
                .collect(Collectors.toMap(
                        LendOrder::getOrderNo,
                        Function.identity(),
                        // 保留第一个
                        (existing, replacement) -> existing
                ));

        List<RepayRecord> repayRecordList = new ArrayList<>();
        for (RepayOrder repayOrder : repayOrderList) {
            String orderNo = repayOrder.getOrderNo();
            LendOrder lendOrder = lendOrderMap.get(orderNo);
            if (lendOrder == null) {
                log.error("还款记录迁移构建失败：订单数据缺失，channel:{}，uid:{}，order:{}，serial:{}",
                        channel, uid, orderNo, repayOrder.getSerial());
                throw new ApiBizException(ResponseEnum.MIGRATE_USER_ERROR, "还款记录迁移构建失败：还款纪录对应的订单数据缺失");
            }
            RepayRecord repayRecord = RepayRecordMapper.INSTANCE.repayOrderToRepayRecord(repayOrder, lendOrder);
            if (repayRecord != null) {
                repayRecordList.add(repayRecord);
            }
        }
        return repayRecordList;
    }

    private boolean isMigrateDataChanged(@NonNull UserMigrateDataBO userMigrateDataBO) {
        String channel = userMigrateDataBO.getChannel();
        String uid = userMigrateDataBO.getUid();

        // 获取最新用户迁移数据
        UserMigrateDataBO latestUserMigrateDataBO = getUserMigrateDataBO(channel, uid);

        // 判断在迁移过程中，用户数据是否发生变更
        UserInfo beforeUserInfo = Optional.ofNullable(userMigrateDataBO.getUserInfo()).orElse(new UserInfo());
        UserInfo lastestUserInfo = Optional.ofNullable(latestUserMigrateDataBO.getUserInfo()).orElse(new UserInfo());
        if (!Objects.equals(beforeUserInfo.getId(), lastestUserInfo.getId())
                || !Objects.equals(beforeUserInfo.getUpdatedAt(), lastestUserInfo.getUpdatedAt())) {
            log.warn("在迁移过程中，用户数据发生变更，channel:{}，uid:{}", channel, uid);
            return true;
        }

        // 判断在迁移过程中，授信申请记录日志是否发生变更
        if (isDataChanged(userMigrateDataBO.getUserApplyLogList(), latestUserMigrateDataBO.getUserApplyLogList(),
                UserApplyLog::getId, UserApplyLog::getUpdatedAt, "授信申请记录日志", channel, uid)) {
            return true;
        }

        // 判断在迁移过程中，授信申请记录是否发生变更
        if (isDataChanged(userMigrateDataBO.getUserApplyList(), latestUserMigrateDataBO.getUserApplyList(),
                UserApply::getId, UserApply::getUpdatedAt, "授信申请记录", channel, uid)) {
            return true;
        }

        // 在迁移过程中，借款记录是否发生变更
        if (isDataChanged(userMigrateDataBO.getLendOrderList(), latestUserMigrateDataBO.getLendOrderList(),
                LendOrder::getId, LendOrder::getUpdatedAt, "借款记录", channel, uid)) {
            return true;
        }

        // 在迁移过程中，借款日志记录是否发生变更
        if (isDataChanged(userMigrateDataBO.getLendOrderExtList(), latestUserMigrateDataBO.getLendOrderExtList(),
                LendOrderExt::getId, LendOrderExt::getUpdatedAt, "借款日志记录", channel, uid)) {
            return true;
        }

        // 在迁移过程中，还款记录是否发生变更
        if (isDataChanged(userMigrateDataBO.getRepayOrderList(), latestUserMigrateDataBO.getRepayOrderList(),
                RepayOrder::getId, RepayOrder::getUpdatedAt, "还款记录", channel, uid)) {
            return true;
        }

        return false;
    }

    /**
     * 通用数据变更比较方法
     */
    private <T> boolean isDataChanged(List<T> beforeList, List<T> latestList,
                                      Function<T, Long> idFunc, Function<T, Date> updatedAtFunc,
                                      String dataType, String channel, String uid) {
        Map<Long, Date> beforeMap = buildMap(beforeList, idFunc, updatedAtFunc);
        Map<Long, Date> latestMap = buildMap(latestList, idFunc, updatedAtFunc);
        if (!Objects.equals(beforeMap, latestMap)) {
            log.warn("在迁移过程中，{}发生变更，channel:{}，uid:{}", dataType, channel, uid);
            return true;
        }
        return false;
    }

}
