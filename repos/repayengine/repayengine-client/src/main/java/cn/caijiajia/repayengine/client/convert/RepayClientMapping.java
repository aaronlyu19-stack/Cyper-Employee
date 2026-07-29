package cn.caijiajia.repayengine.client.convert;

import cn.caijiajia.fundwall.common.resp.GetAmcCompanyInfoResp;
import cn.caijiajia.repayengine.client.wrapper.AmcCompanyWrapper;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * 还款对象映射
 *
 * @author: wuqingwu
 * @create: 2025/07/10 15:25
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = RepayClientMapping.class)
public interface RepayClientMapping {

    RepayClientMapping INSTANCE = Mappers.getMapper(RepayClientMapping.class);

    /**
     * amc机构信息映射
     * @param amcCompanyInfo Amc信息
     * @return 内部对象
     */
    AmcCompanyWrapper convertAmcCompanyWrapper(GetAmcCompanyInfoResp amcCompanyInfo);
}
