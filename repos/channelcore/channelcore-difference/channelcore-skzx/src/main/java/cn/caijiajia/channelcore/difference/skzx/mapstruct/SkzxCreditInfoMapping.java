package cn.caijiajia.channelcore.difference.skzx.mapstruct;

import cn.caijiajia.channelcore.difference.skzx.entity.vo.CompanyInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.SkzxH5CreditInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.UserInfoSync;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 授信同步信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/16
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SkzxCreditInfoMapping {

    SkzxCreditInfoMapping INSTANCE = Mappers.getMapper(SkzxCreditInfoMapping.class);

    /**
     * H5审核信息提交转换360用户信息
     *
     * @param request H5审核信息提交
     * @return 360用户信息
     */
    UserInfoSync toUserInfoSync(SkzxH5CreditInfo request);

    /**
     * H5审核信息提交转换360公司信息
     *
     * @param request H5审核信息提交
     * @return 360公司信息
     */
    CompanyInfoSync toCompanyInfoSync(SkzxH5CreditInfo request);
}
