package cn.caijiajia.payment.domain.bo.common.mail;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2020/1/14
 */
@Data
public class EmailMsg {

    @NotBlank(message = "title 不能为空")
    private String title;

    @NotBlank(message = "content 不能为空")
    private String content;

    @NotBlank(message = "email 不能为空")
    private String email;

    private String trigger = "payment.email";

    private String uid = "0000-0000-0000-0000";

}
