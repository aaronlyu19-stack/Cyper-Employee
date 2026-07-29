package cn.caijiajia.channelcore.components.domain.credit;


import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.constants.enums.CloseStatusEnum;
import io.swagger.annotations.ApiModel;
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
public class UserCloseBo extends BaseInfoBo {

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

}


