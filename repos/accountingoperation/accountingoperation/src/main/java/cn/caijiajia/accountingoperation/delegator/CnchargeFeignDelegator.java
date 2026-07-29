package cn.caijiajia.accountingoperation.delegator;

import cn.caijiajia.cncharge.common.bo.req.KeFuDeductLoanFeeReq;
import cn.caijiajia.cncharge.common.bo.req.KeFuLoanFeeReq;
import cn.caijiajia.cncharge.common.bo.resp.KeFuDeductLoanFeeResp;
import cn.caijiajia.cncharge.common.bo.resp.KeFuLoanFeeCardResp;
import cn.caijiajia.cncharge.common.bo.resp.KeFuLoanFeeOrderResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * date 2019/6/27
 * time 下午2:28
 *
 * @author lilongsheng
 */

@FeignClient(value = "cncharge", path = "/cncharge")
public interface CnchargeFeignDelegator {

    @PostMapping(value = "/kefu/loanFeeOrder")
    KeFuLoanFeeOrderResp keFuGetLoanFeeOrder(@RequestBody KeFuLoanFeeReq req);

    @PostMapping(value = "/kefu/loanFeeCards")
    List<KeFuLoanFeeCardResp> keFuGetLoanFeeCards(@RequestBody KeFuLoanFeeReq req);

    @PostMapping(value = "/kefu/deductFee")
    KeFuDeductLoanFeeResp keFuDeductLoanFee(@RequestBody KeFuDeductLoanFeeReq req);

}
