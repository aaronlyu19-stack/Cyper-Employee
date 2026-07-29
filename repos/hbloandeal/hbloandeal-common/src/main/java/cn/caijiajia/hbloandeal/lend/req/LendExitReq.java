package cn.caijiajia.hbloandeal.lend.req;


import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 借款退出
 * @author gyk
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendExitReq {

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("业务场景:LendExitEnum")
    private String scene;

    @ApiModelProperty("会员产品编码")
    private String vipProductCode;

    @ApiModelProperty("是否曾经勾选过会员产品:勾选过即视为激活过会员券")
    private boolean isSelected;

}
