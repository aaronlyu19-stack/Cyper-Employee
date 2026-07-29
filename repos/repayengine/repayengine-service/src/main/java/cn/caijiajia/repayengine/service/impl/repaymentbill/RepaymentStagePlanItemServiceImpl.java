package cn.caijiajia.repayengine.service.impl.repaymentbill;

import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItemExample;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentStagePlanItemMapper;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentStagePlanItemService;
import cn.caijiajia.repayengine.util.ConvertUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/03/29 10:24
 */
@Service
public class RepaymentStagePlanItemServiceImpl implements IRepaymentStagePlanItemService {

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;


    @Override
    public List<RepaymentStagePlanItem> getByOrderNoAndRepaymentBillNo(List<String> repaymentBillNoList, String orderNo) {
        TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
        TRepaymentStagePlanItemExample.Criteria criteria = stagePlanItemExample.createCriteria().andRepaymentBillNoIn(repaymentBillNoList);
        if(StringUtils.isNotBlank(orderNo)){
            criteria.andStageOrderNoEqualTo(orderNo);
        }
        List<TRepaymentStagePlanItem> tRepaymentStagePlanItems = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
        return ConvertUtils.convertByMapper(tRepaymentStagePlanItems, RepaymentStagePlanItem.class, modelMapper);
    }
}
