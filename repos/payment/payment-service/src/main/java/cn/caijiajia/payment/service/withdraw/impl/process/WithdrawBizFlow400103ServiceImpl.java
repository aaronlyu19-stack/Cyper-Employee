package cn.caijiajia.payment.service.withdraw.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialInput;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialOutput;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawTransInfo;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.common.channel.IChannelService;
import cn.caijiajia.payment.service.common.factory.ChannelServiceFactory;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.withdraw.AbstractWithdrawBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 参数填充
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_WITHDRAW_PROCESS_NODE_400103)
public class WithdrawBizFlow400103ServiceImpl extends AbstractWithdrawBizFlowService {

    @Autowired
    private ChannelServiceFactory channelServiceFactory;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Override
    protected ProcessResult process(WithdrawApplyContext withdrawApplyContext) {
        WithdrawChannelInfo withdrawChannelInfo = withdrawApplyContext.getWithdrawChannelInfo();
        WithdrawTransInfo withdrawTransInfo = withdrawApplyContext.getWithdrawTransInfo();

        // 交易流水号
        withdrawTransInfo.setThirdPartyMerchSerialFullParam(getMerchSerial(withdrawChannelInfo));

        // 商户号信息
        withdrawChannelInfo.setMerchantIdInfoFullParam(getMerchantIdInfo(withdrawChannelInfo));

        return createSuccessProcessResult();
    }

    private String getMerchSerial(WithdrawChannelInfo withdrawChannelInfo) {
        ThirdPartyChannel thirdPartyChannel = withdrawChannelInfo.getThirdPartyChannel();
        String merchId = withdrawChannelInfo.getMerchId();
        IChannelService channelService = channelServiceFactory.getThirdPartyChannelOrDefault(thirdPartyChannel);
        GetMerchSerialInput getMerchSerialInput = GetMerchSerialInput.builder()
                .thirdPartyChannel(thirdPartyChannel)
                .realChannel(thirdPartyChannel)
                .merchId(merchId)
                .build();
        GetMerchSerialOutput getMerchSerialOutput = channelService.getMerchSerial(getMerchSerialInput);
        String merchSerial = getMerchSerialOutput.getMerchSerial();

        return merchSerial;
    }

    /**
     * 商户号配置信息
     * @param withdrawChannelInfo
     * @return
     */
    private MerchantIdInfo getMerchantIdInfo(WithdrawChannelInfo withdrawChannelInfo) {
        ThirdPartyChannel thirdPartyChannel = withdrawChannelInfo.getThirdPartyChannel();
        String merchId = withdrawChannelInfo.getMerchId();

        PayChannelEnum payChannelEnum = PayChannelEnum.valueOf(thirdPartyChannel.getChannelCode().name());
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, merchId);

        return merchantIdInfo;
    }

}
