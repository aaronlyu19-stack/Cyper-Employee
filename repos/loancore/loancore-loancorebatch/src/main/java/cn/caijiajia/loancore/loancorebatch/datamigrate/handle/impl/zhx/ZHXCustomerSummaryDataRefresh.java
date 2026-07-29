package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXLoanDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXTermDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermPo;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * desc: 客户、账户汇总数据刷新 【中禾信】仅限于中禾信使用，目前存储层数据结构不一致，无统一查询方法，先临时拆分
 *
 * @author 1+7
 * @date 2024/12/5 6:33 PM
 */
@Component
@Slf4j
public class ZHXCustomerSummaryDataRefresh implements IDataHandleService {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private ZHXLoanDaoImpl zhxLoanDao;
    @Autowired
    private ZHXTermDaoImpl zhxTermDao;

    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:term:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO migrateDetail) {
        log.info("termMigrate:" + JSONObject.toJSONString(migrateDetail));
        String uid = migrateDetail.getUid();

        // ~ 统计账户
        statAccountZHX(uid);
        // ~ 统计客户
        accountRepositoryProxy.statCustomerSummary(uid, null);
    }

    public void statAccountZHX(String uid) {
        List<ClsLoanPo> clsLoanPos = zhxLoanDao.findLoanListByUid(uid);
        if (CollectionUtils.isEmpty(clsLoanPos)) {
            return;
        }
        List<ClsTermPo> clsTermPos = zhxTermDao.findTermPoList(uid, clsLoanPos.stream().map(ClsLoanPo::getBillNo).collect(Collectors.toList()));
        Map<String,List<ClsLoanPo>> clsLoanPosMap = clsLoanPos.stream().collect(Collectors.groupingBy(ClsLoanPo::getAccountNo));
        Map<String,List<ClsTermPo>> clsTermPosMap = clsTermPos.stream().collect(Collectors.groupingBy(ClsTermPo::getBillNo));

        Map<String,List<ClsTermPo>> clsTermPosByAcctNoMap = clsLoanPosMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .flatMap(loan -> clsTermPosMap.getOrDefault(loan.getBillNo(), Collections.emptyList()).stream())
                                .collect(Collectors.toList())
                ));
        List<AccountDO> accountDOS = accountRepositoryProxy.queryAccountList(uid);
        accountDOS.forEach(accountDO -> statAccountZHX(accountDO, clsTermPosByAcctNoMap.get(accountDO.getAccountNo())));
    }

    /**
     *
     * @param account 账户信息
     * @param allTermList  用户【全量】分期数据
     */
    public void statAccountZHX(AccountDO account, List<ClsTermPo> allTermList) {
        if (CollectionUtils.isNotEmpty(allTermList)) {
            // 在贷本金
            final int loanPrinSum = allTermList.stream().mapToInt(ClsTermPo::getUnpaidPrin).sum();
            account.setLoanPrincipal(loanPrinSum);
            // 逾期天数
            final Integer maxOverdueDays = allTermList.stream().filter(loan -> loan.getOverdueDays() != null).max(Comparator.comparing(ClsTermPo::getOverdueDays)).map(ClsTermPo::getOverdueDays).orElse(IntegerUtil.ZERO);
            account.setOverdueDays(maxOverdueDays);
            final Integer hstMaxOverdueDays = account.getHstMaxOverdueDays();
            if (maxOverdueDays.compareTo(hstMaxOverdueDays) > 0) {
                account.setHstMaxOverdueDays(maxOverdueDays);
            }
            // 逾期阶段
            final OverDueStage hstMaxOverdueStage = account.getHstMaxOverdueStage();
            final OverDueStage maxOverdueStage = allTermList.stream().filter(loan -> loan.getOverdueStage() != null)
                    .max(Comparator.comparing(ClsTermPo::getOverdueStage))
                    .map(e-> OverDueStage.valueFrom(e.getOverdueStage())).orElse(OverDueStage.M0);
            account.setOverdueStage(maxOverdueStage);
            if (maxOverdueStage.getMin() > hstMaxOverdueStage.getMin()) {
                account.setHstMaxOverdueStage(maxOverdueStage);
            }
            accountRepositoryProxy.saveAccount(account);
        }
    }

}
