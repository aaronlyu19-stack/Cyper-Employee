package cn.caijiajia.fundcore.feign.loan.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StageOrdersReq {

    /**
     * 业务类型
     */
    private List<String> businessTypes;

    /**
     * 用户uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 订单号
     */
    private List<String> orderNo;

    @ApiModelProperty("状态")
    private List<String> statuses;

    /**
     * 是否包含stagePlan信息
     */
    @ApiModelProperty("是否包含分期信息")
    private Boolean includePlan;

    /**
     * 查询归档工单
     */
    private Boolean queryArchivedData;

    @ApiModelProperty("查询的天数")
    private Integer days;

}

