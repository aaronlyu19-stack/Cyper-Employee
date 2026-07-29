package cn.caijiajia.repayengine.service.clearing.repository.impl;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.repository.dto.TClearingBill;
import cn.caijiajia.repayengine.repository.dto.TClearingBillExample;
import cn.caijiajia.repayengine.repository.mapper.TClearingBillMapper;
import cn.caijiajia.repayengine.service.clearing.repository.IClearingBillRepository;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.clearing.repository.util.ClearingBillUtils;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.util.Args;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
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
public class ClearingBillRepositoryImpl implements IClearingBillRepository {

    @Autowired
    private TClearingBillMapper mapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayPropertyValidator validator;

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void insertBatch(List<ClearingBill> clearingBillList) {
        List<TClearingBill> recordList = clearingBillList.stream().map(source -> {
            validator.validate(source);
            TClearingBill record = ClearingBillUtils.convert(source, modelMapper);
            record.setCreatedBy(CommonConst.REPAY_ENGINE);
            record.setUpdatedBy(CommonConst.REPAY_ENGINE);
            return record;
        }).collect(Collectors.toList());
        mapper.insertBatchSelective(recordList);
    }

    @Override
    public List<ClearingBill> selectList(List<String> repaymentBillNoList) {
        Args.notEmpty(repaymentBillNoList, "repaymentBillNoList");

        TClearingBillExample example = new TClearingBillExample();
        TClearingBillExample.Criteria criteria = example.createCriteria();

        criteria.andRepaymentBillNoIn(repaymentBillNoList);

        List<TClearingBill> tClearingBillList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tClearingBillList)) {
            return Lists.newArrayList();
        }
        return tClearingBillList.stream()
                .map(source -> ClearingBillUtils.convert(source, modelMapper))
                .collect(Collectors.toList());
    }
}
