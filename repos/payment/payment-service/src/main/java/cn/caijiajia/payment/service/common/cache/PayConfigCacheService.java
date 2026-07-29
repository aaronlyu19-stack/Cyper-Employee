package cn.caijiajia.payment.service.common.cache;

import java.util.List;
import java.util.Optional;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.util.FieldConverter;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * @author liMingLiang
 * @date 2019-07-11
 */
@Repository
public class PayConfigCacheService {

    private static final String BIZ_CODE_CHECK = "bizCode 不能为空";
    private static final String PAY_CHANNEL_CHECK = "payChannel 不能为空";
    private static final String BIZ_TYPE_CHECK = "bizType 不能为空";
    private static final String MERCHANT_ID_CHECK = "merchantId 不能为空";

    private static final String KEY_BIZ_CODE = "bc";
    private static final String KEY_MERCHANT_ID = "mi";
    private static final String KEY_BIZ_TYPE = "bt";
    private static final String KEY_PAY_CHANNEL = "pc";
    private static final String KEY_COLLABORATIVE_ENTITY = "ce";

    private static final String KEY_TOTAL_BIZ_TYPE = "pay_config";
    private static final String KEY_COMMON_BIZ_CODE = "biz_code";
    private static final String KEY_COMMON_BIZ_CODE_BLUR_PAY_CHANNEL = "biz_code_bpc";
    private static final String KEY_COMMON_MERCHANT_ID = "merch_Id";
    private static final String KEY_COMMON_PAY_CHANNEL = "pay_channel";
    private static final String KEY_COMMON_PAY_CHANNEL_BY_BIZ_CODE = "pay_channel_strlist";

    @Autowired
    private IRedisCacheService redisCacheService;

    @Autowired
    private FieldConverter fieldConverter;

    @Autowired
    private PayPropertyValidator validator;

