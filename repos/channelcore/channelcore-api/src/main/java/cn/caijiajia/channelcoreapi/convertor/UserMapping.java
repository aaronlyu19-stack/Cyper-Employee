package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.user.ApiChangeMobileBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.domain.user.UserRegistryBO;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.userauth.common.req.ApiChangeMobileReq;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 进件参数对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface UserMapping {

    UserMapping INSTANCE = Mappers.getMapper(UserMapping.class);

    /**
     * 用户信息影响
     *
     * @param userVo
     * @return
     */
    @Mapping(target = "status", source = "status", qualifiedByName = "mapUserStatus")
    UserBO convertUserBO(UserVo userVo);

    /**
     * 用户注册信息响应转换为用户注册接口响应参数对象
     *
     * @param userRegistryResp 用户注册信息响应
     * @return 用户注册接口响应参数对象
     */
    UserRegistryBO convertToUserRegistryBO(UserRegistryResp userRegistryResp);

    /**
     * API修改手机号请求对象转换
     *
     * @param apiChangeMobileBO API修改手机号请求对象
     * @return API修改手机号请求参数
     */
    ApiChangeMobileReq convertToApiChangeMobileReq(ApiChangeMobileBO apiChangeMobileBO);

    /**
     * 用户状态映射
     *
     * @param status status
     * @return UserStatus
     */
    @Named("mapUserStatus")
    default UserStatus mapUserStatus(Meta.Status status) {
        if (status == null) {
            return null;
        }
        UserStatus userStatus;
        switch (status) {
            case NORMAL:
                userStatus = UserStatus.NORMAL;
                break;
            case NO_PASSWORD:
                userStatus = UserStatus.NO_PASSWORD;
                break;
            case CLOSED:
                userStatus = UserStatus.CLOSED;
                break;
            case CHANGE_MOBILE:
                userStatus = UserStatus.CHANGE_MOBILE;
                break;
            case API_REPLACE:
                userStatus = UserStatus.API_REPLACE;
                break;
            case MOBILE_INVALID:
                userStatus = UserStatus.MOBILE_INVALID;
                break;
            default:
                return null;
        }
        return userStatus;
    }

}
