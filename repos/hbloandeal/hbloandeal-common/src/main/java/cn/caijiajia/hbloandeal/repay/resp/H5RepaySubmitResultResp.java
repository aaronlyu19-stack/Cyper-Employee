package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5还款提交结果resp
 *
 * @author hh～～
 * @date 2022/3/8 下午2:28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5RepaySubmitResultResp {

    @ApiModelProperty("还款状态")
    private String repayStatus;

}
