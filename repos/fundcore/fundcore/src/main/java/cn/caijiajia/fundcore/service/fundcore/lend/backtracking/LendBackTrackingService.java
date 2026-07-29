package cn.caijiajia.fundcore.service.fundcore.lend.backtracking;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.BackTrackingApplyBo;
import cn.caijiajia.fundcore.bo.common.BackTrackingQueryBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;

/**
 * 补录相关
 *
 * @author liuchenglong
 * @date 2021/09/26 下午5:50
 */
public interface LendBackTrackingService {

    /**
     * 补录查询
     *
     * @param bo 请求参数
     * @return {@link QuotaHandleResult}
     */
    QuotaHandleResult query(BackTrackingQueryBo bo);

    /**
     * 补录申请
     *
     * @param lendForm          {@link LendForm}
     * @param quotaHandleInfoBo 额度支用信息参数类
     * @param bo                补录申请参数
     * @return {@link QuotaHandleResult}
     */
    QuotaHandleResult apply(LendForm lendForm, QuotaHandleInfoBo quotaHandleInfoBo, BackTrackingApplyBo bo);

}
