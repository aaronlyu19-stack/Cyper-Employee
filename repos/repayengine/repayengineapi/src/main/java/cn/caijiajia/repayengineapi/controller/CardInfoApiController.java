package cn.caijiajia.repayengineapi.controller;

import cn.caijiajia.repayengine.common.api.req.CreateCardReq;
import cn.caijiajia.repayengine.common.api.resp.CreateCardResp;
import cn.caijiajia.repayengineapi.api.CardInfoApiService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 卡信息
 * @description: 卡信息
 * @author: wuqingwu
 * @create: 2024/09/14 10:42
 */
@Slf4j
@RestController
@RequestMapping("/card")
@Api("卡信息相关操作")
public class CardInfoApiController {

    @Autowired
    private CardInfoApiService cardInfoApiService;


    /**
     * 卡创建
     * @param req 请求对象
     * @return 卡id
     */
    @ApiOperation("卡创建")
    @PostMapping(value = "/createCard")
    public CreateCardResp createCard(@Valid @RequestBody CreateCardReq req) {
        return cardInfoApiService.createCard(req);
    }




}
