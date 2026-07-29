package cn.caijiajia.hbloandeal.bo.preloan;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 预借款借款用途信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanResultTitleBo {

    @ApiModelProperty("公告")
    private String text;

    @ApiModelProperty("跳转链接")
    private String url;

    @ApiModelProperty("标题")
    private String title;

}
