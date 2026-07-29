package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.LoanRechargeTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanRechargeTaskPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * loanRechargeTask参数映射
 *
 * @author wangzhicheng
 **/
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface LoanRechargeTaskConvert {

    LoanRechargeTaskConvert INSTANCE = Mappers.getMapper(LoanRechargeTaskConvert.class);

    /**
     * LoanRechargeTaskDO 转 LoanRechargeTaskPo
     *
     * @param loanRechargeTaskDOList 领域对象
     * @return 数据库对象
     */
    List<LoanRechargeTaskPo> convertLoanRechargeFileTaskPoList(List<LoanRechargeTaskDO> loanRechargeTaskDOList);

    /**
     * LoanRechargeTaskPo 转 LoanRechargeTaskDO
     *
     * @param loanRechargeTaskPoList 数据库对象
     * @return 领域对象
     */
    List<LoanRechargeTaskDO> convertLoanRechargeFileTaskDOList(List<LoanRechargeTaskPo> loanRechargeTaskPoList);

    /**
     * convertLoanRechargeFileTaskPo
     *
     * @param id 主键ID
     * @param handleStatus 处理状态
     * @return LoanRechargeTaskPo
     */
    LoanRechargeTaskPo convertLoanRechargeFileTaskPo(Long id, String handleStatus);

}
