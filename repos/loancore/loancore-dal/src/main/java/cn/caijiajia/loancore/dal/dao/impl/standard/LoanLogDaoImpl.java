package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ILoanLogDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanLogRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanLogMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 订单日志相关数据访问实现
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/1
 */
@Component
public class LoanLogDaoImpl implements ILoanLogDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private LoanLogRepository loanLogRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(LoanLogDO loanLog) {
        final ClsLoanLogEntity clsLoanLogEntity = LoanLogMapper.INSTANCE.convertLoanLog(loanLog);
        if (clsLoanLogEntity.getId() != null) {
            loanLogRepository.updateEntity(em, clsLoanLogEntity, ClsLoanLogEntity.class);
        } else {
            loanLogRepository.save(clsLoanLogEntity);
        }
    }

    @Override
    public void saveAll(List<LoanLogDO> loanLogList) {
        final List<ClsLoanLogEntity> clsLoanLogEntityList = LoanLogMapper.INSTANCE.convertLoanLog(loanLogList);
        // 更新
        clsLoanLogEntityList.stream()
                .filter(clsLoanLogEntity -> clsLoanLogEntity.getId() != null)
                .forEach(clsLoanLogEntity -> loanLogRepository.updateEntity(em, clsLoanLogEntity, ClsLoanLogEntity.class));
        // 新增
        final List<ClsLoanLogEntity> saveLoanLogEntityList = clsLoanLogEntityList.stream().filter(clsLoanLogEntity -> clsLoanLogEntity.getId() == null).collect(Collectors.toList());
        loanLogRepository.saveAll(saveLoanLogEntityList);
    }

    @Override
    public List<LoanLogDO> findLoanLogList(String uid) {
        final List<ClsLoanLogEntity> clsLoanLogEntityList = loanLogRepository.findByUid(uid);
        return LoanLogMapper.INSTANCE.convertLoanLogDomain(clsLoanLogEntityList);
    }

    @Override
    public List<LoanLogDO> findLoanLogList(String uid, String adjustId) {
        throw new UnsupportedOperationException("暂不支持");
    }

    @Override
    public LoanLogDO findLoanLog(String uid, String billNo) {
        final ClsLoanLogEntity clsLoanLogEntity = loanLogRepository.findByBillNo(uid, billNo);
        return LoanLogMapper.INSTANCE.convertLoanLogDomain(clsLoanLogEntity);
    }

    @Override
    public LoanLogDO findLoanLog(String uid, String billNo, String adjustId) {
        final ClsLoanLogEntity clsLoanLogEntity = loanLogRepository.findByBillNoAndAdjustId(uid, billNo,adjustId);
        return LoanLogMapper.INSTANCE.convertLoanLogDomain(clsLoanLogEntity);
    }
}
