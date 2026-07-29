package cn.caijiajia.fundcore.service.fundcore.contract.gen;

import cn.caijiajia.fundcore.bo.common.ContractGenInfoBo;
import cn.caijiajia.fundcore.bo.common.ContractGenResult;

/**
 * 合同生成服务接口
 *
 * @Author wangjingyuan
 * @Date 2019-04-26 13:44
 * @Version 1.0
 **/
public interface IContractGenService {

    /**
     * 是否支持对应的资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    boolean supportBank(String bank);

    /**
     * 生成合同信息
     *
     * @param contractGenInfoBo
     * @return
     */
    ContractGenResult generateContract(ContractGenInfoBo contractGenInfoBo);


}
