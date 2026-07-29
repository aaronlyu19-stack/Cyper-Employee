package cn.caijiajia.payment.service.common.factory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.validation.constraints.NotNull;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.service.common.card.IBindCardService;
import cn.caijiajia.payment.service.common.card.impl.OneClickBindCardServiceImpl;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.util.BizCodeEnum;
import com.google.common.base.Enums;
import com.google.common.collect.ImmutableMap;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.math.NumberUtils;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 绑卡业务工厂类
 * 用于生成绑卡类型对应的service、绑卡业务需要的关键数据（商户号、绑卡验证渠道）
 * <p>
 * 新增绑卡类型时的扩展实现方法：
 * 1.引入新的绑卡业务时，需要增加相应的IBindCardService实现类
 * 2.引入新的支付渠道时，需要增加相应的支付渠道与支付网关配置的渠道关系映射
 *
 * @version 1.0.0
 * @date 2021/11/4
 */
@Component
public class BindCardServiceFactory implements InitializingBean {

    @Autowired
    private OneClickBindCardServiceImpl oneClickBindCardService;

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private PaymentConfigs configs;

    @NotNull
    private ImmutableMap<SignCardTypeEnum, IBindCardService> supportBindCardServiceMap;
    private List<PayChannelEnum> supportPayChannelList;

    private static final String UNDERSCORE_SEPARATOR = "_";


    @Override
    public void afterPropertiesSet() throws Exception {
        supportBindCardServiceMap = new ImmutableMap.Builder<SignCardTypeEnum, IBindCardService>()
                .put(SignCardTypeEnum.ONE_CLICK_BIND, oneClickBindCardService)
                .build();
        supportPayChannelList = Lists.newArrayList();
        supportPayChannelList.add(PayChannelEnum.BAIDUFULLCARDPAY);
    }

    /**
     * 检查当前支付渠道是否可用
     *
     * @param channelEnum 支付渠道
     */
    public void checkSupportPayChannel(PayChannelEnum channelEnum) {
        if (!supportPayChannelList.contains(channelEnum)) {
            throw new CjjServerException(NumberUtils.toInt(BizResponseCodeEnum.THIRD_PARTY_CHANNEL_NOT_FOUND.getCode()),
                    BizResponseCodeEnum.THIRD_PARTY_CHANNEL_NOT_FOUND.getMessage());
        }
    }

    /**
     * 检查有没有可支持的绑卡类型
     *
     * @param bindTypeList
     */
    public void checkSupportBindType(List<SignCardTypeEnum> bindTypeList) {
        List<SignCardTypeEnum> supportBindTypeList =
                Optional.ofNullable(bindTypeList).orElse(Lists.newArrayList()).stream()
                        .filter(bindType -> supportBindCardServiceMap != null && supportBindCardServiceMap.containsKey(bindType))
                        .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(supportBindTypeList)) {
            throw new CjjServerException(NumberUtils.toInt(BizResponseCodeEnum.BIND_CARD_TYPE_ALL_NOT_SUPPORT.getCode()),
                    BizResponseCodeEnum.BIND_CARD_TYPE_ALL_NOT_SUPPORT.getMessage());
        }
    }

    /**
     * 获取绑卡类型对应的service类
     *
     * @param bindType 绑卡类型
     * @return IBindCardService 绑卡类型对应的service
     */
    public IBindCardService getBindCardService(SignCardTypeEnum bindType) {
        return supportBindCardServiceMap.get(bindType);
    }

    /**
     * 获取支付网关配置需要的三方渠道
     *
     * @param payChannel 支付渠道
     * @param flag       渠道标识 1 用于协议支付 0 用于代扣
     * @return 三方渠道
     */
    public ThirdPartyChannel getThirdPartyChannel(PayChannelEnum payChannel, Integer flag) {
        Map<String, String> flagChannelMap = configs.getFlagChannelMap();

        String realChannelStr = flagChannelMap.get(String.join(UNDERSCORE_SEPARATOR, payChannel.name(),
                flag.toString()));
        return Enums.getIfPresent(ThirdPartyChannel.class, realChannelStr).toJavaUtil().orElseThrow(() -> new CjjServerException(NumberUtils.toInt(BizResponseCodeEnum.THIRD_PARTY_CHANNEL_NOT_FOUND.getCode()), BizResponseCodeEnum.THIRD_PARTY_CHANNEL_NOT_FOUND.getMessage()));
    }

    /**
     * 获取签约验卡渠道
     *
     * @param payChannel 支付渠道
     * @param flag       渠道标识 0 一级验卡渠道 1 二级验卡渠道
     * @return 三方渠道
     */
    public ValidationChannel getValidationChannel(PayChannelEnum payChannel, Integer flag) {
        Map<String, String> flagChannelMap = configs.getFlagChannelMap();

        String realChannelStr = flagChannelMap.get(String.join(UNDERSCORE_SEPARATOR, payChannel.name(),
                flag.toString()));
        return Enums.getIfPresent(ValidationChannel.class, realChannelStr).toJavaUtil().orElseThrow(() -> new CjjServerException(NumberUtils.toInt(BizResponseCodeEnum.VALIDATION_CHANNEL_NOT_FOUND.getCode()), BizResponseCodeEnum.VALIDATION_CHANNEL_NOT_FOUND.getMessage()));
    }

    /**
     * 获取商户号
     *
     * @param payChannel
     * @return
     */
    public String getMerchId(BizCodeEnum bizCode, PayChannelEnum payChannel, BizTypeEnum bizType) {
        return payConfigCommonGather.merchantIdInitialize(bizCode.name(), payChannel, bizType)
                .orElseThrow(() -> new CjjServerException(NumberUtils.toInt(BizResponseCodeEnum.MERCH_ID_NOT_FOUND.getCode()), BizResponseCodeEnum.MERCH_ID_NOT_FOUND.getMessage()));
    }


}
