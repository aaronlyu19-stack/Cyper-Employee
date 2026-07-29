package cn.caijiajia.lendengine.service.transdata;

import cn.caijiajia.lendengine.bo.TempTransData;
import cn.caijiajia.lendengine.domain.TLendFixOrdersTemp0708Example;
import cn.caijiajia.lendengine.mapper.TLendFixOrdersTemp0708Mapper;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author handian
 * @Date 2022/3/7 14:06
 * @Description:
 */
@Component
public class DataLoaderHelper {

    @Autowired
    private TLendFixOrdersTemp0708Mapper tLendFixOrdersTemp0708Mapper;

    protected void deleteFixOrdersTemp0708ById(List<TempTransData> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        TLendFixOrdersTemp0708Example example = new TLendFixOrdersTemp0708Example();
        TLendFixOrdersTemp0708Example.Criteria criteria = example.createCriteria();
        criteria.andIdLessThanOrEqualTo(list.get(list.size() - 1).getId());
        tLendFixOrdersTemp0708Mapper.deleteByExample(example);
    }

}
