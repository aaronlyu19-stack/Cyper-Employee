package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanCodeEntity;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface LoanCodeRepository extends BaseRepository<LoanCodeEntity, Long> {

    List<LoanCodeEntity> findAllByUidAndBizSerial(String uid, String bizSerial);

    List<LoanCodeEntity> findAllByUidAndBizSerialAndLoanCode(String uid, String bizSerial, String loanCode);
}