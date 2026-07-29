package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.tag.TagOrderReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagQueryResultReq;
import cn.caijiajia.accountingoperation.common.resp.tag.TagQueryResultResponse;
import cn.caijiajia.accountingoperation.common.resp.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 14:35
 */
@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface MarkTagFeignClient {

    @ApiOperation("资产打标提交接口")
    @RequestMapping(value = "/tag/tagOrder", method = RequestMethod.POST)
    BaseResponse tagOrder(@Valid @RequestBody TagOrderReq tagOrderReq);

    @ApiOperation("资产打标结果查询")
    @RequestMapping(value = "/tag/queryTagResult", method = RequestMethod.POST)
    TagQueryResultResponse queryTagResult(@Valid @RequestBody TagQueryResultReq tagQueryResultReq);

}
