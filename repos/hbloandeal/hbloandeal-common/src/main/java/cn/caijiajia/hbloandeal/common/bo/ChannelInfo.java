package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author shehong
 * @date 2019/2/19
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "渠道信息")
public class ChannelInfo {
    /**
     * 图片路径
     */
    @ApiModelProperty("imageUrl")
    private String imageUrl;

    /**
     * 跳转链接
     */
    @ApiModelProperty("url")
    private String url;
}
