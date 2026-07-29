package cn.caijiajia.repayengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 出让订单还款记录列表查询请求
 * @author Claude Code
 * @date 2026-03-13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "出让订单还款记录列表查询请求")
public class SoldRepayListReq {

    @NotBlank(message = "用户ID不能为空")
    @ApiModelProperty(value = "用户ID", required = true)
    private String uid;

    @ApiModelProperty(value = "业务流水号(订单号),与orderNoList二选一")
    private String bizSerial;

    @ApiModelProperty(value = "订单号列表,与bizSerial二选一,最多支持100个订单号")
    private List<String> orderNoList;

    @Min(value = 1, message = "页码必须大于0")
    @ApiModelProperty(value = "页码,默认1")
    private Integer pageNo = 1;

    @Min(value = 1, message = "每页条数必须大于0")
    @Max(value = 100, message = "每页条数最大100")
    @ApiModelProperty(value = "每页条数,默认20,最大100")
    private Integer pageSize = 20;
}