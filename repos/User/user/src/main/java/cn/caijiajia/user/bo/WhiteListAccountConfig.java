package cn.caijiajia.user.bo;

import lombok.Data;

import java.util.Collections;
import java.util.Set;

/**
 * WhiteListAccountConfig
 *
 * @author huangchengkang
 * @date 2021/1/7 12:21 上午
 */
@Data
public class WhiteListAccountConfig {

    /**
     * 支持的app
     */
    private Set<String> appSet = Collections.emptySet();

    /**
     * 支持的uid
     */
    private Set<String> uidSet = Collections.emptySet();
}
