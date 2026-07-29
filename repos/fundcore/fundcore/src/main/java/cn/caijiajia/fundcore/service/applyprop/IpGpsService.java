package cn.caijiajia.fundcore.service.applyprop;


import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.GpsRangeBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.rediskey.RedisKey;
import cn.caijiajia.fundcore.feign.obtiandata.resp.device.DeviceDetailResp;
import cn.caijiajia.fundcore.bo.ProvinceDataLoadBo;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 授信申请/放款申请属性字段:ip+gps
 *
 * @author ：liugaochao
 * @desc ：加载ip以及gps信息
 * @date ：2025/12/31
 *
 * Redis存储结构示例
 * - 城市列表: fundcore:province:辽宁省:cities ---  cities set 集合
 * - GPS信息: fundcore:province:辽宁省:沈阳市:gps---JSONObject.toJSONString(gpsMap)
 * - IP列表: fundcore:province:辽宁省:沈阳市:ip---  ipSet  set 集合
 *
 */
@Slf4j
@Service
public class IpGpsService {

    @Autowired
    private RedisSerivce redisService;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private Configs configs;

    /**
     * 加载城市列表
     * @param loadBo 数据加载参数
     */
    /**
     * @param province 省份
     * @param gpsCitySet gps 城市列表
     * @param ipCitySet ip 城市列表
     */
    public void loadCityData(String province, Set<String> gpsCitySet, Set<String> ipCitySet) {
        // 存储城市列表 key
        String citiesKey = String.format(RedisKey.PROVINCE_CITIES, province);

        //gps城市列表为空
        if (CollectionUtils.isEmpty(gpsCitySet)) {
            for(String city: ipCitySet ) {
                redisService.setSetKeyValue(citiesKey, city);
            }
            log.info("已存储省份{}的城市列表，redis中共{}个城市: {}", province, redisService.getSetSize(citiesKey), ipCitySet.toString());
            return;
        }

        //ip城市列表为空
        if (CollectionUtils.isEmpty(ipCitySet)) {
            for(String city: gpsCitySet ) {
                redisService.setSetKeyValue(citiesKey, city);
            }
            log.info("已存储省份{}的城市列表，redis中共{}个城市: {}", province, redisService.getSetSize(citiesKey), gpsCitySet);
            return;
        }

        // 求交集：ipCitySet 与 ipCitySet的交集
        Set<String> intersection = new HashSet<>(gpsCitySet);
        intersection.retainAll(ipCitySet);
        for(String city: intersection ) {
            redisService.setSetKeyValue(citiesKey, city);
        }
        log.info("已存储省份{}的城市列表，redis中共{}个城市: {}", province, redisService.getSetSize(citiesKey), intersection);
    }

    /**
     * 加载GPS数据
     * @param loadBo 数据加载参数
     */
    public Set<String> loadGpsData(ProvinceDataLoadBo loadBo) throws Exception {
        log.info("开始加载省份{}的GPS数据", loadBo.getProvince());

        // 城市列表
        Set<String> citySet = new HashSet<>();

        InputStream inputStream = getInputStream(loadBo, loadBo.getGpsFilePath());
        List<List<String>> dataList = EasyExcelUtil.readExcelWithStringList(inputStream, ExcelTypeEnum.XLSX);

        if (dataList == null || dataList.isEmpty()) {
            log.warn("GPS数据文件为空");
            return citySet;
        }

        // 跳过表头，dataList已经忽略了表头
        for (int i = 0; i < dataList.size(); i++) {
            List<String> row = dataList.get(i);

            if (row == null || row.size() < 5) {
                log.warn("GPS数据第{}行格式不正确，跳过", i + 1);
                continue;
            }

            String city = row.get(0);
            if (StringUtils.isBlank(city)) {
                log.warn("GPS数据第{}行城市名为空，跳过", i + 1);
                continue;
            }

            citySet.add(city);

            // 存储GPS信息
            GpsRangeBo gpsRangeBo = new GpsRangeBo();
            //经度
            gpsRangeBo.setLongitudeMin(row.get(1));
            gpsRangeBo.setLongitudeMax(row.get(2));
            //纬度
            gpsRangeBo.setLatitudeMin(row.get(3));
            gpsRangeBo.setLatitudeMax(row.get(4));
            gpsRangeBo.setCity(city);

            String gpsKey = String.format(RedisKey.PROVINCE_CITY_GPS, loadBo.getProvince(), city);
            redisService.set(gpsKey, JSONObject.toJSONString(gpsRangeBo));

            log.info("已存储城市GPS数据: gpsKey={}, GpsRangeBoInfo={}", gpsKey, gpsRangeBo);
        }
        return citySet;
    }

