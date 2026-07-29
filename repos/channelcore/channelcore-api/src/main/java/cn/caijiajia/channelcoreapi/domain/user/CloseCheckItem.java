package cn.caijiajia.channelcoreapi.domain.user;

import cn.caijiajia.customeroperation.common.enums.CheckTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

@ApiModel("注销校验项")
@Getter
@Setter
public class CloseCheckItem {

    @ApiModelProperty("校验类型")
    private CheckTypeEnum closeCheckType;

    @ApiModelProperty("校验结果")
    private Boolean passed;

    @ApiModelProperty("是否强校验")
    private boolean forceCheck;

}