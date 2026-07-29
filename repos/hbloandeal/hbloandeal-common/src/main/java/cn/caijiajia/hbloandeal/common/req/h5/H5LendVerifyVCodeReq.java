package cn.caijiajia.hbloandeal.common.req.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5 借款动码校验req
 *
 * @author hh～～
 * @date 2022/3/1 下午6:51
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendVerifyVCodeReq {

    /**
     * 除了借款环节，其余不用传
     */
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("动码流水号")
    private String seqNo;

    @ApiModelProperty("动码")
    private String vcode;

}
