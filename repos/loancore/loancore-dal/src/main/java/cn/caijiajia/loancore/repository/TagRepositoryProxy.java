package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.dto.TagDTO;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @description: TagRepositoryProxy
 * @author: zfl
 * @create: 2025-09-02 17:44
 **/

@Service
public class TagRepositoryProxy {
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    public void tagIncome(TagDTO tagDTO) {
        String bizSerial = tagDTO.getBizSerial();

        ExceptionUtils.checkArgumentWithExtraMsg(Objects.nonNull(tagDTO.getLoanDO()), ErrorResponseEnum.TAG_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ILoanDao.class).save(tagDTO.getLoanDO());
        ExceptionUtils.checkArgumentWithExtraMsg(Objects.nonNull(tagDTO.getLoanTagDO()), ErrorResponseEnum.TAG_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ILoanTagDao.class).save(tagDTO.getLoanTagDO());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(tagDTO.getTermList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ITermDao.class).saveAll(tagDTO.getTermList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(tagDTO.getTermTagDOList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ITermTagDao.class).save(tagDTO.getTermTagDOList());

        ExceptionUtils.checkArgumentWithExtraMsg(Objects.nonNull(tagDTO.getLoanLogDO()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ILoanLogDao.class).save(tagDTO.getLoanLogDO());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(tagDTO.getTermLogList()), ErrorResponseEnum.REPAY_INCOME_INCOME_ERROR, bizSerial);
        daoFactory.getDao(ITermLogDao.class).saveAll(tagDTO.getTermLogList());

        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(tagDTO.getLoanCodeDOS()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, bizSerial);
        daoFactory.getDao(ILoanCodeDao.class).saveLoanCode(tagDTO.getLoanCodeDOS());

        ExceptionUtils.checkArgumentWithExtraMsg(Objects.nonNull(tagDTO.getLedgerSeqDO()), ErrorResponseEnum.REPAY_APPLY_ORDER_NULL, bizSerial);
        daoFactory.getDao(ILedgerSeqDao.class).save(tagDTO.getLedgerSeqDO());

        // 信贷账户统计信息更新
        accountRepositoryProxy.updateAccountAndCustomer(Lists.newArrayList(tagDTO.getLoanDO()));
    }

}
