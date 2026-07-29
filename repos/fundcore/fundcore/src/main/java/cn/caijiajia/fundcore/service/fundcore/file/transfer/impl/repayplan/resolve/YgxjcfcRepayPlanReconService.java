package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repayplan.resolve;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 这边生成还款计划对账文件
 * Created by huangshimin on 2021-06-03.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YGXJCFC)
public class YgxjcfcRepayPlanReconService implements IRepayPlanResolveService {


    @Override
    public List<String> getStageOrder(Date date) {
        // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/plan/");
        fileNameBuilder.append(new DateTime(date).toString("yyyyMMdd"));
        // S3对账文件路径
        return Lists.newArrayList(fileNameBuilder.toString());
    }

}
