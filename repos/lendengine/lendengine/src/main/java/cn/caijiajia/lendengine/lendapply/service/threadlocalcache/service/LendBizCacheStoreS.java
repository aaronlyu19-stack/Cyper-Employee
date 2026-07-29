//package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.service;
//
//import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
//import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.CacheCell;
//import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.LendBizCacheMetaData;
//import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
//import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
//import cn.caijiajia.lendengine.util.DateUtil;
//import com.google.common.cache.Cache;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.http.util.Args;
//
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//
///**
// * 内部服务，禁止外部直接使用
// *
// * @author liMingLiang
// */
//@Slf4j
//public class LendBizCacheStore {
//
//    /**
//     * 业务线程缓存
//     */
//    private static final ThreadLocal<ConcurrentHashMap<LendBizCacheEnum, CacheCell<?, ?>>> CONTEXT = new ThreadLocal<>();
//
//    /**
//     * 缓存仓库
//     */
//    private static final Map<LendBizCacheEnum, Cache<String, CacheCell<?, ?>>> cache = new ConcurrentHashMap<>();
//
//    /**
//     * 业务流水号
//     */
//    private static final String KEY_BIZ_SERIAL = "bizSerial";
//
//    /**
//     * 缓存超时时间「分钟」
//     */
//    private static final int OVER_TIME_MINUTES = 30;
//
//    /**
//     * 缓存Map初始容量
//     */
//    private static final int MAP_INITIAL_CAPACITY = 64;
//
//
//    private LendBizCacheStore() {
//    }
//
//    static <T, R> void set(String bizSerial, LendBizCacheEnum key, T req, R resp) {
//        Args.notBlank(bizSerial, KEY_BIZ_SERIAL);
//        ConcurrentHashMap<LendBizCacheEnum, CacheCell<?, ?>> map = initStore(bizSerial);
//        map.put(key, CacheCell.build(req, resp));
//    }
//
//    static void clear(String bizSerial, LendBizCacheEnum key) {
//        Args.notBlank(bizSerial, KEY_BIZ_SERIAL);
//        ConcurrentHashMap<LendBizCacheEnum, CacheCell<?, ?>> map = initStore(bizSerial);
//        map.remove(key);
//    }
//
//    static void clearAll() {
//        CONTEXT.remove();
//    }
//
//    @SuppressWarnings("java:S1452")
//    static CacheCell<?, ?> get(String bizSerial, LendBizCacheEnum key) {
//        Args.notBlank(bizSerial, KEY_BIZ_SERIAL);
//        ConcurrentHashMap<LendBizCacheEnum, CacheCell<?, ?>> map = initStore(bizSerial);
//        return map.get(key);
//    }
//
//    /**
//     * 初始化缓存仓库
//     *
//     * @param bizSerial 缓存关联的业务流水号
//     * @return 已初始化完毕的缓存仓库
//     */
//    private static ConcurrentHashMap<LendBizCacheEnum, CacheCell<?, ?>> initStore(String bizSerial) {
//        if (cacheInvalid(bizSerial)) {
//            ConcurrentHashMap<LendBizCacheEnum, CacheCell<?, ?>> map = new ConcurrentHashMap<>(MAP_INITIAL_CAPACITY);
//            map.put(LendBizCacheEnum.BIZ_SERIAL, CacheCell.build(bizSerial, LendBizCacheMetaData.init()));
//            CONTEXT.set(map);
//            return map;
//        }
//        return CONTEXT.get();
//    }
//
//    /**
//     * 缓存是否已失效
//     *
//     * @param bizSerial 缓存关联的业务流水号
//     * @return 已失效标识
//     */
//    private static boolean cacheInvalid(String bizSerial) {
//        ConcurrentHashMap<LendBizCacheEnum, CacheCell<?, ?>> map = CONTEXT.get();
//        if (map == null) {
//            return true;
//        }
//
//        CacheCell<?, ?> bizSerialCacheCell = map.get(LendBizCacheEnum.BIZ_SERIAL);
//        if (bizSerialCacheCell == null || !(bizSerialCacheCell.getReq() instanceof String) || !(bizSerialCacheCell.getResp() instanceof LendBizCacheMetaData)) {
//            LELog.warn(log, null, () -> LogPayLoadInvoke.of("业务缓存组件设计有误: 业务缓存元数据格式有误，已重置缓存", bizSerial, bizSerialCacheCell));
//            return true;
//        }
//
//        String cachedBizSerial = (String) bizSerialCacheCell.getReq();
//        LendBizCacheMetaData metaData = (LendBizCacheMetaData) bizSerialCacheCell.getResp();
//        if (!StringUtils.equals(bizSerial, cachedBizSerial)) {
//            LELog.warn(log, null, () -> LogPayLoadInvoke.of("业务缓存组件设计有误: 未找到关联的业务流水号，已重置缓存", bizSerial, bizSerialCacheCell));
//            return true;
//        }
//
//        if (DateUtil.overtime(metaData.getLaunchTime(), OVER_TIME_MINUTES)) {
//            LELog.warn(log, null, () -> LogPayLoadInvoke.of("业务缓存组件设计有误: 缓存超时，已重置缓存", bizSerial, bizSerialCacheCell));
//            return true;
//        }
//
//        return false;
//    }
//}
