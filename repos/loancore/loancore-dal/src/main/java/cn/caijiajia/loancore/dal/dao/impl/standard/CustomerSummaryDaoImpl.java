package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ICustomerSummaryDao;
import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CustomerSummaryEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.CustomerSummaryRepository;
import cn.caijiajia.loancore.dal.dao.mapper.AccountMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/5.
 */
@Component
public class CustomerSummaryDaoImpl implements ICustomerSummaryDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private CustomerSummaryRepository customerSummaryRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(CustomerSummaryDO customerSummary) {
        final CustomerSummaryEntity customerSummaryEntity = AccountMapper.INSTANCE.convertCustomerSummary(customerSummary);
        if (customerSummaryEntity.getId() != null) {
            customerSummaryRepository.updateEntity(em, customerSummaryEntity, CustomerSummaryEntity.class);
        } else {
            customerSummaryRepository.save(customerSummaryEntity);
        }
    }

    @Override
    public List<CustomerSummaryDO> findCustomerSummaryList(String uid) {
        final List<CustomerSummaryEntity> customerSummaryEntityList = customerSummaryRepository.findByUid(uid);
        return AccountMapper.INSTANCE.convertCustomerSummaryDomain(customerSummaryEntityList);
    }

    @Override
    public CustomerSummaryDO findCustomerSummaryByCustomerNo(String uid, String customerNo) {
        final CustomerSummaryEntity customerSummaryEntity = customerSummaryRepository.findByUidAndCustomerNo(uid, customerNo);
        return AccountMapper.INSTANCE.convertCustomerSummaryDomain(customerSummaryEntity);
    }
}
