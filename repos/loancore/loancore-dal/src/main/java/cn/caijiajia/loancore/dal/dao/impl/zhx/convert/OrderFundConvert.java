package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsOrderFundPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * orderFund相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface OrderFundConvert {

    OrderFundConvert INSTANCE = Mappers.getMapper(OrderFundConvert.class);

    /**
     * OrderFundPo 转 OrderFundDO
     *
     * @param orderFundPo 数据库对象
     * @return 领域对象
     */
    OrderFundDO convertOrderFundDomain(ClsOrderFundPo orderFundPo);

    /**
     * OrderFundPo 转 OrderFundDO
     *
     * @param orderFundPoList 数据库对象
     * @return 领域对象
     */
    List<OrderFundDO> convertOrderFundDomainList(List<ClsOrderFundPo> orderFundPoList);

    /**
     * OrderFundDO 转 ClsOrderFundPo
     *
     * @param orderFundDO 领域对象
     * @return 数据库对象
     */
    ClsOrderFundPo convertOrderFund(OrderFundDO orderFundDO);

    /**
     * OrderFundDO 转 ClsOrderFundPo
     *
     * @param orderFundList 领域对象
     * @return 数据库对象
     */
    List<ClsOrderFundPo> convertOrderFundList(List<OrderFundDO> orderFundList);
}
