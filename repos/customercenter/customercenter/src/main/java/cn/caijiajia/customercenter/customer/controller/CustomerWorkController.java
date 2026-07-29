package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactForm;
import cn.caijiajia.customercenter.base.req.customer.work.CustomerWorkCreateReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerWorkDto;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.common.apimonitor.ApiMonitor;
import cn.caijiajia.customercenter.customer.po.CustomerWorkInfo;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.ICustomerWorkService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.function.Supplier;

/**
 * 客户工作信息操作接口
 *
 * @author 付晓飞
 * @date 2024/6/7 1:51 下午
 */
@RestController
@Api(tags = "客户工作信息核心接口")
@RequestMapping(value = "/customer")
public class CustomerWorkController {

    @Resource
    private ICustomerWorkService customerWorkService;

    @Resource
    private CustomerSnapshotService snapshotService;

    @ApiOperation("新增工作信息")
    @PostMapping("/work")
    @Validated(CustomerContactForm.class)
    @ApiMonitor(apiKey = "customer_work")
    public ResponseData<Integer> addContact(@RequestBody @Valid CustomerWorkCreateReq customerWorkCreateReq) {
        // 新增联系人
        Supplier<Integer> supplier = () -> customerWorkService.saveCustomerWork(customerWorkCreateReq);
        // 记录更新日志(createContactList 为原子方法，在此处进行记录日志)
        int insertNum = snapshotService.executeWithLockAndRecordLog(supplier, customerWorkCreateReq, ActionEnum.CUSTOMER_WORK, null);
        return ResponseUtil.success(insertNum);
    }

    @GetMapping("/work")
    @ApiOperation("查询客户工作信息列表")
    public ResponseData<List<CustomerWorkDto>> queryContactInfo(@RequestParam String uid,
                                                                @RequestParam(required = false) String channel,
                                                                @RequestParam(defaultValue = "false") boolean queryHistory) {
        List<CustomerWorkInfo> workInfoList = customerWorkService.findWorkInfo(uid, channel, queryHistory);
        return ResponseUtil.success(workInfoList, CustomerWorkDto.class);
    }

}
