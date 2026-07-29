package cn.caijiajia.hbloandeal.common.req.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5借款发动码请求参数
 *
 * @author hh～～
 * @date 2022/3/1 下午6:15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendSendVCodeReq {

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("卡号")
    private String cardNo;

    @ApiModelProperty("卡号ID")
    private String cardId;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("场景")
    private String scene;

    @ApiModelProperty("银行")
    private String bank;

    @ApiModelProperty(" 资产包")
    private String assetId;

}
