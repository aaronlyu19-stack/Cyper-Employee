package cn.caijiajia.channelcore.difference.ppd.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdContractUrlRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 111111122222232L;
    @JSONField(name = "order_no")
//    @NotBlank(message = "订单编号不能为空")
    private String orderNo;
    /**
     * 《注册协议》	1	产品页此时可能无订单号
     * 《隐私授权协议》	2	产品页此时可能无订单号
     * 绑卡页	《XXX授权书》	3	委托支付或者代扣协议
     * 还款页	《借款协议》	4	借款协议
     * 确认借款页	《借款协议》	5	借款协议
     * 借款记录	《借款存证协议》	6	借款存证协议 (2020-08-12新增)
     * 确认借款页	《风险保障计划》	7	借款协议 (2020-11-24新增)
     **/
    @JSONField(name = "contract_page")
    @NotNull(message = "合同页面不能为空")
    private Integer  contractPage;

    /**
     * 借据号（循环授信），contract_page = 6 时，必传
     */
    @JSONField(name = "loan_no")
    private String loanNo;

}
