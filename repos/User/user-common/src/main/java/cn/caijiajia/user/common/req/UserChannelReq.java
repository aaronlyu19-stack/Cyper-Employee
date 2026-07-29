package cn.caijiajia.user.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * created by likun on 2018/6/21
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserChannelReq {
    @NotBlank(message = "uid can`t be null")
    private String uid;
    @NotBlank(message = "mobile can`t be null")
    private String mobile;
    @NotBlank(message = "fromAppName can`t be null")
    private String fromAppName;
    @NotBlank(message = "channel can`t be null")
    private String channel;
}
