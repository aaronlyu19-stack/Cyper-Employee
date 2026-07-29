package cn.caijiajia.channelcore.components.domain.credit;


import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.user.UserApplyInfoBO;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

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
public class UserRegisterInfoBo extends BaseInfoBo {

    /**
     * 客户姓名
     */
    private String name;


    /**
     * 手机号码
     */
    private String mobile;

}


