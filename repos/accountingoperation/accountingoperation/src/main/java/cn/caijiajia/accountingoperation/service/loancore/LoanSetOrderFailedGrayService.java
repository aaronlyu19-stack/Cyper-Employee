package cn.caijiajia.accountingoperation.service.loancore;

import cn.caijiajia.accountingoperation.bo.remittance.RemittanceWorkOrder;
import cn.caijiajia.accountingoperation.common.req.loancore.TFCWithdrawVoidReq;
import cn.caijiajia.accountingoperation.common.resp.loancore.TFCWithdrawVoidResp;
import cn.caijiajia.accountingoperation.feign.LoanCoreFeignClient;
import cn.caijiajia.loan.common.resp.operation.OrderFailedResp;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xiongzixuan
 * @date 2020/5/14 4:13 PM
 */
@Service
@Slf4j
public class LoanSetOrderFailedGrayService {

    private static final String WORK_ORDER_NO_KEY = "workOrderNo";

    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;

    public List<OrderFailedResp> setOrderFailed(List<String> orderNos, RemittanceWorkOrder remittanceWorkOrder) {
        List<OrderFailedResp> finalOrderFailedResps = Lists.newArrayList();
        // 构建新核心请求对象
        List<TFCWithdrawVoidReq.TFCWithdrawVoid> tfcWithdrawVoids = orderNos.stream()
                    .map(grayOrderNo -> TFCWithdrawVoidReq.TFCWithdrawVoid.builder().billNo(grayOrderNo).exTxnSeq(remittanceWorkOrder.getTaskNo()).build())
                    .collect(Collectors.toList());
            TFCWithdrawVoidReq tfcWithdrawVoidReq = TFCWithdrawVoidReq.builder().billNoList(tfcWithdrawVoids).build();
            TFCWithdrawVoidResp tfcWithdrawVoidResp = null;
            try {
                tfcWithdrawVoidResp = loanCoreFeignClient.tfcWithdrawVoid(tfcWithdrawVoidReq);
            } catch (Exception e) {
                log.error("call loancore failed",e);
            }
            if (tfcWithdrawVoidResp != null && CollectionUtils.isNotEmpty(tfcWithdrawVoidResp.getBillNoList())) {
                //新核心响应转换成老核心响应
                List<OrderFailedResp> grayOrderFailedResps = tfcWithdrawVoidResp.getBillNoList().stream().map(tfcWithdrawVoidRespBo -> {
                    OrderFailedResp orderFailedResp = new OrderFailedResp();
                    orderFailedResp.setOrderNo(tfcWithdrawVoidRespBo.getBillNo());
                    orderFailedResp.setResult("Y".equals(tfcWithdrawVoidRespBo.getSuccessInd()) ? "SUCCESS" : "FAIL");
                    return orderFailedResp;
                }).collect(Collectors.toList());
                finalOrderFailedResps.addAll(grayOrderFailedResps);
            }

        return finalOrderFailedResps;
    }


}
