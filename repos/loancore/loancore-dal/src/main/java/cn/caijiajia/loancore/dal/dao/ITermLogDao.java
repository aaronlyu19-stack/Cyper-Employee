package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;

import java.util.List;

/**
 * <pre>
 * 分期日志存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ITermLogDao extends IBaseDao {

    /**
     * 保存分期日志
     *
     * @param termLog 分期日志
     */
    void save(TermLogDO termLog);

    /**
     * 批量保存分期日志
     *
     * @param termLogList 分期日志列表
     */
    void saveAll(List<TermLogDO> termLogList);

    /**
     * 查询分期日志列表
     *
     * @param uid 用户id
     * @return 分期日志列表
     */
    List<TermLogDO> findTermLogList(String uid);

    /**
     * 查询分期日志列表
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 分期日志列表
     */
    List<TermLogDO> findTermLogList(String uid, String billNo);

    /**
     * 查询分期日志列表
     *
     * @param uid           用户id
     * @param loanEventEnum 事件码
     * @param adjustIdList  调整id列表
     * @return 分期日志列表
     */
    List<TermLogDO> findTermLogList(String uid, LoanEventEnum loanEventEnum, List<String> adjustIdList);

    /**
     * 查询分期日志
     *
     * @param uid    用户id
     * @param termId 分期id
     * @return 分期日志
     */
    TermLogDO findTermLog(String uid, String termId);

    /**
     * 根据UID查询和adjustId查询termLog
     * @param uid
     * @param adjustId
     * @return
     */
    List<TermLogDO> findByLoanUnionId(String uid, String adjustId);

    /**
     * 根据adjustId查询termLog
     * @param uid 用户id
     * @param adjustId 调整id
     * @return termLog
     */
    List<TermLogDO> findByAdjustId(String uid, String adjustId);


}
