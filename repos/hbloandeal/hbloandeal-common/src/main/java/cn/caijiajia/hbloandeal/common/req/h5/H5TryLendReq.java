package cn.caijiajia.hbloandeal.common.req.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5 借款第一步，trylend请求参数
 *
 * @author hh～～
 * @date 2022/2/22 下午1:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5TryLendReq extends H5BaseReq {

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("借款类型")
    private String lendType;

}
