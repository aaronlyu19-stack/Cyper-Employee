package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.response.ChannelResultResp;
import cn.caijiajia.paymentengine.service.card.IChannelResultService;
import cn.caijiajia.paymentengine.util.RespUtil;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @description: 查询渠道结果
 * @author: wuqingwu
 * @create: 2021/12/09 14:36
 */
@RequestMapping("/channel")
@RestController
@Deprecated
public class ChannelResultController {

    @Autowired
    private IChannelResultService channelResultService;


    @ApiOperation("卡交易记录查询")
    @RequestMapping(value = "/getChannelResult", method = RequestMethod.GET)
    @Deprecated
    public ChannelResultResp getChannelResult(@Valid @RequestParam(value = "bizSerial",required = true) String bizSerial){
        try {
            ChannelResultResp channelResul = channelResultService.getChannelResult(bizSerial);
            return RespUtil.createSuccessResp(channelResul);
        } catch (CjjServerException c){
            return RespUtil.createResp(c.getCode(),c.getMessage(),ChannelResultResp.builder().build());
        } catch (Exception e){
            return RespUtil.createDefalutErrorResp(e.getMessage(),ChannelResultResp.builder().build());
        }

    }


}
