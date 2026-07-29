package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * InsureDto - 保险信息
 *
 * @author: huang_jiangling
 * @date: 2019/11/22
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsureDto {

    @ApiModelProperty("标题")
    private String insureKey;

    @ApiModelProperty("公告")
    private String insureNotice;

    @ApiModelProperty("insureToken")
    private String insureToken;

    @ApiModelProperty("channelList")
    private List<InsureQueryResp.InsureChannel> channelList;

    @ApiModelProperty("message")
    private String message;
}
