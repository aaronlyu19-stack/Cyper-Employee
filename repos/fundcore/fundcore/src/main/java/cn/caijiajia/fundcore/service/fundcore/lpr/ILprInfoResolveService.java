package cn.caijiajia.fundcore.service.fundcore.lpr;

import cn.caijiajia.fundcore.bo.common.LprQueryParam;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;

/**
 * @Author wangjingyuan
 * @Date 2019-08-28 14:16
 * @Version 1.0
 **/
public interface ILprInfoResolveService {

    /**
     * 根据执行日期查询还款计划
     *
     * @param lprParam
     * @return
     */
    void saveLprInfo(LprQueryParam lprParam);

    /**
     * 获取lpr费率信息
     *
     * @param bank
     * @return
     */
    LprQueryResult getLprInfo(String bank);

    /**
     *
     * @param bank
     * @param DefaultBank
     * @return
     */
    LprQueryResult getLprInfoDefault(String bank,String DefaultBank);
}
