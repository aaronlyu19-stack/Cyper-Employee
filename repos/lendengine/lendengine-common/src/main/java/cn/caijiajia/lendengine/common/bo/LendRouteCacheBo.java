package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.lendengine.common.constant.LendRouteCacheStatusEnum;
import lombok.Data;
import lombok.Getter;

/**
 * @author limingliang
 */
@Data
public class LendRouteCacheBo {

    /**
     * 前置缓存状态
     */
    private LendRouteCacheStatusEnum headCacheStatus;

    /**
     * 前置缓存状态描述
     */
    private String headCacheDesc;

    /**
     * 前置缓存时间，格式：yyyy-MM-dd HH:mm:ss
     */
    private String headDateTime;

    /**
     * 后置缓存状态
     */
    private CacheSaveStatus tailCacheStatus;

    /**
     * 后置缓存保存状态描述
     */
    private String tailSaveDesc;

    /**
     * 缓存 Key
     */
    private String cacheKey;

    public enum CacheSaveStatus {

        /**
         * CacheSaveStatus
         */
        SUCCESS("缓存成功"),
        FAILED("缓存失败"),
        NOT_SAVE("未缓存"),
        ;

        @Getter
        private final String caption;

        CacheSaveStatus(String caption) {
            this.caption = caption;
        }


    }
}
