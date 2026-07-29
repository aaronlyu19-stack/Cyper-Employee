package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.*;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.*;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 根据uid删除相关数据
 * @description: ZHXDeleteByUid - 根据uid删除相关数据
 * @author: zfl
 * @create: 2025-11-12
 **/
@Component
@Slf4j
public class ZHXDeleteByUid implements IDataHandleService {

    @Autowired
    private ZHXClsLoanMapper clsLoanMapper;

    @Autowired
    private ZHXClsLoanFundMapper clsLoanFundMapper;

    @Autowired
    private ZHXClsTermMapper clsTermMapper;

    @Autowired
    private ZHXClsTermFundMapper clsTermFundMapper;

    @Autowired
    private ZHXAccountMapper accountMapper;

    @Autowired
    private ZHXCustomerSummaryPoMapper customerSummaryPoMapper;

    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:delete:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxDeleteByUid:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();

        // 删除cls_loan
        Condition<ClsLoanPo> loanCondition = new Condition<>(ClsLoanPo.class);
        loanCondition.and().andEqual(ClsLoanPo::getUid, uid);
        clsLoanMapper.delete(loanCondition);
        log.info("删除cls_loan完成, uid:{}", uid);

        // 删除cls_loan_fund
        Condition<ClsLoanFundPo> loanFundCondition = new Condition<>(ClsLoanFundPo.class);
        loanFundCondition.and().andEqual(ClsLoanFundPo::getUid, uid);
        clsLoanFundMapper.delete(loanFundCondition);
        log.info("删除cls_loan_fund完成, uid:{}", uid);

        // 删除cls_term
        Condition<ClsTermPo> termCondition = new Condition<>(ClsTermPo.class);
        termCondition.and().andEqual(ClsTermPo::getUid, uid);
        clsTermMapper.delete(termCondition);
        log.info("删除cls_term完成, uid:{}", uid);

        // 删除cls_term_fund
        Condition<ClsTermFundPo> termFundCondition = new Condition<>(ClsTermFundPo.class);
        termFundCondition.and().andEqual(ClsTermFundPo::getUid, uid);
        clsTermFundMapper.delete(termFundCondition);
        log.info("删除cls_term_fund完成, uid:{}", uid);

        // 删除account
        Condition<AccountPo> accountCondition = new Condition<>(AccountPo.class);
        accountCondition.and().andEqual(AccountPo::getUid, uid);
        accountMapper.delete(accountCondition);
        log.info("删除account完成, uid:{}", uid);

        // 删除customer_summary
        Condition<CustomerSummaryPo> customerSummaryCondition = new Condition<>(CustomerSummaryPo.class);
        customerSummaryCondition.and().andEqual(CustomerSummaryPo::getUid, uid);
        customerSummaryPoMapper.delete(customerSummaryCondition);
        log.info("删除customer_summary完成, uid:{}", uid);

        log.info("zhxDeleteByUid完成, uid:{}", uid);
    }
}
