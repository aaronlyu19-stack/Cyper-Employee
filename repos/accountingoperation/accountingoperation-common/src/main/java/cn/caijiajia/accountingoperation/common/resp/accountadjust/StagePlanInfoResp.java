package cn.caijiajia.accountingoperation.common.resp.accountadjust;

import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/6/11
 * time 下午6:43
 *
 * @author lilongsheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("调整项目信息响应参数")
public class StagePlanInfoResp {

    /**
     * 资金包id
     */
    private String assetId;
    /**
     * 姓名
     */
    private String name;
    /**
     * uid
     */
    private String uid;
    /**
     * 客户号
     */
    private String customerNo;
    /**
     * 放款机构（中文）
     */
    private String bankName;
    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 调整前总手续费
     */
    private Integer totalLeftFee;
    /**
     * 调整前总滞纳金
     */
    private Integer totalLeftLateFee;

    /**
     * 调整前总罚息
     */
    private Integer totalLeftInterest;

    /**
     * 调整前总担保费
     */
    private Integer totalLeftWarrantyFee;

    /**
     * 剩余提前结清总手续费
     */
    private Integer totalLeftPrepaymentFee;

    private Integer totalLeftPrincipal;


    private List<AccountAdjustPlanInfoDto> stagePlanInfoList;


}
