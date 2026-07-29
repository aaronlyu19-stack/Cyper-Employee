package cn.caijiajia.channelcore.service.userinfo;

import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.productbase.common.resp.user.ApiUserDetailResp;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * 用户详情映射
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ApiUserDetailMapper {
    ApiUserDetailMapper INSTANCE = Mappers.getMapper(ApiUserDetailMapper.class);

    /**
     * 用户详情映射
     *
     * @param userApplyInfoResp 用户申请信息
     * @return 用户详情
     */
    @Mappings({
            @Mapping(source = "identificationNo", target = "identityNo"),
            @Mapping(source = "issueGroup", target = "issuingAuthority"),
            @Mapping(source = "identAddress", target = "identityAddress")
    })
    ApiUserDetailResp mapApiUserDetail(UserApplyInfoResp userApplyInfoResp);

}
