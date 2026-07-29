package cn.caijiajia.fundcore.service.fundcore.common.impl.zjrcbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;


/**
 * @author huchen
 */
@Slf4j
@Service
public class ZjrcBankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static final String REPAY_UPLOAD_BIZ_KEY = "PF-fundaccount-fundcore_repay_standard_info_upload";

    private static final String SUFFIX = "-REPAY_FILE_UPLOAD";

    @Override
    public String getBank() {
        return BankEnum.ZJRCBANK.toString();
    }

    @Override
    public void doAfterRepayOver(ProcessContext context) {
        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        String bizSerial = repayTransBo.getBizSerial();
        if (Objects.equals(TransType.REPAY.name(), repayTransBo.getTransType())
                && repayTransBo.getContractNoSyncResponse() != null
                && StatusEnum.SUCCESS.equals(repayTransBo.getContractNoSyncResponse().getStatus())) {
            bizFlowFactory.createBizFlow(REPAY_UPLOAD_BIZ_KEY, bizSerial + SUFFIX, Maps.newHashMap(), repayTransBo);
        }
    }

}
