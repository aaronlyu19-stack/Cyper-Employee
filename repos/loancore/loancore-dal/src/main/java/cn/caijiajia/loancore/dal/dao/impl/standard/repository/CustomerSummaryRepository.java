package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CustomerSummaryEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface CustomerSummaryRepository extends BaseRepository<CustomerSummaryEntity, Long> {

    CustomerSummaryEntity findByUidAndCustomerNo(String uid, String customerNo);

    @Query(value ="select * from customer_summary t where id>:minId ORDER BY  id asc LIMIT :limitSize",nativeQuery=true)
    List<ClsLoanEntity> findByBillNos(Long minId, Integer limitSize);
}