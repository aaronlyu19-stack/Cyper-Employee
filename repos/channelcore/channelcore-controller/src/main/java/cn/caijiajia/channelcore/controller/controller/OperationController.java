package cn.caijiajia.channelcore.controller.controller;

import cn.caijiajia.channelcore.components.service.operation.OperationService;
import cn.caijiajia.channelcore.req.UserMappingQueryRequest;
import cn.caijiajia.channelcore.resp.UserMappingQueryResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <pre>
 * 运营相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/7/19
 */
@RestController
public class OperationController {

    @Autowired
    private OperationService operationService;

    @ApiOperation(value = "用户映射关系查询")
    @RequestMapping(value = "/operation/queryUserMapping", method = RequestMethod.POST)
    public UserMappingQueryResponse queryUserMapping(@RequestBody @Valid UserMappingQueryRequest request) {
        return operationService.queryUserMapping(request);
    }
}
