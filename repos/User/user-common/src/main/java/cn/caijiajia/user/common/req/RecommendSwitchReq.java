package cn.caijiajia.user.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 个性化推荐开关请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendSwitchReq {

    String uid;

    @NotNull(message = "推送开关状态未传入")
    Boolean on;
}
