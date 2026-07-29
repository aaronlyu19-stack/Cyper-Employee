package cn.caijiajia.user.form;

import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WeixinRegisterAndBindForm {

    private String mobile;
    private String cipherLoginPwd;
    private Integer skVersion;
    private String vcode;
    private String seqNo;
    private String appId;
    private String openId;
    private String unionId;

    public void validate() {
        if (StringUtils.isBlank(this.mobile)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "手机号不能为空");
        }

        if (StringUtils.isBlank(this.cipherLoginPwd)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "密码不能为空");
        }

        if (StringUtils.isBlank(this.vcode)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "验证码不能为空");
        }

        if (StringUtils.isBlank(this.seqNo)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "验证码信息错误");
        }

        if (StringUtils.isBlank(this.appId)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "微信授权信息错误");
        }

        if (StringUtils.isBlank(this.openId)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "微信授权信息错误");
        }
    }
}
