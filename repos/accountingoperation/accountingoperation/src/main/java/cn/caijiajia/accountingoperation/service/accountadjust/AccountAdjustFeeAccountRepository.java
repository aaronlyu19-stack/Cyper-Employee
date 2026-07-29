package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.bo.FeeAccountBo;
import cn.caijiajia.accountingoperation.domain.AccountAdjustFeeAccount;
import cn.caijiajia.accountingoperation.domain.AccountAdjustFeeAccountExample;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustFeeAccountMapper;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * date 2019/7/12
 * time 下午5:35
 *
 * @author lilongsheng
 */
@Repository
@Slf4j
public class AccountAdjustFeeAccountRepository {

    @Autowired
    private AccountAdjustFeeAccountMapper accountAdjustFeeAccountMapper;

    public void updateAdjustFailRecord(Map<String, List<FeeAccountBo>> planMap) {
        for (Map.Entry<String, List<FeeAccountBo>> entry : planMap.entrySet()) {
            AccountAdjustFeeAccountExample example = new AccountAdjustFeeAccountExample();
            example.createCriteria().andStagePlanNoEqualTo(entry.getKey());
            List<AccountAdjustFeeAccount> accountAdjustFeeAccounts = accountAdjustFeeAccountMapper.selectByExample(example);
            if (CollectionUtils.isEmpty(accountAdjustFeeAccounts)) {
                throw new CjjClientException(12001, "根据分期找不到对应的算费信息表");
            }
            AccountAdjustFeeAccount accountAdjustFeeAccount = accountAdjustFeeAccounts.get(0);
            AccountAdjustFeeAccount updateRecord = new AccountAdjustFeeAccount();

            // 兼容后续需求的某一个费用的调整
            for (FeeAccountBo feeAccountBo : entry.getValue()) {
                buildUpdateRecord(accountAdjustFeeAccount, updateRecord, feeAccountBo);
            }
            accountAdjustFeeAccountMapper.updateByPrimaryKeySelective(updateRecord);
        }
    }

    private void buildUpdateRecord(AccountAdjustFeeAccount accountAdjustFeeAccount, AccountAdjustFeeAccount updateRecord, FeeAccountBo feeAccountBo) {
        updateRecord.setId(accountAdjustFeeAccount.getId());
        if (feeAccountBo.getDirection().equals(AccountAdjustOrderDirectionEnum.UP.name())) {
            switch (feeAccountBo.getAccountAdjustFeeTypeEnum()) {
                case FEE:
                    updateRecord.setFee(accountAdjustFeeAccount.getFee() + feeAccountBo.getAmount());
                    break;
                case INTEREST:
                    updateRecord.setInterest(accountAdjustFeeAccount.getInterest() + feeAccountBo.getAmount());
                    break;
                case LATE_FEE:
                    updateRecord.setLateFee(accountAdjustFeeAccount.getLateFee() + feeAccountBo.getAmount());
                    break;
                case WARRANTY_FEE:
                    updateRecord.setWarrantyFee(accountAdjustFeeAccount.getWarrantyFee() + feeAccountBo.getAmount());
                    break;
                case AMC_FEE:
                    updateRecord.setAmcFee(AmountUtil.null2Zero(accountAdjustFeeAccount.getAmcFee()) + AmountUtil.null2Zero(feeAccountBo.getAmount()));
                    break;
                case EARLY_SETTLE_FEE:
                    updateRecord.setEarlySettle(accountAdjustFeeAccount.getEarlySettle() + feeAccountBo.getAmount());
                    break;
                default:
                    break;
            }
        } else {
            switch (feeAccountBo.getAccountAdjustFeeTypeEnum()) {
                case FEE:
                    int fee = accountAdjustFeeAccount.getFee() - feeAccountBo.getAmount();
                    updateRecord.setFee(fee);
                    break;
                case INTEREST:
                    int interest = accountAdjustFeeAccount.getInterest() - feeAccountBo.getAmount();
                    updateRecord.setInterest(interest);
                    break;
                case LATE_FEE:
                    int lateFee = accountAdjustFeeAccount.getLateFee() - feeAccountBo.getAmount();
                    updateRecord.setLateFee(lateFee);
                    break;
                case WARRANTY_FEE:
                    int warrantyFee = accountAdjustFeeAccount.getWarrantyFee() - feeAccountBo.getAmount();
                    updateRecord.setWarrantyFee(warrantyFee);
                    break;
                case AMC_FEE:
                    int amcFee = AmountUtil.null2Zero(accountAdjustFeeAccount.getAmcFee()) - AmountUtil.null2Zero(feeAccountBo.getAmount());
                    updateRecord.setAmcFee(amcFee);
                    break;
                case EARLY_SETTLE_FEE:
                    updateRecord.setEarlySettle(accountAdjustFeeAccount.getEarlySettle() - feeAccountBo.getAmount());
                    break;
                default:
                    break;
            }
        }
    }

