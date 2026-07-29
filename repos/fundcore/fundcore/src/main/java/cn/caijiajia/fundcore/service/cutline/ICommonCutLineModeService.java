package cn.caijiajia.fundcore.service.cutline;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.*;

/**
 * 断直连小贷融合模式
 *
 * @author 陈烨婷
 * @date 2022/11/15 16:05
 */
public interface ICommonCutLineModeService {
    /***
     * 授信申请
     * @param lendForm 上下文
     * @param creditApplyInfo 授信申请数据
     * @return 授信申请结果
     */
    CreditApplyResult applyCredit(LendForm lendForm, CreditApplyInfoBo creditApplyInfo);

    /***
     * 查询授信结果
     * @param creditApplyInfoBo 授信查询参数
     * @return 授信查询结果
     */
    CreditApplyResult queryCreditApply(CreditApplyInfoBo creditApplyInfoBo);

    /***
     * 放款申请
     * @param lendForm 上下文
     * @param quotaHandleQueryBo 放款申请数据
     * @return 授信结果
     */
    QuotaHandleResult handleQuota(LendForm lendForm, QuotaHandleInfoBo quotaHandleQueryBo);

    /***
     * 放款结果查询
     * @param quotaHandleInfoBo 放款查询数据
     * @return 放款结果
     */
    QuotaHandleResult queryLendResult(QuotaHandleQueryBo quotaHandleInfoBo);
}
