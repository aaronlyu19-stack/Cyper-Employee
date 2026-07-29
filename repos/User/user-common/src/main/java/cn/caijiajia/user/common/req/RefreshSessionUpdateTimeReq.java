package cn.caijiajia.user.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class RefreshSessionUpdateTimeReq {

    @NotBlank(message = "uid不能为空！")
    private String uid;

    @NotBlank(message = "appName不能为空！")
    private String appName;

    @NotBlank(message = "sessionId不能为空！")
    private String sessionId;
}
