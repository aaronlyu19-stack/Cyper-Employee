package cn.caijiajia.customercenter.operation.controller;


import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.operation.service.ApprovalLogService;
import cn.caijiajia.customercenter.operation.service.CustomerTemplateLogService;
import cn.caijiajia.customercenter.operation.service.CustomerTemplateService;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import cn.caijiajia.customeroperation.common.vo.ApprovalLogVo;
import cn.caijiajia.customeroperation.common.vo.CustomerTemplateLogVo;
import cn.caijiajia.customeroperation.common.vo.CustomerTemplateVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 功能描述：客户信息模板接口
 *
 * @author 刘豪
 * @date 2024/4/30 16:28
 */
@Api(tags = "【运营系统】客户信息模板接口")
@RequestMapping("/operation")
@RestController
public class CustomerTemplateController {
    @Resource
    private CustomerTemplateService customerTemplateService;

    @Resource
    private CustomerTemplateLogService customerTemplateLogService;

    @Resource
    private ApprovalLogService approvalLogService;


    /**
     * 新增客户信息模板字段。
     * 该接口用于通过请求体中的客户模板信息，创建新的客户信息模板。
     *
     * @param customerTemplateReq 请求体，包含需要创建的客户模板信息。该参数经过验证，确保数据的合法性。
     * @return 返回一个响应体，包含操作结果的成功与否。若操作成功，则返回true；否则返回false。
     */
    @PostMapping("/template")
    @ApiOperation("新增客户信息模版字段")
    public ResponseData<Boolean> create(@RequestBody @Valid CustomerTemplateReq customerTemplateReq) {
        customerTemplateService.createCustomerTemplate(customerTemplateReq);
        return ResponseUtil.success();
    }

    /**
     * 修改客户信息模版字段
     *
     * @param customerTemplateReq 客户模板请求对象，包含需要更新的客户模板信息
     * @return 返回操作结果，包含更新后的客户模板信息
     */
    @PutMapping("/template")
    @ApiOperation("修改客户信息模版字段")
    public ResponseData<ApprovalLogVo> update(@RequestBody @Valid CustomerTemplateReq customerTemplateReq) {

        return ResponseUtil.success(customerTemplateService.updateCustomerTemplate(customerTemplateReq));
    }

    /**
     * 获取模版列表的接口
     *
     * @param customerTemplateQueryReq 客户模版查询请求对象，包含查询条件
     * @return 返回模版列表的响应数据，其中包含客户模版的分页信息和模版详情的Vo对象
     */
    @GetMapping("/templates")
    @ApiOperation("获取模版列表")
    public ResponseData<CustomerPageInfo<CustomerTemplateVo>> queryTemplates(CustomerTemplateQueryReq customerTemplateQueryReq) {
        if (null == customerTemplateQueryReq.getCurrentPage()) {
            customerTemplateQueryReq.setCurrentPage(1);
        }
        if (null == customerTemplateQueryReq.getPageSize()) {
            customerTemplateQueryReq.setPageSize(10);
        }
        return ResponseUtil.success(customerTemplateService.queryTemplates(customerTemplateQueryReq));
    }


    /**
     * 查询客户信息模板的变更记录
     *
     * @param customerTemplateQueryReq 包含查询条件的请求对象，用于指定模板日志的查询条件
     * @return 返回模板变更记录的分页信息，包括分页数据和总数等信息
     */
    @GetMapping("/templates/logs")
    @ApiOperation("客户信息模版变更记录")
    public ResponseData<CustomerPageInfo<CustomerTemplateLogVo>> queryTemplateLogs(CustomerTemplateQueryReq customerTemplateQueryReq) {
        // 调用服务层方法，查询模板日志，并封装成响应对象返回
        return ResponseUtil.success(customerTemplateLogService.queryTemplateLogs(customerTemplateQueryReq));
    }

    /**
     * 查询客户信息模板的审批记录
     *
     * @param customerTemplateQueryReq 包含查询条件的请求对象，用于指定审批记录的查询条件
     * @return 返回审批记录的响应数据，包含客户信息模板的审批记录列表
     */
    @GetMapping("/templates/approval/logs")
    @ApiOperation("客户信息模版审批记录")
    public ResponseData<CustomerPageInfo<ApprovalLogVo>> queryTemplateApprovalLogs(CustomerTemplateQueryReq customerTemplateQueryReq) {
        // 调用服务层方法，查询审批记录，并将结果封装成响应数据返回
        return ResponseUtil.success(approvalLogService.queryApprovalLogs(customerTemplateQueryReq));
    }


}
