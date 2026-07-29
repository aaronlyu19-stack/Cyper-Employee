package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.common.bo.LendLocationBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 重新签约页面居住地信息基础配置
 *
 * @author hh～～
 * @date 2022/7/5 6:24 PM
 */
@Data
public class ResignLocationBaseInfoBo {

    @ApiModelProperty("标题")
    private String lendLocationKey;

    @ApiModelProperty("公告")
    private String lendLocationNotice;

    @ApiModelProperty("借款所在地描述")
    private String lendLocationDesc;

    @ApiModelProperty("借款所在地默认话术文本")
    private String defaultLocationContent;
}
