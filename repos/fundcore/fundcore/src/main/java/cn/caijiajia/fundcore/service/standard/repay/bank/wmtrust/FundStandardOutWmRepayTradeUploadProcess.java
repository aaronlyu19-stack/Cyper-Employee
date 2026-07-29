package cn.caijiajia.fundcore.service.standard.repay.bank.wmtrust;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.fundcore.enums.BizSupportEnum.REPAY;
import static cn.caijiajia.fundcore.enums.StatusEnum.*;
import static cn.caijiajia.fundcore.enums.TransCodeEnum.REPAY_SYNC;
import static cn.caijiajia.fundcore.enums.TransCodeEnum.REPAY_SYNC_QUERY;

/**
 * 外贸信托入账成功后操作
 *
 * @author liuchenglong
 * @date 2023/08/04/14:15
 */
@Slf4j
@Service
public class FundStandardOutWmRepayTradeUploadProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SequenceUtil sequenceUtil;

    private static final String REPAY_TRADE_UPLOAD_RESULT = "repayTradeUploadResult";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        String bank = repayTransBo.getBank();
        if (Objects.isNull(repayTransBo.getDataJson().get(REPAY_TRADE_UPLOAD_RESULT))) {
            repayTransBo.getDataJson().put("repayTradeUploadApplyNo", sequenceUtil.getSeqNo(bank, REPAY));
            CommonResult repayTradeUploadResult = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                    REPAY_SYNC, JSON.toJSONString(repayTransBo), CommonResult.class);
            if (repayTradeUploadResult != null && Objects.equals(repayTradeUploadResult.getStatus(), PROCESS)) {
                // 添加标识，以便不重新同步，而是走向查询
                repayTransBo.getDataJson().put(REPAY_TRADE_UPLOAD_RESULT, PROCESS.name());
            }
            if (repayTradeUploadResult != null && Objects.equals(repayTradeUploadResult.getStatus(), SUCCESS)) {
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("外贸信托还款流水信息上传失败，等待重试");
        }

        if (Objects.equals(repayTransBo.getDataJson().get(REPAY_TRADE_UPLOAD_RESULT), PROCESS.name())) {

            CommonResult repayTradeUploadQueryResult = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                    REPAY_SYNC_QUERY, JSON.toJSONString(repayTransBo), CommonResult.class);
            if (repayTradeUploadQueryResult != null && Objects.equals(repayTradeUploadQueryResult.getStatus(), FAIL)) {
                // 失败后，移除标识，以便重新同步
                repayTransBo.getDataJson().remove(REPAY_TRADE_UPLOAD_RESULT);
                return createPausedProcessResult("外贸信托还款流水信息上传查询结果为失败，等待重试");
            }
            if (repayTradeUploadQueryResult != null && Objects.equals(repayTradeUploadQueryResult.getStatus(), SUCCESS)) {
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("外贸信托还款流水信息上传查询结果未明，等待重试");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
