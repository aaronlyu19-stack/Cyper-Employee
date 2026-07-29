package cn.caijiajia.loancore.component.service.query;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.SubTermBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermTagBo;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 分期相关查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/23
 */
@Component
public class TermQueryService {

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 查询分期信息
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 分期信息
     */
    public Map<String, List<TermBO>> loadTermMap(String uid, List<String> billNoList) {
        final List<TermDO> termDOList = findTerm(uid, billNoList);
        final List<TermBO> termBOList = LoanQueryMapper.INSTANCE.convertTerm(termDOList);
        return termBOList.stream().collect(Collectors.groupingBy(TermBO::getBillNo));
    }

    /**
     * 查询分期信息
     *
     * @param uid        用户id
     * @param billNo 订单号
     * @return 分期信息
     */
    public List<TermBO> loadTerm(String uid, String billNo) {
        final List<TermDO> termDOList = findTerm(uid, billNo);
        return LoanQueryMapper.INSTANCE.convertTerm(termDOList);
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
        return loadTermMap(uid, billNoList);
    }


    /**
     * 查询分期信息
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 分期信息
     */
    public Map<String, List<TermDO>> loadTermBOByBillNosMap(String uid, List<String> billNoList) {
        final List<TermDO> termDOList = findTerm(uid, billNoList);
        return termDOList.stream().collect(Collectors.groupingBy(TermDO::getBillNo));
    }

    /**
     * 查询分期
     *
     * @param uid        用户id
     * @param billNoList 订单号列表
     * @return 分期信息 按分期号分组
     */
    public Map<String, List<TermDO>> findTermMap(String uid, List<String> billNoList) {
        final ITermDao termDao = daoFactory.getDao(ITermDao.class);
        return termDao.findTermList(uid, billNoList).stream().collect(Collectors.groupingBy(TermDO::getTermId));
    }


    /**
     * 查询分期
     *
     * @param uid        用户id
     * @param billNoList 订单号列表
     * @return 分期信息
     */
    public List<TermDO> findTerm(String uid, List<String> billNoList) {
        final ITermDao termDao = daoFactory.getDao(ITermDao.class);
        return termDao.findTermList(uid, billNoList);
    }


    /**
     * 查询分期
     *
     * @param uid        用户id
     * @param billNo 订单号
     * @return 分期信息
     */
    public List<TermDO> findTerm(String uid, String billNo) {
        final ITermDao termDao = daoFactory.getDao(ITermDao.class);
        return termDao.findTermList(uid, billNo);
    }

    /**
     * 查询借据注册
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @param termIdList 分期号
     * @return 借据注册
     */
    public List<TermDO> findTerm(String uid, List<String> billNoList, List<String> termIdList) {
        final ITermDao termDao = daoFactory.getDao(ITermDao.class);
        return termDao.findTermList(uid, billNoList, termIdList);
    }

    /**
     * 查询借据注册(放款场景)
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 借据注册
     */
    public List<TermExtDO> findTermExt(String uid, List<String> billNoList) {
        final ITermExtDao termExtDao = daoFactory.getDao(ITermExtDao.class);
        return termExtDao.findTermExtList(uid, billNoList);
    }

    /**
     * 查询借据注册(放款场景)
     *
     * @param uid        用户id
     * @param billNo 订单号
     * @return 借据注册
     */
    public List<TermExtDO> findTermExt(String uid, String billNo) {
        final ITermExtDao termExtDao = daoFactory.getDao(ITermExtDao.class);
        return termExtDao.findTermExtList(uid, billNo);
    }

    /**
     * 查询借据注册(放款场景)
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 借据注册
     */
    public List<TermTagDO> findTermTag(String uid, List<String> billNoList) {
        final ITermTagDao termTagDao = daoFactory.getDao(ITermTagDao.class);
        return termTagDao.findTermTagList(uid, billNoList);
    }

    /**
     * 按入账流水号查询分期流水
     *
     * @param uid               用户id
     * @param extBizOrderIdList 入账流水号
     * @return 分期日志
     */
    public List<TermLogDO> findRepayTermLog(String uid, List<String> extBizOrderIdList) {
        final ITermLogDao termLogDao = daoFactory.getDao(ITermLogDao.class);
        return termLogDao.findTermLogList(uid, LoanEventEnum.REPAY, extBizOrderIdList);
    }


    /**
     * 按入账流水号查询子分期流水
     *
     * @param uid               用户id
     * @param extBizOrderIdList 入账流水号
     * @return 子分期日志
     */
    public List<SubTermLogDO> findRepaySubTermLog(String uid, List<String> extBizOrderIdList) {
        final ISubTermLogDao termLogDao = daoFactory.getDao(ISubTermLogDao.class);
        return termLogDao.findTermLogList(uid, LoanEventEnum.REPAY, extBizOrderIdList);
    }

    /**
     * 查询分期列表
     *
     * @param uid            用户id
     * @param mainBillNoList 主订单列表
     * @return 分期列表
     */
    public List<SubTermDO> findSubTermByMainBills(String uid, List<String> mainBillNoList) {
        ISubTermDao subTermDao = daoFactory.getDao(ISubTermDao.class);
        return subTermDao.findSubTermListByMainBillNos(uid, mainBillNoList);
    }
    /**
     * 查询分期列表
     *
     * @param uid            用户id
     * @param mainBillNoList 主订单列表
     * @return 分期列表
     */
    public List<SubTermBO> findSubTermBOByMainBills(String uid, List<String> mainBillNoList) {
        List<SubTermDO> subTermDOList = findSubTermByMainBills(uid, mainBillNoList);
        return LoanQueryMapper.INSTANCE.convertSubTermList(subTermDOList);
    }
    /**
     * 查询分期列表
     *
     * @param uid            用户id
     * @param subBillNoList 主订单列表
     * @return 分期列表
     */
    public List<SubTermDO> findSubTerms(String uid, List<String> subBillNoList) {
        ISubTermDao subTermDao = daoFactory.getDao(ISubTermDao.class);
        return subTermDao.findSubTermListBySubBillNos(uid, subBillNoList);
    }

    /**
     * 批量查询分期标签
     *
     * @param uid            用户id
     * @param termIds 主订单列表
     * @return 分期列表
     */
    public List<TermTagBo> loadTermTagByTermIds(String uid, List<String> termIds) {
        List<TermTagDO> termTagDOList = findTermTagDoByTermIds(uid, termIds);
        return LoanQueryMapper.INSTANCE.convertTermTagBoList(termTagDOList);
    }

    /**
     * 批量查询分期标签
     *
     * @param uid            用户id
     * @param billNos 主订单列表
     * @return 分期列表
     */
    public Map<String,List<TermTagBo>> loadTermTagMap(String uid, List<String> billNos) {
        List<TermTagDO> termTagDOList = findTermTag(uid, billNos);
        return LoanQueryMapper.INSTANCE.convertTermTagBoList(termTagDOList)
                .stream()
                .collect(Collectors.groupingBy(TermTagBo::getBillNo));
    }

    /**
     * 查询分期标签
     *
     * @param uid            用户id
     * @param termIds 主订单列表
     * @return 分期列表
     */
    public List<TermTagDO> findTermTagDoByTermIds(String uid, List<String> termIds) {
        ITermTagDao termTagDao = daoFactory.getDao(ITermTagDao.class);
        return termTagDao.findTermTagByTermIds(uid, termIds);
    }



}
