package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.RepairStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.customercenter.CustomerCenterDelegator;
import cn.caijiajia.channelcore.integration.http.feign.jasmine.RateLimiterDelegator;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmAvailableQuotaChangeNotify;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRequest;
import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.pricing.FeeType;
import cn.caijiajia.channelcoreapi.domain.pricing.StagePricingBO;
import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.pricing.PricingService;
import cn.caijiajia.channelcoreapi.util.NumberUtil;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * <pre>
 * 930 批量推送用户定价给度小满
 * 定价系统定价不变,基于渠道定价上限重新计算定价推送
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/17
 */
@Slf4j
@Service
public class DxmUserPricingNotifyServiceImpl extends BaseApiDataFixService implements IApiDataFixService {

    private static final String UID = "uid";
    private static final String CHANNEL = "channel";
    private static final String REGEX = ",";
    private static final String UIDS = "uids";
    private static final String RATE_LIMIT_KEY = "RATE_LIMIT_DXM_QUOTA_NOTIFY";
    private static final Integer RATE_LIMIT_MAX_RETRY = 50;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private PricingService pricingService;
    @Autowired
    private DxmCallBackService dxmCallBackService;
    @Autowired
    private CustomerCenterDelegator customerCenterDelegator;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private RateLimiterDelegator rateLimiterDelegator;

    @Override
    public String fixType() {
        return "DXM_PRICING_CHANGE_NOTIFY";
    }

    /**
     * 根据传参配置修复
     * 该方法解析外部数据中的渠道信息，并根据渠道获取信用配置，然后对每个用户ID执行修复操作
     *
     * @param externalData 包含渠道和用户ID等信息的外部数据字符串
     */
    @Override
    public void fixByJob(String externalData) {
        // 解析外部数据为JSON对象
        JSONObject jsonObject = JSON.parseObject(externalData);
        // 从JSON对象中获取渠道字符串
        String channel = jsonObject.getString(CHANNEL);

        // 根据渠道获取渠道配置信息（可能包括灰度配置）
        final LendConfig lendConfig = channelConfigService.getLendConfig(channel);

        // 生成唯一的批次号
        String batchNo = UuidUtil.uuid();

        // 获取JSON对象中的fixData数组
        String uids = jsonObject.getString(UIDS);
        // 将用户ID字符串分割成列表，并对每个用户ID执行修复操作
        Arrays.asList(uids.split(REGEX)).forEach(uid -> {
            // 执行修复操作，参数包括批次号、用户ID、渠道和信用配置
            this.repair(batchNo, uid, channel, lendConfig);
        });
    }

    /**
     * 根据DP修复数据
     * 该方法通过解析外部数据源，获取渠道配置，并基于这些配置异步处理数据修复请求
     *
     * @param externalData 外部数据源，通常为JSON格式，包含修复所需的信息
     */
    @Override
    public void fixByDp(String externalData) {
        // 解析外部数据源为JSON对象
        JSONObject jsonObject = JSON.parseObject(externalData);
        // 从JSON对象中提取渠道信息
        String channel = jsonObject.getString(CHANNEL);

        // 根据渠道信息获取相应的渠道配置，这里可能涉及到灰度配置的获取
        final LendConfig lendConfig = channelConfigService.getLendConfig(channel);

        // 生成一个唯一的批次号，用于跟踪修复过程
        String batchNo = UuidUtil.uuid();

        // 调用父类的异步修复方法，传递外部数据和一个修复逻辑的Lambda表达式
        super.fixAsync(externalData, () -> super.fixFromOssFile(externalData, dataLineMap -> {
            int count = 0;
            while (count++ <= RATE_LIMIT_MAX_RETRY) {
                // 限流
                if (rateLimiterDelegator.tryAcquireRateLimiter(RATE_LIMIT_KEY)) {
                    count = RATE_LIMIT_MAX_RETRY + 1;
                    // 从数据行映射中获取用户ID
                    final String uid = dataLineMap.get(UID);
                    // 调用修复方法，传递批次号、用户ID、渠道信息和信用配置
                    this.repair(batchNo, uid, channel, lendConfig);
                } else {
                    log.warn(Thread.currentThread().getName() + " 未获取到锁，等待3秒后重试...");
                    try {
                        TimeUnit.SECONDS.sleep(3);
                    } catch (InterruptedException e) {
                        log.warn("等待异常:", e);
                    }
                }
            }
        }));
    }

