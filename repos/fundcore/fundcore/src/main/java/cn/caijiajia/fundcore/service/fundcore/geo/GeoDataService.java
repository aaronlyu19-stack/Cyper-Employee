package cn.caijiajia.fundcore.service.fundcore.geo;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 地理数据服务
 * 从 Redis 获取 IP 和 GPS 数据
 */
@Slf4j
@Service
public class GeoDataService {

    private static final String IP_GEO_KEY_PREFIX = "ip:geo:";
    private static final String GPS_GEO_KEY_PREFIX = "gps:geo:";
    private static final String CITY_LIST_KEY_PREFIX = "city:list:";

    // 业务类型常量
    public static final String BIZ_TYPE_IP = "IP";
    public static final String BIZ_TYPE_GPS = "GPS";
    public static final String BIZ_TYPE_IP_AND_GPS = "IPAndGPS";

    // 返回结果 key 常量
    public static final String RESULT_KEY_PROVINCE = "province";
    public static final String RESULT_KEY_CITY = "city";
    public static final String RESULT_KEY_IP = "ip";
    public static final String RESULT_KEY_GPS = "gps";
    public static final String RESULT_KEY_GPS_ADDRESS = "gpsAddress";

    // dataJson key 常量（用于传递给网关）
    public static final String DATA_KEY_CLIENT_IP_DATA = "clientIpData";
    public static final String DATA_KEY_GPS_DATA = "gpsData";
    public static final String DATA_KEY_GPS_ADDRESS = "gpsAddress";

    @Qualifier(value = "fundcore")
    @Autowired
    private RedisClient redisClient;

    @Autowired
    private Configs configs;

    /**
     * 根据资方获取随机 IP 和 GPS
     *
     * @param bank 资方代码
     * @return Map 包含 province, city, ip, gps(包含lat, lng, address), gpsAddress，如果未配置则返回 null
     */
    public Map<String, Object> getRandomIpAndGpsByBank(String bank) {
        if (bank == null || bank.trim().isEmpty()) {
            log.warn("资方参数为空");
            return null;
        }

        try {
            // 从配置中获取该资方的省份
            String province = getProvinceFromConfig(bank);

            // 如果没有配置，直接返回 null，不做兜底
            if (province == null) {
                log.info("资方 {} 未配置地理数据，不获取 IP 和 GPS", bank);
                return null;
            }

            return getRandomIpAndGpsByProvince(province);

        } catch (Exception e) {
            log.error("获取地理数据失败, bank={}", bank, e);
            return null;
        }
    }

    /**
     * 从配置中获取省份，如果没有配置则返回 null
     */
    private String getProvinceFromConfig(String bank) {
        Map<String, Map<String, List<String>>> fundIpGpsReset = configs.getFundIpGpsReset();

        if (fundIpGpsReset == null || !fundIpGpsReset.containsKey(bank)) {
            return null;
        }

        Map<String, List<String>> resetPropMap = fundIpGpsReset.get(bank);
        if (resetPropMap == null || resetPropMap.isEmpty()) {
            return null;
        }

        // 获取 IPAndGPS 配置的省份列表
        List<String> provinces = resetPropMap.get("randomIpAndGps");
        if (provinces == null || provinces.isEmpty()) {
            return null;
        }

        // 随机选择一个省份（如果配置了多个省份）
        String selectedProvince = provinces.get(new Random().nextInt(provinces.size()));
        log.info("资方 {} 使用配置省份: {}", bank, selectedProvince);
        return selectedProvince;
    }

    /**
     * 随机获取指定省份的匹配 IP 和 GPS（同一个城市）
     *
     * @param province 省份名称
     * @return Map 包含 province, city, ip, gps(包含lat, lng, address)
     */
    public Map<String, Object> getRandomIpAndGpsByProvince(String province) {
        if (province == null || province.trim().isEmpty()) {
            log.warn("省份参数为空");
            return null;
        }

        try {
            // 1. 获取省份下的所有城市
            Set<String> cities = getCitiesByProvince(province);
            if (cities == null || cities.isEmpty()) {
                log.warn("省份 {} 没有城市数据", province);
                return null;
            }

            // 2. 过滤出同时有 IP 和 GPS 数据的城市
            List<String> validCities = new ArrayList<>();
            for (String city : cities) {
                String ipKey = IP_GEO_KEY_PREFIX + province + ":" + city;
                String gpsKey = GPS_GEO_KEY_PREFIX + province + ":" + city;

                // 检查该城市是否同时有 IP 和 GPS 数据
                Boolean hasIp = redisClient.getRedisOps().hasKey(ipKey);
                Boolean hasGps = redisClient.getRedisOps().hasKey(gpsKey);

                if (Boolean.TRUE.equals(hasIp) && Boolean.TRUE.equals(hasGps)) {
                    validCities.add(city);
                }
            }

            if (validCities.isEmpty()) {
                log.warn("省份 {} 没有同时包含 IP 和 GPS 数据的城市", province);
                return null;
            }

            // 3. 从有效城市中随机选择一个
            String randomCity = getRandomElement(new HashSet<>(validCities));
            if (randomCity == null) {
                log.warn("省份 {} 随机选择城市失败", province);
                return null;
            }

            // 3. 从该城市随机获取 IP 和 GPS
            String ipKey = IP_GEO_KEY_PREFIX + province + ":" + randomCity;
            String gpsKey = GPS_GEO_KEY_PREFIX + province + ":" + randomCity;

            String ipJson = redisClient.getRedisOps().opsForSet().randomMember(ipKey);
            String gpsJson = redisClient.getRedisOps().opsForSet().randomMember(gpsKey);

            // 解析 IP 数据为完整的 Map
            Map<String, Object> ipMap = ipJson != null ? JSON.parseObject(ipJson, Map.class) : null;

            // 解析 GPS 数据为完整的 Map
            Map<String, Object> gpsMap = gpsJson != null ? JSON.parseObject(gpsJson, Map.class) : null;
            String gpsAddress = gpsMap != null ? (String) gpsMap.get("address") : null;

            Map<String, Object> result = new HashMap<>();
            result.put(RESULT_KEY_PROVINCE, province);
            result.put(RESULT_KEY_CITY, randomCity);
            result.put(RESULT_KEY_IP, ipMap);  // 返回完整的 IP Map
            result.put(RESULT_KEY_GPS, gpsMap);
            result.put(RESULT_KEY_GPS_ADDRESS, gpsAddress);

            log.info("获取地理数据成功, province={}, city={}, ip={}", province, randomCity, ipMap);
            return result;

        } catch (Exception e) {
            log.error("获取地理数据失败, province={}", province, e);
            return null;
        }
    }

    /**
     * 获取指定省份的所有城市列表
     */
    private Set<String> getCitiesByProvince(String province) {
        String cityListKey = CITY_LIST_KEY_PREFIX + province;
        return redisClient.getRedisOps().opsForSet().members(cityListKey);
    }

    /**
     * 从 Set 中随机选择一个元素
     */
    private <T> T getRandomElement(Set<T> set) {
        if (set == null || set.isEmpty()) {
            return null;
        }
        int randomIndex = new Random().nextInt(set.size());
        int i = 0;
        for (T element : set) {
            if (i == randomIndex) {
                return element;
            }
            i++;
        }
        return null;
    }
}
