package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.ComfirmSignContractReq;
import cn.caijiajia.paymentengine.common.request.ConfirmNoCodeBindCardReq;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.request.TrySignContractReq;
import cn.caijiajia.paymentengine.common.response.ComfirmSignContractResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.RefreshSignCardResp;
import cn.caijiajia.paymentengine.common.response.TrySignContractResp;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.sign.ISignContractService;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 发起协议签约请求
 *
 * @author: wuqingwu
 * @create: 2025/04/10 13:55
 */
@Slf4j
@RequestMapping("/sign")
@RestController
public class SignContractController {

    @Autowired
    private ISignContractService signContractService;
    @Autowired
    private ICardTransService cardTransService;

    /**
     * 发起协议签约
     * @param trySignContractReq 发起协议签约请求对象
     * @return 发起协议签约结果
     */
    @ApiOperation("发起协议签约")
    @RequestMapping(value = "/trySignContract", method = RequestMethod.POST)
    public TrySignContractResp trySignContract(@Valid @RequestBody TrySignContractReq trySignContractReq){
        try {
            return signContractService.trySignContract(trySignContractReq);
        } catch (CjjServerException c){
            log.warn("发起协议签约服务异常:{}",c.getMessage());
            cardTransService.initAbortByBizSerial(trySignContractReq.getBizSerial(), c.getCode(), c.getMessage());
            return RespUtil.createResp(c.getCode(),c.getMessage(),TrySignContractResp.builder().build());
        } catch (Exception e){
            log.warn("发起协议签约未知异常:{}",e.getMessage());
            cardTransService.initAbortByBizSerial(trySignContractReq.getBizSerial(), HBCode.HBCODE_DEFAULT_CODE.getCode(), e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),TrySignContractResp.builder().build());
        }
    }

    /**
     * 确认协议签约
     * @param comfirmSignContract 确认协议签约请求
     * @return 确认协议签约结果
     */
    @ApiOperation("确认协议签约")
    @RequestMapping(value = "/comfirmSignContract", method = RequestMethod.POST)
    public ComfirmSignContractResp comfirmSignContract(@Valid @RequestBody ComfirmSignContractReq comfirmSignContract){
        try {
            return signContractService.comfirmSignContract(comfirmSignContract);
        } catch (CjjServerException c){
            return RespUtil.createResp(c.getCode(),c.getMessage(),ComfirmSignContractResp.builder().build());
        } catch (Exception e){
            log.warn("确认协议签约异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),ComfirmSignContractResp.builder().build());
        }
    }


    /**
     * 更新签约卡
     * @param refreshSignCardReq 更新签约卡请求
     * @return 更新签约卡结果
     */
    @ApiOperation("更新签约卡")
    @RequestMapping(value = "/refreshSignCard", method = RequestMethod.POST)
    public RefreshSignCardResp refreshSignCard(@Valid @RequestBody RefreshSignCardReq refreshSignCardReq){
        try {
            return signContractService.refreshSignCard(refreshSignCardReq);
        } catch (CjjServerException c){
            return RespUtil.createResp(c.getCode(),c.getMessage(),RefreshSignCardResp.builder().build());
        } catch (Exception e){
            log.warn("更新签约卡异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),RefreshSignCardResp.builder().build());
        }
    }
}
