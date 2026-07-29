package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 分期还款提交前置校验返回参数
 * <p>校验通过时 {@code pass=true}；校验不通过统一以异常形式返回错误信息，不会走到此返回体。</p>
 *
 * @author huanghao
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "分期还款提交前置校验返回参数")
public class PendingRepayPreCheckResp {

    @ApiModelProperty("是否校验通过")
    private Boolean pass;
}