    /**
     * 加载IP数据
     * @param loadBo 数据加载参数
     */
    public Set<String> loadIpData(ProvinceDataLoadBo loadBo) throws Exception {
        log.info("开始加载省份{}的IP数据", loadBo.getProvince());
        // 城市列表
        InputStream inputStream = getInputStream(loadBo, loadBo.getIpFilePath());
        List<List<String>> dataList = EasyExcelUtil.readExcelWithStringList(inputStream, ExcelTypeEnum.XLSX);

        if (dataList == null || dataList.isEmpty()) {
            log.warn("IP数据文件为空");
            return new HashSet<>();
        }

        // 按城市分组的IP列表
        Map<String, List<String>> cityIpMap = new HashMap<>();

        // 跳过表头，dataList已经忽略了表头
        for (int i = 0; i < dataList.size(); i++) {
            List<String> row = dataList.get(i);

            if (row == null || row.size() < 4) {
                log.warn("IP数据第{}行格式不正确，跳过", i + 1);
                continue;
            }

            // C0列（索引0）：IP
            String ip = row.get(0);
            // C3列（索引1）：城市
            String city = row.get(1);

            if (StringUtils.isBlank(ip)) {
                log.warn("IP数据第{}行IP为空，跳过", i + 1);
                continue;
            }

            if (StringUtils.isBlank(city)) {
                log.warn("IP数据第{}行城市名为空，跳过", i + 1);
                continue;
            }

            String ipKey = String.format(RedisKey.PROVINCE_CITY_IP, loadBo.getProvince(), city);
            redisService.setSetKeyValue(ipKey, ip);

            // 按城市分组
            cityIpMap.computeIfAbsent(city, k -> new ArrayList<>()).add(ip);
        }

        // 核对一下存入的数据是否有差异
        for (Map.Entry<String, List<String>> entry : cityIpMap.entrySet()) {
            String city = entry.getKey();
            List<String> ipList = entry.getValue();

            String ipKey = String.format(RedisKey.PROVINCE_CITY_IP, loadBo.getProvince(), city);
            Long redisSize = redisService.getSetSize(ipKey);

            log.info("已存储城市IP数据: province={}, city={}, ip数量={}, redis存入ip数量={}", loadBo.getProvince(), city, ipList.size(), redisSize);
        }

        return cityIpMap.keySet();
    }

    /**
     * 获取输入流
     * @param loadBo   数据加载参数
     * @param filePath 文件路径
     * @return 输入流
     * @throws Exception 异常
     */
    private InputStream getInputStream(ProvinceDataLoadBo loadBo, String filePath) throws Exception {
        if (loadBo.isFromOss()) {
            // 从OSS读取
            log.info("从OSS读取文件: bucket={}, filePath={}", loadBo.getBucketName(), filePath);
            return s3Service.downloadFile(loadBo.getBucketName(), filePath);
        } else {
            // 从resources读取
            log.info("从resources目录读取文件: {}", filePath);
            ClassPathResource resource = new ClassPathResource(filePath);
            return resource.getInputStream();
        }
    }


