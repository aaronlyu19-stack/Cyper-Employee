package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermExtLogEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 分期扩展日志存储层接口
 *
 * @author wangtaotao
 */
@Repository
public interface TermExtLogRepository extends BaseRepository<ClsTermExtLogEntity, Long> {

    /**
     * 根据 uid 查询分期扩展日志列表
     *
     * @param uid 用户ID
     * @return 分期扩展日志实体列表
     */
    List<ClsTermExtLogEntity> findByUid(String uid);

    /**
     * 根据 uid 和 billNo 查询分期扩展日志列表
     *
     * @param uid    用户ID
     * @param billNo 订单号
     * @return 分期扩展日志实体列表
     */
    List<ClsTermExtLogEntity> findAllByUidAndBillNo(String uid, String billNo);

    /**
     * 根据 uid 和 termId 查询分期扩展日志
     *
     * @param uid    用户ID
     * @param termId 分期ID
     * @return 分期扩展日志实体
     */
    ClsTermExtLogEntity findByUidAndTermId(String uid, String termId);
}