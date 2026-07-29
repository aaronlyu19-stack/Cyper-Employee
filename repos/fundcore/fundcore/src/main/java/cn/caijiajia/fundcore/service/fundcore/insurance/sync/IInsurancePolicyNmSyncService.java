package cn.caijiajia.fundcore.service.fundcore.insurance.sync;

import cn.caijiajia.fundcore.bo.common.InsurancePolicyNmSyncInfoBo;
import cn.caijiajia.fundcore.bo.common.InsurancePolicyNmSyncResult;

/**
 * 保单同步服务接口
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 18:25
 * @Version 1.0
 **/
public interface IInsurancePolicyNmSyncService {

    /**
     * 是否支持对应的资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    boolean supportBank(String bank);

    /**
     * 保单号同步接口
     *
     * @param infoBo
     * @return
     */
    InsurancePolicyNmSyncResult bindInsurancePolicyNm(InsurancePolicyNmSyncInfoBo infoBo);
}
