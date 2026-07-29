package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;

import java.util.List;

/**
 * @author zfl
 * @date 2025/3/19 21:22
 */
public interface ITermFundDao extends IBaseDao {

    /**
     * 批量保存资金期供
     *
     * @param termFundDOList 资金期供列表
     */
    void saveAll(List<TermFundDO> termFundDOList);

    /**
     * 查询分期列表
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 分期列表
     */
    List<TermFundDO> findTermList(String uid, List<String> billNoList);

    /**
     * 查询分期列表
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @param termIdList 分期号
     * @return 分期列表
     */
    List<TermFundDO> findTermList(String uid, List<String> billNoList, List<String> termIdList);

    /**
     * 根据uid查询
     * @param uid
     * @return
     */
    List<TermFundDO> findByUid(String uid);

    /**
     * 查询分期
     *
     * @param uid    用户id
     * @param termId 分期id
     * @return 分期
     */
    TermFundDO findTerm(String uid, String termId);
}
