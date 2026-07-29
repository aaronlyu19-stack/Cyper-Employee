package cn.caijiajia.hbloandeal.lend.v4;

import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 极速借款参数
 *
 * @author: gyk
 * @date: 2021/12/02
 **/
@Data
@NoArgsConstructor
public class LendT0Req {

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("账户类型（light、heavy）")
    private String accountType;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("借款类型")
    private LendTypeEnum lendType;

    @ApiModelProperty("统一链接标记")
    private String unifiedTag;

    @ApiModelProperty("借款触发场景")
    private LendSchemeSceneEnum scene;
}
