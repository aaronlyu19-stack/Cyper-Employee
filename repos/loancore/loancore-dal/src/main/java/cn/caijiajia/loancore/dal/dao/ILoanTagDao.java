package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.common.req.customer.CustomerLoanTagQueryReq;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;

import java.util.List;

/**
 * <pre>
 * 借据标签存储层接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
public interface ILoanTagDao extends IBaseDao {

    /**
     * 保存借据标签
     *
     * @param loanTag loanTag领域对象
     */
    void save(LoanTagDO loanTag);

    /**
     * 查询借据标签
     *
     * @param uid 用户id
     * @return loanTag领域对象列表
     */
    List<LoanTagDO> findLoanTagList(String uid);

    /**
     * 查询借据标签
     *
     * @param uid    用户id
     * @param billNo 借据号
     * @return loanTag领域对象
     */
    LoanTagDO findLoanTag(String uid, String billNo);

    /**
     * 查询所有借据标签
     *
     * @param uid       用户id
     * @param billNoList 借据号列表
     * @return loanTag领域对象列表
     */
    List<LoanTagDO> findAll(String uid, List<String> billNoList);



    PaginationResp<LoanTagDO> findLoanTagDos(CustomerLoanTagQueryReq req);

    /**
     * 查询所有借据标签
     *
     * @param uid       用户id
     * @param billNo    借据号
     * @param tagTypes  标签类型列表
     * @return loanTag领域对象列表
     */
    LoanTagDO findLoanTag(String uid, String billNo,List<TagType> tagTypes);
}
