package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.qinnobank;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zbank.ZbankCompensatoryReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 秦农代偿对账
 *
 * @author 胡彪
 * @date 2020-07-07
 */
@Service
public class QinnobankCompensatoryReconService extends ZbankCompensatoryReconService {
    @Override
    protected BankEnum getBank() {
        return BankEnum.QINNOBANK;
    }

    @Override
    protected Integer getFreeFeeDays() {
        return 4;
    }

    /**
     * 跟还款对账文件为同一文件
     */
    @Override
    protected String assembFileName(String dateStr, String type) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append(ReconciliationConstant.TYPE_REPAY).append("/");
        fileNameBuilder.append(dateStr);
        // S3对账文件路径
        return fileNameBuilder.toString();
    }

    @Override
    protected Date getRepaidTime(String dateStr) {
        try {
            return DateUtils.stringToDate(dateStr, DateStyle.YYYY_MM_DD);
        } catch (Exception e) {
            return null;
        }
    }
}