    public void saveBizCodeConfigEnabled(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType, BizCodeConfig bizCodeConfig) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);
        Args.notNull(bizType, BIZ_TYPE_CHECK);

        redisCacheService.set(buildKeyBizCodeConfig(bizCode, payChannel, bizType), bizCodeConfig);
    }

    public Optional<BizCodeConfig> getBizCodeConfigEnabled(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);
        Args.notNull(bizType, BIZ_TYPE_CHECK);

        return redisCacheService.get(buildKeyBizCodeConfig(bizCode, payChannel, bizType), BizCodeConfig.class);
    }

    public void saveMerchantIdInfoEnabled(PayChannelEnum payChannel, String merchantId, MerchantIdInfo merchantIdInfo) {
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);
        Args.notNull(merchantId, MERCHANT_ID_CHECK);

        redisCacheService.set(buildKeyMerchantIdInfo(payChannel, merchantId), merchantIdInfo);

    }

    public Optional<MerchantIdInfo> getMerchantIdInfoEnabled(PayChannelEnum payChannel, String merchantId) {
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);
        Args.notNull(merchantId, MERCHANT_ID_CHECK);

        Optional<String> optional = redisCacheService.get(buildKeyMerchantIdInfo(payChannel, merchantId));
        if (!optional.isPresent()) {
            return Optional.empty();
        }
        String str = optional.get();
        MerchantIdInfo merchantIdInfo = JSON.parseObject(str, MerchantIdInfo.class);
        JSONObject jsonObject = JSON.parseObject(str);
        if (jsonObject != null) {
            String fieldMapStr = jsonObject.getString("fieldMap");
            merchantIdInfo.setFieldMap(fieldConverter.toFieldMap(fieldMapStr));

            String fieldMapStrEncrypt = jsonObject.getString("fieldMapEncrypt");
            if (!StringUtils.isBlank(fieldMapStrEncrypt)) {
                merchantIdInfo.setFieldMapEncrypt(fieldConverter.toFieldMap(fieldMapStrEncrypt));
            }
        }
        return Optional.of(validator.requireVerified(merchantIdInfo));
    }

    public void savePayChannelInfo(PayChannelEnum payChannel, PayChannelInfo payChannelInfo) {
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);

        redisCacheService.set(buildKeyPayChannelInfo(payChannel), payChannelInfo);
    }

    public Optional<PayChannelInfo> getPayChannelInfo(PayChannelEnum payChannel) {
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);

        Optional<String> optional = redisCacheService.get(buildKeyPayChannelInfo(payChannel));
        if (!optional.isPresent()) {
            return Optional.empty();
        }
        String str = optional.get();
        PayChannelInfo payChannelInfo = JSON.parseObject(str, PayChannelInfo.class);
        JSONObject jsonObject = JSON.parseObject(str);
        if (jsonObject != null) {
            String customizedArgs = jsonObject.getString("customizedArgs");
            String commonArgs = jsonObject.getString("commonArgs");
            payChannelInfo.setCustomizedArgs(fieldConverter.toFieldMap(customizedArgs));
            payChannelInfo.setCommonArgs(fieldConverter.toFieldMap(commonArgs));
        }
        return Optional.of(validator.requireVerified(payChannelInfo));
    }

    public void savePayChannelListByBizCode(String bizCode, List<String> payChannelList) {
        Args.notNull(bizCode, BIZ_CODE_CHECK);
        Args.notNull(payChannelList, "payChannelList 不能为空");

        redisCacheService.set(buildKeyPayChannelListByBizCode(bizCode), payChannelList);
    }

    public Optional<List<String>> getPayChannelListByBizCode(String bizCode) {
        Args.notNull(bizCode, BIZ_CODE_CHECK);

        Optional<String> optional = redisCacheService.get(buildKeyPayChannelListByBizCode(bizCode));
        if (!optional.isPresent()) {
            return Optional.empty();
        }
        String str = optional.get();
        List<String> payChannelInfo = JSON.parseArray(str, String.class);
        return Optional.ofNullable(payChannelInfo);
    }

    public void saveBizCodeConfigEnabledBlurPayChannel(String bizCode, BizTypeEnum bizType, BizCodeConfig bizCodeConfig) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(bizType, BIZ_TYPE_CHECK);

        redisCacheService.set(buildKeyBizCodeConfigBlurPayChannel(bizCode, bizType), bizCodeConfig);
    }

    public Optional<BizCodeConfig> getBizCodeConfigEnabledBlurPayChannel(String bizCode, BizTypeEnum bizType) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(bizType, BIZ_TYPE_CHECK);

        return redisCacheService.get(buildKeyBizCodeConfigBlurPayChannel(bizCode, bizType), BizCodeConfig.class);
    }

    public void clearAll() {
        redisCacheService.clearAll(KEY_TOTAL_BIZ_TYPE + ":*");
    }

    private String buildKeyBizCodeConfigBlurPayChannel(String bizCode, BizTypeEnum bizType) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_BIZ_CODE_BLUR_PAY_CHANNEL + ":" + KEY_BIZ_CODE + ":" + bizCode + ":" + KEY_BIZ_TYPE + ":" + bizType;
    }

    private String buildKeyPayChannelInfo(PayChannelEnum payChannel) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_PAY_CHANNEL + ":" + KEY_PAY_CHANNEL + ":" + payChannel;
    }

    private String buildKeyMerchantIdInfo(PayChannelEnum payChannel, String merchantId) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_MERCHANT_ID + ":" + KEY_PAY_CHANNEL + ":" + payChannel + ":" + KEY_MERCHANT_ID + ":" + merchantId;
    }

    private String buildKeyBizCodeConfig(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_BIZ_CODE + ":" + KEY_BIZ_CODE + ":" + bizCode + ":" + KEY_PAY_CHANNEL + ":" + payChannel + ":" + KEY_BIZ_TYPE + ":" + bizType;
    }

    private String buildKeyPayChannelListByBizCode(String bizCode) {
        return KEY_TOTAL_BIZ_TYPE + ":" + KEY_COMMON_PAY_CHANNEL_BY_BIZ_CODE + ":" + KEY_BIZ_CODE + ":" + bizCode;
    }
}
