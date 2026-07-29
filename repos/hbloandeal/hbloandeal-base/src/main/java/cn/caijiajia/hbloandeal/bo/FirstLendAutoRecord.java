package cn.caijiajia.hbloandeal.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 首借APP自动跳转记录
 *
 * @author sjh
 * @date 2021/12/2 11:28 AM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FirstLendAutoRecord {
    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("用户是否触发自动试算")
    private boolean triggerautotrialscheme;

    @ApiModelProperty("是否成功进入自动试算")
    private boolean autotrialschemesuccess;

    @ApiModelProperty("试算金额百分比")
    private String autotrialschemeratio;

    @ApiModelProperty("创建时间")
    private String createdate;
}
