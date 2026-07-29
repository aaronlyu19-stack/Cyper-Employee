package cn.caijiajia.customercenter.operation.convert;

import cn.caijiajia.customercenter.operation.po.SensitiveAccessLog;
import cn.caijiajia.customeroperation.common.vo.SensitiveAccessLogVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * 功能描述：客户模板转换
 *
 * @author 刘豪
 * @date 2024/5/1 14:18
 */

@Mapper(componentModel = "spring", imports = {JSONObject.class, JSON.class}, uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class SensitiveConvert {


    @Mapping(source = "createdAt", target = "createdAt", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "updatedAt", target = "updatedAt", qualifiedByName = "localDateTimeToString")
    public abstract SensitiveAccessLogVo convertSensitiveAccessLogVo(SensitiveAccessLog sensitiveAccessLog);

    public abstract List<SensitiveAccessLogVo> convertSensitiveAccessLogVoList(List<SensitiveAccessLog> sensitiveAccessLogs);


}
