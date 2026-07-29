package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.SubTermDO;

import java.util.List;

/**
 * 子期供存储层接口
 * @author zfl
 * @date 2025/3/19 21:20
 */
public interface ISubTermDao extends IBaseDao {

    /**
     * 保存子分期
     *
     * @param subTermDO 子分期
     */
    void save(SubTermDO subTermDO);

    /**
     * 批量保存子分期
     *
     * @param subTermDOS 子分期列表
     */
    void saveAll(List<SubTermDO> subTermDOS);

    /**
     * 查询子分期列表
     *
     * @param uid 用户id
     * @return 子分期列表
     */
    List<SubTermDO> findSubTermList(String uid);

    /**
     * 查询分期列表
     *
     * @param uid        用户id
     * @param mainBillNo 主借据号
     * @return 分期列表
     */
    List<SubTermDO> findSubTermListByMainBillNo(String uid, String mainBillNo);

    /**
     * 查询分期列表
     *
     * @param uid       用户id
     * @param subBillNo 子订单号
     * @return 分期列表
     */
    List<SubTermDO> findSubTermListBySubBillNo(String uid, String subBillNo);

    /**
     * 查询分期列表
     *
     * @param uid            用户id
     * @param mainBillNoList 主订单列表
     * @return 分期列表
     */
    List<SubTermDO>  findSubTermListByMainBillNos(String uid, List<String> mainBillNoList);

    /**
     * 查询分期列表
     *
     * @param uid           用户id
     * @param subBillNoList 子订单列表
     * @return 分期列表
     */
    List<SubTermDO> findSubTermListBySubBillNos(String uid, List<String> subBillNoList);

    /**
     * 查询分期
     *
     * @param uid    用户id
     * @param termId 分期id
     * @return 分期
     */
    SubTermDO findSubTermByTermId(String uid, String termId);

    /**
     * 查询分期列表
     *
     * @param uid        用户id
     * @param termIdList 分期号
     * @return 分期列表
     */
    List<SubTermDO> findSubTermByTermIdList(String uid, List<String> termIdList);


}
