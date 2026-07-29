package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 获取协议内容req
 *
 * @author 陈烨婷
 * @date 2023/11/28 3:27 下午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "获取协议内容req")
public class NegotiateContractContentQueryReq {
    @NotBlank(message = "协议模板不能为空")
    private String contractCode;

    @NotBlank(message = "展期流水号不能为空")
    private String negotiateNo;
}
