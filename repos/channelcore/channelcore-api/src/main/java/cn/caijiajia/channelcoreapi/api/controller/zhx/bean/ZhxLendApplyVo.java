package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.domain.card.BindCardInfoBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <pre>
 * 担保借款申请业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ZhxLendApplyVo {


    /**
     * 借款金额
     */
    @ApiModelProperty(value = "借款金额")
    @NotNull(message = "借款金额不能为空")
    private Integer amount;

    /**
     * 借款期数
     */
    @ApiModelProperty(value = "借款期数")
    @NotNull(message = "借款期数不能为空")
    private Integer stage;

    /**
     * 借款用途
     * <p>
     * "1": "装修",
     * "2": "婚庆",
     * "3": "旅游",
     * "4": "教育",
     * "5": "租房",
     * "6": "汽车周边",
     * "7": "电子数码产品",
     * "8": "医疗",
     * "9": "个人日常消费"
     * </p>
     */
    @ApiModelProperty(value = "借款用途")
    @NotEmpty(message = "借款用途不能为空")
    private String purpose;


    /**
     * 资方
     */
    @ApiModelProperty(value = "资方")
    @NotEmpty(message = "资方不能为空")
    private String bank;

    /**
     * 资金包
     */
    @ApiModelProperty(value = "资金包")
    @NotEmpty(message = "资金包不能为空")
    private String assetId;

    @ApiModelProperty(value = "guarantee-wall透传的担保订单号", example = "biz9a12b3c4d5e", required = true)
    @NotBlank(message = "担保订单号不能为空")
    private String guaranteeOrderNo;

    /**
     * 担保比例
     */
    @ApiModelProperty(value = "融担金额比例（百分制精确小数）", example = "30", required = true)
    @NotNull(message = "担保比例不能为空")
    @DecimalMin(value = "0", message = "担保比例最低0%")
    @DecimalMax(value = "100", message = "担保比例不得超过100%")
    private BigDecimal guaranteeRatio;


    /**
     * 反担保实体信息
     */
    @ApiModelProperty(value = "反担保实体信息")
    private String reverseGuaranteeEntity;

    /**
     * 合作实体信息：如 SJKJ
     */
    @ApiModelProperty(value = "合作实体信息：如 SJKJ")
    @NotEmpty(message = "合作实体信息不能为空")
    private String collaborativeEntity;

    /**
     * 客户风险定价(从pricing获取)
     */
    @ApiModelProperty(value = "客户风险定价（百分制精确小数）", example = "23.99", required = true)
    @DecimalMin(value = "0.0", message = "费率不能小于0")
    @DecimalMax(value = "100", message = "对客定价不得超过100%")
    private BigDecimal lendFeeRate;

    @ApiModelProperty(value = "资方成本定价(百分制精确小数）", example = "3.99", required = true)
    @NotNull(message = "资方成本费率不能为空")
    @DecimalMin(value = "0.0", message = "费率不能小于0")
    @DecimalMax(value = "100", message = "资方成本不得超过100%")
    private BigDecimal fundInterestRate;

    @ApiModelProperty("借款时间")
    @NotNull(message = "借款时间不能为空")
    private LocalDateTime lentTime;


    @ApiModelProperty(value = "借款银行卡ID")
    private String cardId;

    /**
     * 银行卡号
     */
    private String bankCardNo;

    @ApiModelProperty(value = "银行卡信息")
    private BindCardInfoBO bindCardInfo;

}
