/**
 *
 */
package cn.caijiajia.payment.controller.obsolete;

import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.resp.CardBinResp;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinV2Bo;
import cn.caijiajia.payment.form.CardInfoRequestForm;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author gogogo
 */
@RestController
public class BankInfoController {

    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    /**
     * 根据卡号获取卡片相关信息
     */
    @RequestMapping(value = "/cardInfo", method = RequestMethod.GET)
    public CardBinBo getCardInfo(@SpringQueryMap CardInfoRequestForm form) {
        return bankInfoService.getCardInfo(form.getCardNo(), form.getCardType(), form.getValidateLength(),form.getValidateSuperNet());
    }

    /**
     * 通过支付渠道查询卡bin
     * @param cardNo
     * @return
     */
    @GetMapping("cardBin/getCardBin/{cardNo}")
    public CardBinResp getCardBin(@PathVariable(name = "cardNo") String cardNo){
        CardBinV2Bo cardBinBo = bankInfoService.getCardBinFromChinaPay(cardNo,null);
        if(cardBinBo != null){
            return modelMapper.map(cardBinBo,CardBinResp.class);
        }
        return null;
    }

}
