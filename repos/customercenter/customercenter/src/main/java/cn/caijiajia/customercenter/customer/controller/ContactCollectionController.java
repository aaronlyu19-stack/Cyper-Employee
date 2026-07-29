package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionLatestReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionQueryForm;
import cn.caijiajia.customercenter.base.resp.CustomerCollectionDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.customer.service.ICustomerContactCollectionService;
import io.swagger.annotations.Api;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 号码服务操作接口
 *
 * @author 黄士民
 * @date 2024/6/18 11:04
 */
@RestController
@Api(tags = "号码服务操作接口")
public class ContactCollectionController {

    @Resource
    private ICustomerContactCollectionService contactCollectionService;

    @PostMapping("/contact/saveBatch")
    public ResponseData<Boolean> saveContactBatch(@RequestBody @Validated List<ContactCollectionSaveReq> contactCollectionForms) {
        contactCollectionService.batchSaveContactCollection(contactCollectionForms);
        return ResponseUtil.success();
    }

    @PostMapping("/contact/save")
    public ResponseData<Boolean> saveContact(@RequestBody @Validated ContactCollectionSaveReq contactCollectionForm) {
        contactCollectionService.addContactCollection(contactCollectionForm);
        return ResponseUtil.success();
    }

    @DeleteMapping("/contact/{uid}")
    public ResponseData<Boolean> delete(@PathVariable("uid") String uid) {
        contactCollectionService.deleteContactCollection(uid);
        return ResponseUtil.success();
    }

    @PostMapping("/contact/latest")
    public ResponseData<Map<String, List<CustomerCollectionDto>>> queryLatest(@RequestBody @Validated CustomerCollectionLatestReq customerCollectionLatestReq) {
        Map<String, List<CustomerCollectionDto>> customerCollectionList = contactCollectionService.queryCustomerCollectionLatest(customerCollectionLatestReq);
        return ResponseUtil.success(customerCollectionList);
    }

    @PostMapping("/contact/query")
    public ResponseData<Map<String, List<CustomerCollectionDto>>> query(@RequestBody @Validated CustomerCollectionQueryForm queryForm) {
        Map<String, List<CustomerCollectionDto>> customerCollectionList = contactCollectionService.queryCustomerCollectionList(queryForm);
        return ResponseUtil.success(customerCollectionList);
    }
}
