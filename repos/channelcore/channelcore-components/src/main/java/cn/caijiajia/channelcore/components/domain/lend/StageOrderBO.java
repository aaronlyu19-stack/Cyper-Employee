package cn.caijiajia.channelcore.components.domain.lend;

import cn.caijiajia.channelcore.vo.StagePlanVO;
import cn.caijiajia.channelcore.vo.SubStageOrderVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/14.
 */
@Getter
@Setter
public class StageOrderBO {

    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("小贷订单号")
    private String orderNo;

    @ApiModelProperty("总期数")
    private Integer totalTerm;

    @ApiModelProperty("订单状态")
    private String orderStatus;

    @ApiModelProperty("应还总金额")
    private Integer amount;

    @ApiModelProperty("应还本金")
    private Integer principle;

    @ApiModelProperty("应还利息")
    private Integer interest;

    @ApiModelProperty("应还保费")
    private Integer warrantyFee;

    @ApiModelProperty("应还罚息")
    private Integer pen;

    @ApiModelProperty("应还提前结清手续费")
    private Integer preFee;



    @ApiModelProperty("已还总金额")
    private Integer paidAmount;

    @ApiModelProperty("已还本金")
    private Integer paidPrinciple;

    @ApiModelProperty("已还利息")
    private Integer paidInterest;

    @ApiModelProperty("已还保费")
    private Integer paidWarrantyFee;

    @ApiModelProperty("已还罚息")
    private Integer paidPen;

    @ApiModelProperty("已还提前结清手续费")
    private Integer paidPreFee;


    @ApiModelProperty("未还总金额")
    private Integer unPaidAmount;

    @ApiModelProperty("未还本金")
    private Integer unPaidPrinciple;

    @ApiModelProperty("未还利息")
    private Integer unPaidInterest;

    @ApiModelProperty("未还保费")
    private Integer unPaidWarrantyFee;

    @ApiModelProperty("未还罚息")
    private Integer unPaidPen;

    @ApiModelProperty("未还提前结清手续费")
    private Integer unPaidPreFee;



    @ApiModelProperty("优惠本金")
    private Integer couponPrinciple;

    @ApiModelProperty("优惠利息")
    private Integer couponInterest;

    @ApiModelProperty("优惠保费")
    private Integer couponWarrantyFee;

    @ApiModelProperty("调整本金")
    private Integer adjustPrinciple;

    @ApiModelProperty("调整利息")
    private Integer adjustInterest;

    @ApiModelProperty("调整保费")
    private Integer adjustWarrantyFee;

    @ApiModelProperty("分期列表")
    private List<StagePlanBO> stagePlanList;

    @ApiModelProperty("子订单列表")
    private List<SubStageOrderVO> subStageOrderVOList;
}
