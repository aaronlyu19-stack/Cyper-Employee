package cn.caijiajia.accountingoperation.common.req.ares;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 预约详情查询请求
 *
 * @author: wuqingwu
 * @create: 2025/09/19 15:18
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryReserveDetailReq {
    @ApiModelProperty("预约号")
    @NotBlank(message = "预约号不能为空")
    private String reserveNo;

}
