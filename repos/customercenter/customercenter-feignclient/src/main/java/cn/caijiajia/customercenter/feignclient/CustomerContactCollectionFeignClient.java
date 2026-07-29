package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionLatestReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionQueryForm;
import cn.caijiajia.customercenter.base.resp.CustomerCollectionDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * @author 黄士民
 * @date 2024/7/19 10:41
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CustomerContactCollectionFeignClient {


    /**
     * 批量保存号码服务数据
     *
     * @param contactCollectionForms
     */
    @PostMapping("/contact/saveBatch")
    ResponseData<Boolean> saveContactBatch(@RequestBody @Validated List<ContactCollectionSaveReq> contactCollectionForms);

    /**
     * 添加联系人
     *
     * @param contactCollectionForm
     */
    @PostMapping("/contact/save")
    ResponseData<Boolean> saveContact(@RequestBody @Validated ContactCollectionSaveReq contactCollectionForm);

    /**
     * 根据uid删除号码记录
     *
     * @param uid
     */
    @DeleteMapping("/contact/{uid}")
    ResponseData<Boolean> delete(@PathVariable("uid") String uid);


    /**
     * 查询多个uid最新的号码服务列表
     *
     * @param customerCollectionLatestReq 请求参数
     * @return
     */
    @PostMapping("/contact/latest")
    ResponseData<Map<String, List<CustomerCollectionDto>>> queryLatest(@RequestBody @Validated CustomerCollectionLatestReq customerCollectionLatestReq);

    /**
     * 根据时间区间，查询多个uid的号码类型数据
     *
     * @param queryForm 请求参数
     * @return
     */
    @PostMapping("/contact/query")
    ResponseData<Map<String, List<CustomerCollectionDto>>> query(@RequestBody @Validated CustomerCollectionQueryForm queryForm);
}
