package cn.caijiajia.customercenter.operation.convert;

import cn.caijiajia.customercenter.base.po.SystemConfig;
import cn.caijiajia.customeroperation.common.req.SystemConfigReq;
import cn.caijiajia.customeroperation.common.vo.SystemConfigVo;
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
public abstract class SystemConfigConvert {


    @Mapping(source = "createdAt", target = "createdAt", qualifiedByName = "localDateTimeToString")
    @Mapping(source = "updatedAt", target = "updatedAt", qualifiedByName = "localDateTimeToString")
    public abstract SystemConfigVo convertSystemConfigVo(SystemConfig systemConfig);

    public abstract List<SystemConfigVo> convertSystemConfigVoList(List<SystemConfig> systemConfigList);

    @Mapping(source = "createdBy", target = "createdBy", ignore = true)
    @Mapping(source = "updatedBy", target = "updatedBy", ignore = true)
    @Mapping(source = "templateType", target = "templateType", ignore = true)
    public abstract SystemConfigReq convertSystemConfigReq(SystemConfig systemConfig);

    public abstract List<SystemConfigReq> convertSystemConfigReqList(List<SystemConfig> systemConfigList);

}
