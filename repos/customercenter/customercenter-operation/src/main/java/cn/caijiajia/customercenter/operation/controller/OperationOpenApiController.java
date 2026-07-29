package cn.caijiajia.customercenter.operation.controller;

import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.operation.service.CustomerTemplateService;
import cn.caijiajia.customeroperation.common.req.CustomerCenterTemplateReq;
import cn.caijiajia.customeroperation.common.req.GetCardPhotosReq;
import cn.caijiajia.customeroperation.common.resp.base.CardPhotoPageInfo;
import cn.caijiajia.customeroperation.common.resp.CardPhotosResp;
import cn.caijiajia.customeroperation.common.vo.CustomerCenterTemplateVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 功能描述：openAPI接口
 *
 * @author 刘豪
 * @date 2024/5/13 10:16
 */
@Api(tags = "【运营系统】OPENAPI接口")
@RestController
@RequestMapping("/operation/openapi")
public class OperationOpenApiController {

    @Resource
    private CustomerTemplateService customerTemplateService;

    /**
     * 查询客户信息模板的接口。该接口供客户中心系统使用，用于校验字段是否符合规定的枚举值。
     *
     * @param customerTemplateQueryReq 客户信息模板查询请求对象，通过RequestBody接收前端传来的JSON数据，需要进行合法性验证。
     * @return 返回一个响应体，其中包含客户信息模板的列表。若查询成功，响应状态为成功，返回模板列表；否则，返回相应的错误信息。
     */
    @PostMapping("/template/query")
    @ApiOperation("客户信息模版,给客户中心系统使用，用于校验字段是否符合规定枚举")
    public ResponseData<List<CustomerCenterTemplateVo>> queryTemplate(@RequestBody @Valid CustomerCenterTemplateReq customerTemplateQueryReq) {
        // 调用服务层方法，查询客户信息模板，并将结果封装成响应体返回
        return ResponseUtil.success(customerTemplateService.queryTemplate(customerTemplateQueryReq));
    }

    /**
     * 通过用户标识查询用户身份证正反面信息，需要增加水印
     *
     * @param cardPhotosReq 请求体
     * @return 返回身份证正反面信息 base64
     */
    @GetMapping("/getIdCardPhotos")
    @ApiOperation("通过用户标识查询用户身份证正反面信息，需要增加水印")
    public ResponseData<CardPhotoPageInfo<CardPhotosResp>> getIdCardPhotos(@Valid GetCardPhotosReq cardPhotosReq) {
        return ResponseUtil.success(customerTemplateService.getIdCardPhotos(cardPhotosReq));
    }
}
