package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 开票信息查询提交请求
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("开票信息查询提交请求")
public class InvoiceQueryReq {

    @NotBlank(message = "用户ID不能为空")
    @ApiModelProperty("用户ID")
    private String uid;

    @NotBlank(message = "业务流水号不能为空")
    @ApiModelProperty("业务流水号（调用方生成）")
    private String bizSerial;

    @NotEmpty(message = "订单号列表不能为空")
    @Size(max = 100, message = "订单号列表最多100条")
    @ApiModelProperty("订单号列表，最多100条")
    private List<String> orderNos;
}
