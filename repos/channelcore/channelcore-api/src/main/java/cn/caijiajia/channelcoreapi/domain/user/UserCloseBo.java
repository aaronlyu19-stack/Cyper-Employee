package cn.caijiajia.channelcoreapi.domain.user;


import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.user.CloseStatusEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * <strong>用户注销对象</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("用户注销对象")
public class UserCloseBo {

    /**
     * 客户姓名
     */
    private String name;


    /**
     * 手机号码
     */
    private String mobile;

    /**
     * 申请流水号
     */
    private String requestSerial;

    private CloseStatusEnum status;

    private String cuid;

    private String uid;

    private String channel;

    private ResponseEnum errorEnum;

    private String errorMessage;
}


