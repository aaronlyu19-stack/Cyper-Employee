package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.req.paging.BasePagingReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 账户日志查询请求
 *
 * @author: wuqingwu
 * @create: 2025/08/21 18:38
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户日志查询请求")
public class QueryAccountLogListReq extends BasePagingReq {

    /**
     * 账户编号
     */
    @ApiModelProperty("账户编号")
    @NotBlank(message = "账户编号不能为空")
    private String accountId;
}
