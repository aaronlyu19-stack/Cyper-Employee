package cn.caijiajia.channelcore.difference.zhx.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ZhxLendQueryResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 111267380123549081L;

    private String userId;
    private String thirdOrderNo;
    /**资方用户id */
    private String uid;
    /**资方订单号 */
    private String fundsOrderNo;
    private Long resultTime;
    private Long applyTime;
    private LendOrderStatusEnum loanStatus;
    private String auditStatus;
    private String message;
    private BigDecimal annualFeeRate;
    private Integer amount;
    private Long lendSuccessTime;
    private String assetBank;
    private Date repaymentDate;
    private String applyNo;
    private String bankCardNo;
    private String bankName;
    /**
     * 订单详情
     */
    private OrderInfoResp orderInfo;

}
