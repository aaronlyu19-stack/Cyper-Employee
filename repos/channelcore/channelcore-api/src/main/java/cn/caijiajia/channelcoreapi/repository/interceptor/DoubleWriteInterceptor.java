package cn.caijiajia.channelcoreapi.repository.interceptor;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.*;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.DbDoubleWriteConfig;
import cn.caijiajia.channelcoreapi.config.SpringContextHelper;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.TableName;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.convertor.*;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.repository.po.*;
import cn.caijiajia.channelcoreapi.util.ThreadLocalMapUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;
import java.util.Properties;

/**
 * 双写拦截器
 *
 * @author wangtaotao
 */
@Slf4j
@Intercepts({
        @Signature(type = StatementHandler.class, method = "prepare", args = {java.sql.Connection.class, Integer.class})
})
@Component
public class DoubleWriteInterceptor implements Interceptor {

    /**
     * 参数元数据-entity
     */
    private static final String META_PARAM_ENTITY = "entity";
    /**
     * 元数据-mappedStatement
     */
    private static final String META_OBJECT_MAPPED_STATEMENT = "delegate.mappedStatement";

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        String apiMigrate = ThreadLocalMapUtil.get(ThreadLocalMapUtil.API_MIGRATE);
        if (Objects.equals(apiMigrate, Indicator.Y.name())) {
            log.info("Intercepted do nothing when api migrating");
            return invocation.proceed();
        }
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        // 获取sql类型
        MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
        MappedStatement mappedStatement = (MappedStatement) metaObject.getValue(META_OBJECT_MAPPED_STATEMENT);
        SqlCommandType sqlCommandType = mappedStatement.getSqlCommandType();
        if (!SqlCommandType.INSERT.equals(sqlCommandType) && !SqlCommandType.UPDATE.equals(sqlCommandType)) {
            return invocation.proceed();
        }
        String sql = statementHandler.getBoundSql().getSql().trim().toLowerCase();
        Object paramObject = statementHandler.getBoundSql().getParameterObject();
        MetaObject metaParamObject = SystemMetaObject.forObject(paramObject);
        try {
            return invocation.proceed();
        } finally {
            // 在原始sql执行完毕后再执行双写逻辑
            this.doubleWrite(sql, sqlCommandType, metaParamObject);
        }
    }

    /**
     * 双写数据
     *
     * @param sql             被拦截sql
     * @param sqlCommandType  sql类型
     * @param metaParamObject 参数元数据
     */
    private void doubleWrite(String sql, SqlCommandType sqlCommandType, MetaObject metaParamObject) {
        try {
            ChannelApiConfigs channelApiConfigs = SpringContextHelper.getBean("channelApiConfigs");
            final DbDoubleWriteConfig dbDoubleWriteConfig = channelApiConfigs.getDbDoubleWriteConfig();
            this.writeToAccessLog(sql, sqlCommandType, metaParamObject, dbDoubleWriteConfig);
            this.writeToUserInfo(sql, sqlCommandType, metaParamObject, dbDoubleWriteConfig);
            this.writeToUserApply(sql, sqlCommandType, metaParamObject, dbDoubleWriteConfig);
            this.writeToLendTrialLog(sql, sqlCommandType, metaParamObject, dbDoubleWriteConfig);
            this.writeToLendOrder(sql, sqlCommandType, metaParamObject, dbDoubleWriteConfig);
            this.writeToRepayTrialLog(sql, sqlCommandType, metaParamObject, dbDoubleWriteConfig);
            this.writeToRepayOrder(sql, sqlCommandType, metaParamObject, dbDoubleWriteConfig);
            this.writeToBindCard(sql, sqlCommandType, metaParamObject, dbDoubleWriteConfig);
        } catch (Exception e) {
            // 双写失败，不抛出异常，只记录日志,不影响主流程
            log.warn("Intercepted Failed to double write", e);
        }

    }

    /**
     * 双写绑卡记录
     *
     * @param sql                 被拦截sql
     * @param sqlCommandType      sql类型
     * @param metaParamObject     参数元数据
     * @param dbDoubleWriteConfig 双写配置
     */
    private void writeToBindCard(String sql, SqlCommandType sqlCommandType, MetaObject metaParamObject, DbDoubleWriteConfig dbDoubleWriteConfig) {
        if (!sql.contains(TableName.BIND_CARD_RECORD.getTableName()) || !Indicator.isTrue(dbDoubleWriteConfig.getWriteToBindCard())) {
            return;
        }
        log.info("Intercepted bind_card_record SQL: {}", sql);
        BindCardRecord bindCardRecord = (BindCardRecord) metaParamObject.getValue(META_PARAM_ENTITY);
        BindCardWrapMapper bindCardWrapMapper = SpringContextHelper.getBean("bindCardWrapMapper");
        final String channel = bindCardRecord.getChannel();
        final String requestSerial = bindCardRecord.getRequestSerial();
        final String cuid = bindCardRecord.getCuid();
        final String bankCardNo = bindCardRecord.getBankCardNo();
        final String assetBank = bindCardRecord.getAssetBank();
        BindCard bindCard = bindCardWrapMapper.findByChannelAndSerial(channel, requestSerial);
        if (bindCard == null) {
            bindCard = bindCardWrapMapper.findByChannelAndCardNoAndCuidAndAssetBank(channel, bankCardNo, cuid, assetBank);
        }
        if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            if (bindCard == null) {
                // 新增bus_bind_card
                bindCard = BindCardRecordMapper.INSTANCE.bindCardRecordToBindCard(bindCardRecord);
                bindCardWrapMapper.insert(bindCard);
            } else {
                // 同一张卡同个绑定资方，绑定多次重复更新记录
                BindCardRecordMapper.INSTANCE.updateBindCard(bindCard, bindCardRecord);
                bindCardWrapMapper.updateByPrimaryKey(bindCard);
            }
        }
        if (SqlCommandType.UPDATE.equals(sqlCommandType)) {
            if (bindCard == null) {
                log.warn("Intercepted bind_card_record update bus_bind_card SQL ignore by bankCardNo {} and channel {}", bankCardNo, channel);
            } else {
                // 更新bus_bind_card
                BindCardRecordMapper.INSTANCE.updateBindCard(bindCard, bindCardRecord);
                bindCardWrapMapper.updateByPrimaryKey(bindCard);
            }
        }
    }

    /**
     * 双写还款记录
     *
     * @param sql                 被拦截sql
     * @param sqlCommandType      sql类型
     * @param metaParamObject     参数元数据
     * @param dbDoubleWriteConfig 双写配置
     */
    private void writeToRepayOrder(String sql, SqlCommandType sqlCommandType, MetaObject metaParamObject, DbDoubleWriteConfig dbDoubleWriteConfig) {
        if (!sql.contains(TableName.REPAY_RECORD.getTableName()) || !Indicator.isTrue(dbDoubleWriteConfig.getWriteToRepayOrder())) {
            return;
        }
        log.info("Intercepted repay_record SQL: {}", sql);
        RepayRecord repayRecord;
        try {
            repayRecord = (RepayRecord) metaParamObject.getValue(META_PARAM_ENTITY);
        } catch (Exception e) {
            // 人工\线下等批扣存储还款记录时要取的是list,但这部分数据并不需要同步到bus_repay_order,可忽略
            log.warn("Intercepted repay_record SQL ignore");
            return;
        }
        RepayOrderWrapMapper repayOrderWrapMapper = SpringContextHelper.getBean("repayOrderWrapMapper");
        final String channel = repayRecord.getChannel();
        final String channelRepaySerial = repayRecord.getChannelRepaySerial();
        RepayOrder repayOrder = repayOrderWrapMapper.queryBySerialAndChannel(channelRepaySerial, channel);
        if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            if (repayOrder == null) {
                repayOrder = RepayRecordMapper.INSTANCE.repayRecordToRepayOrder(repayRecord);
                repayOrderWrapMapper.insert(repayOrder);
            }
        }
        if (SqlCommandType.UPDATE.equals(sqlCommandType)) {
            if (repayOrder == null) {
                log.warn("Intercepted repay_record update repay_order SQL ignore by repaySerial {} and channel {}", repayRecord.getRepaySerial(), repayRecord.getChannel());
            } else {
                RepayRecordMapper.INSTANCE.updateRepayOrder(repayOrder, repayRecord);
                repayOrderWrapMapper.updateByPrimaryKey(repayOrder);
            }
        }
    }

    /**
     * 双写还款试算记录
     *
     * @param sql                 被拦截sql
     * @param sqlCommandType      sql类型
     * @param metaParamObject     参数元数据
     * @param dbDoubleWriteConfig 双写配置
     */
    private void writeToRepayTrialLog(String sql, SqlCommandType sqlCommandType, MetaObject metaParamObject, DbDoubleWriteConfig dbDoubleWriteConfig) {
        if (!sql.contains(TableName.REPAY_TRIAL_RECORD.getTableName()) || !Indicator.isTrue(dbDoubleWriteConfig.getWriteToRepayTrialLog())) {
            return;
        }
        log.info("Intercepted repay_trial_record SQL: {}", sql);
        RepayTrialRecord repayTrialRecord = (RepayTrialRecord) metaParamObject.getValue(META_PARAM_ENTITY);
        RepayTrailLogWrapMapper repayTrailLogWrapMapper = SpringContextHelper.getBean("repayTrailLogWrapMapper");
        final String channel = repayTrialRecord.getChannel();
        final String channelRepayTrialSerial = repayTrialRecord.getChannelRepayTrialSerial();
        RepayTrailLog repayTrailLog = repayTrailLogWrapMapper.getLatestBySerialAndChannel(channelRepayTrialSerial, channel);
        if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            // 新增repay_trial_log
            if (repayTrailLog == null) {
                repayTrailLog = RepayTrailRecordMapper.INSTANCE.repayTrialRecordToRepayTrailLog(repayTrialRecord);
                repayTrailLogWrapMapper.insert(repayTrailLog);
            }
        }
        if (SqlCommandType.UPDATE.equals(sqlCommandType)) {
            // 更新repay_trial_log
            if (repayTrailLog == null) {
                log.warn("Intercepted repay_trial_record update repay_trial_log SQL ignore by requestSerial {} and channel {}", channelRepayTrialSerial, channel);
            } else {
                RepayTrailRecordMapper.INSTANCE.updateRepayTrailLog(repayTrailLog, repayTrialRecord);
                repayTrailLogWrapMapper.updateByPrimaryKey(repayTrailLog);
            }
        }
    }

    /**
     * 双写借款订单记录
     *
     * @param sql                 被拦截sql
     * @param sqlCommandType      sql类型
     * @param metaParamObject     参数元数据
     * @param dbDoubleWriteConfig 双写配置
     */
    private void writeToLendOrder(String sql, SqlCommandType sqlCommandType, MetaObject metaParamObject, DbDoubleWriteConfig dbDoubleWriteConfig) {
        if (!sql.contains(TableName.LEND_RECORD.getTableName()) || !Indicator.isTrue(dbDoubleWriteConfig.getWriteToLendOrder())) {
            return;
        }
        log.info("Intercepted lend_record SQL: {}", sql);
        LendRecord lendRecord = (LendRecord) metaParamObject.getValue(META_PARAM_ENTITY);
        LendOrderWrapMapper lendOrderWrapMapper = SpringContextHelper.getBean("lendOrderWrapMapper");
        LendOrderExtWrapMapper lendOrderExtWrapMapper = SpringContextHelper.getBean("lendOrderExtWrapMapper");
        final String channel = lendRecord.getChannel();
        final String channelLendSerial = lendRecord.getChannelLendSerial();
        LendOrder lendOrder = lendOrderWrapMapper.queryBySerialAndChannel(channelLendSerial, channel);
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtBySerialAndChannel(channelLendSerial, channel);
        if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            // 新增bus_lend_order
            if (lendOrder == null) {
                lendOrder = LendRecordMapper.INSTANCE.lendRecordToLendOrder(lendRecord);
                lendOrderWrapMapper.insert(lendOrder);
            }
            // 新增bus_lend_order_ext
            if (lendOrderExt == null) {
                lendOrderExt = LendRecordMapper.INSTANCE.lendRecordToLendOrderExt(lendRecord);
                lendOrderExtWrapMapper.insert(lendOrderExt);
            }
        }
        if (SqlCommandType.UPDATE.equals(sqlCommandType)) {
            // 更新bus_lend_order
            if (lendOrder == null) {
                log.warn("Intercepted lend_record update bus_lend_order SQL ignore by requestSerial {} and channel {}", channelLendSerial, channel);
            } else {
                LendRecordMapper.INSTANCE.updateLendOrder(lendOrder, lendRecord);
                lendOrderWrapMapper.updateByPrimaryKey(lendOrder);
            }
            // 更新bus_lend_order_ext
            if (lendOrderExt == null) {
                log.warn("Intercepted lend_record update bus_lend_order_ext SQL ignore by requestSerial {} and channel {}", channelLendSerial, channel);
            } else {
                LendRecordMapper.INSTANCE.updateLendOrderExt(lendOrderExt, lendRecord);
                lendOrderExtWrapMapper.updateByPrimaryKey(lendOrderExt);
            }
        }
    }

    /**
     * 双写借款试算记录
     *
     * @param sql                 被拦截sql
     * @param sqlCommandType      sql类型
     * @param metaParamObject     参数元数据
     * @param dbDoubleWriteConfig 双写配置
     */
    private void writeToLendTrialLog(String sql, SqlCommandType sqlCommandType, MetaObject metaParamObject, DbDoubleWriteConfig dbDoubleWriteConfig) {
        if (!sql.contains(TableName.LEND_TRIAL_RECORD.getTableName()) || !Indicator.isTrue(dbDoubleWriteConfig.getWriteToLendTrialLog())) {
            return;
        }
        log.info("Intercepted lend_trial_record SQL: {}", sql);
        LendTrialRecord lendTrialRecord = (LendTrialRecord) metaParamObject.getValue(META_PARAM_ENTITY);
        LendTrailLogWrapMapper lendTrailLogWrapMapper = SpringContextHelper.getBean("lendTrailLogWrapMapper");
        final String channel = lendTrialRecord.getChannel();
        final String channelLendTrialSerial = lendTrialRecord.getChannelLendTrialSerial();
        LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLatestBySerialAndChannel(channelLendTrialSerial, channel);
        if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            // 新增bus_lend_trail_log
            if (lendTrailLog == null) {
                lendTrailLog = LendTrailRecordMapper.INSTANCE.lendTrialRecordToLendTrailLog(lendTrialRecord);
                lendTrailLogWrapMapper.insert(lendTrailLog);
            }
        }
        if (SqlCommandType.UPDATE.equals(sqlCommandType)) {
            // 更新bus_lend_trail_log
            if (lendTrailLog == null) {
                log.warn("Intercepted lend_trial_record update bus_lend_trail_log SQL ignore by requestSerial {} and channel {}", channelLendTrialSerial, channel);
            } else {
                LendTrailRecordMapper.INSTANCE.updateLendTrailLog(lendTrailLog, lendTrialRecord);
                lendTrailLogWrapMapper.updateByPrimaryKey(lendTrailLog);
            }
        }
    }

    /**
     * 双写授信记录
     *
     * @param sql                 被拦截sql
     * @param sqlCommandType      sql类型
     * @param metaParamObject     参数元数据
     * @param dbDoubleWriteConfig 双写配置
     */
    private void writeToUserApply(String sql, SqlCommandType sqlCommandType, MetaObject metaParamObject, DbDoubleWriteConfig dbDoubleWriteConfig) {
        if (!sql.contains(TableName.CREDIT_APPLY_RECORD.getTableName()) || !Indicator.isTrue(dbDoubleWriteConfig.getWriteToUserApply())) {
            return;
        }
        log.info("Intercepted credit_apply_record SQL: {}", sql);
        CreditApplyRecord creditApplyRecord = (CreditApplyRecord) metaParamObject.getValue(META_PARAM_ENTITY);
        UserApplyLogWrapMapper userApplyLogWrapMapper = SpringContextHelper.getBean("userApplyLogWrapMapper");
        UserApplyWrapMapper userApplyWrapMapper = SpringContextHelper.getBean("userApplyWrapMapper");
        final String channel = creditApplyRecord.getChannel();
        final String requestSerial = creditApplyRecord.getRequestSerial();
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(requestSerial, channel);
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(requestSerial, channel);
        if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            // 新增bus_user_apply_log
            if (userApplyLog == null) {
                userApplyLog = CreditApplyRecordMapper.INSTANCE.creditApplyRecordToUserApplyLog(creditApplyRecord);
                userApplyLogWrapMapper.insert(userApplyLog);
            }
        }
        if (SqlCommandType.UPDATE.equals(sqlCommandType)) {
            final CreditApplyStatus creditStatus = creditApplyRecord.getCreditStatus();
            if (creditStatus.getOrder() <= CreditApplyStatus.SUBMIT_SUCCESS.getOrder()) {
                // 更新bus_user_apply_log
                if (userApplyLog == null) {
                    log.warn("Intercepted credit_apply_record update bus_user_apply_log SQL ignore by requestSerial {} and channel {}", requestSerial, channel);
                } else {
                    CreditApplyRecordMapper.INSTANCE.updateUserApplyLog(userApplyLog, creditApplyRecord);
                    userApplyLogWrapMapper.updateByPrimaryKey(userApplyLog);
                }
                // 新增bus_user_apply
                if (CreditApplyStatus.SUBMIT_SUCCESS.equals(creditStatus)) {
                    if (userApply == null) {
                        userApply = CreditApplyRecordMapper.INSTANCE.creditApplyRecordToUserApply(creditApplyRecord);
                        userApplyWrapMapper.insert(userApply);
                    }
                }
            } else {
                // 更新bus_user_apply
                if (userApply == null) {
                    log.warn("Intercepted credit_apply_record update bus_user_apply SQL ignore by requestSerial {} and channel {}", requestSerial, channel);
                } else {
                    CreditApplyRecordMapper.INSTANCE.updateUserApply(userApply, creditApplyRecord);
                    userApplyWrapMapper.updateByPrimaryKey(userApply);
                }
            }
        }
    }

    /**
     * 用户映射表双写
     *
     * @param sql                 被拦截sql
     * @param sqlCommandType      sql类型
     * @param metaParamObject     参数元数据
     * @param dbDoubleWriteConfig 双写配置
     */
    private void writeToUserInfo(String sql, SqlCommandType sqlCommandType, MetaObject metaParamObject, DbDoubleWriteConfig dbDoubleWriteConfig) {
        if (!sql.contains(TableName.USER_MAPPING.getTableName()) || !Indicator.isTrue(dbDoubleWriteConfig.getWriteToUserInfo())) {
            return;
        }
        log.info("Intercepted user_mapping SQL: {}", sql);
        UserMapping userMapping = (UserMapping) metaParamObject.getValue(META_PARAM_ENTITY);
        UserInfoWrapMapper userInfoWrapMapper = SpringContextHelper.getBean("userInfoWrapMapper");
        final String uid = userMapping.getUid();
        final String channel = userMapping.getChannel();
        UserInfo userInfo = userInfoWrapMapper.queryByUidAndChannel(uid, channel);
        if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            // 新增bus_user_info
            if (userInfo == null) {
                userInfo = UserInfoMapper.INSTANCE.userMappingToUserInfo(userMapping);
                userInfoWrapMapper.insert(userInfo);
            }
        }
        if (SqlCommandType.UPDATE.equals(sqlCommandType)) {
            if (userInfo == null) {
                log.warn("Intercepted user_mapping update bus_user_info SQL ignore by uid {} and channel {}", uid, channel);
            } else {
                if (Indicator.isTrue(userMapping.getClosed())) {
                    // 用户注销
                    userInfoWrapMapper.deleteByUidAndChannel(uid, channel);
                    // 新增bus_user_info_closed
                    UserInfoClosedWrapMapper userInfoClosedWrapMapper = SpringContextHelper.getBean("userInfoClosedWrapMapper");
                    UserInfoClosed userInfoClosed = userInfoClosedWrapMapper.queryByUidAndChannel(uid, channel);
                    if (userInfoClosed == null) {
                        userInfoClosed = UserInfoMapper.INSTANCE.userInfoToUserInfoClosed(userInfo);
                        userInfoClosed.setClosedAt(new Date());
                        userInfoClosedWrapMapper.insert(userInfoClosed);
                    }
                } else {
                    // 更新bus_user_info
                    UserInfoMapper.INSTANCE.updateUserInfo(userInfo, userMapping);
                    userInfoWrapMapper.updateByPrimaryKeySelective(userInfo);
                }
            }
        }
    }

    /**
     * 双写撞库记录
     *
     * @param sql                 被拦截sql
     * @param sqlCommandType      sql类型
     * @param metaParamObject     参数元数据
     * @param dbDoubleWriteConfig 双写配置
     */
    private void writeToAccessLog(String sql, SqlCommandType sqlCommandType, MetaObject metaParamObject, DbDoubleWriteConfig dbDoubleWriteConfig) {
        if (!sql.contains(TableName.ACCESS_RECORD.getTableName()) || !Indicator.isTrue(dbDoubleWriteConfig.getWriteToAccessLog())) {
            return;
        }
        log.info("Intercepted access_record SQL: {}", sql);
        final AccessRecord accessRecord = (AccessRecord) metaParamObject.getValue(META_PARAM_ENTITY);
        AccessLogWrapMapper accessLogWrapMapper = SpringContextHelper.getBean("accessLogWrapMapper");
        final String channel = accessRecord.getChannel();
        final String requestSerial = accessRecord.getRequestSerial();
        AccessLog accessLog = accessLogWrapMapper.getAccessLogBySerial(requestSerial, channel);
        if (SqlCommandType.INSERT.equals(sqlCommandType)) {
            // 新增bus_access_log
            if (accessLog == null) {
                accessLog = AccessRecordMapper.INSTANCE.accessRecordToAccessLog(accessRecord);
                accessLogWrapMapper.insert(accessLog);
            }
        }
        if (SqlCommandType.UPDATE.equals(sqlCommandType)) {
            // 更新bus_access_log
            if (accessLog == null) {
                log.warn("Intercepted access_record update bus_access_log SQL ignore by channel {} and requestSerial {}", channel, requestSerial);
            } else {
                AccessRecordMapper.INSTANCE.updateAccessLog(accessLog, accessRecord);
                accessLogWrapMapper.updateByPrimaryKey(accessLog);
            }
        }
    }

    @Override
    public Object plugin(Object target) {
        if (target instanceof StatementHandler) {
            return Plugin.wrap(target, this);
        }
        return target;
    }

    @Override
    public void setProperties(Properties properties) {
        // 可用于读取配置属性
    }
}