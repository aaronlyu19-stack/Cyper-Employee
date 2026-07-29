package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;

import java.util.List;

/**
 * <pre>
 * 账务码存储层服务接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/26
 */
public interface ILoanCodeDao extends IBaseDao {

    /**
     * 查询全部的账务码配置
     *
     * @param bizVersion 版本号
     * @return 账务码配置
     */
    List<LoanCodeConfigDO> queryLoanCodeConfig(int bizVersion);

    /**
     * 批量保存配置
     *
     * @param loanCodeConfigList 账务码配置
     */
    void save(List<LoanCodeConfigDO> loanCodeConfigList);

    /**
     * 批量保存账务码
     *
     * @param loanCodeList 账务码
     */
    void saveLoanCode(List<LoanCodeDO> loanCodeList);

    /**
     * 查询用户的loanCode
     * @param uid  用户uid
     * @return 账务码
     */
    List<LoanCodeDO> findByUid(String uid);

    /**
     * 查询用户的loanCode
     * @param uid  用���uid
     * @param bizSerial 业务流水
     * @return 账务码
     */
    List<LoanCodeDO> findByUidBizSerial(String uid, String bizSerial);

    /**
     * 根据uid、业务流水和账务码查询
     *
     * @param uid       用户uid
     * @param bizSerial 业务流水（adjustId）
     * @param loanCode  账务码编码（如9020）
     * @return 账务码列表
     */
    List<LoanCodeDO> findByUidAndBizSerialAndLoanCode(String uid, String bizSerial, String loanCode);
}
