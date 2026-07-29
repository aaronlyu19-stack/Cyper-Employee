package cn.caijiajia.payment.domain.bo.common.wechat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by huchaofeng on 2017/5/4.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WeChatBillSummaryBo {

    //示例：
    //总交易单数,总交易额,总退款金额,总企业红包退款金额,手续费总金额
    //`3,`0.03,`0.00,`0.00,`0.00000

    private String orderNumber;

    //单位转化为分
    private Integer totalAmount;

    //单位转化为分
    private Integer totalRefundAmount;

    //单位转化为分
    private Integer redPacketsRefundAmount;

    //单位转化为0.0001分，相当于乘以100000
    private Integer totalFee;

}
