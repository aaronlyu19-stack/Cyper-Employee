package cn.caijiajia.loancore.component.service.query;

import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.mapper.FundLoanQueryMapper;
import cn.caijiajia.loancore.dal.dao.ITermFundDao;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 资金账-分期相关查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/23
 */
@Component
public class TermFundQueryService {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private FundLoanQueryMapper fundLoanQueryMapper;

    /**
     * 查询分期-按订单分组
     *
     * @param uid        用户id
     * @param billNoList 订单号列表
     * @return Map<String, List < TermFundDO>>
     */
    public Map<String, List<TermFundDO>> loadTermBOByBillNosMap(String uid, List<String> billNoList) {
        final List<TermFundDO> termDOList = this.findTerm(uid, billNoList);
        return termDOList.stream().collect(Collectors.groupingBy(TermFundDO::getBillNo));
    }

    /**
     * 查询分期信息
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 分期信息
     */
    public Map<String, List<TermBO>> loadTermMap(String uid, List<String> billNoList) {
        final List<TermFundDO> termDOList = findTerm(uid, billNoList);
        final List<TermBO> termBOList = fundLoanQueryMapper.convertTerm(termDOList);
        return termBOList.stream().collect(Collectors.groupingBy(TermBO::getBillNo));
    }

    /**
     * 查询分期信息
     *
     * @param uid             用户id
     * @param repayLoanBOList 订单号
     * @return 分期信息
     */
    public Map<String, List<TermBO>> loadTermMapByRepay(String uid, List<RepayLoanBO> repayLoanBOList) {
        List<String> billNoList = repayLoanBOList.stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        return this.loadTermMap(uid, billNoList);
    }

    /**
     * 查询分期
     *
     * @param uid        用户id
     * @param billNoList 订单号列表
     * @return 分期信息
     */
    public List<TermFundDO> findTerm(String uid, List<String> billNoList) {
        final ITermFundDao termFundDao = daoFactory.getDao(ITermFundDao.class);
        return termFundDao.findTermList(uid, billNoList);
    }

    /**
     * 查询借据注册
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @param termIdList 分期号
     * @return 借据注册
     */
    public List<TermFundDO> findTerm(String uid, List<String> billNoList, List<String> termIdList) {
        final ITermFundDao termFundDao = daoFactory.getDao(ITermFundDao.class);
        return termFundDao.findTermList(uid, billNoList, termIdList);
    }
}
