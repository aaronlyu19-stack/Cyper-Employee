package cn.caijiajia.repayengine.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WechatRefundReq {

    /**
     * 微信扣款流水号
     */
    private String incomeSerial;

    /**
     * 打包还款
     */
    private String isPack;
}
