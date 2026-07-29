package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service;


import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.CacheCell;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LendBizCacheStoreTest {
    @BeforeEach
    public void setUp() {
        LendBizCacheStore.clearAll();
    }

    @Test
    public void set_BizSerialBlank_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            LendBizCacheStore.set("", LendBizCacheEnum.BIZ_SERIAL, "req", "resp");
        });
    }

    @Test
    public void set_CacheDoesNotExist_CreatesNewCache() {
        LendBizCacheStore.set("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req", "resp");
        CacheCell<?, ?> cache = LendBizCacheStore.get("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req2");
        assertNull(cache);
    }

    @Test
    public void set_CacheExists_UsesExistingCache() {
        LendBizCacheStore.set("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req", "resp");
        CacheCell<?, ?> cache = LendBizCacheStore.get("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req");
        assertNotNull(cache);
        LendBizCacheStore.set("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req2", "resp2");
        cache = LendBizCacheStore.get("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req");
        assertNotNull(cache);
    }

    @Test
    public void clear_ClearsSpecificCache() {
        LendBizCacheStore.set("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req", "resp");
        LendBizCacheStore.clear("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req");
        CacheCell<?, ?> cache = LendBizCacheStore.get("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req");
        assertNull(cache);
    }

    @Test
    public void clearAll_ClearsAllCaches() {
        LendBizCacheStore.set("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req", "resp");
        LendBizCacheStore.clearAll();
        assertTrue(LendBizCacheStore.CACHE.isEmpty());
    }

    @Test
    public void get_RetrievesCacheCell() {
        LendBizCacheStore.set("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req", "resp");
        CacheCell<?, ?> cacheCell = LendBizCacheStore.get("bizSerial", LendBizCacheEnum.BIZ_SERIAL, "req");
        assertNotNull(cacheCell);
        assertEquals("req", cacheCell.getReq());
        assertEquals("resp", cacheCell.getResp());
        assertEquals("bizSerial", cacheCell.getBizSerial());
    }
}