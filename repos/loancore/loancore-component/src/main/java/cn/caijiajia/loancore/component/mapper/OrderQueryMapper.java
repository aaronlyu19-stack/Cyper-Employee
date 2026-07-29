package cn.caijiajia.loancore.component.mapper;

import cn.caijiajia.loancore.common.util.DateMapper;
import cn.caijiajia.loancore.component.bo.common.OrderBO;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 订单交易流水查询相关参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateMapper.class)
public interface OrderQueryMapper {

    OrderQueryMapper INSTANCE = Mappers.getMapper(OrderQueryMapper.class);

    /**
     * 订单交易流水DO转业务对象
     *
     * @param orderDO 订单交易流水DO
     * @return 业务对象
     */
    OrderBO convertOrderBO(OrderDO orderDO);

    /**
     * 订单交易流水DO转业务对象
     *
     * @param orderFundDO 资金订单交易流水DO
     * @return 业务对象
     */
    OrderBO convertOrderBO(OrderFundDO orderFundDO);

}
