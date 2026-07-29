package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liuchenglong
 * @date 2022/01/17/12:45 下午
 */
@Service
public class FundStandardRepayApplyNoGenerateProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        // 创建还款申请号
        createRepayApplyNo(repayTransBo);

        return createSuccessProcessResult();
    }

    /**
     * 创建还款申请号
     *
     * @param repayTransBo
     */
    public void createRepayApplyNo(RepayTransBo repayTransBo) {
        TransLog transLog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
        String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
        //回购类型和还款类型流水号生成规则区分
        if (BizSupportEnum.BUY_BACK.name().equals(transLog.getTransType())) {
            String buyBackNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.BUY_BACK);
            if (StringUtils.isNotBlank(buyBackNo)) {
                repayNo = buyBackNo;
            }
        }
        if (StringUtils.isNotBlank(repayNo)) {
            TransLog uploadLog = new TransLog();
            uploadLog.setTransSerial(transLog.getTransSerial());
            uploadLog.setSerialNo(repayNo);
            transLogService.updateByPrimaryKeySelective(uploadLog);
            repayTransBo.setRepayApplyNo(repayNo);
        } else {
            // 生成失败，抛异常
            throw new CjjClientException(ErrorResponse.DB_UPDATE_ERR_CODE, "还款申请号生成失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
