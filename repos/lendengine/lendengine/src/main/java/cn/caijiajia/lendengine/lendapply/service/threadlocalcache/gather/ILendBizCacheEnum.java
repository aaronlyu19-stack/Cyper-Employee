package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;

/**
 * @author liMingLiang
 */
public interface ILendBizCacheEnum {

    LendBizCacheEnum cacheEnum();

    String getCaption();
}
