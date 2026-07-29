package cn.caijiajia.lendengine.service.impl.orderpayoff;

import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.domain.TOrderPayoff;
import cn.caijiajia.lendengine.domain.TOrderPayoffExample;
import cn.caijiajia.lendengine.mapper.TOrderPayoffMapper;
import cn.caijiajia.lendengine.service.orderpayoff.IOrderPayOffService;
import cn.caijiajia.lendengine.service.orderpayoff.OrderPayOff;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;


/**
 * @auther: handian
 * @createTime: 2022年07月11日11:32 上午
 * @Description:
 */
@Service
public class OrderPayOffServiceImpl implements IOrderPayOffService {

    @Autowired
    private TOrderPayoffMapper orderPayoffMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public OrderPayOff getByOrderNo(String orderNo, String applyStatus) {
        Args.notNull(orderNo, "orderNo");
        TOrderPayoffExample example = new TOrderPayoffExample();
        TOrderPayoffExample.Criteria criteria = example.createCriteria();
        criteria.andOrderNoEqualTo(orderNo);
        if (StringUtils.isNotBlank(applyStatus)) {
            criteria.andOrderStatusEqualTo(applyStatus);
        }
        List<TOrderPayoff> tOrderPayoffs = orderPayoffMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tOrderPayoffs)) {
            return null;
        }
        OrderPayOff orderPayOff = new OrderPayOff();
        modelMapper.map(tOrderPayoffs.get(0), orderPayOff);
        return orderPayOff;
    }

    @Override
    public List<OrderPayOff> getByOrderNos(List<String> orderNos, String applyStatus) {
        Args.notEmpty(orderNos, "orderNos");
        TOrderPayoffExample example = new TOrderPayoffExample();
        TOrderPayoffExample.Criteria criteria = example.createCriteria();
        criteria.andOrderNoIn(orderNos);
        if (StringUtils.isNotBlank(applyStatus)) {
            criteria.andOrderStatusEqualTo(applyStatus);
        }
        List<TOrderPayoff> tOrderPayoffs = orderPayoffMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tOrderPayoffs)) {
            return Collections.emptyList();
        }

        return ConvertUtils.convertByMapper(tOrderPayoffs, OrderPayOff.class, modelMapper);
    }

    @Override
    public int saveNoError(OrderPayOff orderPayOff) {
        Args.notNull(orderPayOff, "orderPayOff");
        TOrderPayoff tOrderPayoff = new TOrderPayoff();
        modelMapper.map(orderPayOff, tOrderPayoff);
        tOrderPayoff.setCreateBy(TradeUtils.nvl(tOrderPayoff.getCreateBy(), LEConstants.SYSTEM));
        tOrderPayoff.setUpdateBy(TradeUtils.nvl(tOrderPayoff.getUpdateBy(), LEConstants.SYSTEM));
        return batchSave(Lists.newArrayList(tOrderPayoff));
    }

    @Override
    public int batchSave(List<TOrderPayoff> orderPayOffs) {
        Args.notEmpty(orderPayOffs, "orderPayOffs");
        return orderPayoffMapper.batchInsert(orderPayOffs);
    }
}