    public List<AccountAdjustFeeAccount> queryRecordByStagePlanNos(List<String> stagePlanNos) {
        AccountAdjustFeeAccountExample example = new AccountAdjustFeeAccountExample();
        example.createCriteria().andStagePlanNoIn(stagePlanNos);
        return accountAdjustFeeAccountMapper.selectByExample(example);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void batchInsert(List<AccountAdjustBo.AccountAdjustFeeAccountInfo> accountAdjustFeeAccountInfos) {
        accountAdjustFeeAccountMapper.batchInsert(accountAdjustFeeAccountInfos);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void updateRecordByStagePlanNos(List<AccountAdjustBo.AccountAdjustFeeAccountInfo> accountAdjustFeeAccountInfos) {
        accountAdjustFeeAccountInfos.forEach(v -> {
            AccountAdjustFeeAccountExample example = new AccountAdjustFeeAccountExample();
            example.createCriteria().andStagePlanNoEqualTo(v.getStagePlanNo());
            AccountAdjustFeeAccount updateRecord = new AccountAdjustFeeAccount();
            updateRecord.setPrincipal(v.getPrincipal());
            updateRecord.setFee(v.getFee());
            updateRecord.setLateFee(v.getLateFee());
            updateRecord.setInterest(v.getInterest());
            updateRecord.setWarrantyFee(v.getWarrantyFee());
            updateRecord.setEarlySettle(v.getEarlySettle());
            accountAdjustFeeAccountMapper.updateByExampleSelective(updateRecord, example);
        });

    }

    public void saveAccountAdjustFeeAccountInfo(List<AccountAdjustBo.AccountAdjustFeeAccountInfo> feeAccountInfos) {
        List<AccountAdjustBo.AccountAdjustFeeAccountInfo> accountAdjustFeeAccountInfos = feeAccountInfos;
        List<String> stagePlanNos = accountAdjustFeeAccountInfos.stream().map(AccountAdjustBo.AccountAdjustFeeAccountInfo::getStagePlanNo).collect(Collectors.toList());
        List<AccountAdjustFeeAccount> accountAdjustFeeAccounts = queryRecordByStagePlanNos(stagePlanNos);
        if (CollectionUtils.isEmpty(accountAdjustFeeAccounts)) {
            batchInsert(accountAdjustFeeAccountInfos);
        } else {
            List<String> existStagePlanNos = accountAdjustFeeAccounts.stream().map(AccountAdjustFeeAccount::getStagePlanNo).collect(Collectors.toList());
            stagePlanNos.removeAll(existStagePlanNos);
            List<AccountAdjustBo.AccountAdjustFeeAccountInfo> updateRecords = accountAdjustFeeAccountInfos.stream().filter(v -> existStagePlanNos.contains(v.getStagePlanNo())).collect(Collectors.toList());
            List<AccountAdjustBo.AccountAdjustFeeAccountInfo> insertRecords = accountAdjustFeeAccountInfos.stream().filter(v -> stagePlanNos.contains(v.getStagePlanNo())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(updateRecords)) {
                updateRecordByStagePlanNos(updateRecords);
            }
            if (CollectionUtils.isNotEmpty(insertRecords)) {
                batchInsert(insertRecords);
            }
        }
        log.info("AccountAdjustFeeAccountInfo 处理完成");
    }
}