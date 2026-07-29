package cn.caijiajia.customercenter.customer.service.district;

import cn.caijiajia.customercenter.customer.bo.CustomerAddressParserConfig;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.DistrictAreaChangeInfo;
import cn.caijiajia.customercenter.customer.po.DistrictAreaInfo;
import cn.caijiajia.customercenter.customer.repository.DistrictAreaChangeInfoRepo;
import cn.caijiajia.customercenter.customer.repository.DistrictAreaInfoRepo;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.rabbitmq.utils.Md5Utils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.convert.DurationStyle;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * 行政区处理service
 * 将行政区的表根据
 * 省市区
 * 省区
 * 省市
 * 市区等排列，存储到内存中
 * <p>
 * 总共600KB左右
 * <p>
 * 全国一共34个省级行政区，23个省，4个直辖市，2个特别行政区，5个自治区
 *
 * @author 黄士民
 * @date 2024/5/30 11:28
 */
@Slf4j
@Service
public class DistrictAreaService extends Thread implements InitializingBean {


    @Autowired
    private DistrictAreaInfoRepo districtAreaInfoRepo;

    @Autowired
    private DistrictAreaChangeInfoRepo districtAreaChangeInfoRepo;

    @Autowired
    private CustomerConfigs configs;

    /**
     * 读写锁，确保缓存读写安全
     * 刷新缓存时禁止读取数据
     * 读取数据时禁止写入数据
     */
    // 行政区信息表（district_area_info）的锁
    protected final ReentrantReadWriteLock districtAreaLock = new ReentrantReadWriteLock();

    /**
     * 省市区的名称锁
     */
    protected final ReentrantReadWriteLock uniqAreaNameIndexRwLock = new ReentrantReadWriteLock();

    /**
     * 行政区划分变更表（district_area_change_info）的锁
     */
    protected final ReentrantReadWriteLock districtAreaChangeLock = new ReentrantReadWriteLock();

    /**
     * 区域信息索引
     */
    protected static final Map<String, AreaData> districtArea = new HashMap<>();

    /**
     * 市信息
     */
    protected static final AtomicReference<List<City>> cityList = new AtomicReference<>();

    /**
     * 县区信息
     */
    protected static final AtomicReference<List<District>> districtList = new AtomicReference<>();

    /**
     * 省份名称索引（前两个字符）
     */
    protected static final Map<String, List<Province>> provinceNameIndexMap = new HashMap<>();

    /**
     * 一般情况下，省市区名称不会有重复的，这边的map就是存放省市区名称的，key就是uniq_名称
     */
    protected static final Map<String, AreaData> uniqAreaNameIndexs = new HashMap<>();

    /**
     * 将省市区进行组装后填充的map
     */
    protected static final Map<String, DistrictAreaChangeInfo> districtAreaChange = new HashMap<>();

    private volatile boolean canRefresh = true;

    protected volatile String lastAllDistrictAreaInfosMd5 = "NONE";

    /**
     * 行政区变更的md5
     */
    protected volatile String lastAllDistrictAreaChangeInfosMd5 = "NONE";

    /**
     * 直辖市
     */
    private static final List<String> municipality = Arrays.asList("上海市", "北京市", "重庆市", "天津市");

    /**
     * 省直辖县：全国一共有29个省直辖县，其中河南1个，湖北4个，海南15个，新疆9个
     * 城市用省直辖县填充
     */
    private static final Map<String, List<String>> provincialCounties = new HashMap<>();

    static {
        provincialCounties.put("河南省", Collections.singletonList("济源市"));
        provincialCounties.put("湖北省", Arrays.asList("仙桃市", "潜江市", "天门市", "神农架林区"));
        provincialCounties.put("海南省", Arrays.asList("五指山市", "文昌市", "琼海市", "万宁市", "东方市", "定安县", "屯昌县", "澄迈县", "临高县", "琼中黎族苗族自治县", "保亭黎族苗族自治县", "白沙黎族自治县", "昌江黎族自治县", "乐东黎族自治县", "陵水黎族自治县"));
        provincialCounties.put("新疆维吾尔自治区", Arrays.asList("石河子市", "阿拉尔市", "图木舒克市", "五家渠市", "北屯市", "铁门关市", "双河市", "可克达拉市", "昆玉市", "胡杨河市", "新星市"));
    }

