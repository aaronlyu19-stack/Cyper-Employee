package cn.caijiajia.payment.service.common.cache;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.merchpay.PayChannelMerchIdInfoCacheBo;
import com.alibaba.fastjson.JSON;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019-07-11
 */
@Service
public class MerchPayCacheService {

    private static final String BIZ_CODE_CHECK = "bizCode 不能为空";
    private static final String FACTOR_CHECK = "factor 不能为空";

    private static final String KEY_TOTAL_BIZ_TYPE = "merchpay";
    private static final String KEY_COMMON_BIZ_CODE = "bizcode";
    private static final String KEY_COMMON_ACCOUNT_INFO = "accountinfo";
    private static final String KEY_COMMON_ACCOUNT_INFO_BALANCE = "balance";
    private static final String KEY_COMMON_ACCOUNT_INFO_QUERY_RESULT = "queryresult";
    private static final String KEY_COMMON_PAY_CHANNEL = "paychannel";
    private static final String KEY_COMMON_MERCH_ID = "merchid";
    private static final String KEY_COMMON_COUNT = "count";
    private static final String KEY_COMMON_SUM = "sum";
    private static final String KEY_COMMON_AMT = "amt";
    private static final String KEY_COMMON_MUL_DAY = "mulDay";
    private static final String KEY_SINGLE_STATISTICS = "single";

    @Autowired
    private IRedisCacheService redisCacheService;

    /**
     * bizCode累计值，自然日
     *
     * @param bizCode
     * @param factor
     * @return
     */
    public Optional<Long> getBizCodeCountDay(String bizCode, String factor) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(factor, FACTOR_CHECK);

