package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.dal.dao.domain.GuaranteeBankInfoDO;

import java.util.List;

/**
 * 合作资方信息数据访问层接口
 *
 * @author zfl
 * @date 2025/5/14 11:36
 */
public interface IGuaranteeBankInfoDao extends IBaseDao {

    /**
     * 保存合作资方信息
     *
     * @param bankInfoDO 合作资方信息
     */
    void save(GuaranteeBankInfoDO bankInfoDO);

    /**
     * 保存合作资方信息
     *
     * @param bankInfoDOs 合作资方信息
     */
    void saveAll(List<GuaranteeBankInfoDO> bankInfoDOs);

    /**
     * 根据银行名称、资产编号、担保方式查询合作资方信息
     *
     * @param bank           银行名称
     * @param assetId        资产编号
     * @param guaranteeModel 担保方式
     * @return 合作资方信息
     */
    GuaranteeBankInfoDO findGuaranteeBankInfo(String bank, String assetId, GuaranteeModelEnum guaranteeModel);

    /**
     * 根据银行名称、资产编号查询合作资方信息
     *
     * @param bank    银行名称
     * @param assetId 资产编号
     * @return 合作资方信息
     */
    List<GuaranteeBankInfoDO> findGuaranteeBankInfoList(String bank, String assetId);

}
