package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.api.controller.BaseReq;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <pre>
 * 提审请求结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ZhxLendSyncReq extends BaseReq {


    private static final long serialVersionUID = -1401485363380080293L;

    /**
     * 申请流水号
     */
    @NotEmpty(message = "申请流水号不能为空")
    private String applySerial;

    /**
     * 放款状态
     */
    @ApiModelProperty("放款状态")
    @NotNull(message = "放款状态不能为空")
    private ZhxLendStatus status;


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
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;

    /**
     * 放款产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetId;

    @ApiModelProperty(value = "借款用途说明")
    private String lendPurpose;

    @ApiModelProperty(value = "融担金额比例（百分制精确小数）")
    private BigDecimal guaranteeRatio;

    @ApiModelProperty(value = "资方利率（百分制精确小数）")
    private BigDecimal fundInterestRate;
}
