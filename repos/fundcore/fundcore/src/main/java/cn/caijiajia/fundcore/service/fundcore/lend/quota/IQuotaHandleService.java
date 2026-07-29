package cn.caijiajia.fundcore.service.fundcore.lend.quota;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import com.alibaba.fastjson.JSONObject;

/**
 * 额度支用接口类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 15:25
 * @Version 1.0
 **/
public interface IQuotaHandleService {

    /**
     * 是否支持对应的资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    boolean supportBank(String bank);

    /**
     * 额度支用
     *
     * @param lendForm 额度支用请求参数
     * @return 额度支用同步结果
     */
    QuotaHandleResult handleQuota(LendForm lendForm, QuotaHandleInfoBo quotaHandleInfoBo);

    /**
     * 体系化取数
     * <p>
     * 对粤财实现类的苟且，默认实现
     *
     * @param lendTransBo
     * @return
     */
    default JSONObject obtainData(LendTransBo lendTransBo) {
        return null;
    }

    /**
     * 体系化取数
     * <p>
     *
     * @param lendTransBo
     * @return
     */
    default JSONObject loanTrial(LendTransBo lendTransBo) {
        return null;
    }

    default JSONObject obtainDataByStrategy(LendTransBo lendTransBo) {
        return null;
    }
}
