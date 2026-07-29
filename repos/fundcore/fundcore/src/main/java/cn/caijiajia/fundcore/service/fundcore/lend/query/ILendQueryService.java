package cn.caijiajia.fundcore.service.fundcore.lend.query;

import cn.caijiajia.fundcore.bo.common.QuotaHandleQueryBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.ycbo.request.QueryTrustAccountRequest;
import cn.caijiajia.fundcore.bo.ycbo.response.QueryTrustAccountResponse;

/**
 * 放款结果查询接口类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 17:33
 * @Version 1.0
 **/
public interface ILendQueryService {

    /**
     * 是否支持对应的资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    boolean supportBank(String bank);

    /**
     * 放款结果查询
     *
     * @param quotaHandleQueryBo
     * @return
     */
    QuotaHandleResult queryLendResult(QuotaHandleQueryBo quotaHandleQueryBo);

}
