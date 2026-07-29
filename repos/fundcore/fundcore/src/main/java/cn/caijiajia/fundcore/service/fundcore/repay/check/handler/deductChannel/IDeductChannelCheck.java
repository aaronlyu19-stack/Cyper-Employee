package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.deductChannel;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductChannelAndProtocolModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductFlexibleRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 *
 * @author huangshimin
 * @date 2024/2/20
 *
 * 扣款渠道及协议支付配置
 *
 */
public interface IDeductChannelCheck {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    enum DeductChannelSceneType {
        FUND_PAYMENT_SIGN_CHANNEL_LIST(1, "资方支持的扣款渠道"),

        ;
        private int sort;
        private String msg;
    }

    void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductChannelAndProtocolModule fundDeductChannelAndProtocolModule);

    DeductChannelSceneType scene();
}
