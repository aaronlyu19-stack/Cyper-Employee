package cn.caijiajia.payment.service.channel.allinpayrule;

import cn.caijiajia.payment.common.configuration.entity.AllinPayRepayLimit;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.enums.ReconResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayTransService;
import cn.caijiajia.payment.util.DateUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author limingliang
 */
@Component
public class AllInContractPaySinglePayLimitRule implements PayLimitRule {

    @Autowired
    private Configs configs;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    AllinPayTransService allinPayTransService;

    public static final String MERCHANT_ID = "merchantId";

    @Override
    public boolean checkPayRuleV2(UserPayForm payForm) {
        AllinPayRepayLimit allinPayRepayLimit = configs.getAllinPayRepayLimit();
        Integer daySuccessCountLimit = allinPayRepayLimit.getDaySuccessCountLimit();
        String merchantId = allinPayTransService.merchantIdInitialize(
                payForm.getBizCode(), BizTypeEnum.WITHHOLD);
        if (daySuccessCountLimit != null) {
            TransLogExample example = new TransLogExample();
            example.createCriteria()
                    .andUidEqualTo(payForm.getUid())
                    .andMerchIdEqualTo(merchantId)
                    .andCardNoEqualTo(payForm.getCardNo())
                    .andMerchDateEqualTo(DateUtil.getNow())
                    .andResultEqualTo(ReconResultStatus.SUCCESS.toString())
                    .andThirdPartyChannelEqualTo(ThirdPartyChannel.ALLINPAY.toString());
            Integer successTransCount = transLogMapper.countByExample(example);
            return successTransCount < daySuccessCountLimit;
        }
        return false;
    }
}
