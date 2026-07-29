package cn.sunline.cls.base.facility.query.arch;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.TermStatus;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 分期计划查询相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
public interface ClsTermQueryService {

    /**
     * 根据订单查询所有期供 并转成Map - key = billNo
     * @param clsLoans
     * @return
     */
    Map<String, List<ClsTerm>> queryTermMapByBillNos(List<ClsLoan> clsLoans);
    /**
     * 根据分期号查询所有期供
     * 如果分期表中查不到就去归档表中查
     * @param termIds
     * @return
     */
    List<ClsTerm> queryTermsByTermIds(List<String> termIds);
    /**
     * 根据借据查询所有期供
     * @param clsLoans
     * @return
     */
    List<ClsTerm> queryTermsByLoans(List<ClsLoan> clsLoans);

    /**
     * 分组查询分期计划
     *
     * @param termIds 分期号
     * @return 分期计划
     */
    List<ClsTerm> groupQueryClsTerms(List<String> termIds);

    /**
     * 分组查询分期计划
     *
     * @param billNos 借据号
     * @param uids    用户uid
     * @return 分期计划
     */
    List<ClsTerm> groupQueryClsTerms(List<String> billNos, List<String> uids);

    /**
     * 分组查询分期计划
     *
     * @param billNos 借据号
     * @param uid     用户uid
     * @return 分期计划
     */
    List<ClsTerm> groupQueryClsTermsByUidAndBillNosAndTermStatus(String uid, List<String> billNos, List<TermStatus> termStatus);

    /**
     * 分组查询分期计划
     *
     * @param billNos 借据号
     * @return 分期计划
     */
    List<ClsTerm> groupQueryClsTermsByBillNos(List<String> billNos);

    /**
     * 分组查询分期计划
     *
     * @param billNos 借据号
     * @return 分期计划
     */
    List<ClsTerm> groupQueryClsTermsByBillNosAndTermStatus(List<String> billNos, List<TermStatus> termStatus);
}
