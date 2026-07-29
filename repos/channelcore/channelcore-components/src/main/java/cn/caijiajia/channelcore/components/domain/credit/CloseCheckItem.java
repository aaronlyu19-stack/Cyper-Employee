package cn.caijiajia.channelcore.components.domain.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 注销校验项
 *
 * @author wangtaotao
 */
@ApiModel("注销校验项")
@Getter
@Setter
public class CloseCheckItem {

    @ApiModelProperty("校验类型")
    private String checkType;

    @ApiModelProperty("校验结果")
    private Boolean status;

    @ApiModelProperty("是否强校验")
    private boolean forceCheck;

}