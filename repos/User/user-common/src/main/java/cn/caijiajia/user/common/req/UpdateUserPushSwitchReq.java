package cn.caijiajia.user.common.req;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * UpdateUserPushSwitchReq
 *
 * @author huangchengkang
 * @date 2023/8/4 12:46
 */
@Data
public class UpdateUserPushSwitchReq {
    @NotBlank
    private String uid;

    @NotNull
    private JSONObject switchs;
}
