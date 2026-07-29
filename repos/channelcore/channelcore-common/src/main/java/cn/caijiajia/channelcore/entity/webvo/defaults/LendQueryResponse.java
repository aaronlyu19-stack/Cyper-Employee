package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Setter
@Getter
public class LendQueryResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 2495211546192335966L;
    private String userId;
    private String thirdOrderNo;
    private String fundsOrderNo;
    private Long resultTime;
    private Long applyTime;
    private String loanStatus;
    private String auditStatus;
    private String message;
    private BigDecimal annualFeeRate;
    private Integer amount;
    private Long lendSuccessTime;
    private String assetBank;
    private Date repaymentDate;
    private String uid;
    private String applyNo;
    private String bankCardNo;
    private String bankName;
    /**
     * 是否amc放款
     * Y（是），N（否）
     */
    private String whetherAmc;

    /**
     * amc主体
     */
    private String amcCompany;

    /**
     * 资产管理咨询费
     */
    private Integer orderAmcFee;

    /**
     * 待还资产管理咨询费
     */
    private Integer orderLeftAmcFee;
    /**
     * 借款期数
     */
    private Integer stage;
    /**
     * 订单详情
     */
    private OrderInfoResp orderInfo;

    /**
     * 权益订单信息
     */
    private EquityOrderInfoVO equityOrderInfo;


    @Builder(builderMethodName = "lendQueryResponseBuilder")
    public LendQueryResponse(String userId, String thirdOrderNo, Long resultTime, String loanStatus, String message,
                             String result, String reasonCode, String reasonMsg, BigDecimal annualFeeRate,Integer amount) {
        super();
        this.userId = userId;
        this.thirdOrderNo = thirdOrderNo;
        this.resultTime = resultTime;
        this.loanStatus = loanStatus;
        this.message = message;
        this.setResult(result);
        this.setReasonCode(reasonCode);
        this.setReasonMsg(reasonMsg);
        this.setAmount(amount);
        this.setAnnualFeeRate(annualFeeRate);
    }

    ;

    public LendQueryResponse() {
        super();
    }

    ;

}
