package cn.caijiajia.hbloandeal.common.resp.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5 借款基础返回参数
 *
 * @author hh～～
 * @date 2022/2/22 下午1:53
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class H5BaseResp {

    @ApiModelProperty("借款生命周期，负责整个借款四步中的各项缓存数据的唯一标识")
    private String loanLifeToken;

}
