package cn.sunline.cls.base.service.api.comm.loan.proto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * 余额子成分信息
 * 被引用服务列表:</br>
 * {ContractInfo} 合同详情</br>
 *
 * @author chenpengyu 13526652680
 * 2017年3月22日 下午2:31:47
 */
@ApiModel(value = "余额子成分信息")
@Getter
@Setter
public class LoanSubBnpNewItem implements Serializable {
    private static final long serialVersionUID = -8225576735173662825L;

    /**
     * 余额成分代码
     */
    @JsonProperty
    @ApiModelProperty(value = "余额子成分代码")
    private String bnpType;
    /**
     * 余额成分名称
     */
    @JsonProperty
    @ApiModelProperty(value = "余额子成分名称")
    private String bnpName;
    /**
     * 应还金额
     */
    @JsonProperty
    @ApiModelProperty(value = "应还金额")
    private Integer schdAmt;
    /**
     * 应还金额
     */
    @JsonProperty
    @ApiModelProperty(value = "应还金额")
    private Integer schdTotAmt;
    /**
     * 已还金额
     */
    @JsonProperty
    @ApiModelProperty(value = "已还金额")
    private Integer paidAmt;
    /**
     * 未还金额
     */
    @JsonProperty
    @ApiModelProperty(value = "未还金额")
    private Integer unpaidAmt;
    /**
     * 调整金额
     */
    @JsonProperty
    @ApiModelProperty(value = "调整金额")
    private Integer adjAmt;
    /**
     * 优惠金额
     */
    @JsonProperty
    @ApiModelProperty(value = "优惠金额")
    private Integer couponAmt;
    /**
     * 原始放款金额
     */
    @JsonProperty
    @ApiModelProperty(value = "原始放款金额")
    private Integer origSchdAmt;


}
