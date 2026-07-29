package cn.caijiajia.repayengine.service.income.impl;

import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.service.income.IIncomeService;
import cn.caijiajia.repayengine.service.income.repository.IIncomeBillRepository;
import cn.caijiajia.repayengine.service.income.repository.dto.IncomeBill;
import cn.caijiajia.repayengine.service.income.util.IncomeBillRecordBuilder;
import cn.caijiajia.repayengine.service.income.util.IncomeBillRecordV3Builder;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.sunline.feignclient.model.tfc.RepayIncomeReqFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/5/8
 */
@Slf4j
@Service
public class IncomeServiceImpl implements IIncomeService {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IIncomeBillRepository incomeBillRepository;

    /**
     * 根据入账试算信息进行记录
     */
    @Override
    public void insertFromIncomeTrial(RepayApplyBo repayApplyBo, Map<String, BaseDeductBill> deductBillMap, RepayIncomeReq incomeTrialReq, RepayIncomeResp incomeTrialResp) {
        List<IncomeBill> incomeBillList = null;
        try {
            incomeBillList = IncomeBillRecordBuilder.buildIncomeBillList(repayApplyBo, deductBillMap, incomeTrialReq, incomeTrialResp);
        } catch (Exception e) {
            RE_LOG.warn(e, "入账单创建出现异常，请尽快排查");
        }
        if (CollectionUtils.isEmpty(incomeBillList)) {
            RE_LOG.warn(null, LogPayLoad.of("生成的入账单为空", incomeTrialResp));
            return;
        }
        try {
            incomeBillRepository.insertBatch(incomeBillList);
        } catch (DuplicateKeyException e) {
            RE_LOG.warn(e, LogPayLoad.of("入账单incomeBill持久化发生异常，插入重复", incomeBillList));
        } catch (IllegalArgumentException e) {
            RE_LOG.error(e, LogPayLoad.of("入账单incomeBill持久化发生异常", incomeBillList));
            throw e;
        }
    }

    /**
     * 根据入账试算信息进行记录
     */
    @Override
    public void insertFromIncomeTrialV3(RepayApplyBo repayApplyBo, Map<String, DeductBill> deductBillMap, RepayIncomeReqFeign repayIncomeReqFeign, RepayIncomeResp incomeTrialResp) {
        List<IncomeBill> incomeBillList = null;
        try {
            incomeBillList = IncomeBillRecordV3Builder.buildIncomeBillList(repayApplyBo, deductBillMap, repayIncomeReqFeign, incomeTrialResp);
        } catch (Exception e) {
            RE_LOG.warn(e, "入账单创建出现异常，请尽快排查");
        }
        if (CollectionUtils.isEmpty(incomeBillList)) {
            RE_LOG.warn(null, LogPayLoad.of("生成的入账单为空", incomeTrialResp));
            return;
        }
        try {
            incomeBillRepository.insertBatch(incomeBillList);
        } catch (DuplicateKeyException e) {
            RE_LOG.warn(e, LogPayLoad.of("入账单incomeBill持久化发生异常，插入重复", incomeBillList));
        } catch (IllegalArgumentException e) {
            RE_LOG.error(e, LogPayLoad.of("入账单incomeBill持久化发生异常", incomeBillList));
            throw e;
        }
    }
}