    @Override
    public void run() {

        while (this.canRefresh) {
            // 开始处理行政区变更的数据
            refreshDistrictAreaChange();
            // 开始处理行政区全量数据
            refreshDistrictArea();
            // 计算下次刷新的时机
            CustomerAddressParserConfig customerAddressParserConfig = configs.getCustomerAddressParserConfig();
            if (EnvUtil.isLocal()) {
                customerAddressParserConfig.setCacheRefreshDuration("30s");
                customerAddressParserConfig.setCacheRefreshOffsetSeconds(10);
            }
            // 分散刷新时机
            Duration fixedRate = DurationStyle.detectAndParse(customerAddressParserConfig.getCacheRefreshDuration());
            int fixedRateOffsetSeconds = customerAddressParserConfig.getCacheRefreshOffsetSeconds();
            long fixedRateSec = fixedRate.getSeconds();
            if (fixedRateOffsetSeconds > 0) {
                int randomSec = ThreadLocalRandom.current().nextInt(0, fixedRateOffsetSeconds * 2);
                fixedRateSec += randomSec - fixedRateOffsetSeconds;
            }

            // 休眠
            try {
                sleep(Duration.ofSeconds(fixedRateSec).toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                this.canRefresh = false;
            }
        }
    }


    /**
     * 初始化
     */
    @Override
    public void afterPropertiesSet() {
        this.setName("refreshDistrictAreaCache");
        this.start();
    }

    /**
     * 释放资源
     */
    @PreDestroy
    public void shutdown() {
        this.canRefresh = false;
        this.interrupt();
    }


    /**
     * 开始刷新有过变更的行政区信息
     */
    public void refreshDistrictAreaChange() {
        // 查找所有发生过变更的行政区信息
        List<DistrictAreaChangeInfo> districtAreaChangeInfoRepoAll = getAllDistrictAreaChangeInfos();
        if (CollectionUtils.isNotEmpty(districtAreaChangeInfoRepoAll)) {

            Map<String, DistrictAreaChangeInfo> districtAreaChangeInfoMap = new HashMap<>(districtAreaChangeInfoRepoAll.size());
            districtAreaChangeInfoRepoAll.forEach(v -> districtAreaChangeInfoMap.put(v.getCode(), v));

            // 将发生变更的行政区放到内存中
            try {
                districtAreaChangeLock.writeLock().lock();
                districtAreaChange.clear();
                districtAreaChange.putAll(districtAreaChangeInfoMap);
                log.info("刷新变更的行政区成功，size = {}", districtAreaChange.size());
            } finally {
                districtAreaChangeLock.writeLock().unlock();
            }
        }
    }

    /**
     * 获取全量变更的行政区数据，判断和上下文中lastAllDistrictAreaChangeInfosMd5，是否一致，一致代表数据没有发生过变更
     *
     * @return 返回行政区数据
     */
    private List<DistrictAreaChangeInfo> getAllDistrictAreaChangeInfos() {
        List<DistrictAreaChangeInfo> allDistrictAreaChangeInfos = districtAreaChangeInfoRepo.findAllDistrictAreaChangeInfos();
        byte[] bytes = objectToByteArray(allDistrictAreaChangeInfos);
        if (Objects.isNull(bytes) || bytes.length == 0) {
            return allDistrictAreaChangeInfos;
        }

        // 计算数据md5
        String md5 = Md5Utils.md5AsBase64(bytes);
        if (Objects.equals(md5, lastAllDistrictAreaChangeInfosMd5) && !districtAreaChange.isEmpty()) {
            allDistrictAreaChangeInfos.clear();
            return Collections.emptyList();
        } else {
            log.info("lastAllDistrictAreaChangeInfosMd5 is {} , current md5 : {}", lastAllDistrictAreaChangeInfosMd5, md5);
            lastAllDistrictAreaChangeInfosMd5 = md5;
        }
        return allDistrictAreaChangeInfos;
    }


    @SneakyThrows
    protected byte[] objectToByteArray(Object obj) {
        byte[] bytes;
        ObjectOutputStream objectOutputStream = null;
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            objectOutputStream = new ObjectOutputStream(byteArrayOutputStream);
            objectOutputStream.writeObject(obj);
            bytes = byteArrayOutputStream.toByteArray();
        } finally {
            if (Objects.nonNull(objectOutputStream)) {
                objectOutputStream.close();
            }
        }
        return bytes;
    }

    /**
     * 取全量的行政区数据，跟上下文的md5做判断是否一致，一致代表无变化，无需重新加载
     *
     * @return 返回全量的数据
     */
    private List<DistrictAreaInfo> getAllDistrictAreaInfos() {
        List<DistrictAreaInfo> allDistrictAreaInfos = findAllDistrictAreaInfos();
        byte[] bytes = objectToByteArray(allDistrictAreaInfos);
        if (Objects.isNull(bytes) || bytes.length == 0) {
            return allDistrictAreaInfos;
        }

        // 计算数据md5
        String md5 = Md5Utils.md5AsBase64(bytes);
        if (Objects.equals(md5, lastAllDistrictAreaInfosMd5) && !districtArea.isEmpty()) {
            allDistrictAreaInfos.clear();
            return Collections.emptyList();
        } else {
            log.info("lastAllDistrictAreaInfosMd5 is {} , current md5 : {}", lastAllDistrictAreaInfosMd5, md5);
            lastAllDistrictAreaInfosMd5 = md5;
        }
        return allDistrictAreaInfos;
    }

    /**
     * 查询所有的行政区划分信息，如果发生了异常兜底使用本地配置文件里的数据
     *
     * @return 行政区信息
     */
    private List<DistrictAreaInfo> findAllDistrictAreaInfos() {
        try {
            List<DistrictAreaInfo> allDistrictAreaInfos = districtAreaInfoRepo.findAllDistrictAreaInfos();
            if (CollectionUtils.isNotEmpty(allDistrictAreaInfos)) {
                return allDistrictAreaInfos;
            }
        } catch (Exception exception) {
            // 读本地
            return findLocalDistrictAreaInfos();
        }
        // 读本地
        return findLocalDistrictAreaInfos();
    }

