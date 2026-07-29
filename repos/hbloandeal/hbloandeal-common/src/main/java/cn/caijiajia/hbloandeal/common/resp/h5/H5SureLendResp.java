package cn.caijiajia.hbloandeal.common.resp.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5 借款确认返回
 *
 * @author hh～～
 * @date 2022/3/2 上午10:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5SureLendResp {

    @ApiModelProperty("放款状态")
    private String lendStatus;

    @ApiModelProperty("放款结果话术")
    private String lendResultDesc;

}
