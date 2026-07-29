package cn.caijiajia.channelcoreapi.domain.user;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API修改手机号请求对象
 *
 * @author liuchenglong
 * @date 2025-08-13 17:05
 */
@Data
@Accessors(chain = true)
public class ApiChangeMobileBO {

    /**
     * uid
     */
    private String uid;

    /**
     * 新手机号
     */
    private String newMobile;

    /**
     * api渠道
     */
    private String apiChannel;

    /**
     * 授信lawId
     */
    private String lawId;
}