    /**
     * 读取本地districtcode.properties的行政区信息
     *
     * @return
     */
    private List<DistrictAreaInfo> findLocalDistrictAreaInfos() {
        try {
            Properties properties = new Properties();
            properties.load(getClass().getClassLoader().getResourceAsStream("districtcode.properties"));

            List<DistrictAreaInfo> objects = new ArrayList<>();

            properties.forEach((code, name) -> {
                DistrictAreaInfo districtAreaInfo = new DistrictAreaInfo();
                if (code.toString().length() != 6) {
                    log.warn("错误的districtAreaCode : {}", code);
                    return;
                }
                if (Objects.equals("0000", code.toString().substring(2, 6))) {
                    districtAreaInfo.setDistrict("PROVINCE");
                } else if (Objects.equals("00", code.toString().substring(4, 6))) {
                    districtAreaInfo.setCodeType("CITY");
                    districtAreaInfo.setParentCode(String.format("%s0000", code.toString().substring(0, 2)));
                } else {
                    districtAreaInfo.setCodeType("AREA");
                    districtAreaInfo.setParentCode(String.format("%s00", code.toString().substring(0, 4)));
                }
                districtAreaInfo.setCode(code.toString());
                districtAreaInfo.setDistrict(name.toString());
                objects.add(districtAreaInfo);
            });
            return objects;
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    /**
     * 刷新行政区
     * 1.优先将全量数据按照省市区三种格式进行拆分，放到对应的map中
     * 2.将城市关联到对应的省份
     * 3.将县区关联到上属的省市
     * 4.地区的名称是唯一的，唯一名称的命名规则为uniq_pcd这种类型作为key
     * 将省份的名称放进map
     * 将省市名称、市名称放到map
     * 将省市区名称、省区、市区名称、区名称放进map
     * 5. 将uniq开头的放到省市区名称的map中
     * 6. 将剩余的其他pcd开头的放进行政区map中
     */
    public void refreshDistrictArea() {
        List<DistrictAreaInfo> allDistrictAreaInfos = getAllDistrictAreaInfos();

        if (CollectionUtils.isNotEmpty(allDistrictAreaInfos)) {
            // 省份
            Map<String, Province> provinceMap = new HashMap<>();
            // 城市
            Map<String, City> cityMap = new HashMap<>();
            // 县区
            Map<String, District> districtMap = new HashMap<>();

            // 将表中的数据按照省市区进行拆分，填充到对应的map中
            buildProvinceCityDistrictMap(allDistrictAreaInfos, provinceMap, cityMap, districtMap);

        }
    }

    private void refreshDistrictAreaIndexs(Map<String, AreaData> districtAreaMap, Map<String, List<Province>> provinceName2IndexMap) {
        districtAreaLock.writeLock().lock();
        try {
            districtArea.clear();
            provinceNameIndexMap.clear();
            districtArea.putAll(districtAreaMap);
            provinceNameIndexMap.putAll(provinceName2IndexMap);
        } finally {
            districtAreaLock.writeLock().unlock();
        }
        districtAreaMap.clear();
        provinceName2IndexMap.clear();
    }

    /**
     * 根据地址名称进行省市区拆分
     *
     * @param districtAreaMap
     */
    private void refreshUniqAreaNameIndexs(Map<String, AreaData> districtAreaMap) {
        // 省份覆盖城市，城市覆盖地区
        Map<String, AreaData> newUniqAreaNameIndexs = new TreeMap<>();
        districtAreaMap.forEach((key, areaData) -> {
            // 县区的名称
            if (key.startsWith("uniq_d_")) {
                AreaData parent = areaData.getParent();
                List<String> districtNames = areaData.getOtherNames();
                List<String> cityNames = parent.getOtherNames();
                uniqCityDistrict(newUniqAreaNameIndexs, cityNames, districtNames, areaData);
            }

            // 城市的名称
            if (key.startsWith("uniq_c_")) {
                AreaData parent = areaData.getParent();
                List<String> cityNames = areaData.getOtherNames();
                List<String> pNames = parent.getOtherNames();
                uniqProvinceCity(newUniqAreaNameIndexs, pNames, cityNames, areaData);
            }

            // 省份的名称
            if (key.startsWith("uniq_p_")) {
                List<String> provinceNames = areaData.getOtherNames();
                provinceNames.forEach(pName -> {
                    String simpleProvinceName = lastReplace(pName, "省", "市", "特别行政区", "自治区");
                    newUniqAreaNameIndexs.put(String.format("9_%s", simpleProvinceName), areaData);
                });
            }
        });

        updateUniqAreaNameIndexs(newUniqAreaNameIndexs);
    }

    /**
     * 以新疆维吾尔自治区吐鲁番市为例
     * <p>
     * 保存三份数据
     * 6_吐鲁番
     * 1_新疆维吾尔自治区吐鲁番
     * 3_新疆维吾尔吐鲁番
     *
     * @param newUniqAreaNameIndexs 唯一地区名称组成的Map
     * @param pNames                省份名称
     * @param cityNames             城市名称
     * @param areaData              具体的地址信息
     */
    private void uniqProvinceCity(Map<String, AreaData> newUniqAreaNameIndexs, List<String> pNames, List<String> cityNames, AreaData areaData) {
        pNames.forEach(pName -> {
            String simpleProvinceName = lastReplace(pName, "省", "市", "特别行政区", "自治区");
            cityNames.forEach(cName -> {
                String simpleCityName = lastReplace(cName, "市", "地区", "自治州", "盟");
                newUniqAreaNameIndexs.put(String.format("6_%s", simpleCityName), areaData);
                // 省+城市
                newUniqAreaNameIndexs.put(String.format("1_%s%s", pName, simpleCityName), areaData);
                newUniqAreaNameIndexs.put(String.format("3_%s%s", simpleProvinceName, simpleCityName), areaData);
            });
        });
    }

    /**
     * 以鸡西市城子河区为例
     * <p>
     * 保存三份数据
     * 5_城子河
     * 2_鸡西市城子河
     * 4_鸡西城子河
     *
     * @param newUniqAreaNameIndexs 唯一地区名称组成的Map
     * @param cityNames             城市名称
     * @param districtNames         县区名称
     * @param areaData              具体的地址信息
     */
    private void uniqCityDistrict(Map<String, AreaData> newUniqAreaNameIndexs, List<String> cityNames, List<String> districtNames, AreaData areaData) {
        cityNames.forEach(cityName -> {
            String simpleCityName = lastReplace(cityName, "市", "地区", "自治州", "盟");
            districtNames.forEach(districtName -> {
                // 去除后缀
                String simpleDistrictName = lastReplace(districtName, "县", "区", "市", "左旗", "右旗");
                newUniqAreaNameIndexs.put(String.format("5_%s", simpleDistrictName), areaData);
                // 城市 + 区县
                newUniqAreaNameIndexs.put(String.format("2_%s%s", cityName, simpleDistrictName), areaData);
                newUniqAreaNameIndexs.put(String.format("4_%s%s", simpleCityName, simpleDistrictName), areaData);
            });
        });

    }

    /**
     * 将最新解析的省市区名称key放到上下文中
     *
     * @param newUniqAreaNameIndexs 省市区名称唯一的map
     */
    private void updateUniqAreaNameIndexs(Map<String, AreaData> newUniqAreaNameIndexs) {
        uniqAreaNameIndexRwLock.writeLock().lock();
        try {
            uniqAreaNameIndexs.clear();
            uniqAreaNameIndexs.putAll(newUniqAreaNameIndexs);
        } finally {
            uniqAreaNameIndexRwLock.writeLock().unlock();
        }
        newUniqAreaNameIndexs.clear();
    }

    private String lastReplace(String key, String... replaces) {
        if (key.length() <= 2) {
            return key;
        }
        for (String replace : replaces) {
            int lastIndexOf = key.lastIndexOf(replace);
            if (lastIndexOf > 0) {
                key = key.substring(0, lastIndexOf);
                return key;
            }
        }
        return key;
    }

    /**
     * key为pcd_省份城市县区名称/uniq_d_县区名称，value是具体的县区信息
     * 例：浙江省绍兴市上虞市
     * 按照省市区、省区、市区三个拼接保存
     *
     * @param districtMap
     * @param uniqNameKeys
     * @param districtAreaMap
     */
    private void districtIndexs(Map<String, District> districtMap, Set<String> uniqNameKeys, Map<String, AreaData> districtAreaMap) {
        districtMap.forEach((code, district) -> {
            List<String> provinceNames = district.getProvince().getOtherNames();
            List<String> cityNames = district.getCity().getOtherNames();
            List<String> districtNames = district.getOtherNames();

            // 依次遍历，省份->城市->县区
            provinceNames.forEach(provinceName -> {
                cityNames.forEach(cityName -> {
                    districtNames.forEach(districtName -> {
                        computeIfAbsent(districtAreaMap, String.format("pcd_%s_%s_%s", provinceName, cityName, districtName), district);
                        computeIfAbsent(districtAreaMap, String.format("pd_%s_%s", provinceName, districtName), district);
                        computeIfAbsent(districtAreaMap, String.format("cd_%s_%s", cityName, districtName), district);

                        // 唯一县区名称
                        String uniqDistrictNameKey = String.format("uniq_d_%s", districtName);
                        if (districtAreaMap.containsKey(uniqDistrictNameKey)) {
                            uniqNameKeys.add(uniqDistrictNameKey);
                        } else {
                            districtAreaMap.put(uniqDistrictNameKey, district);
                        }
                    });
                });
            });
        });
        uniqNameKeys.forEach(districtAreaMap::remove);
        uniqNameKeys.clear();
        districtAreaMap.putAll(districtMap);
        districtMap.clear();
    }

    /**
     * 根据省市区、省区、市区三个拼接key，再已存在的map中查询，如果已经有存在的数据，并且是最新年份的，就不用重新设置。
     *
     * @param districtAreaMap
     * @param key
     * @param district
     */
    private void computeIfAbsent(Map<String, AreaData> districtAreaMap, String key, District district) {
        AreaData areaData = districtAreaMap.get(key);
        // 相同名称返回最新的国标码，可能名称是一样的，但是国标吗有更新
        if (Objects.nonNull(areaData)
                && areaData.getYear() > district.getYear()) {
            return;
        }
        districtAreaMap.put(key, district);

    }

    /**
     * key为pc_省份城市名称/uniq_c城市名称，value是具体的城市信息
     * 例：山东山泰安市
     * pc_山东省_泰安市/uniq_c_泰安市
     *
     * @param cityMap
     * @param uniqNameKeys
     * @param districtAreaMap
     */
    private void cityIndexs(Map<String, City> cityMap, Set<String> uniqNameKeys, Map<String, AreaData> districtAreaMap) {
        cityMap.forEach((code, city) -> {
            List<String> provinceNames = city.getProvince().getOtherNames();
            List<String> cityNames = city.getOtherNames();

            provinceNames.forEach(provinceName -> {
                cityNames.forEach(cityName -> {
                    districtAreaMap.put(String.format("pc_%s_%s", provinceName, cityName), city);
                    // 唯一城市名称索引
                    String uniqCityNameKey = String.format("uniq_c_%s", cityName);
                    // 有可能省份和城市的名称是一样的，例如上海市，这边只保留一个
                    if (districtAreaMap.containsKey(uniqCityNameKey)) {
                        uniqNameKeys.add(uniqCityNameKey);
                    } else {
                        districtAreaMap.put(uniqCityNameKey, city);
                    }
                });
            });

        });
        uniqNameKeys.forEach(districtAreaMap::remove);
        uniqNameKeys.clear();
        districtAreaMap.putAll(cityMap);
        cityMap.clear();
    }

    /**
     * key为p_省份名称/uniq_p省份名称，value是具体的省份信息
     * 如：山东省
     * p_山东省/uniq_p山东省
     * 全国34省级行政区，map会添加68个数据
     *
     * @param provinceMap
     * @param uniqNameKeys
     * @param districtAreaMap
     * @param provinceName2IndexMap
     */
    private void provinceIndexs(Map<String, Province> provinceMap, Set<String> uniqNameKeys, Map<String, AreaData> districtAreaMap,
                                Map<String, List<Province>> provinceName2IndexMap) {
        provinceMap.forEach((code, province) -> {
            province.getOtherNames().forEach(provinceName -> {
                String provinceName2Char = provinceName.substring(0, Math.min(2, provinceName.length()));
                if (!provinceName2IndexMap.containsKey(provinceName2Char)) {
                    provinceName2IndexMap.put(provinceName2Char, new ArrayList<>());
                }
                provinceName2IndexMap.get(provinceName2Char).add(province);
                districtAreaMap.put(String.format("p_%s", provinceName), province);
                // 唯一省名称索引
                String uniqProvinceNameKey = String.format("uniq_p_%s", provinceName);
                // 有可能省份和城市的名称是一样的，例如上海市，这边只保留一个。省份名称是唯一的
                if (districtAreaMap.containsKey(uniqProvinceNameKey)) {
                    uniqNameKeys.add(uniqProvinceNameKey);
                } else {
                    districtAreaMap.put(uniqProvinceNameKey, province);
                }
            });
        });
        uniqNameKeys.forEach(districtAreaMap::remove);
        uniqNameKeys.clear();
        districtAreaMap.putAll(provinceMap);
        provinceMap.clear();
    }


    /**
     * 将县区与省市做关联
     *
     * @param districtMap 县区
     * @param cityMap     城市
     * @param provinceMap 省份
     */
    private void districtRelatedCityProvince(Map<String, District> districtMap, Map<String, City> cityMap, Map<String, Province> provinceMap) {
        // 将县区的城市找到(关联城市和县区)
        districtMap.forEach((code, district) -> {
            City city = cityMap.get(district.getParentCode());
            if (Objects.isNull(city)) {
                // 直辖市，自治区
                String provinceCode = String.format("%s0000", code.substring(0, 2));
                Province province = provinceMap.get(provinceCode);
                if (municipality.contains(province.getDistrict())) {
                    // 直辖市填充城市
                    city = initCity(province.getCode(), province.getDistrict(), province.getCode(), province.getVersion(), province.getYear());
                } else if (isProvincialCounties(province.getDistrict(), district.getDistrict())) {
                    // 省直辖县：用县区填充城市
                    city = initCity(district.getCode(), district.getDistrict(), district.getCode(), district.getVersion(), district.getYear());
                } else {
                    log.warn("当前区域的城市找不到：districtCode = {} , districtName = {}", code, district.getDistrict());
                    city = initCity(district.getCode(), district.getDistrict(), district.getCode(), district.getVersion(), district.getYear());
                }
                city.setProvince(province);
                province.addChild(city);
                // 重新填充城市信息
                cityMap.put(city.getCode(), city);
            }

            // 设置县区的上述省市
            district.setCity(city);
            district.setProvince(city.getProvince());
            // 填充城市的下属县区编码
            city.addChild(district);
        });
    }

    /**
     * 判断是否省直辖县
     *
     * @param provinceName 省份名称
     * @param districtName 县区名称
     * @return
     */
    public boolean isProvincialCounties(String provinceName, String districtName) {
        if (provincialCounties.containsKey(provinceName)) {
            List<String> provinceAndTowns = provincialCounties.get(provinceName);
            return provinceAndTowns.contains(districtName);
        }
        return false;
    }

    /**
     * 将城市关联到对应的省份
     *
     * @param cityMap     市
     * @param provinceMap 省份
     */
    private void cityRelatedProvince(Map<String, City> cityMap, Map<String, Province> provinceMap) {
        // 将城市的省份找到(关联省份和城市)
        cityMap.forEach((code, city) -> {
            // 根据code查找省份
            Province province = provinceMap.get(city.getParentCode());
            if (Objects.isNull(province)) {
                log.warn("当前城市的省份找不到：cityCode = {} , cityName = {}", code, city.getDistrict());
                // 没有找到省份，使用前两位拼接0000，继续查询
                String provinceCode = String.format("%s0000", code.substring(0, 2));
                province = provinceMap.get(provinceCode);
            }
            city.setProvince(province);
            // 将城市的编码填充到省份的子编码中
            province.addChild(city);
        });

    }

    /**
     * 构建省市区map
     *
     * @param allDistrictAreaInfos 所有的行政区信息
     * @param provinceMap          省份map
     * @param cityMap              市map
     * @param districtMap          县区map
     */
    private void buildProvinceCityDistrictMap(List<DistrictAreaInfo> allDistrictAreaInfos, Map<String, Province> provinceMap, Map<String, City> cityMap, Map<String, District> districtMap) {
        // 数据转存
        Iterator<DistrictAreaInfo> iterator = allDistrictAreaInfos.iterator();
        while (iterator.hasNext()) {
            DistrictAreaInfo area = iterator.next();
            String type = area.getCodeType();
            switch (type) {
                case "PROVINCE":
                    putProvince(provinceMap, area);
                    break;
                case "CITY":
                    putCity(cityMap, area);
                    break;
                case "AREA":
                    putDistrict(districtMap, area);
                    break;
                default:
                    break;
            }
            // 移除数据
            iterator.remove();
        }

        // 进行城市和省份的关联
        cityRelatedProvince(cityMap, provinceMap);

        // 省市区，进行关联
        districtRelatedCityProvince(districtMap, cityMap, provinceMap);

        buildDistrictCacheMap(districtMap, cityMap, provinceMap);
    }

    /**
     * 将解析后的省市区map，进行名称归类。
     *
     * @param districtMap 县区
     * @param cityMap     城市
     * @param provinceMap 省份
     */
    private void buildDistrictCacheMap(Map<String, District> districtMap, Map<String, City> cityMap, Map<String, Province> provinceMap) {
        // 省市区名称是唯一的，放进集合中
        Set<String> uniqNameKeys = new HashSet<>();

        Map<String, List<Province>> provinceName2IndexMap = new HashMap<>();

        // 市区县全集初始化
        Collection<City> cities = cityMap.values();
        ArrayList<District> districts = new ArrayList<>(districtMap.values());
        List<City> citiesFiled = filterCities(cities, districts);

        cityList.set(citiesFiled);
        districtList.set(districts);

        // 最终行政区解析后的Map
        Map<String, AreaData> districtAreaMap = new HashMap<>();

        // 第一步，将省份名称建立索引信息
        provinceIndexs(provinceMap, uniqNameKeys, districtAreaMap, provinceName2IndexMap);

        // 第二步，将省市名称建立索引信息
        cityIndexs(cityMap, uniqNameKeys, districtAreaMap);

        // 第三步，将省市区建立索引信息
        districtIndexs(districtMap, uniqNameKeys, districtAreaMap);

        // 开始刷新唯一索引
        refreshUniqAreaNameIndexs(districtAreaMap);

        // 刷新
        refreshDistrictAreaIndexs(districtAreaMap, provinceName2IndexMap);


    }

    private void putDistrict(Map<String, District> districtMap, DistrictAreaInfo area) {
        String code = area.getCode();
        if (districtMap.containsKey(code)) {
            // 编码一致，县区的名称发生变更
            AreaData areaData = districtMap.get(code);
            areaData.getOtherNames().add(area.getDistrict());
            // 拿最新发布的名称
            if (area.getVersion() > areaData.getVersion()) {
                // 替换行政区划对应的名称
                areaData.setDistrict(area.getDistrict());
            }
        } else {
            districtMap.put(code, initDistrict(area));
        }
    }

    private void putCity(Map<String, City> cityMap, DistrictAreaInfo area) {
        String code = area.getCode();
        if (cityMap.containsKey(code)) {
            // 编码一致，有时候城市的名字也会发生变更
            AreaData areaData = cityMap.get(code);
            areaData.getOtherNames().add(area.getDistrict());
            // 拿最新发布的名称
            if (area.getVersion() > areaData.getVersion()) {
                // 替换行政区划对应的名称
                areaData.setDistrict(area.getDistrict());
                areaData.setYear(area.getYear());
            }
        } else {
            cityMap.put(code, initCity(area.getCode(), area.getDistrict(),
                    area.getParentCode(), area.getVersion(), area.getYear()));
        }
    }

    private void putProvince(Map<String, Province> provinceMap, DistrictAreaInfo area) {
        String code = area.getCode();
        if (provinceMap.containsKey(code)) {
            // 有时候行政编码一致，省份的名称变了也有可能，需要替换最新的
            AreaData areaData = provinceMap.get(code);
            areaData.getOtherNames().add(area.getDistrict());
            // 比较，是否需要替换，拿最新一年的名称
            if (area.getVersion() > areaData.getVersion()) {
                // 替换行政区划对应的名称
                areaData.setDistrict(area.getDistrict());
            }
        } else {
            provinceMap.put(code, initProvince(area));
        }
    }

    /**
     * 初始化县区信息
     *
     * @param districtAreaInfo
     * @return
     */
    private District initDistrict(DistrictAreaInfo districtAreaInfo) {
        District district = new District();
        district.setCode(districtAreaInfo.getCode());
        district.setDistrict(districtAreaInfo.getDistrict());
        district.getOtherNames().add(districtAreaInfo.getDistrict());
        district.setParentCode(districtAreaInfo.getParentCode());
        district.setVersion(districtAreaInfo.getVersion() == null ? 0 : districtAreaInfo.getVersion());
        district.setYear(districtAreaInfo.getYear() == null ? 0 : districtAreaInfo.getYear());
        return district;
    }

    /**
     * 初始化城市信息
     *
     * @param code         城市code
     * @param address      城市地址
     * @param provinceCode 省份编码
     * @param version      版本
     * @param year         年份
     * @return
     */
    private City initCity(String code, String address, String provinceCode, int version, int year) {
        City city = new City();
        city.setCode(code);
        city.setDistrict(address);
        city.getOtherNames().add(address);
        city.setParentCode(provinceCode);
        city.setVersion(version);
        city.setYear(year);
        return city;
    }

    /**
     * 初始化省份信息
     *
     * @param districtAreaInfo 行政区
     * @return 省份信息
     */
    private Province initProvince(DistrictAreaInfo districtAreaInfo) {
        Province province = new Province();
        province.setCode(districtAreaInfo.getCode());
        province.setDistrict(districtAreaInfo.getDistrict());
        province.setParentCode(districtAreaInfo.getParentCode());
        province.getOtherNames().add(districtAreaInfo.getDistrict());
        province.setYear(districtAreaInfo.getYear());
        return province;
    }

    /**
     * 根据key，从行政区map中获取value
     *
     * @param indexKey
     * @return
     */
    private AreaData readAreaData(String indexKey) {
        districtAreaLock.readLock().lock();
        try {
            return districtArea.get(indexKey);
        } finally {
            districtAreaLock.readLock().unlock();
        }
    }

    /**
     * 根据县区名称，查询地区信息
     *
     * @param districtName 县区名称
     * @return
     */
    public District findDistrictByDistrictName(String districtName) {
        String uniqDistrictNameKey = String.format("uniq_d_%s", districtName);
        return (District) readAreaData(uniqDistrictNameKey);
    }

    /**
     * 根据省市区名称查询省市区信息
     *
     * @param provinceName 省份名称
     * @param cityName     城市名称
     * @param districtName 县区名称
     * @return 地区信息
     */
    public District findDistrictByProvinceCityDistrict(String provinceName, String cityName, String districtName) {
        String key = String.format("pcd_%s_%s_%s", provinceName, cityName, districtName);
        AreaData areaData = readAreaData(key);
        if (Objects.isNull(areaData)) {
            areaData = findDistrictByDistrictName(districtName);
        }
        return (District) areaData;
    }

    /**
     * 根据省市区code，获取变更后的区域信息
     *
     * @param code
     * @return
     */
    public DistrictAreaChangeInfo findNewestAreaData(String code) {
        try {
            districtAreaChangeLock.readLock().lock();
            return districtAreaChange.get(code);
        } finally {
            districtAreaChangeLock.readLock().unlock();
        }
    }

    /**
     * 根据省份名称、城市名称、城镇名称查询数据
     * 省 + 市
     * 省 + 区
     * 省 + 城镇
     *
     * @param provinceName 省份名称
     * @param districtName 城市名称/县区名称/城镇名称
     * @return 地区信息
     */
    public District findDistrictByProvinceAndOtherName(String provinceName, String districtName) {
        String key = String.format("pd_%s_%s", provinceName, districtName);
        AreaData areaData = readAreaData(key);
        if (Objects.isNull(areaData)) {
            areaData = findDistrictByDistrictName(districtName);
        }
        return (District) areaData;
    }

    /**
     * 根据省份，城市，县区，城镇匹配规则
     * 入参顺序
     * 1.provinceName 省份名称
     * 2.cityName     城市名称
     * 3.districtName 县区名称
     * 4.town         城镇名称
     *
     * @return 地区信息
     */
    public District findDistrictByProvinceCityDistrictTown(String... name) {
        District districtByPd = null;
        String provinceName = name[0];
        for (int i = 1; i < name.length; i++) {
            if (districtByPd != null) {
                // 如果已经存在了，直接跳过即可
                break;
            }
            String districtName = name[i];
            districtByPd = findDistrictByProvinceAndOtherName(provinceName, districtName);
        }

        return districtByPd;
    }

    /**
     * 根据省份/城市名称 + 县区名称查询数据
     *
     * @param cityName     省份/城市名称
     * @param districtName 县区名称
     * @return 县区信息
     */
    public District findDistrictByCityDistrict(String cityName, String districtName) {
        String key = String.format("cd_%s_%s", cityName, districtName);
        AreaData areaData = readAreaData(key);
        if (Objects.isNull(areaData)) {
            areaData = findDistrictByDistrictName(districtName);
        }
        return (District) areaData;
    }

    /**
     * 根据城市 + 县区/省份+县区查询
     *
     * @param provinceName 省份名称
     * @param cityName     城市民称
     * @param districtName 县区名称
     * @return 地区信息
     */
    public District findDistrictByProvinceDistrictAndCityDistrict(String provinceName, String cityName, String districtName) {
        District district1 = findDistrictByCityDistrict(cityName, districtName);
        District district2 = findDistrictByCityDistrict(provinceName, districtName);
        return district1 == null ? district2 : district1;
    }

    /**
     * 根据省市名称查询信息
     *
     * @param provinceName 省份名称
     * @param cityName     城市名称
     * @return 城市信息
     */
    public City findCityByProvinceCity(String provinceName, String cityName) {
        String key = String.format("pc_%s_%s", provinceName, cityName);
        AreaData areaData = readAreaData(key);
        if (Objects.isNull(areaData)) {
            return findCityByCityName(cityName);
        }
        return (City) areaData;
    }

    public City findCityByCityName(String cityName) {
        String uniqueCityNameKey = String.format("uniq_c_%s", cityName);
        return (City) readAreaData(uniqueCityNameKey);
    }

    /**
     * 根据省份名称查询数据
     *
     * @param name 省份名称
     * @return 省份信息
     */
    public Province findProvinceByName(String name) {
        String key = String.format("p_%s", name);
        return (Province) readAreaData(key);
    }

    /**
     * 根据城市编码获取地区信息
     *
     * @param code 城市编码
     * @param <T>
     * @return 返回地区信息
     */
    public <T extends AreaData> T findByCode(String code) {
        return (T) readAreaData(code);
    }

    /**
     * 主要用于匹配公司开头的地址名称
     *
     * @param companyName 公司名称
     * @return 地址信息
     */
    public AreaData findAreaByCompanyName(String companyName) {
        uniqAreaNameIndexRwLock.readLock().lock();
        try {
            Set<Map.Entry<String, AreaData>> entries = uniqAreaNameIndexs.entrySet();
            for (Map.Entry<String, AreaData> entry : entries) {
                if (companyName.startsWith(entry.getKey().substring(2))) {
                    return entry.getValue();
                }
            }
            return null;
        } finally {
            uniqAreaNameIndexRwLock.readLock().unlock();
        }
    }

    /**
     * 根据省份名称前两个字符查询信息
     *
     * @param provinceName2Char 省份名称前两个字符
     * @return 省份信息
     */
    public List<Province> findByProvinceName2Char(String provinceName2Char) {
        return provinceNameIndexMap.get(provinceName2Char);
    }

    /**
     * 获取所有城市信息
     *
     * @return 所有城市信息
     */
    public List<City> getAllCities() {
        return cityList.get();
    }

    /**
     * 获取所有县区信息
     *
     * @return 所有县区信息
     */
    public List<District> getAllDistricts() {
        return districtList.get();
    }

    /**
     * 根据县区名称和年份过滤城市
     *
     * @param cities    所有城市
     * @param districts 县区
     * @return 过滤后的城市
     */
    private List<City> filterCities(Collection<City> cities, Collection<District> districts) {
        Map<String, Map<String, List<District>>> districtMap = new HashMap<>();
        for (District district : districts) {
            if (district.getProvince() != null) {
                String code = district.getProvince().getCode();
                if (!districtMap.containsKey(code)) {
                    districtMap.put(district.getProvince().getCode(), new HashMap<>());
                }
                Map<String, List<District>> districtNameMap = districtMap.get(code);
                if (!districtNameMap.containsKey(district.getDistrict())) {
                    districtNameMap.put(district.getDistrict(), new ArrayList<>());
                }
                districtNameMap.get(district.getDistrict()).add(district);
            }
        }
        return cities.stream().filter(city -> {
            if (city.getProvince() == null || !districtMap.containsKey(city.getProvince().getCode())) {
                return true;
            }
            List<District> districtList = districtMap.get(city.getProvince().getCode()).get(city.getDistrict());
            boolean b = districtList == null || districtList.stream().allMatch(district -> district.getYear() < city.getYear());
            if (!b) {
                Iterator<? extends AreaData> iterator = city.getProvince().getChildren().iterator();
                while (iterator.hasNext()) {
                    City next = (City) iterator.next();
                    if (StringUtils.equals(next.getDistrict(), city.getDistrict())
                            && StringUtils.equals(next.getCode(), city.getCode())
                            && next.getYear() >= city.getYear()) {
                        // 直辖县不移除
                        if (next.getChildren() != null && next.getChildren().size() == 1 &&
                                StringUtils.equals(next.getChildren().get(0).getCode(), city.getCode())) {
                            b = true;
                            break;
                        } else {
                            iterator.remove();
                        }
                    }
                }
            }
            return b;
        }).collect(Collectors.toList());
    }
}
