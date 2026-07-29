package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.ICustomerSummaryDao;
import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.AccountConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXCustomerSummaryPoMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.CustomerSummaryPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 中禾信客户实现
 *
 * @author zfl
 * @date 2025/3/8 13:16
 */
@Component
public class ZHXCustomerSummaryDaoImpl extends CommonBaseMapper<ZHXCustomerSummaryPoMapper, CustomerSummaryPo> implements ICustomerSummaryDao {

    @Autowired
    private ZHXCustomerSummaryPoMapper zhxCustomerSummaryPoMapper;

    @Override
    public void save(CustomerSummaryDO customerSummary) {
        if (Objects.isNull(customerSummary)) {
            return;
        }
        CustomerSummaryPo customerSummaryPo = AccountConvert.INSTANCE.convertCustomerSummary(customerSummary);
        saveOrUpdate(customerSummaryPo);
    }

    @Override
    public List<CustomerSummaryDO> findCustomerSummaryList(String uid) {
        Condition<CustomerSummaryPo> condition = new Condition<>(CustomerSummaryPo.class);
        condition.and()
                .andEqual(CustomerSummaryPo::getUid, uid);
        return AccountConvert.INSTANCE.convertCustomerSummaryDomain(zhxCustomerSummaryPoMapper.findAllByCondition(condition));
    }

    @Override
    public CustomerSummaryDO findCustomerSummaryByCustomerNo(String uid, String customerNo) {
        Condition<CustomerSummaryPo> condition = new Condition<>(CustomerSummaryPo.class);
        condition.and()
                .andEqual(CustomerSummaryPo::getUid, uid)
                .andEqual(CustomerSummaryPo::getCustomerNo, customerNo);
        return AccountConvert.INSTANCE.convertCustomerSummaryDomain(zhxCustomerSummaryPoMapper.findOne(condition));
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
