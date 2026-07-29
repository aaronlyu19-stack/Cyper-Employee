package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;

import java.util.List;

/**
 * <pre>
 * 分期扩展存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ITermExtDao extends IBaseDao {

    /**
     * 保存分期扩展
     *
     * @param termExt 分期扩展
     */
    void save(TermExtDO termExt);

    /**
     * 批量保存分期扩展
     *
     * @param termExtDOList 分期扩展列表
     */
    void saveAll(List<TermExtDO> termExtDOList);

    /**
     * 查询分期扩展
     *
     * @param uid 用户ID
     * @return 分期扩展列表
     */
    List<TermExtDO> findTermExtList(String uid);

    /**
     * 查询分期扩展
     *
     * @param uid    用户ID
     * @param billNo 订单号
     * @return 分期扩展列表
     */
    List<TermExtDO> findTermExtList(String uid, String billNo);

    /**
     * 查询分期扩展
     *
     * @param uid        用户ID
     * @param billNoList 订单号
     * @return 分期扩展列表
     */
    List<TermExtDO> findTermExtList(String uid, List<String> billNoList);

    /**
     * 查询分期扩展
     *
     * @param uid    用户ID
     * @param termId 分期ID
     * @return 分期扩展
     */
    TermExtDO findTermExt(String uid, String termId);

}
