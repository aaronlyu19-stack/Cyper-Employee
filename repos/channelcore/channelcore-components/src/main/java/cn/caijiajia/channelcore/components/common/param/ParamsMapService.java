package cn.caijiajia.channelcore.components.common.param;

import cn.caijiajia.channelcore.components.common.ServiceFetchCommon;
import cn.caijiajia.channelcore.components.common.validate.item.ValidateItem;
import cn.caijiajia.channelcore.components.common.validate.item.service.IValidateService;
import cn.caijiajia.channelcore.components.domain.FieldHandleTypeVo;
import cn.caijiajia.channelcore.components.domain.ParamsMapConfigVo;
import cn.caijiajia.channelcore.repository.entity.ParamsMapConfig;
import cn.caijiajia.channelcore.repository.settlerule.ParamsMapConfigRepo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 参数映射配置服务
 *
 * @author wuxiaoxing
 * @date 2023/4/17 18:17
 */
@Service
public class ParamsMapService {
    @Autowired
    private ParamsMapConfigRepo paramsMapConfigRepo;
    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    /**
     * 加载参数映射配置
     *
     * @param channel       通道
     * @param interfaceCode 接口
     * @param paramType     参数类型
     * @return List<ParamsMapConfigVo>
     */
    public List<ParamsMapConfigVo> loadParamsMapConfig(String channel, String interfaceCode, String paramType) {
        return refreshParamsMapConfig(channel, interfaceCode, paramType);
    }

    /**
     * 查询参数映射配置
     *
     * @param channel       通道
     * @param interfaceCode 接口
     * @param paramType     参数类型
     * @return List<ParamsMapConfigVo>
     */
    public List<ParamsMapConfigVo> queryParamsMapConfigList(String channel, String interfaceCode, String paramType) {
        List<ParamsMapConfig> paramsMapConfigs = paramsMapConfigRepo.queryByChannelAndInterfaceCodeAndParamType(channel, interfaceCode, paramType);
        if (CollectionUtils.isNotEmpty(paramsMapConfigs)) {
            return paramsMapConfigs.stream()
                    .map(paramsMapConfig -> {
                        ParamsMapConfigVo paramsMapConfigVo = new ParamsMapConfigVo();
                        BeanUtils.copyProperties(paramsMapConfig, paramsMapConfigVo);
                        if (StringUtils.isNotBlank(paramsMapConfig.getFieldCheck())) {
                            Map<String, ValidateItem> validateItemMap = Maps.newHashMap();
                            Map<String, String> checkMap = JSON.parseObject(paramsMapConfig.getFieldCheck(), new TypeReference<Map<String, String>>() {
                            });
                            for (Map.Entry<String, String> stringEntry : checkMap.entrySet()) {
                                IValidateService validateService = serviceFetchCommon.fetchValidateService(stringEntry.getKey());
                                ValidateItem validateItem = validateService.convertToValidateItem(stringEntry.getValue());
                                if (Objects.nonNull(validateItem)) {
                                    validateItemMap.put(stringEntry.getKey(), validateItem);
                                }
                            }
                            paramsMapConfigVo.setValidateItemMap(validateItemMap);
                        }
                        if (StringUtils.isNotBlank(paramsMapConfig.getFieldHandleType())) {
                            paramsMapConfigVo.setFieldHandleTypeVo(JSON.parseObject(paramsMapConfig.getFieldHandleType(), FieldHandleTypeVo.class));
                        }
                        return paramsMapConfigVo;
                    })
                    .collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }


    private synchronized List<ParamsMapConfigVo> refreshParamsMapConfig(String channel, String interfaceCode, String paramType) {
        return queryParamsMapConfigList(channel, interfaceCode, paramType);

    }
}
