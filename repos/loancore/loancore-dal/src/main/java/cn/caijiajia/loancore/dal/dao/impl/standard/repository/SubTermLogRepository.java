package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubTermLogEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 子分期日志
 * @author zfl
 * @date 2025/5/13 18:20
 */
@Repository
public interface SubTermLogRepository extends BaseRepository<ClsSubTermLogEntity, Long> {
    /**
     * 根据子借据关联id查询
     *
     * @param uid 用户编号
     * @param logUnionId 关联id
     * @return 子期供log信息
     */
    @Query("select t from ClsSubTermLogEntity t where t.uid =?1 and t.logUnionId =?2")
    List<ClsSubTermLogEntity> findByLogUnionId(String uid, String logUnionId);

    @Query("select t from ClsSubTermLogEntity t where t.uid =?1 and t.adjustType =?2 and t.adjustId in ?3")
    List<ClsSubTermLogEntity> findSubTermLogList(String uid, String name, List<String> extBizOrderIdList);
}
