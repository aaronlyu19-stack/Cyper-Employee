package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import com.alibaba.fastjson.JSONObject;

/**
 * 授信申请服务接口
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 20:26
 * @Version 1.0
 **/
public interface ICreditApplyService {

    /**
     * 是否支持对应的资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    boolean supportBank(String bank);

    /**
     * 授信申请
     *
     * @param creditApplyInfo 授信申请请求参数
     * @return 授信申请结果
     */
    CreditApplyResult applyCredit(LendForm lendForm, CreditApplyInfoBo creditApplyInfo);

    /**
     * 授信申请结果查询
     *
     * @param creditApplyInfoBo 授信申请查询参数
     * @return 授信申请结果
     */
    CreditApplyResult queryCreditApply(CreditApplyInfoBo creditApplyInfoBo);

    /**
     * 根据策略参数模板进行取数
     * @param lendTransBo
     * @return
     */
    default JSONObject obtainDataByStrategy(LendTransBo lendTransBo) {
        return null;
    }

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
     * 授信额度查询
     * @param creditApplyInfo
     * @return
     */
    default CreditApplyResult queryCreditLimit(CreditApplyInfoBo creditApplyInfo) {
        return null;
    }
}
