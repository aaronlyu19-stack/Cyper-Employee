package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.paymentengine.common.request.ContractChannelReq;
import cn.caijiajia.paymentengine.common.response.ContractChannelResp;
import cn.caijiajia.paymentengine.service.card.ICardManageService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 卡管理
 * @description: 卡管理
 * @author: wuqingwu
 * @create: 2024/10/11 16:35
 */
@RequestMapping("/card/manage")
@RestController
@Slf4j
public class CardManageController {

    @Autowired
    private ICardManageService cardManageService;

    /**
     * 卡签约渠道查询
     * @param contractChannelReq 请求信息
     * @return 签约渠道
     */
    @ApiOperation("卡签约渠道查询")
    @PostMapping("/queryContractChannel")
    public ContractChannelResp queryContractChannel(@Valid @RequestBody ContractChannelReq contractChannelReq){
        return cardManageService.queryContractChannel(contractChannelReq);
    }

}
