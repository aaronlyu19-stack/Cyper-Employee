package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.TermExtLogDO;

import java.util.List;

/**
 * <pre>
 * 分期扩展日志存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ITermExtLogDao extends IBaseDao {

    /**
     * 保存分期扩展日志
     *
     * @param termExtLog 分期扩展日志
     */
    void save(TermExtLogDO termExtLog);

    /**
     * 批量保存分期扩展日志
     *
     * @param termExtLogList 分期扩展日志列表
     */
    void saveAll(List<TermExtLogDO> termExtLogList);

    /**
     * 查询分期扩展日志
     *
     * @param uid 用户id
     * @return 分期扩展日志
     */
    List<TermExtLogDO> findTermExtLogList(String uid);

    /**
     * 查询分期扩展日志
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 分期扩展日志
     */
    List<TermExtLogDO> findTermExtLogList(String uid, String billNo);

    /**
     * 查询分期扩展日志
     *
     * @param uid    用户id
     * @param termId 分期id
     * @return 分期扩展日志
     */
    TermExtLogDO findTermExtLog(String uid, String termId);

}
