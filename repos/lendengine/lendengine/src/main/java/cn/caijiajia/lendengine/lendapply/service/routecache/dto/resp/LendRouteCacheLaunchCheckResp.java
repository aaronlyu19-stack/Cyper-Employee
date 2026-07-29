package cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class LendRouteCacheLaunchCheckResp {

    /**
     * 缓存可用
     */
    private boolean cacheEnabled;

    /**
     * 缓存禁用时的描述信息
     */
    private String disabledMsg;
}
