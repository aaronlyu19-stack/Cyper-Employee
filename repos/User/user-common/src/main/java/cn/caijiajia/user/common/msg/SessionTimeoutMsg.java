package cn.caijiajia.user.common.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 *
 * @author machao
 * @date 2018/10/19
 *
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SessionTimeoutMsg {
    private String uid;
    private String sessionId;
    private String appName;

    /**
     *
     * get all params from ParameterThreadLocal.java
     *
     */
    private Map<String,Object> parameters;
}
