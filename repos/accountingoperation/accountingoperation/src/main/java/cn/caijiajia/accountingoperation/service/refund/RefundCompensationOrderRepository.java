package cn.caijiajia.accountingoperation.service.refund;

import cn.caijiajia.accountingoperation.domain.RefundCompensationOrder;
import cn.caijiajia.accountingoperation.domain.RefundCompensationOrderExample;
import cn.caijiajia.accountingoperation.mapper.RefundCompensationOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * date 2020/2/11
 * time 下午2:33
 *
 * @author lilongsheng
 */
@Repository
@Slf4j
public class RefundCompensationOrderRepository {
    @Autowired
    private RefundCompensationOrderMapper refundCompensationOrderMapper;

    public List<RefundCompensationOrder> queryByOrderNos(ArrayList<String> orderNos) {
        RefundCompensationOrderExample example = new RefundCompensationOrderExample();
        example.createCriteria().andOrderNoIn(orderNos);
        return refundCompensationOrderMapper.selectByExample(example);
    }

    public List<RefundCompensationOrder> queryLockOrderByOrderNos(List<String> orderNos) {
        RefundCompensationOrderExample example = new RefundCompensationOrderExample();
        example.createCriteria().andOrderNoIn(orderNos).andRefundableEqualTo(Boolean.FALSE.toString());
        return refundCompensationOrderMapper.selectByExample(example);
    }
}
