package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsOrderEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface OrderRepository extends BaseRepository<ClsOrderEntity, Long> {

    @Query("select t from ClsOrderEntity t where t.uid =?1 and t.orderId =?2")
    ClsOrderEntity findByOrderId(String uid, String orderId);

    @Query("select t from ClsOrderEntity t where t.uid =?1 and t.origOrderId =?2")
    List<ClsOrderEntity> findOrderListByOrigOrderId(String uid, String origOrderId);

    @Query("select t from ClsOrderEntity t where t.uid =?1 and t.origOrderId =?2 and t.orderId in ?3")
    List<ClsOrderEntity> findOrderListByOrderId(String uid, String origOrderId, List<String> orderIdList);

    @Query("select t from ClsOrderEntity t where t.uid =?1 and t.billNo in ?2")
    List<ClsOrderEntity> findOrderListByBillNo(String uid, List<String> billNoList);

    @Query("select t from ClsOrderEntity t where t.uid =?1  and t.extBizOrderId in ?2")
    List<ClsOrderEntity> findOrderListByIncomeSerials(String uid, List<String> incomeSerials);
}