    /**
     * 修复数据并保存修复记录
     *
     * @param batchNo    批次号
     * @param uid        用户ID
     * @param channel    渠道
     * @param lendConfig 资产车间配置
     */
    public void repair(String batchNo, String uid, String channel, LendConfig lendConfig) {
        final String channelPricingUpper = lendConfig.getChannelPricingUpper();
        if (StringUtils.isBlank(channelPricingUpper)) {
            super.saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.IGNORE.name(), "渠道定价上限为空，忽略推送", fixType());
            return;
        }

        UserApply userApply = userApplyWrapMapper.getUserApply(uid, channel);
        if (userApply == null || StringUtils.isBlank(userApply.getCuid())) {
            super.saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.IGNORE.name(), "用户进件申请信息为空，忽略推送", fixType());
            return;
        }

        final CustomerMainDto customerMainDto = customerCenterDelegator.queryMainInfo(uid);
        if (customerMainDto == null || StringUtils.isBlank(customerMainDto.getCertificateNo())) {
            super.saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.IGNORE.name(), "客户证件号为空，忽略推送", fixType());
            return;
        }

        final UserPricingBO userPricingInfo = pricingService.getUserPricingInfo(uid, channel);
        if (userPricingInfo == null || CollectionUtils.isEmpty(userPricingInfo.getStagePricingBOList())) {
            super.saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.IGNORE.name(), "用户真实定价为空，忽略推送", fixType());
            return;
        }

        final BigDecimal annualFeeRate = userPricingInfo.getStagePricingBOList().stream()
                .filter(stagePricingBO -> FeeType.ANNUAL_FEE_RATE.getCode().equals(stagePricingBO.getFeeType()))
                .map(StagePricingBO::getFeeValue)
                .max(BigDecimal::compareTo)
                .map(it -> NumberUtil.multiply(it, new BigDecimal(100), 6))
                .orElse(BigDecimal.ZERO);
        if (annualFeeRate.compareTo(new BigDecimal(channelPricingUpper)) <= 0) {
            super.saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.IGNORE.name(), "用户真实定价小于等于渠道定价上限，忽略推送", fixType());
            return;
        }
        log.info("用户定价大于渠道定价上限, 推送新定价给渠道, 用户:{} 渠道: {} 年化利率: {} 渠道定价上限: {}", uid, channel, annualFeeRate, channelPricingUpper);
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        try {
            dxmCallBackService.notifyNoConvert(DxmRequest.builder()
                    .data(DxmRequest.RequestData.builder()
                            .reqSn(UuidUtil.uuid())
                            .timestamp(String.valueOf(System.currentTimeMillis()))
                            .bizMsg(DxmAvailableQuotaChangeNotify.builder()
                                    .prcid(customerMainDto.getCertificateNo())
                                    .customerId(Long.valueOf(userApply.getCuid()))
                                    .transactionId(userApply.getSerial())
                                    .scenarioTypeOrg("1")
                                    .occurTimeOrg(DateUtil.convert2Str(new Date(), DateUtil.STANDARD_DATE_TIME_FORMAT))
                                    .build())
                            .build())
                    .bizType("institutionReoffer")
                    .build(), "availableQuotaChangeNotify", availableQuotaChangeNotify, egressAlias);
            super.saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.SUCCESS.name(), RepairStatusEnum.SUCCESS.getDesc(), fixType());
        } catch (Exception e) {
            log.warn("推送渠道定价失败, 推送渠道定价给渠道失败, 用户:{} 渠道: {} 失败原因: {}", uid, channel, e);
            super.saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.FAIL.name(), StringUtils.defaultIfBlank(e.getMessage(), RepairStatusEnum.FAIL.getDesc()), fixType());
        }
    }

}
