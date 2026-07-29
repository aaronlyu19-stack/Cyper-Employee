package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.bo.UserPaySignContractInfoBo;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.service.common.SpringContextWrapper;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.common.channel.ThirdPartyChannelService;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigProxyRepository;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.util.CollectionUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 渠道筛选规则集
 * 1.是否有可用渠道检查
 * 2.渠道列表刷新-渠道个性化规则
 * 3.渠道列表刷新-支持分账
 *
 * @date 2021-09-01 10:39
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400112)
public class UserPayBizFlow400112ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private SpringContextWrapper springContextWrapper;

    @Autowired
    private IPayConfigCommonGather payConfigGather;

    @Autowired
    private PaymentPayConfigFunctions payConfigFunctions;

    @Autowired
    private IPayConfigProxyRepository payConfigProxyRepository;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {
        PayRouterResultBo payRouterResult = userPayApplyContext.getPayRouterResultFullParam();
        // 1.是否有可用渠道检查
        if (Objects.isNull(payRouterResult)
                || CollectionUtils.isEmpty(payRouterResult.getAvailableChannelList())) {
            log.warn("process={}, biz error channelList.size <= 0", BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400112);
            return createSuccessProcessResult();
        }

        List<ThirdPartyChannel> availableChannelList = payRouterResult.getAvailableChannelList();
        UserPayForm userPayForm = userPayApplyContext.getUserPayForm();

        // 1.过滤出 bizCode 支持的渠道
        availableChannelList = calcBizCodeSupportChannelRule(userPayForm.getBizCode(), availableChannelList);
        payRouterResult.setAvailableChannelList(availableChannelList);
        if (CollectionUtils.isEmpty(availableChannelList)) {
            // 无可用渠道
            log.info("UserPay channel router channel list is empty step:bizCode rule, bizSerial={}", userPayForm.getBizSerial());
            return createSuccessProcessResult();
        }

        // 2.渠道列表刷新-渠道个性化规则
        BankCardInfoBo bankCardInfo = userPayApplyContext.getBankCardInfo();
        userPayForm.setBankCardInfoBoFullParam(bankCardInfo);
        availableChannelList = calcThirdPartyChannelRule(userPayForm, availableChannelList);
        payRouterResult.setAvailableChannelList(availableChannelList);
        if (CollectionUtils.isEmpty(availableChannelList)) {
            // 无可用渠道
            log.info("UserPay channel router channel list is empty step:channel rule, bizSerial={}", userPayForm.getBizSerial());
            return createSuccessProcessResult();
        }

        // 3.渠道列表刷新-支持分账
        if (!CollectionUtil.isEmpty(userPayForm.getMulShareInfos())) {
            // 分账
            availableChannelList = calcShareThirdPartyChannelsV2(userPayForm, availableChannelList);
            payRouterResult.setAvailableChannelList(availableChannelList);
            if (CollectionUtils.isEmpty(availableChannelList)) {
                // 无可用渠道
                log.info("UserPay channel router channel list is empty step:share amount, bizSerial={}", userPayForm.getBizSerial());
                return createSuccessProcessResult();
            }
        }

        return createSuccessProcessResult();
    }

    /**
     * 根据bizcode看是否支持该渠道
     */
    private List<ThirdPartyChannel> calcBizCodeSupportChannelRule(String bizCode, List<ThirdPartyChannel> channelList) {
        if (CollectionUtils.isEmpty(channelList)) {
            return Lists.newArrayList();
        }

        List<ThirdPartyChannel> supportChannelList = Lists.newArrayList();
        List<String> bizCodeChannelList = payConfigProxyRepository.supportChannelList(bizCode);
        for (ThirdPartyChannel channel : channelList) {
            if (bizCodeChannelList.contains(channel.name())) {
                supportChannelList.add(channel);
            }
        }
        return supportChannelList;
    }

    /**
     * 渠道列表刷新-渠道个性化规则
     *
     * @param userPayForm
     * @param channelList
     * @return
     */
    private List<ThirdPartyChannel> calcThirdPartyChannelRule(UserPayForm userPayForm, List<ThirdPartyChannel> channelList) {

        List<ThirdPartyChannel> supportChannelList = Lists.newArrayList();
        // 小贷订单不一定传输支付协议信息，不为空时进行查询
        if (mulEntityDataShardingTableService.useXdDataTable(userPayForm.getEntityTypeEnum()) && CollectionUtils.isNotEmpty(userPayForm.getUserPaySignContractInfoBos())) {
            // 小贷
            return useSharePayChannel(userPayForm.getUserPaySignContractInfoBos(), channelList);
        }

        for (ThirdPartyChannel channel : channelList) {
            ThirdPartyChannelService channelService = queryService(channel);
            if (channelService.isSupportV2(userPayForm)) {
                supportChannelList.add(channel);
            }
        }

        return supportChannelList;
    }

    /**
     * 使用入参共享过来的协议支付渠道
     *
     * @param userPaySignContractInfoBos 共享协议号信息
     * @param channelList                支持的渠道列表
     * @return 可用渠道列表
     */
    private List<ThirdPartyChannel> useSharePayChannel(List<UserPaySignContractInfoBo> userPaySignContractInfoBos, List<ThirdPartyChannel> channelList) {
        List<ThirdPartyChannel> supportChannelList = Lists.newArrayList();
        if (CollectionUtil.isEmpty(userPaySignContractInfoBos)) {
            return supportChannelList;
        }

        Map<ThirdPartyChannel, UserPaySignContractInfoBo> payChannelSignContractMap = userPaySignContractInfoBos.stream()
                .filter(userPaySignContractInfoBo
                        -> userPaySignContractInfoBo.getThirdPartyChannel() != null && StringUtils.isNotBlank(userPaySignContractInfoBo.getContractNo()))
                .collect(Collectors.toMap(UserPaySignContractInfoBo::getThirdPartyChannel, Function.identity()));
        for (ThirdPartyChannel channel : channelList) {
            ThirdPartyChannel channelCode = channel.getChannelCode();
            if (payChannelSignContractMap.containsKey(channelCode)) {
                if (!supportChannelList.contains(channel)) {
                    supportChannelList.add(channel);
                }
            }
        }
        return supportChannelList;
    }

    /**
     * 渠道列表刷新-支持分账
     *
     * @param form
     * @param channelList
     * @return
     */
    private List<ThirdPartyChannel> calcShareThirdPartyChannelsV2(UserPayForm form, List<ThirdPartyChannel> channelList) {
        List<ThirdPartyChannel> ledgerChannels = Lists.newArrayList();
        for (ThirdPartyChannel channel : channelList) {
            Optional<Pair<PayChannelEnum, BizTypeEnum>> pairOptional = payConfigFunctions.parseChannelForUserPay(channel);
            if (!pairOptional.isPresent()) {
                continue;
            }
            Pair<PayChannelEnum, BizTypeEnum> pair = pairOptional.get();
            List<MulShareInfo> mulShareInfos = payConfigGather.shareMerchantInfos(
                    form.getBizCode(), pair.getLeft(), pair.getRight());
            if (CollectionUtils.isNotEmpty(mulShareInfos)) {
                ledgerChannels.add(channel);
            }
        }
        return ledgerChannels;
    }

    private ThirdPartyChannelService queryService(ThirdPartyChannel channel) {
        return springContextWrapper.getBean4NameClass(channel.getImplName(), ThirdPartyChannelService.class);
    }
}
