package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;

import java.util.List;

/**
 * 子借据相关数据访问层接口
 *
 * @author zfl
 */
public interface ISubLoanDao extends IBaseDao {

    /**
     * 保存借据
     *
     * @param subLoanDO 子借据对象
     */
    void save(SubLoanDO subLoanDO);

    /**
     * 保存借据
     *
     * @param subLoanDOS 子借据对象
     */
    void saveAll(List<SubLoanDO> subLoanDOS);

    /**
     * 查询用户所有借据
     *
     * @param uid 用户id
     * @return 子借据列表
     */
    List<SubLoanDO> findLoanListByUid(String uid);

    /**
     * 根据主借据编号查询子借据
     *
     * @param uid 用户id
     * @param mainBillNo 主借据编号
     * @return 子借据对象
     */
    List<SubLoanDO> findLoanByMainBillNo(String uid, String mainBillNo);

    /**
     * 根据主借据集合查询子借据
     *
     * @param uid 用户id
     * @param mainBillNos 主借据编号
     * @return key：主借据号，val:子借据信息
     */
    List<SubLoanDO> findLoanByMainBillNos(String uid, List<String>  mainBillNos);

    /**
     * 根据子借据编号查询子借据
     *
     * @param uid 用户id
     * @param subBillNo 子借据编号
     * @return 子借据对象
     */
    SubLoanDO findLoanBySubBillNo(String uid, String subBillNo);


    /**
     * 根据子借据编号查询子借据
     *
     * @param uid 用户id
     * @param subBillNos 子借据编号
     * @return 子借据对象
     */
    List<SubLoanDO> findLoanBySubBillNos(String uid, List<String> subBillNos);


}
