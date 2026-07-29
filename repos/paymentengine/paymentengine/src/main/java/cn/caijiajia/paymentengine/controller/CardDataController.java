package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.request.CardInfoReq;
import cn.caijiajia.paymentengine.common.request.CardTransReq;
import cn.caijiajia.paymentengine.common.request.DefaultDebitCardReq;
import cn.caijiajia.paymentengine.common.response.CardInfoResp;
import cn.caijiajia.paymentengine.common.response.CardTransResp;
import cn.caijiajia.paymentengine.common.response.DefaultDebitCardResp;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import cn.caijiajia.paymentengine.common.vo.CardTransVo;
import cn.caijiajia.paymentengine.common.vo.DefaultCardVo;
import cn.caijiajia.paymentengine.service.bo.CardInfoBo;
import cn.caijiajia.paymentengine.service.bo.DefaultCardBo;
import cn.caijiajia.paymentengine.service.card.ICardDataService;
import cn.caijiajia.paymentengine.util.ConvertUtils;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/03 16:52
 */
@RequestMapping("/card/data")
@RestController
@Slf4j
public class CardDataController {

    @Autowired
    private ICardDataService cardDataService;
    @Autowired
    private ModelMapper modelMapper;

    @ApiOperation("卡交易记录查询")
    @RequestMapping(value = "/getCardTransList", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "paymentengine")
    public CardTransResp getCardTransList(@Valid @RequestBody CardTransReq cardTransReq){
        PagingResult<CardTransVo> result = cardDataService.getCardTransList(cardTransReq);
        CardTransResp resp = modelMapper.map(result, CardTransResp.class);
        resp.setCardTransList(result.getRecords());
        return RespUtil.createSuccessResp(resp);
    }

    @ApiOperation("查询卡列表,包含预绑卡")
    @RequestMapping(value = "/getCardInfoList", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "paymentengine")
    public CardInfoResp getCardInfoList(@Valid @RequestBody CardInfoReq cardInfoReq){
        try {
            List<CardInfoBo> cardInfoBoList= cardDataService.getCardInfoList(cardInfoReq);
            List<CardInfoVo> cardInfoVoList = ConvertUtils.convertByMapper(cardInfoBoList, CardInfoVo.class, modelMapper);
            return RespUtil.createSuccessResp(CardInfoResp.builder().cardInfoList(cardInfoVoList).build());
        } catch (CjjServerException c){
            return RespUtil.createResp(c.getCode(),c.getMessage(),CardInfoResp.builder().build());
        } catch (Exception e){
            log.warn("查询异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),CardInfoResp.builder().build());
        }
    }

    @ApiOperation("查询储蓄卡默认卡列表")
    @RequestMapping(value = "/getDefaultDebitCardList", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "paymentengine")
    public DefaultDebitCardResp getDefaultDebitCardList(@Valid @RequestBody DefaultDebitCardReq defaultDebitCardReq){
        try {
            List<DefaultCardBo> defaultCardBoList= cardDataService.getDefaultDebitCardList(defaultDebitCardReq);
            List<DefaultCardVo> defaultCardVoList = ConvertUtils.convertByMapper(defaultCardBoList, DefaultCardVo.class, modelMapper);
            return RespUtil.createSuccessResp(DefaultDebitCardResp.builder().defaultCardVoList(defaultCardVoList).build());
        } catch (CjjServerException c){
            return RespUtil.createResp(c.getCode(),c.getMessage(),DefaultDebitCardResp.builder().build());
        } catch (Exception e){
            log.warn("查询异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),DefaultDebitCardResp.builder().build());
        }
    }
}
