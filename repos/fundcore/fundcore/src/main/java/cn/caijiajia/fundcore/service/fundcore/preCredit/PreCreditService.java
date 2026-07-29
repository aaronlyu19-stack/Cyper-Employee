package cn.caijiajia.fundcore.service.fundcore.preCredit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.LprApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import com.alibaba.fastjson.JSONObject;
/**

* @Description:    风控查询

* @Author:         zhanghua

* @CreateDate:     2019/10/28 8:44 下午

* @UpdateUser:     zhanghua

* @UpdateDate:     2019/10/28 8:44 下午

* @UpdateRemark:

* @Version:        1.0

*/
public interface PreCreditService {

    /**
     * 是否支持对应的资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    boolean supportBank(String bank);

    /**
     * 风控
     *
     * @param creditApplyInfo
     * @return 授信申请结果
     */
    LprApplyResult applyLpr(LendForm lendForm, CreditApplyInfoBo creditApplyInfo);

    /**
     * 风控申请结果查询
     *
     * @param creditApplyInfoBo 授信申请查询参数
     * @return 授信申请结果
     */
    LprApplyResult queryLpr(CreditApplyInfoBo creditApplyInfoBo);

}
