package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class TcfqLendQueryResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 540008970496375176L;
    /**
     * 合作方用户ID
     **/
    private String userId;
    /**
     * 第三方订单号
     **/
    private String thirdOrderNo;
    /**
     * 资金方名称
     **/
    private String assetBank;
    /**
     * 放款金额
     */
    private Integer amount;
    /**
     * 年化利率
     */
    private BigDecimal annulFeeRate;

    /**
     * 订单变更时间
     **/
    private Long resultTime;

    @Builder(builderMethodName = "tcfqLendQueryResponseBuilder")
    public TcfqLendQueryResponse(String userId, String thirdOrderNo, String assetBank, Long resultTime, Integer amount, BigDecimal annulFeeRate,
                                 String result, String reasonCode, String reasonMsg) {
        super(result, reasonCode, reasonMsg);
        this.userId = userId;
        this.thirdOrderNo = thirdOrderNo;
        this.assetBank = assetBank;
        this.resultTime = resultTime;
        this.amount = amount;
        this.annulFeeRate = annulFeeRate;
    }

    ;

    public TcfqLendQueryResponse() {
        super();
    }

    ;
}
