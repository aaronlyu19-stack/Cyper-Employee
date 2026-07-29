package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author handian
 * @Date 2021/12/6 11:47
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("订单信息")
public class OrderInfoBo {

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "流水号")
    private String bizSerial;

    @ApiModelProperty(value = "订单状态")
    private String lendStatus;

    @ApiModelProperty(value = "订单真实状态")
    private String applyStatus;

    @ApiModelProperty(value = "放款银行")
    private String assetBank;

    @ApiModelProperty(value = "资方资产编号")
    private String assetProductId;

    @ApiModelProperty(value = "期数")
    private Integer stage;

    @ApiModelProperty(value = "放款金额")
    private Integer lendAmount;

    @ApiModelProperty(value = "放款卡id")
    private String lendCardId;

    @ApiModelProperty(value = "accountType")
    private String accountType;

    @ApiModelProperty(value = "业务类型")
    private String bizType;

    @ApiModelProperty(value = "借款渠道")
    private String lendSource;

    @ApiModelProperty(value = "订单创建日期")
    private Date createdAt;

    @ApiModelProperty(value = "对客订单号")
    private String cusOrderNo;

    @ApiModelProperty(value = "订单申请时间")
    private Date applyTime;

    @ApiModelProperty(value = "借款类型，预借款「PRELOAN」或正式借款「LOAN」")
    private String lendType;

    @ApiModelProperty(value = "父流水号")
    private String parentBizSerial;

    @ApiModelProperty(value = "申请金额")
    private Integer applyPrincipal;

    @ApiModelProperty(value = "是否降额借款")
    private boolean reduceLend;

    @ApiModelProperty(value = "是否使用权益")
    private boolean usedEquity;

    @ApiModelProperty(value = "资金标签")
    private String fundTag;

    @ApiModelProperty(value = "借款用途")
    private String lendPurpose;

    @ApiModelProperty(value = "借款用途")
    private String lendPurposeMapping;

    @ApiModelProperty(value = "借款所在地")
    private String lendLocation;

    @ApiModelProperty(value = "真实借款利率")
    private BigDecimal lendFeeRate;

    @ApiModelProperty(value = "客户年化利率")
    private BigDecimal customerIrr;

    /**
     * 曝光权益类型
     */
    @ApiModelProperty(value = "曝光权益类型")
    private String exposeEquityProductClass;

    /**
     * 曝光权益令牌
     */
    @ApiModelProperty(value = "曝光权益令牌")
    private String exposeEquityToken;

    /**
     * 勾选权益后的对客权益利率
     */
    @ApiModelProperty(value = "勾选权益的对客利率")
    private BigDecimal equityCustomerRate;
}
