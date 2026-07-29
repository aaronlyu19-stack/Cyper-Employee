package cn.caijiajia.fundcore.service.standard.credit.check;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;

/**
 * @author zengxiaojie
 */
public interface CreditBeforeCheckService {

    /**
     * 授信检查
     *
     * @param lendTransBo
     * @return
     */
    CreditBeforeCheckResult check(LendTransBo lendTransBo);

    /**
     * 授信检查项
     *
     * @return
     */
    String getCheckItemName();

    /**
     * 设置排序
     *
     * @param sortOrder
     */
    void setSortOrder(int sortOrder);

    /**
     * 获取排序
     *
     * @return
     */
    int getSortOrder();

    void setFailHandler(String failHandler);

    String getFailHandler();
}
