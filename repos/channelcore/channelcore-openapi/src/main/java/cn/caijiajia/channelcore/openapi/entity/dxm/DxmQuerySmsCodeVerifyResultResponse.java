package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/8/3 17:42
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmQuerySmsCodeVerifyResultResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 5953586283911530493L;

    /**
     * 验证状态 1-验证成功 2-验证失败 3-验证失效
     */
    private Integer verifyStatus;
}
