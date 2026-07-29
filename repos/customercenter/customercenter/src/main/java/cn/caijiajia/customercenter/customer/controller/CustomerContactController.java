package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.annotations.ChannelNotConvert;
import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.CustomerEventType;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactForm;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerAddressDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerContactDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMobileDto;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.common.apimonitor.ApiMonitor;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMobileInfo;
import cn.caijiajia.customercenter.customer.service.*;
import cn.caijiajia.customercenter.customer.service.impl.CustomerServiceImpl;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.function.Supplier;

/**
 * 客户联系信息控制层
 * 提供 联系地址、联系人、联系方式 处理接口
 *
 * @author 付晓飞
 * @date 2024/5/22 3:49 下午
 */
@Api(tags = "客户联系信息接口")
@RestController
@RequestMapping(value = "/customer")
public class CustomerContactController {
    @Resource
    private ICustomerContactService customerContactService;

    @Resource
    private CustomerSnapshotService snapshotService;

    @Resource
    private ICustomerMainService customerMainService;

    @Resource
    private CharacterFilterService characterFilterService;

    @Resource
    private CustomerFixService customerFixService;

    @Resource
    private CustomerServiceImpl customerService;

    /**
     * 新增联系人
     * @param contactCreateReq  联系人信息请求
     * @return 新增数量
     */
    @ApiOperation("新增联系人")
    @PostMapping("/contact")
    @Validated(CustomerContactForm.class)
    @ApiMonitor(apiKey = "customer_contact")
    public ResponseData<Integer> addContact(@RequestBody @Valid CustomerContactCreateReq contactCreateReq) {
        // 新增联系人
        Supplier<Integer> supplier = () -> customerContactService.overrideContactList(contactCreateReq);
        // 记录更新日志(createContactList 为原子方法，在此处进行记录日志)
        int insertNum = snapshotService.executeWithLockAndRecordLog(supplier, contactCreateReq, ActionEnum.CUSTOMER_CONTACT, null);
        // 发送联系人变更消息
        customerService.sendCustomerMsg(contactCreateReq,null, CustomerEventType.CHANGE_CONTACT);
        return ResponseUtil.success(insertNum);
    }

    /**
     * 查询客户联系人列表
     * @param uid  用户id
     * @param channel  渠道
     * @param queryHistory  是否查询历史数据
     * @return  联系人列表
     */
    @GetMapping("/contact")
    @ApiOperation("查询客户联系人列表")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<List<CustomerContactDto>> queryContactInfo(@RequestParam(value = "uid") String uid,
                                                                   @RequestParam(value = "channel", required = false) @ChannelNotConvert String channel,
                                                                   @RequestParam(value = "queryHistory", defaultValue = "false") boolean queryHistory) {
        List<CustomerContactInfo> contactList = customerContactService.findContactList(uid, channel, queryHistory);
        return ResponseUtil.success(contactList, CustomerContactDto.class);
    }

    /**
     * 新增客户联系方式
     * @param req  联系方式信息请求
     * @return  是否成功
     */
    @PostMapping("/mobile")
    @ApiOperation("添加客户联系方式")
    @ApiMonitor(apiKey = "customer_mobile")
    public ResponseData<Boolean> addMobile(@RequestBody @Valid CustomerMobileReq req) {
        customerContactService.addCustomerMobile(req);
        return ResponseUtil.success();
    }

    /**
     * 查询客户联系方式
     * @param uid  用户id
     * @param channel  渠道
     * @return 联系方式列表
     */
    @GetMapping("/mobile")
    @ApiOperation("查询客户联系方式")
    public ResponseData<List<CustomerMobileDto>> getMobiles(@RequestParam String uid,
                                                            @RequestParam(value = "channel", required = false) String channel) {
        List<CustomerMobileInfo> moblieList = customerContactService.findMoblieList(uid, channel);
        return ResponseUtil.success(moblieList, CustomerMobileDto.class);
    }

    /**
     * 新增用户地址
     * @param addressCreateReq  地址信息请求
     * @return 是否新增成功
     */
    @ApiOperation("新增用户地址")
    @PostMapping("/address")
    @ApiMonitor(apiKey = "customer_address")
    public ResponseData<Boolean> addAddress(@RequestBody @Valid CustomerAddressCreateReq addressCreateReq) {
        Supplier<Long> supplier = () -> customerContactService.addAddress(addressCreateReq);
        Long id = snapshotService.executeWithLockAndRecordLog(supplier, addressCreateReq, ActionEnum.CUSTOMER_ADDRESS, null);
        if (addressCreateReq.getAddressType() == CustomerAddressType.APPLY_LBS_ADDRESS) {
            customerMainService.updateAddressId(addressCreateReq.getCustomerNo(), addressCreateReq.getUid(), id, null);
        } else if (addressCreateReq.getAddressType() == CustomerAddressType.RESIDENCE_ADDRESS) {
            customerMainService.updateAddressId(addressCreateReq.getCustomerNo(), addressCreateReq.getUid(), null, id);
        }
        return ResponseUtil.success(true);
    }

    /**
     * 查询用户地址
     * @param uid         用户uid
     * @param channel     渠道
     * @param addressType   地址类型
     * @return 地址列表
     */
    @ApiOperation("查询用户地址")
    @GetMapping("/address")
    public ResponseData<List<CustomerAddressDto>> getAddress(@RequestParam String uid,
                                                             @RequestParam(required = false) String channel,
                                                             @RequestParam(required = false) String addressType) {
        fixAddress(uid);
        List<CustomerAddressDto> addressList = customerContactService.findAddressList(uid, channel, addressType);
        addressList.stream()
                .filter(x -> !StringUtils.equals(x.getAddressType(), CustomerAddressType.RESIDENCE_ADDRESS.getDesc()))
                .forEach(x -> characterFilterService.filterUserAddressInfo(x));
        return ResponseUtil.success(addressList);
    }

    /**
     * 查询用户最新进件地址
     * @param uid  用户uid
     * @return  地址信息
     */
    @ApiOperation("查询用户最新进件地址")
    @GetMapping("/lastApplyAddress")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CustomerAddressDto> lastLBSAddress(@RequestParam(value = "uid") String uid) {
        CustomerAddressDto lbsAddress = customerContactService.findLastLBSAddress(uid);
        characterFilterService.filterUserAddressInfo(lbsAddress);
        return ResponseUtil.success(lbsAddress);
    }

    /**
     * 修复客户地址信息
     *
     * @param uid   用户uid
     */
    private void fixAddress(String uid) {
        try {
            CustomerMainInfo customer = customerMainService.findCustomerByUid(uid);
            // 修复客户地址信息
            customerFixService.fixCustomerApplyAddress(customer, null);
        } catch (Exception e) {
            LogUtil.warn("修复客户地址失败", "CustomerContactController.getAddress", e);
        }
    }

}
