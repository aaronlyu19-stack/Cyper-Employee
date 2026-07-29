package cn.caijiajia.loancore.dal.dao.impl.zhx.convert;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsOrderPo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * order相关参数映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface OrderConvert {

    OrderConvert INSTANCE = Mappers.getMapper(OrderConvert.class);

    /**
     * ClsOrderPo 转 OrderDO
     *
     * @param orderPo 数据库对象
     * @return 领域对象
     */
    OrderDO convertOrderDomain(ClsOrderPo orderPo);

    /**
     * ClsOrderPo 转 OrderDO
     *
     * @param orderPoList 数据库对象
     * @return 领域对象
     */
    List<OrderDO> convertOrderDomainList(List<ClsOrderPo> orderPoList);


    /**
     * OrderDO 转 ClsOrderPo
     *
     * @param orderDO 领域对象
     * @return 数据库对象
     */
    ClsOrderPo convertOrder(OrderDO orderDO);

    /**
     * OrderFundDO 转 ClsOrderPo
     *
     * @param orderList 领域对象
     * @return 数据库对象
     */
    List<ClsOrderPo> convertOrderList(List<OrderDO> orderList);
}