        return redisCacheService.get(buildKeyBizCodeCountDay(bizCode, factor), Long.class);
    }

    /**
     * bizCode累计值，多个自然日累计值
     *
     * @param bizCode
     * @param factor
     * @return
     */
    public Optional<Long> getBizCodeCountMulDay(String bizCode, String factor) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(factor, FACTOR_CHECK);

        return redisCacheService.get(buildKeyBizCodeCountMulDay(bizCode, factor), Long.class);
    }

    /**
     * bizCode累计金额，自然日
     *
     * @param bizCode
     * @param factor
     * @return
     */
    public Optional<Long> getBizCodeAmtSumDay(String bizCode, String factor) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(factor, FACTOR_CHECK);

        return redisCacheService.get(buildKeyBizCodeAmtSumDay(bizCode, factor), Long.class);
    }

    /**
     * bizCode累计值，自然日
     *
     * @param bizCode
     * @param factor
     * @return
     */
    public long incrementExpireAtBizCodeCountDay(String bizCode, String factor, long value, int timeOutDay) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(factor, FACTOR_CHECK);

        return redisCacheService.incrementExpireAt(buildKeyBizCodeCountDay(bizCode, factor), value, timeOutDay);
    }

    /**
     * bizCode累计值，多个自然日累计值
     *
     * @param bizCode
     * @param factor
     * @return
     */
    public long incrementExpireAtBizCodeCountMulDay(String bizCode, String factor, long value, int timeOutDay) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(factor, FACTOR_CHECK);

        return redisCacheService.incrementExpireAt(buildKeyBizCodeCountMulDay(bizCode, factor), value, timeOutDay);
    }

    /**
     * bizCode累计金额，自然日
     *
     * @param bizCode
     * @param factor
     * @return
     */
    public long incrementExpireAtBizCodeAmtSumDay(String bizCode, String factor, long value, int timeOutDay) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(factor, FACTOR_CHECK);

        return redisCacheService.incrementExpireAt(buildKeyBizCodeAmtSumDay(bizCode, factor), value, timeOutDay);
    }

    /**
     * bizCode累计金额，自然日
     *
     * @param bizCode
     * @param factor
     * @return
     */
    public long incrementExpireAtHour(String bizCode, String factor, long value, int timeOutHour) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(factor, FACTOR_CHECK);

        return redisCacheService.incrementExpireAtHour(buildKeyBizCodeAmtSumDay(bizCode, factor), value, timeOutHour);
    }

    /**
     * 删除固定缓存， key 生成规则：buildKeyBizCodeAmtSumDay()
     *
     * @param bizCode
     * @return
     */
    public void deleteBizCodeAmtSumDay(String bizCode, String factor) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notBlank(factor, FACTOR_CHECK);

        String key = buildKeyBizCodeAmtSumDay(bizCode, factor);
        redisCacheService.delete(key);
    }

    /**
     * merchpay，单个缓存值
     *
     * @param bizCode
     * @return
     */
    public Optional<String> getSingleValue(String bizCode, String factor) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notBlank(factor, FACTOR_CHECK);

        String key = buildKeyBizCodeSingleStatistics(bizCode, factor);
        return redisCacheService.get(key);
    }

    /**
     * merchpay，单个缓存值
     *
     * @param bizCode
     * @return
     */
    public void setSingleIfAbsent(String bizCode, String factor, Object value) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notBlank(factor, FACTOR_CHECK);
        Args.notNull(value, "value");

        String key = buildKeyBizCodeSingleStatistics(bizCode, factor);
        redisCacheService.setIfAbsent(key, value);
    }

    /**
     * merchpay 保存账户信息：余额
     *
     * @param payChannelEnum
     * @param merchId
     * @param value
     */
    public void saveChannelAccountBalance(PayChannelEnum payChannelEnum, String merchId, Long value) {
        Args.notNull(payChannelEnum, "payChannelEnum");
        Args.notBlank(merchId, "merchId");
        Args.notNull(value, "value");

        String key = buildKeyAccountInfoBalance(payChannelEnum, merchId);
        redisCacheService.set(key, value);
    }

    /**
     * merchpay 获取账户信息：余额
     *
     * @param payChannelEnum
     * @param merchId
     */
    public Long getChannelAccountBalance(PayChannelEnum payChannelEnum, String merchId) {
        Args.notNull(payChannelEnum, "payChannelEnum");
        Args.notBlank(merchId, "merchId");

        String key = buildKeyAccountInfoBalance(payChannelEnum, merchId);
        Optional<String> balanceStr = redisCacheService.get(key);

        return balanceStr.isPresent() ? Long.valueOf(balanceStr.get()) : null;
    }

    /**
     * merchpay 保存账户信息：余额
     *
     * @param payChannelEnum
     * @param merchId
     * @param payChannelMerchIdInfoCacheBo
     */
    public void saveChannelAccountInfo(PayChannelEnum payChannelEnum, String merchId, PayChannelMerchIdInfoCacheBo payChannelMerchIdInfoCacheBo) {
        Args.notNull(payChannelEnum, "payChannelEnum");
        Args.notBlank(merchId, "merchId");
        Args.notNull(payChannelMerchIdInfoCacheBo, "payChannelMerchIdInfoCacheBo");

        String key = buildKeyMerchPayChannelMerchInfo(payChannelEnum, merchId);
        redisCacheService.set(key, JSON.toJSONString(payChannelMerchIdInfoCacheBo));
    }

    /**
     * merchpay 获取账户信息：余额
     *
     * @param payChannelEnum
     * @param merchId
     */
    public PayChannelMerchIdInfoCacheBo getChannelAccountInfo(PayChannelEnum payChannelEnum, String merchId) {
        Args.notNull(payChannelEnum, "payChannelEnum");
        Args.notBlank(merchId, "merchId");

        String key = buildKeyMerchPayChannelMerchInfo(payChannelEnum, merchId);
        Optional<PayChannelMerchIdInfoCacheBo> payChannelMerchIdInfoCacheBoOpt = redisCacheService.get(key, PayChannelMerchIdInfoCacheBo.class);

        return payChannelMerchIdInfoCacheBoOpt.isPresent() ? payChannelMerchIdInfoCacheBoOpt.get() : null;
    }

    /**
     * merchpay 保存账户信息：查询状态：SUCCESS or FAILED
     *
     * @param payChannelEnum
     * @param merchId
     * @param value {@link TransResultStatus#SUCCESS} {@link TransResultStatus#FAILED}
     */
    public void saveChannelAccountInfoQueryStatus(PayChannelEnum payChannelEnum, String merchId, TransResultStatus value) {
        Args.notNull(payChannelEnum, "payChannelEnum");
        Args.notBlank(merchId, "merchId");
        Args.notNull(value, "value");

        String key = buildKeyAccountInfoQueryStatus(payChannelEnum, merchId);
        redisCacheService.set(key, value.name());
    }

    /**
     * merchpay 获取账户信息：查询状态：SUCCESS or FAILED
     *
     * @param payChannelEnum
     * @param merchId
     */
    public String getChannelAccountInfoQueryStatus(PayChannelEnum payChannelEnum, String merchId) {
        Args.notNull(payChannelEnum, "payChannelEnum");
        Args.notBlank(merchId, "merchId");

        String key = buildKeyAccountInfoQueryStatus(payChannelEnum, merchId);
        Optional<String> queryStatusStr = redisCacheService.get(key);

        return queryStatusStr.isPresent() ? queryStatusStr.get() : TransResultStatus.FAILED.name();
    }

    /**
     * 删除固定缓存， key 生成规则：buildKeyBizCodeSingleStatistics()
     *
     * @param bizCode
     * @return
     */
    public void deleteBizCodeSingleStatistics(String bizCode, String factor) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notBlank(factor, FACTOR_CHECK);

        String key = buildKeyBizCodeSingleStatistics(bizCode, factor);
        redisCacheService.delete(key);
    }

    public void clearAll() {
        redisCacheService.clearAll(KEY_TOTAL_BIZ_TYPE + ":*");
    }

    /**
     * 笔数统计，自然日
     *
     * @param bizCode
     * @param factor
     * @return
     */
    private String buildKeyBizCodeCountDay(String bizCode, String factor) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_BIZ_CODE + ":" + bizCode + ":" + KEY_COMMON_COUNT + ":" + factor;
    }

    /**
     * 笔数统计，多个自然日
     *
     * @param bizCode
     * @param factor
     * @return
     */
    private String buildKeyBizCodeCountMulDay(String bizCode, String factor) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_BIZ_CODE + ":" + bizCode + ":" + KEY_COMMON_COUNT + ":" + KEY_COMMON_MUL_DAY + ":" + factor;
    }

    /**
     * 金额统计，自然日
     *
     * @param bizCode
     * @param factor
     * @return
     */
    private String buildKeyBizCodeAmtSumDay(String bizCode, String factor) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_BIZ_CODE + ":" + bizCode + ":" + KEY_COMMON_AMT + ":" + KEY_COMMON_SUM + ":" + factor;
    }

    /**
     * 单值
     *
     * @param bizCode
     * @param factor
     * @return
     */
    private String buildKeyBizCodeSingleStatistics(String bizCode, String factor) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_BIZ_CODE + ":" + bizCode + ":" + KEY_SINGLE_STATISTICS + ":" + factor;
    }

    /**
     * 代付账户信息
     * value：balance
     * 
     * @param payChannelEnum
     * @param merchId
     * @return
     */
    private String buildKeyAccountInfoBalance(PayChannelEnum payChannelEnum, String merchId) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_ACCOUNT_INFO + ":" + KEY_COMMON_ACCOUNT_INFO_BALANCE + ":" + KEY_COMMON_PAY_CHANNEL + ":" + payChannelEnum.name() + ":" + KEY_COMMON_MERCH_ID + ":" + merchId;
    }

    /**
     * 代付支付渠道商户信息
     * value：balance
     *
     * @param payChannelEnum
     * @param merchId
     * @return
     */
    private String buildKeyMerchPayChannelMerchInfo(PayChannelEnum payChannelEnum, String merchId) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_ACCOUNT_INFO + ":" + KEY_COMMON_PAY_CHANNEL + ":" + payChannelEnum.name() + ":" + KEY_COMMON_MERCH_ID + ":" + merchId;
    }

    /**
     * 代付账户信息查询结果
     * value：balance
     *
     * @param payChannelEnum
     * @param merchId
     * @return
     */
    private String buildKeyAccountInfoQueryStatus(PayChannelEnum payChannelEnum, String merchId) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_ACCOUNT_INFO + ":" + KEY_COMMON_ACCOUNT_INFO_QUERY_RESULT + ":" + KEY_COMMON_PAY_CHANNEL + ":" + payChannelEnum.name() + ":" + KEY_COMMON_MERCH_ID + ":" + merchId;
    }

}
