package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.ILoanCodeFundDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeFundDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 账务码相关存储代理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/11
 */
@Service
public class LoanCodeRepositoryProxy {

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 账务码版本
     * 应用灰度上线使用
     */
    private static final int loanCodeVersion = 2;

    /**
     * 批量保存账务码
     *
     * @param loanCodeList 账务码列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveLoanCode(List<LoanCodeDO> loanCodeList) {
        final ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        loanCodeDao.saveLoanCode(loanCodeList);
    }

    /**
     * 查询账务码配置列表
     *
     * @return 账务码配置列表, 按loan_code分组
     */
    public Map<String, List<LoanCodeConfigDO>> queryLoanCodeConfigMap() {
        // TODO 缓存
        ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        List<LoanCodeConfigDO> codeConfigDOS = loanCodeDao.queryLoanCodeConfig(loanCodeVersion);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(codeConfigDOS), "账务码配置列表为空");
        return codeConfigDOS.stream().collect(Collectors.groupingBy(LoanCodeConfigDO::getLoanCode));
    }

    /**
     * 查询账务码列表
     *
     * @param uid       用户id
     * @param bizSerial 业务流水号
     * @return 账务码列表
     */
    public List<LoanCodeDO> queryLoanCodeList(String uid, String bizSerial) {
        ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        return loanCodeDao.findByUidBizSerial(uid, bizSerial);
    }

    /**
     * 查询账务码列表
     *
     * @param uid       用户id
     * @param bizSerial 业务流水号
     * @return 账务码列表
     */
    public List<LoanCodeFundDO> queryLoanFundCodeList(String uid, String bizSerial) {
        ILoanCodeFundDao loanCodeDao = daoFactory.getDao(ILoanCodeFundDao.class);
        return loanCodeDao.findByUid(uid, bizSerial);
    }
}
