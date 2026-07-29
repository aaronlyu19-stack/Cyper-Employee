package cn.caijiajia.accountingoperation.delegator;

import cn.caijiajia.bankgateway.common.bo.GetOrderInfoBo;
import cn.caijiajia.bankgateway.common.bo.OrderReexChangeBo;
import cn.caijiajia.bankgateway.common.bo.OrderReexChangeReq;
import cn.caijiajia.bankgateway.common.req.CipherRequest;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

/**
 * date 2019/6/24
 * time 下午2:39
 *
 * @author lilongsheng
 */
@FeignClient(value = "bankgateway", path = "/bankgateway")
public interface BankgatewayFeignDelegator {
    @PostMapping(value = "/querySupportBank")
    QuerySupportBankResp querySupportBank(@RequestBody QuerySupportBankReq querySupportBankReq);

    @PostMapping(value = "/repay")
    RepayResp repay(@Valid @RequestBody CipherRequest cipherRequest);

    /**
     * 退汇申请接口
     *
     * @param orderReexChangeReq
     */
    @PostMapping(value = "/orderReexChangeApply")
    OrderReexChangeBo orderReexChangeApply(@RequestBody OrderReexChangeReq orderReexChangeReq);

    /**
     * 退汇结果查询接口——待定
     *
     * @param reexChangeReq
     * @return
     */
    @PostMapping(value = "/orderReexChangeQuery")
    List<OrderReexChangeBo> orderReexChangeQuery(@RequestBody OrderReexChangeReq reexChangeReq);

    /**
     * 查询订单相关信息
     *
     * @param getOrderInfoBo
     * @return
     */
    @PostMapping(value = "/getOrderInfos")
    QueryOrderStatusResp getOrderInfos(@RequestBody GetOrderInfoBo getOrderInfoBo);

}
