package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo;

import cn.caijiajia.customercenter.base.constants.BaseRedisKeyConstants;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.customer.po.AddressCode;
import cn.caijiajia.customercenter.customer.repository.DivisionCodeMappingRepo;
import cn.caijiajia.divisioncode.common.constants.AddressCodeType;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhangnenghua
 * @create 2025/3/5 19:17
 */
@Slf4j
@Service
public class DistrictCodeCache {

    private static final String CACHE_KEY_FORMAT = BaseRedisKeyConstants.DIVISION_CODE_REDIS_KEY + "%s";

    @Autowired
    private DivisionCodeMappingRepo divisionCodeMappingRepo;

    @Autowired
    private RedisOperationHelper redisOperationHelper;

    /**
     * 获取省份列表
     *
     * @return 省份列表
     * @throws CjjServerException 当获取缓存失败时抛出
     */
    public List<AddressCode> getProvinceList() {
        return getAddressCodeList(AddressCodeType.PROVINCE, "省份");
    }

    /**
     * 获取城市列表
     *
     * @return 城市列表
     * @throws CjjServerException 当获取缓存失败时抛出
     */
    public List<AddressCode> getCityList() {
        return getAddressCodeList(AddressCodeType.CITY, "城市");
    }

    /**
     * 获取地区列表
     *
     * @return 地区列表
     * @throws CjjServerException 当获取缓存失败时抛出
     */
    public List<AddressCode> getAreaList() {
        return getAddressCodeList(AddressCodeType.AREA, "地区");
    }

    /**
     * 根据地址码类型获取地址码列表
     *
     * @param addressCodeType 地址码类型
     * @param logContext      日志上下文信息
     * @return 地址码列表
     */
    private List<AddressCode> getAddressCodeList(AddressCodeType addressCodeType, String logContext) {
        try {
            String cacheKey = String.format(CACHE_KEY_FORMAT, addressCodeType.toString());
            // 尝试从Redis读取缓存
            return redisOperationHelper.fetchAndCacheUseTypeReference(cacheKey,
                    () -> {
                        try {
                            return divisionCodeMappingRepo.getAddressCodeList(
                                    AddressCode.builder().codeType(addressCodeType.toString()).build(), null);
                        } catch (Exception e) {
                            log.error("数据库查询{}列表失败", logContext, e);
                            throw new CjjServerException(400,"数据库查询失败", e);
                        }
                    },
                    new TypeReference<List<AddressCode>>() {},
                    60 * 30);
        } catch (Exception e) {
            log.error("获取{}列表缓存失败", logContext, e);
            throw new CjjServerException(400,"获取缓存失败", e);
        }
    }
}
