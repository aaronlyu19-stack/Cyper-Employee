package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.paymentengine.common.request.UnBindCardCheckReq;
import cn.caijiajia.paymentengine.common.request.UnBindCardReq;
import cn.caijiajia.paymentengine.common.response.UnBindCardCheckResp;
import cn.caijiajia.paymentengine.common.response.UnBindCardResp;
import cn.caijiajia.paymentengine.service.card.IUnBindCardService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 解绑卡
 *
 * @author: wuqingwu
 * @create: 2024/12/12 14:25
 */
@Slf4j
@RequestMapping("/card")
@RestController
public class UnBindCardController {

    @Autowired
    private IUnBindCardService unBindCardService;


    /**
     * 银行卡解绑申请
     * @param unBindCardReq 请求对象
     * @return 结果
     */
    @ApiOperation("银行卡解绑申请")
    @RequestMapping(value = "/unBindCard", method = RequestMethod.POST)
    public UnBindCardResp unBindCard(@Valid @RequestBody UnBindCardReq unBindCardReq){
        return unBindCardService.unBindCard(unBindCardReq);
    }


    /**
     * 银行卡解绑校验（不进行数据库操作）
     * 与 unBindCard 接口的区别：
     * 1. 仅执行业务规则校验，不涉及数据持久化
     * 2. 不检查数据库中是否存在重复申请
     * 3. 不记录失败信息到数据库
     *
     * 适用场景：前置校验、预校验等不需要实际落库的场景
     *
     * @param unBindCardCheckReq 解绑卡校验请求对象
     * @return 解绑卡校验结果
     */
    @ApiOperation("银行卡解绑校验")
    @RequestMapping(value = "/unBindCardCheck", method = RequestMethod.POST)
    public UnBindCardCheckResp unBindCardCheck(@Valid @RequestBody UnBindCardCheckReq unBindCardCheckReq){
        return unBindCardService.unBindCardCheck(unBindCardCheckReq);
    }

}
