package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessExtFactsReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessResp;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.AccessExtendFacts;
import cn.caijiajia.channelcoreapi.processor.access.AccessContext;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

/**
 * 撞库相关业务对象映射
 *
 * @author wangtaotao
 * @date 2025/01/21
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {LocalDateTime.class, DateUtil.class},
        uses = CommonMapping.class)
public interface AccessMapping {

    AccessMapping INSTANCE = Mappers.getMapper(AccessMapping.class);

    /**
     * 转换渠道撞库扩展信息
     *
     * @param accessExtFactsReq 渠道撞库扩展信息
     * @return ChannelExtendFacts
     */
    AccessExtendFacts convertAccessChannelExtend(AccessExtFactsReq accessExtFactsReq);

    /**
     * 转换渠道撞库扩展信息,增加空处理
     *
     * @param accessExtFactsReq 渠道撞库扩展信息
     * @return ChannelExtendFacts
     */
    @Named("convertAccessChannelExtendWithNullCheck")
    default AccessExtendFacts convertAccessChannelExtendWithNullCheck(AccessExtFactsReq accessExtFactsReq) {
        if (accessExtFactsReq == null) {
            return new AccessExtendFacts();
        }
        return convertAccessChannelExtend(accessExtFactsReq);
    }

    /**
     * 转换渠道撞库请求参数
     *
     * @param accessReq 渠道撞库请求参数
     * @return AccessBO
     */
    @Mappings({
            @Mapping(target = "accessExtendFacts", source = "accessExtFactsReq", qualifiedByName = "convertAccessChannelExtendWithNullCheck"),
            @Mapping(target = "channelMobile", source = "mobile"),
            @Mapping(target = "channelIdNo", source = "idNo"),
            @Mapping(target = "accessScene", constant = "ACCESS"),
            @Mapping(target = "channelAccessTime", expression = "java(accessReq.getChannelAccessTime() == null ? LocalDateTime.now() : DateUtil.parseLocalDateTime(accessReq.getChannelAccessTime()))"),
    })
    AccessBO convertAccessBO(AccessReq accessReq);

    /**
     * 转换渠道撞库请求参数
     *
     * @param accessReq 渠道撞库请求参数
     * @return AccessBO
     */
    @Mappings({
            @Mapping(target = "accessBO", source = "accessReq"),
    })
    AccessContext convertAccessContext(AccessReq accessReq);

    /**
     * 转换渠道撞库响应参数
     *
     * @param accessBO 渠道撞库响应参数
     * @return AccessResp
     */
    AccessResp convertAccessRes(AccessBO accessBO);

}
