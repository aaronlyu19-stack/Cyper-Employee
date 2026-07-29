package cn.caijiajia.fundcore.service.fundtransflow.flowstatus;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.domain.FundRequestRecord;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * @desc ：对资交易流程 : 流程开始
 * @auth ：majc
 * @date ：2024/2/29
 **/
@Component
public class FundTransFlowStartProcessor extends AbstractFundTransFlowProcessor {
    @Override
    public ProcessResult processBefore(FundTransFlowContext context) {
        ProcessResult processResult = checkFlowStatus(context);
        if (processResult == null) {
            saveFlowRecord(context);
        }
        return processResult;
    }


    /**
     * 用于 校验监控进入初始化状态时的前置校验
     *
     * @param node
     * @param context
     * @return
     */
    public ProcessResult checkFlowStatus(FundTransFlowContext context) {
        try {
            String bizSerial = context.getBizSerial();
            FundRequestRecord fundRequestRecord = fundRequestRecordService.getFundRequestRecord(bizSerial, context.getBizType());
            if (fundRequestRecord != null) {
                catchWarn(JSONObject.toJSONString(fundRequestRecord));
                fundRequestRecord.setStatus(FundTransFLowStatusEnum.ERROR.name());
                fundRequestRecordService.updateRequestRecord(fundRequestRecord);
                return successResult("流程状态异常,跳过该流程");
            }

        } catch (Exception e) {
            catchWarn(context.getBizSerial(), e);
        }
        return null;
    }

    public void saveFlowRecord(FundTransFlowContext context) {
        exceptionHandler(() -> {
            FundRequestRecord fundRequestRecord = new FundRequestRecord();
            BeanUtils.copyProperties(context, fundRequestRecord);
            fundRequestRecord.setBizSerial(context.getBizSerial());
            fundRequestRecord.setBizType(context.getBizType().name());
            fundRequestRecord.setStatus(FundTransFLowStatusEnum.START.name());
            fundRequestRecord.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
            fundRequestRecordService.saveRequestRecord(fundRequestRecord);
        });
    }

    @Override
    public void processAfter(FundTransFlowContext context) {

    }

    @Override
    public FundTransFLowStatusEnum fundTransFlowStatus() {
        return FundTransFLowStatusEnum.START;
    }

}
