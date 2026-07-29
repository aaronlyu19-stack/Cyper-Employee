package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.paymentengine.domain.bo.cardbin.CardBinBo;
import cn.caijiajia.paymentengine.service.cardbin.ICardBinService;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 银行卡服务接口
 * @version 1.0.0
 * @date 2021/9/26
 */
@RequestMapping("cardBin")
@RestController
public class CardBinController {


    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ICardBinService cardBinService;


    /**
     * 银行卡bin查询
     * @param cardNo 卡号，必传
     * @param cardType 卡类型，可为空
     *                 优先查卡系统；查询不到时，通过payment系统查询银联获取
     * @return 卡bin信息
     */
    @ApiOperation("银行卡BIN查询")
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    @GetMapping("/getCardBin")
    public CardBinResp getCardBin(@RequestParam("cardNo") String cardNo,
                                  @RequestParam(name = "cardType",required = false) String cardType,@RequestParam(name = "validateLength",required = false) Boolean validateLength){
        return convert(cardBinService.getCardBin(cardNo, cardType,validateLength));
    }

    private CardBinResp convert(CardBinBo cardBinBo){
        if(cardBinBo != null && StringUtils.isNotBlank(cardBinBo.getCardBin())){
            return modelMapper.map(cardBinBo,CardBinResp.class);
        }
        return null;
    }


}
