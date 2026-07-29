package cn.caijiajia.channelcoreapi.processor.settlecert;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.SettleCertMapping;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.repository.SettleCertRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.SettleCertRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 结清证明流程基类
 *
 * @author liuchenglong
 * @date 2025/09/06/16:07
 */
@Component
public abstract class BaseSettleCertProcess extends BaseProcess<SettleCertContext> {

    @Autowired
    private SettleCertRecordRepository settleCertRecordRepository;

    @Override
    protected boolean retryOnException(ProcessContext<SettleCertContext> processContext,
                                       SettleCertContext settleCertContext,
                                       Exception exception) {
        return true;
    }

    @Override
    protected void handException(ProcessContext<SettleCertContext> processContext, SettleCertContext settleCertContext, Exception exception) {
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
        if (exception instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) exception;

            SettleCertApplyBO settleCertApplyBO = settleCertContext.getSettleCertApplyBO();
            settleCertApplyBO.setCode(ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode()));
            settleCertApplyBO.setMsg(apiBizException.getErrorMsg());

            updateSettleCertRecord(settleCertApplyBO);
        }
    }

    /**
     * 上下文属性字段缺失时，加载上线文属性字段
     *
     * @param settleCertContext 结清证明上线文
     */
    protected void loadIfAbsent(SettleCertContext settleCertContext) {
        if (settleCertContext.getSettleCertApplyBO() == null) {
            String channel = settleCertContext.getChannel();
            String applySerial = settleCertContext.getApplySerial();
            String channelLoanId = settleCertContext.getChannelLoanId();
            // 获取文件纪录
            SettleCertRecord settleCertRecord = settleCertRecordRepository.findByChannelParams(channel, applySerial, channelLoanId);
            // 使用SettleCertRecord转换为SettleCertApplyBO
            SettleCertApplyBO settleCertApplyBO = SettleCertMapping.INSTANCE.convertToSettleCertApplyBO(settleCertRecord);
            settleCertContext.setSettleCertApplyBO(settleCertApplyBO);
        }
    }

    /**
     * 更新结清证明申请记录
     *
     * @param settleCertApplyBO 结清证明申请BO
     */
    protected void updateSettleCertRecord(SettleCertApplyBO settleCertApplyBO) {
        String channel = settleCertApplyBO.getChannel();
        String applySerial = settleCertApplyBO.getApplySerial();
        settleCertRecordRepository.updateSettleCertRecord(channel, applySerial, settleCertApplyBO);
    }

}
