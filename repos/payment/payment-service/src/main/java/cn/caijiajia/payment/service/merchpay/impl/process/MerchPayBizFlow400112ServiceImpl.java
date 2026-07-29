package cn.caijiajia.payment.service.merchpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.client.feign.paygw.IMerchPayPayGwClient;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayQueryAccountBalanceGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayQueryAccountBalanceGwResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.MerchPayConfigV2;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.MerchPayRealChannelStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.BizCodeConfigInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransConfigInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.service.common.IBizCodeService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商户代付流程 - 查询账户余额节点
 * 用于退款流程中查询商户号账户余额，确保余额充足
 *
 * @author yude
 * @date 2025-12-18
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400112)
public class MerchPayBizFlow400112ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IMerchantIdRepository merchantIdRepository;
    @Autowired
    private PaymentConfigs paymentConfigs;
    @Autowired
    private IMerchPayPayGwClient merchPayPayGwClient;


    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();

        // 如果是退款请求，查询账户余额
        TransResultStatus transResultStatus = getAccountBalance(merchPayTransInfo);
        if (TransResultStatus.FAILED.equals(transResultStatus)) {
            return createPausedProcessResult("账户余额获取异常");
        }
        return createSuccessProcessResult();
    }


    /**
     * 获取账户余额
     *
     * @param merchPayTransInfo 退款交易信息
     * @return 查询状态
     */
    private TransResultStatus getAccountBalance(MerchPayTransInfo merchPayTransInfo) {
        try {
            // 1. 校验必要参数
            String userPayChannel = merchPayTransInfo.getUserPayChannel();
            if (StringUtils.isBlank(userPayChannel)) {
                log.warn("正向交易渠道为空，无法查询账户余额");
                return TransResultStatus.FAILED;
            }

            // 2. 转换支付渠道枚举
            PayChannelEnum payChannelEnum;
            try {
                payChannelEnum = PayChannelEnum.valueOf(userPayChannel);
            } catch (IllegalArgumentException e) {
                log.warn("不支持的支付渠道: {}", userPayChannel, e);
                return TransResultStatus.FAILED;
            }

            // 3. 查询商户号信息
            MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(
                payChannelEnum,
                merchPayTransInfo.getUserPayMerchId()
            );

            if (merchantIdInfo == null) {
                log.warn("未找到商户号信息，渠道: {}, 商户号: {}",
                    payChannelEnum, merchPayTransInfo.getUserPayMerchId());
                return TransResultStatus.FAILED;
            }

            // 4. 构建查询请求
            MerchPayQueryAccountBalanceGwRequest merchPayQueryAccountBalanceGwRequest = new MerchPayQueryAccountBalanceGwRequest();
            MerchPayQueryAccountBalanceGwRequest.ThirdChannelForm thirdChannelForm = buildMerchPayQueryAccountBalanceThirdChannelForm(merchantIdInfo);
            merchPayQueryAccountBalanceGwRequest.setThirdChannelForm(thirdChannelForm);

            // 5. 获取配置信息
            MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2()
                    .getPayGwConfig(ThirdPartyChannel.valueOf(merchantIdInfo.getPayChannel().name()),
                            ThirdPartyChannel.valueOf(merchantIdInfo.getPayChannel().name()),
                            MerchPayRealChannelStepEnum.QUERY_ACCOUNT_BALANCE);

            // 如果配置信息为空，则返回成功，余额设置为 0
            if (ObjectUtil.isEmpty(payGwConfig)) {
                log.warn("未找到支付网关配置，渠道: {}, 商户号: {}",
                        payChannelEnum, merchPayTransInfo.getUserPayMerchId());
                merchPayTransInfo.setAccountBalance(0L);
                return TransResultStatus.SUCCESS;
            }

            merchPayQueryAccountBalanceGwRequest.setAppId(payGwConfig.getAppId());
            merchPayQueryAccountBalanceGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

            // 6. 调用查询接口
            MerchPayQueryAccountBalanceGwResponse merchPayQueryAccountBalanceGwResponse = merchPayPayGwClient.queryAccountBalance(merchPayQueryAccountBalanceGwRequest);

            // 7. 处理查询结果
            if (TransResultStatus.SUCCESS.equals(merchPayQueryAccountBalanceGwResponse.getTransResultStatusEnum())
                && merchPayQueryAccountBalanceGwResponse.getAccountBalance() != null) {
                Long accountBalance = merchPayQueryAccountBalanceGwResponse.getAccountBalance();
                log.info("成功获取商户号余额，账户号: {}, 余额: {}", merchantIdInfo.getMerchantId(), accountBalance);
                merchPayTransInfo.setAccountBalance(accountBalance);
                return TransResultStatus.SUCCESS;
            }

            log.warn("查询商户号余额失败，返回状态: {}",
                merchPayQueryAccountBalanceGwResponse.getTransResultStatusEnum());

        } catch (Exception e) {
            log.error("查询商户号余额异常，渠道: {}, 商户号: {}",
                merchPayTransInfo.getUserPayChannel(),
                merchPayTransInfo.getUserPayMerchId(), e);
        }
        return TransResultStatus.FAILED;
    }


    /**
     * 构建查询账户余额请求参数
     *
     * @param merchantIdInfo 商户号信息
     * @return 请求参数
     */
    private MerchPayQueryAccountBalanceGwRequest.ThirdChannelForm buildMerchPayQueryAccountBalanceThirdChannelForm(MerchantIdInfo merchantIdInfo) {
        MerchPayQueryAccountBalanceGwRequest.ThirdChannelForm thirdChannelForm = new MerchPayQueryAccountBalanceGwRequest.ThirdChannelForm();

        MerchPayQueryAccountBalanceGwRequest.MerchInfo mechInfo = new MerchPayQueryAccountBalanceGwRequest.MerchInfo();
        mechInfo.setMerchId(merchantIdInfo.getMerchantId());
        mechInfo.setMerchIdInfoJson(merchantIdInfo.getMerchantConfig());
        mechInfo.setExtend(merchantIdInfo.getExtend());
        thirdChannelForm.setMerchInfo(mechInfo);

        MerchPayQueryAccountBalanceGwRequest.PayPayInfo payPayInfo = new MerchPayQueryAccountBalanceGwRequest.PayPayInfo();
        thirdChannelForm.setPayPayInfo(payPayInfo);
        return thirdChannelForm;
    }

}
