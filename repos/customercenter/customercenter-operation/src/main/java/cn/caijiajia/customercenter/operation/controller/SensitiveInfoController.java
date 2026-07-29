package cn.caijiajia.customercenter.operation.controller;

import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.operation.service.SensitiveService;
import cn.caijiajia.customeroperation.common.req.SensitiveAccessQueryReq;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import cn.caijiajia.customeroperation.common.vo.SensitiveAccessLogVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 功能描述：敏感信息查询接口
 *
 * @author 刘豪
 * @date 2024/5/2 14:46
 */
@Api(tags="【运营系统】敏感信息查询接口")
@RestController
public class SensitiveInfoController {

    @Resource
    private SensitiveService sensitiveService;

    /**
     * 查询敏感信息访问日志
     *
     * @param queryReq 查询请求参数，包含分页、筛选条件等信息
     * @return 返回敏感信息访问日志的分页响应数据
     */
    @GetMapping("/sensitive/access/logs")
    @ApiOperation("敏感信息访问日志")
    public ResponseData<CustomerPageInfo<SensitiveAccessLogVo>> querySensitiveAccessLogs(SensitiveAccessQueryReq queryReq) {
        // 调用敏感服务查询敏感信息访问日志
        return ResponseUtil.success(sensitiveService.querySensitiveAccessLogs(queryReq));
    }

}
