package cn.caijiajia.payment.feignclient;

import cn.caijiajia.loanutil.bo.CardBinBo;
import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.DeductLimitReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * @author liMingLiang
 * @since 2019/11/11
 * @deprecated 已废弃，请尽快弃用
 */
@Deprecated
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT)
public interface PaymentDeprecatedFeignClient {

    /**
     * 根据卡号获取卡片相关信息
     */
    @GetMapping(value = "/cardInfo")
    CardBinBo getCardInfo(@RequestParam("cardNo") String cardNo,
                          @RequestParam("cardType") String cardType,
                          @RequestParam("validateLength") Boolean validateLength,
                          @RequestParam("validateSuperNet") Boolean validateSuperNet);

    @PostMapping(value = "/bankInfoPost")
    List<CardBinBo> getBankInfoBypost(@Valid @RequestBody DeductLimitReq req);

}