    /**
     * 授信申请之前，漂洗一下ip以及gps
     * @param lendTransBo lendTransBo
     */
    public Map<String,String> resetIpOrGps(LendTransBo lendTransBo) {
        Map<String,String> randomPropMap = new HashMap<>();
        Map<String, Map<String,List<String>>> fundIpGpsReset = configs.getFundIpGpsReset();
        if (fundIpGpsReset == null || fundIpGpsReset.isEmpty()) {
            return randomPropMap;
        }
        Map<String,List<String>> resetPropMap = fundIpGpsReset.get(lendTransBo.getBank());
        if (resetPropMap == null || resetPropMap.isEmpty()) {
            return randomPropMap;
        }

        //重置一些属性字段
        for(String key : resetPropMap.keySet()) {
            if ("IPAndGPS".equals(key)) {
                List<String> provinceList = resetPropMap.get("IPAndGPS");
                String randomProvince = provinceList.get(new Random().nextInt(provinceList.size()));
                //存储城市列表的key,比如:fundcore:province:辽宁省:cities
                String citiesKey = String.format(RedisKey.PROVINCE_CITIES, randomProvince);
                //从省份下面的城市列表里面随机取出一个城市,比如：沈阳市
                String randomCity = redisService.randomMemberFromSet(citiesKey);
                if (StringUtils.isBlank(randomCity)) {
                    log.info("从redis随机取省份下面城市失败,province: {}", randomProvince);
                    return randomPropMap;
                }
                if (Objects.isNull(lendTransBo.getDataJson())) {
                    return randomPropMap;
                }
                //GPS 重置
                resetGps(lendTransBo, randomProvince,randomCity, randomPropMap);
                //IP 重置
                resetIp(lendTransBo, randomProvince,randomCity, randomPropMap);
            }
        }
        return randomPropMap;
    }

    /**
     * ip重置
     * @param lendTransBo 放款transBo
     * @param randomProvince 随机省份
     * @param randomCity 随机城市
     * @param randomPropMap 存放随机生成的数据
     */
    private void resetIp(LendTransBo lendTransBo, String randomProvince, String randomCity,Map<String,String> randomPropMap) {
        DeviceDetailResp deviceDetailResp;
        //ip相关信息存放在这里
        JSONObject deviceDetailJson = lendTransBo.getDataJson().getJSONObject("deviceDetailResp");
        if (deviceDetailJson == null) {
            deviceDetailResp = new DeviceDetailResp();
        } else {
            deviceDetailResp = JSONObject.parseObject(JSONObject.toJSONString(deviceDetailJson), DeviceDetailResp.class);
        }
        //从沈阳市的ip集合里面随机取出一个ip地址  fundcore:province:辽宁省:沈阳市:ip
        String ipKey = String.format(RedisKey.PROVINCE_CITY_IP, randomProvince, randomCity);
        String randomIp = redisService.randomMemberFromSet(ipKey);
        deviceDetailResp.setClientIp(randomIp);

        //另外,振兴脚本里面如果有 ipv6ProxyCodeMap,则会使用ipv6ProxyCodeMap 里面的ip信息
        JSONObject ipv6ProxyCodeMap = lendTransBo.getDataJson().getJSONObject("ipv6ProxyCodeMap");
        if (ipv6ProxyCodeMap != null) {
            ipv6ProxyCodeMap.remove("7");
        }

        log.info("重置ip信息, ipKey:{}, randomIp: {}", ipKey, randomIp);
        //重置ip信息
        lendTransBo.getDataJson().put("ip", randomIp);
        lendTransBo.getDataJson().put("ipv6ProxyCodeMap", ipv6ProxyCodeMap);
        lendTransBo.getDataJson().put("deviceDetailResp", deviceDetailResp);
        randomPropMap.put("randomIp", randomIp);
    }

    /**
     * GPS 重置
     * @param lendTransBo 放款transBo
     * @param randomProvince 随机省份
     * @param randomCity 随机城市
     * @param randomPropMap 存放随机生成的数据
     */
    private void resetGps(LendTransBo lendTransBo, String randomProvince, String randomCity,Map<String,String> randomPropMap) {
        //取出沈阳市的GPS经纬度的范围  fundcore:province:辽宁省:沈阳市:gps
        String gpsKey = String.format(RedisKey.PROVINCE_CITY_GPS, randomProvince, randomCity);
        String gpsInfo = redisService.get(gpsKey);
        GpsRangeBo gpsRangeBo = JSONObject.parseObject(gpsInfo, GpsRangeBo.class);

        //meridian-经线
        BigDecimal minMeridian = new BigDecimal(gpsRangeBo.getLongitudeMin());
        BigDecimal maxMeridian = new BigDecimal(gpsRangeBo.getLongitudeMax());
        BigDecimal randomMeridian = getRandomBigDecimalInClosedRange(minMeridian, maxMeridian, 6);
        //parallel-纬线
        BigDecimal minParallel = new BigDecimal(gpsRangeBo.getLatitudeMin());
        BigDecimal maxParallel = new BigDecimal(gpsRangeBo.getLatitudeMax());
        BigDecimal randomParallel = getRandomBigDecimalInClosedRange(minParallel, maxParallel, 6);

        log.info("重置gps信息,gpsKey:{}, 经度meridian: {}, 纬度parallel: {}", gpsKey, randomMeridian, randomParallel);
        lendTransBo.getDataJson().put("meridian",randomMeridian.toString());
        lendTransBo.getDataJson().put("parallel",randomParallel.toString());

        randomPropMap.put("meridian", randomMeridian.toString());
        randomPropMap.put("parallel", randomParallel.toString());
    }

