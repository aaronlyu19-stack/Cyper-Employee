package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanExtDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanExtensionInfoDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanExtPo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * loanExt相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanExtConvert {

    LoanExtConvert INSTANCE = Mappers.getMapper(LoanExtConvert.class);

    /**
     * ClsLoanExtPo 转 LoanExtDO
     *
     * @param loanExtPo 数据库对象
     * @return 领域对象
     */
    @Mapping(target = "extension", source = "extension", qualifiedByName = "convertLoanExtension")
    LoanExtDO convertLoanExtDomain(ClsLoanExtPo loanExtPo);

    /**
     * ClsLoanExtPo 转 LoanExtDO
     *
     * @param loanExtPoList 数据库对象
     * @return 领域对象
     */
    List<LoanExtDO> convertLoanExtDomainList(List<ClsLoanExtPo> loanExtPoList);

    /**
     * loanExtDO 转 ClsLoanExtPo
     *
     * @param loanExtDO 领域对象
     * @return 数据库对象
     */
    @Mapping(target = "extension", source = "extension", qualifiedByName = "convertLoanExtensionStr")
    ClsLoanExtPo convertLoanExt(LoanExtDO loanExtDO);

    /**
     * loanExtDO 转 ClsLoanExtPo
     *
     * @param loanExtDOList 领域对象
     * @return 数据库对象
     */
    List<ClsLoanExtPo> convertLoanExtList(List<LoanExtDO> loanExtDOList);

    /**
     * loanExtension 转 LoanExtensionInfoDO
     *
     * @param extension 扩展参数
     * @return LoanExtensionInfoDO
     */
    @Named("convertLoanExtension")
    default LoanExtensionInfoDO convertLoanExtension(String extension) {
        if (StringUtils.isBlank(extension)) {
            return null;
        }
        return JSON.parseObject(extension, LoanExtensionInfoDO.class);
    }

    /**
     * LoanExtensionInfoDO 转 json
     *
     * @param loanExtensionInfoDO LoanExtensionInfoDO
     * @return String
     */
    @Named("convertLoanExtensionStr")
    default String convertLoanExtensionStr(LoanExtensionInfoDO loanExtensionInfoDO) {
        if (loanExtensionInfoDO == null) {
            return null;
        }
        return JSON.toJSONString(loanExtensionInfoDO);
    }
}
