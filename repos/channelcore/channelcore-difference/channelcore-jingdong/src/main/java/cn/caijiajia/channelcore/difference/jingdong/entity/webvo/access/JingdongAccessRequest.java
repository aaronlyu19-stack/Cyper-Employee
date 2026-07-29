package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.access;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
public class JingdongAccessRequest extends JingdongRequestBody {

    private static final long serialVersionUID = 6121212333110101L;


    /** 业务场景
     * LOAN_APPLY 申请
     *
     *  CASH_APPLY 提现
     * */
    private String businessType;

    @NotNull(message = "用户信息不能为空")
    @Valid
    private UserInfo userInfo;

    @Data
    public final static class UserInfo{

        @NotBlank(message = "用户ID不能为空")
        private String userId;

        @NotBlank(message = "用户姓名不能为空")
        private String username;

        @NotBlank(message = "证件类型不能为空")
        private String certType;

        @NotBlank(message = "密文身份证不能为空")
        private String encryptedCertNo;
    }


}
