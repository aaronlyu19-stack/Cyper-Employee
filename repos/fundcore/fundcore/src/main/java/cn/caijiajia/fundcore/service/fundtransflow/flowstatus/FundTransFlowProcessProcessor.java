package cn.caijiajia.fundcore.service.fundtransflow.flowstatus;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.domain.FundRequestRecord;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @desc ： 对资交易流程 : 处理中
 * @auth ：majc
 * @date ：2024/2/29
 **/
@Component
public class FundTransFlowProcessProcessor extends AbstractFundTransFlowProcessor {

    /**
     * 资方流程流转状态 ：处理中
     * 流程处理前 校验流程状态是否异常，数据合规性
     *
     * @param context
     * @return
     */
    @Override
    public ProcessResult processBefore(FundTransFlowContext context) {
        try {
            String bizSerial = context.getBizSerial();
            FundRequestRecord fundRequestRecord = fundRequestRecordService.getFundRequestRecord(bizSerial, context.getBizType());
            if (fundRequestRecord != null && FundTransFLowStatusEnum.ERROR.name().equals(fundRequestRecord.getStatus())) {
                catchWarn(JSONObject.toJSONString(fundRequestRecord));
                return pausedResult("流程状态异常,暂停该流程");
            }
            if (fundRequestRecord != null && context.getBizNo() != null && fundRequestRecord.getBizNo() != null) {
                boolean equals = context.getBizNo().equals(fundRequestRecord.getBizNo());
                if (!equals) {
                    catchWarn(JSONObject.toJSONString(fundRequestRecord));
                    return pausedResult("流程状态异常,暂停该流程");
                }
            }

        } catch (Exception e) {
            catchWarn(context.getBizSerial(), e);
        }
        return null;
    }

    /**
     * 资方流程流转状态 ：处理中
     * 流程处理中获取到资方明确结果，对相关数据进行记录
     *
     * @param context
     * @return
     */
    @Override
    public void processAfter(FundTransFlowContext context) {
        exceptionHandler(() -> {
            String bizSerial = context.getBizSerial();
            FundRequestRecord fundTransFlowRecord = fundRequestRecordService.getFundRequestRecord(bizSerial, context.getBizType());
            if (fundTransFlowRecord == null) {
                return;
            }
            JSONObject bizParam = fundTransFlowRecord.getBizParam() == null ? new JSONObject() : JSONObject.parseObject(fundTransFlowRecord.getBizParam());

            FundRequestRecord changeFlow = new FundRequestRecord();
            changeFlow.setId(fundTransFlowRecord.getId());
            changeFlow.setStatus(FundTransFLowStatusEnum.PROCESS.name());
            Optional.ofNullable(context.getBizParam()).ifPresent(v -> {
                bizParam.putAll(JSONObject.parseObject(JSONObject.toJSONString(v)));
                changeFlow.setBizParam(bizParam.toJSONString());
            });
            fundRequestRecordService.updateRequestRecord(changeFlow);
        });
    }

    @Override
    public FundTransFLowStatusEnum fundTransFlowStatus() {
        return FundTransFLowStatusEnum.PROCESS;
    }
}
