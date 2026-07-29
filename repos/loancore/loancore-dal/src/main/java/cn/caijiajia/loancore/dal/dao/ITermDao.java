package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.TermDO;

import java.util.List;

/**
 * <pre>
 * 分期存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ITermDao extends IBaseDao {

    /**
     * 保存分期
     *
     * @param term 分期
     */
    void save(TermDO term);

    /**
     * 批量保存分期
     *
     * @param termList 分期列表
     */
    void saveAll(List<TermDO> termList);

    /**
     * 批量保存分期（包含空值字段）
     *
     * @param termList 分期列表
     */
    void saveAllWithNull(List<TermDO> termList);

    /**
     * 查询分期列表
     *
     * @param uid 用户id
     * @return 分期列表
     */
    List<TermDO> findTermList(String uid);

    /**
     * 查询分期列表
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 分期列表
     */
    List<TermDO> findTermList(String uid, String billNo);

    /**
     * 查询分期列表
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 分期列表
     */
    List<TermDO> findTermList(String uid, List<String> billNoList);

    /**
     * 查询分期列表
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @param termIdList 分期号
     * @return 分期列表
     */
    List<TermDO> findTermList(String uid, List<String> billNoList, List<String> termIdList);

    /**
     * 查询分期列表
     *
     * @param uid           用户id
     * @param loanAccountNo 账户号
     * @return 分期列表
     */
    List<TermDO> findTermListByAcct(String uid, String loanAccountNo);

    /**
     * 查询分期
     *
     * @param uid    用户id
     * @param termId 分期id
     * @return 分期
     */
    TermDO findTerm(String uid, String termId);

}
