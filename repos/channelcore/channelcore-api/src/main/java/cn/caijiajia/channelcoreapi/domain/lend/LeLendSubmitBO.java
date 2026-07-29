package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.domain.card.BindCardInfoBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

/**
 * lendengine 借款提交请求
 *
 * @author liuchenglong
 * @date 2025-02-25 19:23
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeLendSubmitBO {

    /**
     * 用户Id
     */
    private String uid;
    /**
     * 渠道用户Id
     */
    private String cuid;
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 借款请求的唯一流水号，对应前台loanLifeToken
     */
    private String bizSerial;
    /**
     * 借款发起渠道
     */
    private String lendSource;
    /**
     * 借款卡Id
     */
    private String lendCardId;
    /**
     * 还款卡Id
     */
    private String repayCardId;
    /**
     * 资方
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetProductId;
    /**
     * 借款金额
     */
    private Integer lendAmount;
    /**
     * 期数
     */
    private Integer stage;
    /**
     * 产品编码，同产品工厂编码
     */
    private String productCd;
    /**
     * 优惠券Id
     */
    private String couponId;

    /**
     * 担保订单号不能为空
     */
    private String guaranteeOrderNo;

    /**
     * 担保比例
     */
    @ApiModelProperty(value = "担保比例")
    private BigDecimal guaranteeRatio;

    /**
     * 担保模式
     */
    @ApiModelProperty(value = "担保模式")
    private BigDecimal guaranteeModel;


    /**
     * 反担保实体信息
     */
    @ApiModelProperty(value = "反担保实体信息")
    private String reverseGuaranteeEntity;

    /**
     * 合作实体信息：如 SJKJ
     */
    @ApiModelProperty(value = "合作实体信息：如 SJKJ")
    private String collaborativeEntity;

    /**
     * 客户风险定价(从pricing获取)
     */
    @ApiModelProperty("客户风险定价(从pricing获取)")
    private BigDecimal lendFeeRate;


    @ApiModelProperty("借款时间")
    private LocalDateTime lentTime;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 资方成本费率
     */
    private BigDecimal fundInterestRate;

    /**
     * 借款用途
     */
    private String purpose;

    /**
     * 大字段内容
     */
    private Map<String, Object> extField;

    /**
     * 银行卡信息
     */
    private BindCardInfoBO bindCardInfo;
}
