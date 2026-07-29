package cn.caijiajia.channelcore.difference.liantong.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LiantongBindCardRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1121212333430000L;

    @NotBlank(message = "银行编码不能为空")
    private String bankCode;

    @NotBlank(message = "银行户名不能为空")
    private String bankName;

    @NotBlank(message = "银行卡号不能为空")
    private String bankCard;

    @NotBlank(message = "银行预留手机号不能为空")
    private String bankMobile;

    /**
        1：用户借款交易验证
        2：绑卡 短验
        3: 用户主动还款交易验证
     */
    @NotBlank(message = "类型不能为空")
    private String type;

    /**
     沃支付借款订单号  Type=3 必传
     */
    private String loanNo;

    /**
     * 还款期数
     Type=3 必传
     0提前结清
     1期
     2期
     3期...
     */
    private String installmentNos;

    /**
     * 扣款金额
     Type=3 必传
     */
    private String repayAmount;

    /**
     * 沃支付还款单号
     Type=3 必传
     */
    private String repayNo;

    /**
     * 还款类型
     Type=3 必传
     1:正常还款
     2:提前结清
     3:逾期还款
     4:部分还款
     */
    private String repayType;


}
