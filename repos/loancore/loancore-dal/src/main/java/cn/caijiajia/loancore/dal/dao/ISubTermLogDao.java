package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.dal.dao.domain.SubTermLogDO;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;

import java.util.List;

/**
 * 子期供日志存储层接口
 * @author zfl
 * @date 2025/3/19 21:21
 */
public interface ISubTermLogDao extends IBaseDao {

    /**
     * 保存子期供
     *
     * @param subTermLogDO 子期供日志对象
     */
    void save(SubTermLogDO subTermLogDO);

    /**
     * 保存子期供
     *
     * @param subTermLogDOS 子期供日志对象
     */
    void saveAll(List<SubTermLogDO> subTermLogDOS);

    /**
     * 根据UID查询和adjustId查询termLog
     * @param uid 用户uid
     * @param logUnionId 关联id
     * @return subTermLogDO
     */
    List<SubTermLogDO> findByLoanSubLogUnionId(String uid, String logUnionId);

    /**
     * 根据UID查询和adjustId查询termLog
     * @param uid 用户uid
     * @param loanEventEnum 事件
     * @param extBizOrderIdList extBizOrderId
     * @return subTermLogDO
     */
    List<SubTermLogDO> findTermLogList(String uid, LoanEventEnum loanEventEnum, List<String> extBizOrderIdList);
}
