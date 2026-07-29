package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermExtEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author wangtaotao
 */
@Repository
public interface TermExtRepository extends BaseRepository<ClsTermExtEntity, Long> {

    /**
     * 根据uid和billNo查询
     *
     * @param uid
     * @param billNo
     * @return
     */
    List<ClsTermExtEntity> findAllByUidAndBillNo(String uid, String billNo);

    /**
     * 根据uid和billNoList查询
     *
     * @param uid
     * @param billNoList
     * @return
     */
    List<ClsTermExtEntity> findAllByUidAndBillNoIn(String uid, List<String> billNoList);

    /**
     * 根据uid和termId查询
     *
     * @param uid
     * @param termId
     * @return
     */
    ClsTermExtEntity findByUidAndTermId(String uid, String termId);
}