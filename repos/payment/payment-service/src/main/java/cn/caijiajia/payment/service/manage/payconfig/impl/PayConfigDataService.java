package cn.caijiajia.payment.service.manage.payconfig.impl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.manage.field.FileField;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.bo.manage.s3file.S3FilePath;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.service.manage.payconfig.ILocalPathMockService;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigProxyRepository;
import cn.caijiajia.payment.util.FieldHandler;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.util.Args;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 支付配置公有逻辑
 *
 * @author liMingLiang
 * @date 2019-06-17
 */
@Slf4j
@Service
public class PayConfigDataService {

    private static final String BIZ_CODE_CHECK = "bizCode 不能为空";
    private static final String PAY_CHANNEL_CHECK = "payChannel 不能为空";
    private static final String BIZ_TYPE_CHECK = "bizType 不能为空";
    private static final String MERCHANT_ID_CHECK = "merchantId 不能为空";

    @Autowired
    private IPayConfigProxyRepository payConfigProxyRepository;

    @Autowired
    private PayConfigS3FileService fileService;

    @Autowired(required = false)
    private ILocalPathMockService localPathMockService;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    public List<MulShareInfo> shareMerchantInfos(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);
        Args.notNull(bizType, BIZ_TYPE_CHECK);

        Optional<BizCodeConfig> bizCodeConfig = payConfigProxyRepository.getBizCodeConfig(bizCode, payChannel, bizType);
        if (!bizCodeConfig.isPresent()) {
            return Lists.newArrayList();
        }
        return bizCodeConfig.get().fetchShareMerchInfos().getMulShareInfos();
    }

    public Map<String, PayChannelField> safetyFieldMapByMerchantId(PayChannelEnum payChannel, String merchantId) {
        Args.notBlank(merchantId, MERCHANT_ID_CHECK);
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);

        Map<String, PayChannelField> map = getFieldMapByMerchantId(payChannel, merchantId);
        return requireValuesExistHeavy(map, payChannel, merchantId);
    }

    public Optional<BizCodeConfig> payChannelEnabledByBizCode(String bizCode, BizTypeEnum bizType) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(bizType, BIZ_TYPE_CHECK);
        return payConfigProxyRepository.getBizCodeConfigBlurPayChannel(bizCode, bizType);
    }

    /**
     * 商户号初始化
     * @param bizCode 策略码
     * @param payChannel 支付渠道
     * @param bizType 支付场景
     * @return 商户号
     */
    public Optional<String> merchantIdInitialize(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType) {
        Args.notBlank(bizCode, BIZ_CODE_CHECK);
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);
        Args.notNull(bizType, BIZ_TYPE_CHECK);

        Optional<BizCodeConfig> bizCodeConfig = payConfigProxyRepository.getBizCodeConfig(bizCode, payChannel, bizType);
        return bizCodeConfig.map(BizCodeConfig::getMerchantId);
    }

    public List<Pair<String, FileField>> s3FileList(PayChannelEnum payChannel) {
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);

        List<Pair<String, FileField>> fileFieldList = Lists.newArrayList();
        Set<String> merchantIdSet = Sets.newHashSet();
        PayChannelInfo payChannelInfo = payConfigProxyRepository.safetyGetPayChannelInfo(payChannel);

        Map<String, PayChannelField> customizedArgs = payChannelInfo.getCustomizedArgs();
        List<MerchantIdInfo> merchantIdInfoList = payConfigProxyRepository.getMerchantIdInfoByPayChannel(payChannel);
        merchantIdInfoList.forEach(merchantIdInfo ->
                merchantIdInfo.getFieldMap().forEach((key, value) -> {
                    if (value.getType() == PayChannelFieldType.FILE) {
                        FileField source = (FileField) value;
                        FileField target = (FileField) customizedArgs.get(key);
                        target = JSON.parseObject(JSON.toJSONString(target), FileField.class);
                        FieldHandler.assemble(source, target);
                        fileFieldList.add(Pair.of(merchantIdInfo.getMerchantId(), target));
                        merchantIdSet.add(validator.requireVerified(merchantIdInfo.getMerchantId()));
                    }
                }));

        payChannelInfo.getCommonArgs().values().forEach(field -> {
            if (field.getType() == PayChannelFieldType.FILE) {
                merchantIdSet.forEach(merchantId -> fileFieldList.add(Pair.of(merchantId, (FileField) field)));
            }
        });
        fileFieldList.forEach(item -> mockLocalPathReplace(payChannel, item.getRight()));
        return fileFieldList;
    }

    /**
     * 对属性参数进行校验，具有较重的资源消耗行为
     * 注：若文件不存在则会重新拉取文件
     */
    private Map<String, PayChannelField> requireValuesExistHeavy(Map<String, PayChannelField> map, PayChannelEnum payChannel, String merchantId) {
        for (PayChannelField value : map.values()) {
            validator.validate(value);

            // todo-gzz: error 后续去掉
            if (PayChannelEnum.BAIDUFULLCARDPAY.equals(payChannel)) {
                if (configSmartFunctions.isSwitchOn(FunSwitchCode.BAI_DU_LOG_BAIDUFULLCARDPAY)) {
                    log.info("PayConfigDataService requireValuesExistHeavy map={} value={} merchantId={}", JSONObject.toJSONString(map), JSONObject.toJSONString(value), merchantId);
                }
            }

            if (!PayChannelEnum.BAIDUFULLCARDPAY.equals(payChannel)) {
                if (configSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_ID_INFO_NO_CHECK, payChannel.name())) {
                    value.checkValues();
                }
            }

            if (value.getType() == PayChannelFieldType.FILE) {
                FileField field = (FileField) value;
                mockLocalPathReplace(payChannel, field);
                if (field.getModule().getDownload()) {
                    S3FilePath s3FilePath = S3FilePath.build(field, merchantId);
                    // todo-gzz: 同时更新kms证书
                    if (!StringUtils.isBlank(s3FilePath.getFileName())
                            && s3FilePath.getFileName().startsWith(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)) {
                        fileService.downloadFileFromKms(s3FilePath);
                    } else {
                        fileService.downloadFile(s3FilePath);
                    }
                }
            }
        }
        return map;
    }

    /**
     * 本地调试时使用的目录较Docker容器特殊，故需要替换为其他路径
     */
    private void mockLocalPathReplace(PayChannelEnum payChannel, FileField field) {
        if (localPathMockService == null) {
            return;
        }
        localPathMockService.replaceLocalPath(payChannel, field);
    }

    /**
     * 配置能获取到就返回，不校验有效性
     */
    private Map<String, PayChannelField> getFieldMapByMerchantId(PayChannelEnum payChannel, String merchantId) {
        Args.notBlank(merchantId, MERCHANT_ID_CHECK);
        Args.notNull(payChannel, PAY_CHANNEL_CHECK);

        PayChannelInfo payChannelInfo = payConfigProxyRepository.safetyGetPayChannelInfo(payChannel);
        MerchantIdInfo merchantIdInfo = payConfigProxyRepository.safetyGetMerchantIdInfo(payChannel, merchantId);

        Map<String, PayChannelField> customizedArgs = payChannelInfo.getCustomizedArgs();

        Map<String, PayChannelField> merchantIdArgs;
        Map<String, PayChannelField> merchantIdArgsEncrypt = null;
        if (configSmartFunctions.isSwitchOn(FunSwitchCode.USE_KMS_CERT_SWITCH, merchantId)) {
            // todo-gzz: 使用加密配置字段
            merchantIdArgsEncrypt = merchantIdInfo.getFieldMapEncrypt();
            log.info("PayConfigDataService getFieldMapByMerchantId use merchantIdArgsEncrypt payChannel={}, merchantId={}", payChannel.name(), merchantId);
        }
        merchantIdArgs = merchantIdInfo.getFieldMap();

        if (configSmartFunctions.isSwitchOn(FunSwitchCode.KMS_USE_OLD_CERT_SWITCH, merchantId)) {
            // 使用非加密配置信息,通过此方法如果修改配置信息后加密配置有问题可以回切到未加密的配置信息
            log.info("PayConfigDataService getFieldMapByMerchantId use not encrypt merchantIdArgs payChannel={}, merchantId={}", payChannel.name(), merchantId);

            merchantIdArgsEncrypt = null;
        }

        // todo-gzz: 配置信息拿加密字段，则新老配置比对，若值不一样打印日志，并以新配置为准
        try {
            if (!MapUtils.isEmpty(merchantIdArgsEncrypt)) {
                merchantIdArgsEncrypt.forEach((key, value) -> {
                    if (!PayChannelFieldType.FILE.name().equals(value.getType().name())) {
                        PayChannelField payChannelField = merchantIdInfo.getFieldMap().get(key);
                        if (!StringUtils.equals(value.getValue(), payChannelField.getValue())) {
                            log.warn("Kms encrypt merchIdInfo diff channel={}, merchId={}, name={}", payChannel.name(), merchantId, value.getName());
                            value.setValue(payChannelField.getValue());
                        }
                    }
                });
                merchantIdArgs = merchantIdArgsEncrypt;
            }
        } catch (Exception e) {
            log.error("Kms encrypt merchIdInfo diff error channel={}, merchId={} ", payChannel.name(), merchantId, e);
        }

        FieldHandler.assemble(merchantIdArgs, customizedArgs);
        customizedArgs.putAll(payChannelInfo.getCommonArgs());

        if (configSmartFunctions.isSwitchOn(FunSwitchCode.KMS_USE_OLD_CERT_SWITCH, merchantId)) {
            // 使用非加密配置信息,通过此方法如果修改配置信息后加密配置有问题可以回切到未加密的配置信息
            // todo-gzz: error 后续会把customizedArgs字段去掉不打印
            log.info("PayConfigDataService getFieldMapByMerchantId use not encrypt merchantIdArgs return payChannel={}, merchantId={}, customizedArgs={}", payChannel.name(), merchantId, JSONObject.toJSONString(customizedArgs));

            return customizedArgs;
        }

        // todo-gzz: 使用加密证书文件
        customizedArgs.forEach((key, value) -> {
            if (PayChannelFieldType.FILE.name().equals(value.getType().name())) {
                if (configSmartFunctions.isSwitchOn(FunSwitchCode.USE_KMS_CERT_SWITCH, merchantId)) {
                    String fileName = value.getValue();
                    if (!StringUtils.isBlank(fileName)
                            && !fileName.startsWith(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)) {
                        String encryptFileName = StringUtils.join(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX, fileName);
                        value.setValue(encryptFileName);
                        log.info("Cert encrypt use merchId={}, value={}", merchantId, JSONObject.toJSONString(value));
                    }
                }
            }
        });
        return customizedArgs;
    }

}
