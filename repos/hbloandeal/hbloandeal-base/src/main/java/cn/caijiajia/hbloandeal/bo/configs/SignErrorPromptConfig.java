package cn.caijiajia.hbloandeal.bo.configs;

import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import lombok.*;

import java.util.Optional;

/**
 * @Auther: zhaoyakun
 * @Date: 2019-05-23
 * @Description: 签约错误提示信息
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignErrorPromptConfig {
    // 发送动码错误提示
    private String sendMsg;
    // 验证动码错误提示
    private String verifyMsg;

    public static String getSendMsg(SignErrorPromptConfig signErrorPromptConfig) {
        String sendMsg = Optional.ofNullable(signErrorPromptConfig).orElseGet(SignErrorPromptConfig::new).getSendMsg();
        return Optional.ofNullable(sendMsg).orElse(ErrorResponseConstants.SIGN_SEND_ERR_MSG);
    }

    public static String getVerifyMsg(SignErrorPromptConfig signErrorPromptConfig) {
        String verifyMsg = Optional.ofNullable(signErrorPromptConfig).orElseGet(SignErrorPromptConfig::new).getVerifyMsg();
        return Optional.ofNullable(verifyMsg).orElse(ErrorResponseConstants.SIGN_VERIFY_ERR_MSG);
    }

}
