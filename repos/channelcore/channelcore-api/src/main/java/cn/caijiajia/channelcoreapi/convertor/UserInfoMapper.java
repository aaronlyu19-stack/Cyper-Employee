package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * 用户记录转换器
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {
                Indicator.class
        },
        uses = CommonMapping.class)
public interface UserInfoMapper {
    UserInfoMapper INSTANCE = Mappers.getMapper(UserInfoMapper.class);

    /**
     * UserMapping 转换 UserInfo
     * id不转换
     *
     * @param userMapping userMapping
     * @return UserInfo
     */
    @Mappings({
            @Mapping(target = "cuid", source = "cuid"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "name", source = "name"),
            @Mapping(target = "mobile", source = "mobile"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "defaultRepayCard", source = "lastRepayCard"),
            @Mapping(target = "defaultLendCard", source = "lastLendCard"),
            @Mapping(target = "md5", expression = "java(org.apache.commons.lang3.StringUtils.defaultIfBlank(userMapping.getIdNoMd5(), userMapping.getMobileMd5()))"),
    })
    @BeanMapping(ignoreByDefault = true)
    UserInfo userMappingToUserInfo(UserMapping userMapping);

    /**
     * userInfo 转换 userMapping
     *
     * @param userInfo    userInfo
     * @param userMapping userMapping
     */
    @InheritConfiguration(name = "userMappingToUserInfo")
    void updateUserInfo(@MappingTarget UserInfo userInfo, UserMapping userMapping);

    /**
     * userInfo 转换 userInfoClosed
     *
     * @param userInfo 用户信息
     * @return UserInfoClosed
     */
    UserInfoClosed userInfoToUserInfoClosed(UserInfo userInfo);

    @Mapping(target = "cuid", source = "cuid")
    @Mapping(target = "uid", source = "uid")
    @Mapping(target = "channel", source = "channel")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "mobile", source = "mobile")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "lastRepayCard", source = "defaultRepayCard")
    @Mapping(target = "lastLendCard", source = "defaultLendCard")
    @Mapping(target = "idNoMd5", source = "md5")
    @Mapping(target = "closed", expression = "java(Indicator.N)")
    @BeanMapping(ignoreByDefault = true)
    UserMapping userInfoToUserMapping(UserInfo userInfo);
}