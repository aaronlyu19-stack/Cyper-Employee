package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * date 2020/2/10
 * time 下午4:01
 *
 * @author lilongsheng
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundOrderDetailReq {
    @ApiModelProperty("订单号")
    @NotNull
    @NotEmpty
    private List<String> orderNos;
}