    /**
     * 在 [min, max] 范围内生成一个随机的 BigDecimal 数值（闭区间）
     * @param min   最小值（包含）
     * @param max   最大值（包含）
     * @param scale 保留的小数位数
     * @return 随机生成的 BigDecimal
     */
    private BigDecimal getRandomBigDecimalInClosedRange(BigDecimal min, BigDecimal max, int scale) {
        if (min.compareTo(max) > 0) {
            throw new IllegalArgumentException("max must be greater than or equal to min");
        }
        if (min.compareTo(max) == 0) {
            return min.setScale(scale, RoundingMode.HALF_UP);
        }

        Random random = new Random();
        // 微调 max，使其变为 max + 1ulp（最小单位），从而在 [min, max+ε) 中取值时能覆盖 max
        // 根据 scale=6，最小单位是 1e-6
        BigDecimal step = new BigDecimal("0.000001");
        BigDecimal adjustedMax = max.add(step);

        BigDecimal range = adjustedMax.subtract(min);
        // [0.0, 1.0)
        double d = random.nextDouble();
        BigDecimal result = min.add(range.multiply(BigDecimal.valueOf(d)));

        // 四舍五入到指定位数，并确保不超过原 max（可选校验）
        result = result.setScale(scale, RoundingMode.HALF_UP);
        if (result.compareTo(max) > 0) {
            // 防止因浮点误差略微超限
            result = max;
        }

        return result;
    }

    /**
     * 放款申请的时候,需要取出授信时存入到facts中的数据
     * 重置ip以及gps
     * @param lendTransBo lendTransBo
     * @param facts facts
     */
    public void resetIpOrGpsFromFacts(LendTransBo lendTransBo, Map<String, Object> facts) {
        if (Objects.isNull(lendTransBo.getDataJson())) {
            return;
        }
        if (facts == null || facts.isEmpty()) {
            return;
        }
        Object randomIpGpsObj = facts.get("randomIpGpsMap");
        if (randomIpGpsObj ==  null) {
            return;
        }
        //从facts中取出数据重置
        try {
            Map randomIpGpsMap = JSON.parseObject(JSON.toJSONString(randomIpGpsObj), Map.class);
            if (randomIpGpsMap.isEmpty()) {
                return;
            }

            lendTransBo.getDataJson().put("meridian",randomIpGpsMap.get("meridian"));
            lendTransBo.getDataJson().put("parallel",randomIpGpsMap.get("parallel"));

            //ip相关信息存放在这里
            DeviceDetailResp deviceDetailResp;
            JSONObject deviceDetailJson = lendTransBo.getDataJson().getJSONObject("deviceDetailResp");
            if (deviceDetailJson == null) {
                deviceDetailResp = new DeviceDetailResp();
            } else {
                deviceDetailResp = JSONObject.parseObject(JSONObject.toJSONString(deviceDetailJson), DeviceDetailResp.class);
            }
            deviceDetailResp.setClientIp(randomIpGpsMap.get("randomIp").toString());
            //另外,振兴脚本里面如果有 ipv6ProxyCodeMap,则会使用ipv6ProxyCodeMap 里面的ip信息
            JSONObject ipv6ProxyCodeMap = lendTransBo.getDataJson().getJSONObject("ipv6ProxyCodeMap");
            if (ipv6ProxyCodeMap != null) {
                ipv6ProxyCodeMap.remove("7");
            }
            //重置ip信息
            lendTransBo.getDataJson().put("ip", randomIpGpsMap.get("randomIp").toString());
            lendTransBo.getDataJson().put("ipv6ProxyCodeMap", ipv6ProxyCodeMap);
            lendTransBo.getDataJson().put("deviceDetailResp", deviceDetailResp);
        } catch (Exception e) {
            log.error("放款从facts中取出数据失败,lendTransBo={}, facts={}", lendTransBo.getDataJson().toJSONString(), facts);
        }
    }
}
