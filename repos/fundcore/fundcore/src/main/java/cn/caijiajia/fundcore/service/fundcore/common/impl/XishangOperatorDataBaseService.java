package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;


@Slf4j
@Service
public class XishangOperatorDataBaseService extends OperatorDataBaseAdapter{

    @Override
    public void doAfterRepaySuccess(ProcessContext context, TransLog transLog) {

        RepayTransBo repayTransBo = (RepayTransBo) context.getRequestParam();
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();

        boolean isOffline = true;

        RepayTypeEnum repayTypeEnum = repayTransBo.getRepayReq().getRepayTypeEnum();
        if (repayTypeEnum != null && repayTypeEnum.equals(RepayTypeEnum.ONLINE)){
            isOffline = false;
        }

        //只对线下还款做更新
        if (!Objects.isNull(repayTrialResp) && isOffline){
            transLog.setAmount(repayTrialResp.getTrialAmount().intValue());
        }

        log.info("锡商还款transLog:{}", JSONObject.toJSONString(transLog));
    }

    @Override
    public String getBank() {
        return BankEnum.XISHANG.toString();
    }
}
