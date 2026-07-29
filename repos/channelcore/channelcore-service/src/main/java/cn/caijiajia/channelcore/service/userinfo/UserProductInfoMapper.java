package cn.caijiajia.channelcore.service.userinfo;

import cn.caijiajia.productbase.common.resp.UserProductInfoResp;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * 用户产品信息映射
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserProductInfoMapper {
    UserProductInfoMapper INSTANCE = Mappers.getMapper(UserProductInfoMapper.class);

    /**
     * 用户产品信息映射
     *
     * @param userProductInfoResp 用户产品信息
     * @return 用户产品信息
     */
    UserProductInfoResp mapUserProductInfoResp(cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp userProductInfoResp);

}
