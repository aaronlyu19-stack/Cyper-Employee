package cn.caijiajia.repayengine.service.income.repository.impl;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.repository.dto.TIncomeBillWithBLOBs;
import cn.caijiajia.repayengine.repository.mapper.TIncomeBillMapper;
import cn.caijiajia.repayengine.service.income.repository.IIncomeBillRepository;
import cn.caijiajia.repayengine.service.income.repository.dto.IncomeBill;
import cn.caijiajia.repayengine.service.income.repository.util.IncomeBillUtils;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
@Repository
public class IncomeBillRepositoryImpl implements IIncomeBillRepository {

    @Autowired
    private TIncomeBillMapper mapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayPropertyValidator validator;

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void insertBatch(List<IncomeBill> incomeBillList) {
        List<TIncomeBillWithBLOBs> recordList = incomeBillList.stream().map(source -> {
            validator.validate(source);
            TIncomeBillWithBLOBs record = IncomeBillUtils.convert(source, modelMapper);
            record.setCreatedBy(CommonConst.REPAY_ENGINE);
            record.setUpdatedBy(CommonConst.REPAY_ENGINE);
            return record;
        }).collect(Collectors.toList());
        mapper.insertBatchSelective(recordList);
    }
}
