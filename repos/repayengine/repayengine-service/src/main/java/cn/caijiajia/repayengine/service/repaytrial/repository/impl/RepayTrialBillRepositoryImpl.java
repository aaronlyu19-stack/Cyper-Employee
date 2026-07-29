package cn.caijiajia.repayengine.service.repaytrial.repository.impl;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.repository.dto.TRepayTrialBillExample;
import cn.caijiajia.repayengine.repository.dto.TRepayTrialBillWithBLOBs;
import cn.caijiajia.repayengine.repository.mapper.TRepayTrialBillMapper;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.repaytrial.repository.IRepayTrialBillRepository;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Slf4j
@Repository
public class RepayTrialBillRepositoryImpl implements IRepayTrialBillRepository {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private TRepayTrialBillMapper mapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayPropertyValidator validator;

    @Override
    public void insert(RepayTrialBill repayTrialBill) {
        validator.validate(repayTrialBill);
        TRepayTrialBillWithBLOBs record = RepayTrialBillUtils.convert(repayTrialBill, modelMapper);
        record.setCreatedBy(CommonConst.REPAY_ENGINE);
        record.setUpdatedBy(CommonConst.REPAY_ENGINE);
        mapper.insertSelective(record);
    }

    @Override
    public List<RepayTrialBill> selectByRepayApplyNo(String repayApplyNo) {
        Args.notBlack(repayApplyNo, "repayApplyNo");

        TRepayTrialBillExample example = new TRepayTrialBillExample();
        TRepayTrialBillExample.Criteria criteria = example.createCriteria();

        criteria.andRepayApplyNoEqualTo(repayApplyNo);

        List<TRepayTrialBillWithBLOBs> tRepayTrialBillList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tRepayTrialBillList)) {
            return Lists.newArrayList();
        }
        return tRepayTrialBillList.stream()
                .map(source -> RepayTrialBillUtils.convert(source, modelMapper))
                .collect(Collectors.toList());
    }

    @Override
    public List<RepayTrialBill> selectByRepayTrialBillNo(String repayTrialBillNo) {
        Args.notBlack(repayTrialBillNo, "repayTrialBillNo");

        TRepayTrialBillExample example = new TRepayTrialBillExample();
        TRepayTrialBillExample.Criteria criteria = example.createCriteria();

        criteria.andRepayTrialBillNoEqualTo(repayTrialBillNo);

        List<TRepayTrialBillWithBLOBs> tRepayTrialBillList = mapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(tRepayTrialBillList)) {
            return Lists.newArrayList();
        }
        if (CollectionUtils.size(tRepayTrialBillList) > 1) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.DATABASE_SELECT_MULTI_RECORD_ERROR.getMsg(), repayTrialBillNo));
        }
        return tRepayTrialBillList.stream()
                .map(source -> RepayTrialBillUtils.convert(source, modelMapper))
                .collect(Collectors.toList());
    }
}
