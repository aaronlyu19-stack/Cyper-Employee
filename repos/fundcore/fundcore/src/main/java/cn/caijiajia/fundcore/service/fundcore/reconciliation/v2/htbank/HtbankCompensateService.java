package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CommonReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zhanghua
 */
@Slf4j
@Service
public class HtbankCompensateService extends CommonReconService {

    protected List<String> getRepaySubTransTypeList() {
        return null;
    }


    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        return false;
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        return false;
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {

    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {

    }

    @Override
    protected BankEnum getBank() {
        return BankEnum.HTBANK;
    }



}
