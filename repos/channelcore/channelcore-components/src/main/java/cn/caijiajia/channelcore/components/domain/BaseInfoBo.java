package cn.caijiajia.channelcore.components.domain;


import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * <strong>审核申请</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("授信申请请求对象")
public class BaseInfoBo  {

    @ApiModelProperty("外部用户id")
    private String openId;

    private String uid;

    private String channel;

    private ChannelBusinessErrorEnum errorEnum;

    private String errorMessage;


    //公参
    private Map<String,Object> commonParam = new HashMap<>();
    private String bizKey;
}


