package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P20001")
public class RepayTrialBizFlowP20001Service extends BaseBillRepayTrialBizFlowProcess {


    @Override
    protected ProcessResult process(BillRepayBizFlowContext repayBizFlowContext) {
        BillRepaymentTrialReq billRepaymentTrialReq = repayBizFlowContext.getRepaymentTrialReqV3();
        checkParam(billRepaymentTrialReq);


        BizFlowRepaymentTrialBo repaymentTrialBo = getBizFlowRepaymentTrialBo(billRepaymentTrialReq);
        //还款时间转换为日期
        Date repayDay = new DateTime(repaymentTrialBo.getRepayDate()).withTimeAtStartOfDay().toDate();
        repaymentTrialBo.setRepayDate(repayDay);
        billRepaymentTrialReq.setRepayDate(repayDay);

        repayBizFlowContext.setOriginalRepaymentTrialBo(repaymentTrialBo);


        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return "P10001-参数转换";
    }

    private BizFlowRepaymentTrialBo getBizFlowRepaymentTrialBo(BillRepaymentTrialReq repaymentTrialReqV3) {
        return BeanCopyUtil.depthCopy(repaymentTrialReqV3, BizFlowRepaymentTrialBo.class);
    }

    private void checkParam(BillRepaymentTrialReq repaymentTrialReqV3) {
        if(repaymentTrialReqV3.getTrialType() == TrialTypeEnum.BY_AMOUNT
                && repaymentTrialReqV3.getRepayAmount() == null
                && CollectionUtils.isEmpty(repaymentTrialReqV3.getTrialDeducts())) {
            throw new IllegalArgumentException("根据还款金额试算需传入还款金额或还款单");
        }


    }
}
