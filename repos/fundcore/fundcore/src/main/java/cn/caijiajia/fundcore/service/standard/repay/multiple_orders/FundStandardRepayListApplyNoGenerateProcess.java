package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class FundStandardRepayListApplyNoGenerateProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private TransLogService transLogService;
    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        // todo 下面代码可优化重构

        String bank = repayListTransBo.getBank();
        String repayNo = sequenceUtil.getSeqNo(bank, BizSupportEnum.REPAY);
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andParentSerialEqualTo(repayListTransBo.getBizSerial());
        List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
        //回购类型和还款类型流水号生成规则区分
        if (BizSupportEnum.BUY_BACK.name().equals(transLogs.get(0).getTransType())){
            String buyBackNo=sequenceUtil.getSeqNo(bank, BizSupportEnum.BUY_BACK);
            if(StringUtils.isNotBlank(buyBackNo)){
                repayNo = buyBackNo;
            }
        }
        if (StringUtils.isNotBlank(repayNo)) {
            transLogService.updateTransLogSerialNoByParentSerials(repayListTransBo.getBizSerial(),repayNo);
            repayListTransBo.setRepayApplyNo(repayNo);
            String finalRepayNo = repayNo;
            repayListTransBo.getRepayTransBoList().forEach(repayTransBo -> repayTransBo.setRepayApplyNo(finalRepayNo));
        } else {
            // 生成失败，抛异常
            throw new CjjClientException(ErrorResponse.DB_UPDATE_ERR_CODE, "多订单还款申请号生成失败");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
