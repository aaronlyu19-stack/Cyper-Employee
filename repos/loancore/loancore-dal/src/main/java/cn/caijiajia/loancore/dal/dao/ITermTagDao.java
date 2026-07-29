package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;

import java.util.List;

/**
 * <pre>
 * 分期标签存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ITermTagDao extends IBaseDao {

    /**
     * 保存分期标签
     *
     * @param termTag 分期标签
     */
    void save(TermTagDO termTag);

    /**
     * 保存分期标签
     *
     * @param termTags 分期标签
     */
    void save(List<TermTagDO> termTags);

    /**
     * 查询分期标签列表
     *
     * @param uid 用户ID
     * @return 分期标签列表
     */
    List<TermTagDO> findTermTagList(String uid);

    /**
     * 查询分期标签列表
     *
     * @param uid    用户ID
     * @param billNo 订单号
     * @return 分期标签列表
     */
    List<TermTagDO> findTermTagList(String uid, String billNo);

    /**
     * 查询分期标签列表
     *
     * @param uid        用户ID
     * @param billNoList 订单号
     * @return 分期标签列表
     */
    List<TermTagDO> findTermTagList(String uid, List<String> billNoList);

    /**
     * 查询分期标签
     *
     * @param uid    用户ID
     * @param termId 分期ID
     * @return 分期标签
     */
    TermTagDO findTermTag(String uid, String termId);

    /**
     * 查询分期标签
     *
     * @param uid    用户ID
     * @param termId 分期ID
     * @return 分期标签
     */
    List<TermTagDO> findTermTagByTermIds(String uid, List<String> termId);

}
