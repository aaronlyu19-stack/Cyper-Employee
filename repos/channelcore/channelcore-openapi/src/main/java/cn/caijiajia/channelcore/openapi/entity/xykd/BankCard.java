package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 用户的绑卡列表
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankCard implements Serializable {
    private static final long serialVersionUID = -988788369858744339L;

    /**
     * 卡id
     * API提现和API还款时会传给合作方
     */
    private String bankCardId;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 银行编号
     */
    private String bankCode;
    /**
     * 银行名
     */
    private String bankName;
    /**
     * 预留手机号
     */
    private String cardMobile;
}
