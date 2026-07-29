package cn.caijiajia.repayfront.common.req;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 还款置灰请求
 *
 * @author baizhaojun
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(description = "还款置灰请求")
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RepayOrderConfReq extends RepaymentCheckReq {

    @NotNull
    @ApiModelProperty("账期号列表，支持多账期还款")
    private List<String> billNoList;

    @NotNull
    @ApiModelProperty(name = "订单种类", required = true)
    private RepayCategory repayCategory;
}
