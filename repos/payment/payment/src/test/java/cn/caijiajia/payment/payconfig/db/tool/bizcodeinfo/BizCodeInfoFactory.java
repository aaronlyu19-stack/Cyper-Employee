package cn.caijiajia.payment.payconfig.db.tool.bizcodeinfo;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.PayInnerCode;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.ShareInfo;

/**
 * @author liMingLiang
 * @date 2019-06-26
 */
public class BizCodeInfoFactory {

    private BizCodeInfoFactory() {
    }

    public static BizCodeConfig build(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType, String merchantId, String shareMerchantId) {
        BizCodeConfig bizCodeConfig = new BizCodeConfig();
        bizCodeConfig.setBizCode(bizCode);
        bizCodeConfig.setPayChannel(payChannel);
        bizCodeConfig.setMerchantId(merchantId);
        bizCodeConfig.setMerchantName(merchantId + "名字");
        bizCodeConfig.setBizDesc(bizCodeConfig.getBizCode() + "描述");
        bizCodeConfig.setBizName(bizCodeConfig.getBizCode() + "名字");
        bizCodeConfig.setChannelBizType(bizType);
        bizCodeConfig.setCreatedBy(PayInnerCode.PAYMENT);
        bizCodeConfig.setUpdatedBy(PayInnerCode.PAYMENT);
        bizCodeConfig.setEnabled(true);
        bizCodeConfig.fetchExtend();

        if (shareMerchantId != null) {
            bizCodeConfig.fetchExtend().setShareInfo(ShareInfo.builder().enabled(true).merchantId(shareMerchantId).build());
        }
        return bizCodeConfig;
    }
}
