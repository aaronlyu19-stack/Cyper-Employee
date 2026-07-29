package cn.caijiajia.feignclient.api;

import cn.caijiajia.repayengine.common.api.constant.ServiceConstant;
import cn.caijiajia.repayengine.common.api.req.CreateCardReq;
import cn.caijiajia.repayengine.common.api.resp.CreateCardResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 卡信息
 * @description: 卡信息
 * @author: wuqingwu
 * @create: 2024/09/14 11:30
 */

@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CardInfoApiFeignclient {

    /**
     * 创建卡
     * @param req 请求对象
     * @return 卡ID
     */
    @ApiOperation("创建卡")
    @PostMapping(value = "/card/createCard")
    CreateCardResp createCard(@Valid @RequestBody CreateCardReq req);
}
