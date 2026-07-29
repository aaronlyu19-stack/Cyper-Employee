package cn.caijiajia.hbloandeal.common.req.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5 借款基础请求参数
 *
 * @author hh～～
 * @date 2022/2/22 下午1:44
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class H5BaseReq {

    @ApiModelProperty("借款生命周期，负责整个借款四步中的各项缓存数据的唯一标识")
    private String loanLifeToken;

    @ApiModelProperty("当前步骤code码")
    private String stepCode;

    @ApiModelProperty("用户id")
    private String uid;

}
