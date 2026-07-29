package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubLoanDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubLoanFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubTermDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubTermFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanFundPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermFundPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermPo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 根据uid和订单号修复订单号
 *
 * @description: ZHXFixBillNo - 根据uid和原始订单号查询，修复成新订单号
 * @author: zfl
 * @create: 2025-11-27
 **/
@Component
@Slf4j
public class ZHXFixBillNo implements IDataHandleService {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ZHXSubLoanDaoImpl subLoanDao;
    @Autowired
    private ZHXSubTermDaoImpl subTermDao;
    @Autowired
    private ZHXSubLoanFundDaoImpl subLoanFundDao;
    @Autowired
    private ZHXSubTermFundDaoImpl subTermFundDao;

    @Override
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxFixBillNo:" + JSONObject.toJSONString(dataMigrateDetail));

        String uid = dataMigrateDetail.getUid();

        // 从dynamicFields解析原始订单号和新订单号
        String dynamicFields = dataMigrateDetail.getDynamicFields();
        if (StringUtils.isEmpty(dynamicFields)) {
            log.error("dynamicFields为空, uid:{}", uid);
            throw new RuntimeException("dynamicFields为空");
        }

        JSONObject fieldsJson = JSONObject.parseObject(dynamicFields);
        String oldFundBillNo = fieldsJson.getString("oldFundBillNo");
        String newFundBillNo = fieldsJson.getString("newFundBillNo");
        String oldBillNo = fieldsJson.getString("oldBillNo");
        String newBillNo = fieldsJson.getString("newBillNo");

        if (StringUtils.isEmpty(oldBillNo) || StringUtils.isEmpty(newBillNo)) {
            log.error("原始订单号或新订单号为空, uid:{}, oldBillNo:{}, newBillNo:{}", uid, oldBillNo, newBillNo);
            throw new RuntimeException("原始订单号或新订单号为空");
        }

        log.info("开始修复订单号, uid:{}, oldBillNo:{}, newBillNo:{}", uid, oldBillNo, newBillNo);
        // 修复cls_loan表的订单号
        ILoanDao loanDao = daoFactory.getDao(ILoanDao.class);
        LoanDO loanDo = loanDao.findLoan(uid, oldBillNo);
        if (loanDo != null) {
            loanDo.setBillNo(newBillNo);
            loanDao.save(loanDo);
            log.info("修复cls_loan订单号完成, uid:{}, oldBillNo:{}, newBillNo:{}",
                    uid, oldBillNo, newBillNo);
        } else {
            log.warn("cls_loan未找到匹配记录, uid:{}, oldBillNo:{}", uid, oldBillNo);
        }
        // 修复cls_term表的订单号
        ITermDao termDao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList = termDao.findTermList(uid, oldBillNo);
        if (CollectionUtils.isNotEmpty(termList)) {
            termList.forEach(term -> {
                term.setBillNo(newBillNo);
                term.setTermId(term.getTermId().replace(oldBillNo, newBillNo));
            });
            termDao.saveAll(termList);
        }
        // 修复cls_sub_loan表的订单号
        List<ClsSubLoanPo> subLoanList = subLoanDao.findSubLoanPoListByMainBillNo(uid, oldBillNo);
        if (CollectionUtils.isNotEmpty(subLoanList)) {
            subLoanList.forEach(
                    subLoan -> {
                        subLoan.setMainBillNo(newBillNo);
                        subLoan.setSubBillNo(subLoan.getSubBillNo().replace(oldBillNo, newBillNo));
                    }
            );
            subLoanDao.save(subLoanList);
        }

        // 修复cls_sub_term表的订单号
        List<ClsSubTermPo> subTermDOS = subTermDao.findSubTermPoListByMainBillNo(uid, oldBillNo);
        if (CollectionUtils.isNotEmpty(subTermDOS)) {
            subTermDOS.forEach(
                    subTerm -> {
                        subTerm.setMainBillNo(newBillNo);
                        subTerm.setSubBillNo(subTerm.getSubBillNo().replace(oldBillNo, newBillNo));
                        subTerm.setTermId(subTerm.getTermId().replace(oldBillNo, newBillNo));
                    }
            );
            subTermDao.save(subTermDOS);
        }

        // 修复cls_Loan_Tag表的订单号
        ILoanTagDao loanTagDao = daoFactory.getDao(ILoanTagDao.class);
        LoanTagDO loanTag = loanTagDao.findLoanTag(uid, oldBillNo);
        if (loanTag != null) {
            loanTag.setBillNo(newBillNo);
            loanTagDao.save(loanTag);
        }
        // 修复cls_Term_Tag表的订单号
        ITermTagDao termTagDao = daoFactory.getDao(ITermTagDao.class);
        List<TermTagDO> termTagDOS = termTagDao.findTermTagList(uid, oldBillNo);
        if (CollectionUtils.isNotEmpty(termTagDOS)) {
            termTagDOS.forEach(termTag -> {
                termTag.setBillNo(newBillNo);
                termTag.setTermId(termTag.getTermId().replace(oldBillNo, newBillNo));
            });
            termTagDao.save(termTagDOS);
        }
        // 修复cls_loan_fund表的订单号
        ILoanFundDao loanFundDao = daoFactory.getDao(ILoanFundDao.class);
        LoanFundDO loanFundDO = loanFundDao.findLoanFund(uid, oldFundBillNo);
        if (loanFundDO != null) {
            loanFundDO.setBillNo(newFundBillNo);
            loanFundDO.setOutBillNo(newBillNo);
            loanFundDao.save(loanFundDO);
        }

        ITermFundDao termFundDao = daoFactory.getDao(ITermFundDao.class);
        // 修复cls_term表的订单号
        List<TermFundDO> termFundDOS = termFundDao.findTermList(uid, Lists.newArrayList(oldFundBillNo));
        if (CollectionUtils.isNotEmpty(termFundDOS)) {
            termFundDOS.forEach(term -> {
                term.setBillNo(newFundBillNo);
                term.setTermId(term.getTermId().replace(oldFundBillNo, newFundBillNo));
            });
            termFundDao.saveAll(termFundDOS);
        }
        // 修复cls_sub_loan_fund表的订单号
        List<ClsSubLoanFundPo> subLoanFundPoList = subLoanFundDao.findSubLoanFundPoListByMainBillNo(uid, oldFundBillNo);
        if (CollectionUtils.isNotEmpty(subLoanFundPoList)) {
            subLoanFundPoList.forEach(
                    subLoanFundPo -> {
                        subLoanFundPo.setSubBillNo(subLoanFundPo.getSubBillNo().replace(oldFundBillNo, newFundBillNo));
                        subLoanFundPo.setMainBillNo(newFundBillNo);
                    }
            );
            subLoanFundDao.save(subLoanFundPoList);
        }
        // 修复cls_sub_term_fund表的订单号
        List<ClsSubTermFundPo> subTermFundPoList = subTermFundDao.findSubTermPoListByMainBillNo(uid, oldFundBillNo);
        if (CollectionUtils.isNotEmpty(subTermFundPoList)) {
            subTermFundPoList.forEach(
                    subTermFundPo -> {
                        subTermFundPo.setSubBillNo(subTermFundPo.getSubBillNo().replace(oldFundBillNo, newFundBillNo));
                        subTermFundPo.setMainBillNo(newFundBillNo);
                        subTermFundPo.setTermId(subTermFundPo.getTermId().replace(oldFundBillNo, newFundBillNo));
                    }
            );
            subTermFundDao.save(subTermFundPoList);
        }

    }
}