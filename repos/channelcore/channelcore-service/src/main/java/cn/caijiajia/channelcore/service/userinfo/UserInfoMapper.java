package cn.caijiajia.channelcore.service.userinfo;

import cn.caijiajia.productbase.common.resp.UserInfoResp;
import cn.caijiajia.user.common.resp.UserVo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * 用户信息转换
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserInfoMapper {
    UserInfoMapper INSTANCE = Mappers.getMapper(UserInfoMapper.class);

    /**
     * 用户信息转换
     *
     * @param userVo 用户对象
     * @return 用户信息
     */
    @Mappings({
            @Mapping(source = "uid", target = "uid"),
            @Mapping(source = "fromAppName", target = "channel"),
            @Mapping(source = "createdAt", target = "registerTime")
    })
    UserInfoResp mapUserInfoResp(UserVo userVo);

}
