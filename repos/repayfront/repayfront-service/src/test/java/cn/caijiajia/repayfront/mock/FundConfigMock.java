package cn.caijiajia.repayfront.mock;

import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;
import cn.caijiajia.repayfront.configuration.impl.FundConfigGatherImpl;
import org.mockito.Mockito;

import java.util.Optional;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/4/26 10:38
 **/
public class FundConfigMock {
    public static void stab(FundConfigGatherImpl fundConfigGather) {
        Mockito.when(fundConfigGather.weChatPay(Mockito.any(), Mockito.any(),false)).thenAnswer(mock -> {
            PayToolFundConfig payToolFundConfig = PayToolFundConfig.builder()
                    .payType(PayType.WECHAT_PAY.name())
                    .assetBank(mock.getArgument(0))
                    .assetId(mock.getArgument(1))
                    .exposed(true)
                    .supported(true)
                    .build();
            Optional<PayToolFundConfig> payToolFundConfigOpt = Optional.of(payToolFundConfig);
            return payToolFundConfigOpt;
        });

        Mockito.when(fundConfigGather.aliPaySdk(Mockito.any(), Mockito.any(), false)).thenAnswer(mock -> {
            PayToolFundConfig payToolFundConfig = PayToolFundConfig.builder()
                    .payType(PayType.ALIPAY_SDK.name())
                    .assetBank(mock.getArgument(0))
                    .assetId(mock.getArgument(1))
                    .exposed(true)
                    .supported(true)
                    .build();
            Optional<PayToolFundConfig> payToolFundConfigOpt = Optional.of(payToolFundConfig);
            return payToolFundConfigOpt;
        });

        Mockito.when(fundConfigGather.aliPayApi(Mockito.any(), Mockito.any(), false)).thenAnswer(mock -> {
            PayToolFundConfig payToolFundConfig = PayToolFundConfig.builder()
                    .payType(PayType.ALIPAY_API.name())
                    .assetBank(mock.getArgument(0))
                    .assetId(mock.getArgument(1))
                    .exposed(true)
                    .supported(true)
                    .build();
            Optional<PayToolFundConfig> payToolFundConfigOpt = Optional.of(payToolFundConfig);
            return payToolFundConfigOpt;
        });
    }
}
