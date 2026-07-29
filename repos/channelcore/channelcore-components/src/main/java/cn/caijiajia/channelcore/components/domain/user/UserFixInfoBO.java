package cn.caijiajia.channelcore.components.domain.user;

import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 *
 * @author xiayu
 */
@Getter
@Setter
@ApiModel("进件信息对象")
public  class UserFixInfoBO {

    /**
     * 客户姓名
     */
    private String name;

    /**
     * 手机号码
     */
    private String mobile;

    /**
     * 手机号码
     */
    private String uid;


    /**
     * 手机号码
     */
    private String openId;

    /**
     * 手机号码
     */
    private String channel;
}