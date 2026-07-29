package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 获取贷后减免协议内容req
 *
 * @author 陈烨婷
 * @date 2023/01/02 2:18 下午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "获取贷后减免协议内容req")
public class ReductionContractContentQueryReq {
    @NotEmpty(message = "协议模板不能为空")
    private List<String> contractCodeList;

    @NotBlank(message = "减免流水号不能为空")
    private String reductionNo;

    @NotBlank(message = "订单号不能为空")
    private String orderNo;
}
