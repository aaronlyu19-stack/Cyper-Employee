package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limingliang
 */
@Data
public class LendBizCacheMetaData {

    private LocalDateTime launchTime;

    public static LendBizCacheMetaData init() {
        LendBizCacheMetaData metaData = new LendBizCacheMetaData();
        metaData.setLaunchTime(LocalDateTime.now());
        return metaData;
    }
}
