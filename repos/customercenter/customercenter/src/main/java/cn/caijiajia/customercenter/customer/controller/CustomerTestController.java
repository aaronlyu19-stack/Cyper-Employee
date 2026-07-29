package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.customer.bo.CustomerInfoBaseBo;
import cn.caijiajia.customercenter.customer.job.CustomerCardRealNameFixJob;
import cn.caijiajia.customercenter.customer.job.CustomerChangeLogFixJob;
import cn.caijiajia.customercenter.customer.job.CustomerImageFixJob;
import cn.caijiajia.customercenter.customer.service.ICustomerChannelService;
import cn.caijiajia.customercenter.customer.service.ICustomerContactCollectionService;
import cn.caijiajia.customercenter.customer.service.ICustomerHashService;
import cn.caijiajia.customercenter.customer.service.ICustomerPropertyService;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 客户测试controller
 *
 * @author 黄士民
 * @date 2024/5/13 14:30
 */
@Profile(value = {"dev", "local", "sit"})
@RestController
@Api(tags = "客户中心测试controller")
public class CustomerTestController {

    @Resource
    private ICustomerHashService iCustomerHashService;

    @Resource
    private ICustomerContactCollectionService contactCollectionService;

    @Resource
    private ICustomerPropertyService customerPropertyService;

    @Resource
    private ICustomerChannelService customerChannelService;

    @Resource
    private CustomerImageFixJob customerImageFixJob;


    @Resource
    private CustomerCardRealNameFixJob customerCardRealNameFixJob;

    @Resource
    private CustomerChangeLogFixJob customerChangeLogFixJob;

    /**
     * @param customerInfoBaseBo hash的bo
     */
    @PostMapping(value = "/testSaveOrUpdateCustomerHash")
    @ApiOperation("测试创建客户hash数据")
    public void testSaveOrUpdateCustomerHash(@RequestBody CustomerInfoBaseBo customerInfoBaseBo) {
        iCustomerHashService.saveOrUpdateCustomerHash(customerInfoBaseBo);
    }

    /**
     * 测试保存客户号码服务
     * @param contactCollectionBo hash的bo
     */
    @PostMapping(value = "/testSaveContactCollection")
    @ApiOperation("测试保存客户号码服务")
    public void testSaveContactCollectionBo(@RequestBody ContactCollectionSaveReq contactCollectionBo) {
        contactCollectionService.addContactCollection(contactCollectionBo);
    }

    /**
     * 测试保存客户资产
     * @param object hash的bo
     */
    @PostMapping(value = "/testSavePropertyInfo")
    @ApiOperation("测试保存客户资产")
    public void testSavePropertyInfo(@RequestBody Object object) {

        CustomerPropertyInfoReq customerPropertyInfoReq = JSONObject.parseObject(JSONObject.toJSONString(object), CustomerPropertyInfoReq.class);

        customerPropertyService.saveProperty(customerPropertyInfoReq);

    }

    /**
     * 测试查询客户资产
     * @param uid uid
     * @param customerNo 客户编号
     * @param channel 渠道
     * @param propertyTypeList 属性类型
     * @return 客户资产信息
     */
    @GetMapping(value = "/testQueryPropertyInfo")
    @ApiOperation("测试查询客户资产")
    public CustomerPropertyDto testQueryPropertyInfo(@RequestParam String uid,
                                                     @RequestParam(required = false) String customerNo,
                                                     @RequestParam(required = false) String channel,
                                                     @RequestParam List<PropertyEnum> propertyTypeList) {
        return customerPropertyService.queryProperty(uid, customerNo, channel, propertyTypeList);
    }

    /**
     * 测试更新支付宝账户
     * @param jsonObject jsonObject
     */
    @PostMapping(value = "/testUpdateAlipayAccount")
    @ApiOperation("测试更新支付宝账户")
    public void testUpdateAlipayAccount(@RequestBody JSONObject jsonObject) {
        String uid = jsonObject.getString("uid");
        String account = jsonObject.getString("account");
        customerChannelService.updateCustomerAlipayAccount(uid, account);
    }


    /**
     * 测试修改客户image
     */
    @GetMapping(value = "/testCustomerImageFix")
    @ApiOperation("测试修改客户image")
    public void testCustomerImageFix() {

        customerImageFixJob.execute("");
    }

    /**
     * 测试修改客户card
     * */
    @GetMapping(value = "/testCustomerCardFix")
    @ApiOperation("测试修改客户card")
    public void testCustomerCardFix() {
        customerCardRealNameFixJob.execute("");
    }

    /**
     * 测试修复客户changeLog
     * */
    @GetMapping(value = "/testCustomerChangeLogFix")
    @ApiOperation("测试修复客户changeLog")
    public void testCustomerChangeLogFix(@RequestParam(name = "externalData")String externalData) {
        customerChangeLogFixJob.execute(externalData);
    }

}
