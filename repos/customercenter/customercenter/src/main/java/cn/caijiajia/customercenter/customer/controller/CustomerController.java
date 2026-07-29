package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.enums.ActionEnum;
import cn.caijiajia.customercenter.base.enums.CustomerEventType;
import cn.caijiajia.customercenter.base.enums.CustomerRealnameStatus;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.req.customer.*;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.*;
import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.common.apimonitor.ApiMonitor;
import cn.caijiajia.customercenter.customer.datafix.CustomerDataCheckService;
import cn.caijiajia.customercenter.customer.enums.DataCheckTypeEnum;
import cn.caijiajia.customercenter.customer.po.CustomerChangeLog;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.service.CharacterFilterService;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.personas.common.resp.UserApplyInfoChangeLogResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;
import java.util.function.Supplier;

/**
 * 客户信息操作接口
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@RestController
@Api(tags = "客户信息核心接口")
public class CustomerController {

    @Resource
    private ICustomerService customerService;

    @Resource
    private ICustomerMainService customerMainService;

    @Resource
    private CustomerSnapshotService customerSnapshotService;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private CharacterFilterService characterFilterService;

    @Resource
    private CustomerDataCheckService customerDataCheckService;

    /**
     * 创建客户:未实名但发生交易的客户
     *
     * @param customerPreCreateReq 客户 信息
     * @return 客户号，若创建失败，为空
     */
    @PostMapping("/customer/preCreate")
    @ApiOperation("创建客户:未实名但发生交易的客户")
    @ApiMonitor(apiKey = "customer_pre_create")
    public ResponseData<String> preCreateCustomer(@RequestBody @Validated CustomerPreCreateReq customerPreCreateReq) {
        Supplier<String> supplier = () -> customerService.preCreate(customerPreCreateReq);
        String customerNo = customerSnapshotService.executeWithLockAndRecordLog(supplier, customerPreCreateReq, ActionEnum.CUSTOMER_PRE_CREATE, null);
        return ResponseUtil.success(customerNo);
    }

    /**
     * 创建实名客户
     *
     * @param customerCreateReq 客户信息
     * @return 客户号，若创建失败，为空
     */
    @PostMapping("/customer")
    @ApiOperation("创建实名客户")
    @ApiMonitor(apiKey = "customer_create")
    public ResponseData<String> createCustomer(@RequestBody @Validated CustomerCreateReq customerCreateReq) {
        CustomerMainInfo oldMainInfo = customerMainService.findCustomerNotCache(customerCreateReq.getUid(), null);
        Supplier<String> supplier;
        //如果证件号不为空，增加一个用证件号加锁，防止同一身份证号创建多个客户（一般是多渠道同时进来时会触发）
        if (StringUtils.isNotBlank(customerCreateReq.getCertificateNo())) {
            supplier = () -> LockUtil.createCustomerLock(
                    () -> customerService.create(customerCreateReq),
                    customerCreateReq.getCertificateNo());
        } else {
            //默认用uid加锁创建客户信息
            supplier = () -> customerService.create(customerCreateReq);
        }
        String customerNo = customerSnapshotService.executeWithLockAndRecordLog(supplier, customerCreateReq,
                ActionEnum.CUSTOMER_CREATE, null);
        // 发送客户创建消息
        customerService.sendCustomerMsg(customerCreateReq, oldMainInfo, CustomerEventType.CREATE);
        // 发送联系人变更消息
        if (CollectionUtils.isNotEmpty(customerCreateReq.getContactList())) {
            CustomerContactCreateReq customerContactCreateReq = modelMapper.map(customerCreateReq, CustomerContactCreateReq.class);
            customerService.sendCustomerMsg(customerContactCreateReq, null, CustomerEventType.CHANGE_CONTACT);
        }
        // 数据校验及修复
        customerDataCheckService.submitCheck(customerCreateReq, DataCheckTypeEnum.MAIN.name());
        return ResponseUtil.success(customerNo);
    }

    /**
     * 客户实名
     *
     * @param realNameReq 客户信息
     * @return 客户号，若实名失败，为空
     */
    @PostMapping("/customer/realname")
    @ApiOperation("客户实名")
    @ApiMonitor(apiKey = "customer_realname")
    public ResponseData<String> customerRealName(@RequestBody @Validated CustomerRealNameReq realNameReq) {
        Supplier<String> supplier = () -> customerService.realName(realNameReq);
        ActionEnum action = ActionEnum.CUSTOMER_REALNAME;
        if (realNameReq.getRealnameStatus() == CustomerRealnameStatus.REALNAME_REJECTED) {
            // 实名被拒
            action = ActionEnum.CUSTOMER_REALNAME_REJECTED;
        }
        String customerNo = customerSnapshotService.executeWithLockAndRecordLog(supplier, realNameReq, action, null);
        // 发送实名信息变更日志
        customerService.sendCustomerMsg(realNameReq, null, CustomerEventType.REALNAME);
        // 数据校验及修复
        customerDataCheckService.submitCheck(realNameReq, DataCheckTypeEnum.MAIN.name());
        return ResponseUtil.success(customerNo);
    }

    /**
     * 查询客户信息
     *
     * @param customerQueryReq 查询条件
     * @return 客户信息
     */
    @GetMapping("/customer")
    @ApiOperation("查询客户信息")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CustomerInfoDto> queryInfo(CustomerQueryReq customerQueryReq) {
        CustomerInfoDto customerInfo = customerService.findCustomer(customerQueryReq);
        return ResponseUtil.success(customerInfo);
    }

    /**
     * 更新个人信息
     *
     * @param req 更新信息
     * @return 是否更新成功
     */
    @PutMapping("/customer")
    @ApiOperation("更新个人信息")
    @ApiMonitor(apiKey = "customer_update")
    public ResponseData<Boolean> updateCommonInfo(@RequestBody @Valid CustomerUpdateReq req) {
        // 查询更新前的客户信息，用于判断手机号是否变更
        CustomerMainInfo oldMainInfo = customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo());
        // 执行更新操作（包含事务提交和缓存清空）
        Supplier<Boolean> supplier = () -> customerService.updateInfo(req);
        boolean updateResult = customerSnapshotService.executeWithLockAndRecordLog(supplier, req, ActionEnum.CUSTOMER_UPDATE, req.getOperator());
        // 发送客户变更消息
        customerService.sendCustomerMsg(req, oldMainInfo, CustomerEventType.CHANGE_INFO);
        // 数据校验及修复
        customerDataCheckService.submitCheck(req, DataCheckTypeEnum.MAIN.name());
        return ResponseUtil.success(updateResult);
    }

    /**
     * 客户学历信息
     *
     * @param req 学历信息
     * @return 是否更新成功
     */
    @PostMapping("/customer/education")
    @ApiOperation("客户学历信息")
    @ApiMonitor(apiKey = "customer_education")
    public ResponseData<Boolean> infoSupplement(@RequestBody @Valid CustomerEducationReq req) {
        Supplier<Boolean> supplier = () -> customerService.educationProcess(req);
        boolean result = customerSnapshotService.executeWithLockAndRecordLog(supplier, req, ActionEnum.CUSTOMER_EDUCATION, null);
        return ResponseUtil.success(result);
    }

    /**
     * 更新身份证
     *
     * @param req 更新信息
     * @return 是否更新成功
     */
    @PutMapping("/customer/certificate")
    @ApiOperation("更新身份证")
    @ApiMonitor(apiKey = "customer_certificate_update")
    public ResponseData<Boolean> updateCertificate(@RequestBody @Valid CustomerCertificateUpdateReq req) {
        Supplier<Boolean> supplier = () -> customerService.updateCustomerCertificate(req);
        boolean updateResult = customerSnapshotService.executeWithLockAndRecordLog(supplier, req, ActionEnum.CUSTOMER_CERTIFICATE_UPDATE, req.getOperator());
        // 发送更新身份证信息
        customerService.sendCustomerMsg(req, null, CustomerEventType.CHANGE_CERTIFICATE);
        // 数据校验及修复
        customerDataCheckService.submitCheck(req, DataCheckTypeEnum.MAIN.name());
        return ResponseUtil.success(updateResult);
    }

    /**
     * 客户管制
     *
     * @param req 管制请求
     * @return 是否成功
     */
    @PostMapping("/customer/block")
    @ApiOperation("客户管制")
    @ApiMonitor(apiKey = "customer_block")
    public ResponseData<Boolean> block(@RequestBody @Valid CustomerStatusReq req) {
        Supplier<Boolean> supplier = () -> customerService.block(req);
        boolean updateResult = customerSnapshotService.executeWithLockAndRecordLog(supplier, req, ActionEnum.CUSTOMER_BLOCK, req.getOperator());
        // 发送客户管制信息
        customerService.sendCustomerMsg(req, null, CustomerEventType.BLOCKED);
        return ResponseUtil.success(updateResult);
    }

    /**
     * 客户解除管制
     *
     * @param req 解除管制请求
     * @return 是否成功
     */
    @PostMapping("/customer/unblock")
    @ApiOperation("客户解除管制")
    @ApiMonitor(apiKey = "customer_unblock")
    public ResponseData<Boolean> unblock(@RequestBody @Valid CustomerStatusReq req) {
        Supplier<Boolean> supplier = () -> customerService.unblock(req);
        boolean updateResult = customerSnapshotService.executeWithLockAndRecordLog(supplier, req, ActionEnum.CUSTOMER_UNBLOCK, req.getOperator());
        // 发送解除客户管制信息
        customerService.sendCustomerMsg(req, null, CustomerEventType.ACTIVE);
        return ResponseUtil.success(updateResult);
    }

    /**
     * 查询客户主要信息
     *
     * @param uid uid
     * @return 客户主要信息
     */
    @GetMapping("/customer/mainInfo/{uid}")
    @ApiOperation("查询客户主要信息")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<CustomerMainDto> queryMainInfo(@PathVariable(name = "uid") String uid) {
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerByUid(uid);
        if (customerMainInfo == null) {
            return ResponseUtil.success();
        }
        CustomerMainDto customerMainDto = modelMapper.map(customerMainInfo, CustomerMainDto.class);
        customerMainDto.setRealname(customerMainInfo.hasRealName());
        // 实名状态
        CustomerRealnameStatus realNameStatus = CustomerRealnameStatus.getStatusByCode(customerMainInfo.getRealname());
        customerMainDto.setRealnameStatus(Objects.isNull(realNameStatus) ? null : realNameStatus.name());
        characterFilterService.filterMainDto(customerMainDto);
        return ResponseUtil.success(customerMainDto);
    }

    /**
     * 根据客户号查询客户主要信息
     *
     * @param customerNo 客户号
     * @return 客户主要信息
     */
    @GetMapping("/customer/mainInfo")
    @ApiOperation("查询客户主要信息")
    public ResponseData<CustomerMainDto> queryMainInfoByCustomerNo(@RequestParam String customerNo) {
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerByCustomerNo(customerNo);
        if (customerMainInfo == null) {
            return ResponseUtil.success();
        }
        CustomerMainDto customerMainDto = modelMapper.map(customerMainInfo, CustomerMainDto.class);
        customerMainDto.setRealname(customerMainInfo.hasRealName());
        characterFilterService.filterMainDto(customerMainDto);
        return ResponseUtil.success(customerMainDto);
    }

    /**
     * 批量查询客户信息
     *
     * @param queryReq 查询参数
     * @return 客户信息
     */
    @PostMapping("/customers")
    @ApiOperation("批量查询客户主要信息")
    @HttpLogControlConfig(subSampleRate = {"listhub:0"}, sampleRate = 1)
    public ResponseData<List<CustomerInfoDto>> queryMainInfosBatch(@RequestBody CustomerBatchQueryReq queryReq) {
        List<CustomerInfoDto> infos = customerService.findCustomerBatch(queryReq);
        return ResponseUtil.success(infos);
    }

    /**
     * 查询客户变更日志
     *
     * @param uid  uid
     * @param from 开始时间
     * @param to   结束时间
     * @return 客户变更日志
     */
    @GetMapping("/customer/changelogs/{uid}")
    @ApiOperation("查询客户变更日志")
    public ResponseData<List<CustomerChangeLogDto>> queryChangeLogByUid(@PathVariable("uid") String uid,
                                                                        @RequestParam(value = "from", required = false) Date from,
                                                                        @RequestParam(value = "to", required = false) Date to) {
        List<CustomerChangeLog> changeLogs = customerSnapshotService.getCustomerChangeLogByUid(uid, from, to);
        return ResponseUtil.success(changeLogs, CustomerChangeLogDto.class);
    }

    /**
     * 查询客户变更日志
     *
     * @param uid uid
     * @return 客户变更日志
     */
    @GetMapping("/customer/changelogs")
    @ApiOperation("查询客户变更日志")
    public ResponseData<UserApplyInfoChangeLogResp> queryChangeLogByUid(@RequestParam("uid") String uid) {
        List<CustomerChangeLog> changeLogs = customerSnapshotService.getCustomerChangeLogByUid(uid, null, null);
        UserApplyInfoChangeLogResp resp = new UserApplyInfoChangeLogResp();
        if (CollectionUtils.isEmpty(changeLogs)) {
            return ResponseUtil.success(resp);
        }
        List<UserApplyInfoChangeLogResp.UserApplyChangeLog> changeLogList = new ArrayList<>();
        for (CustomerChangeLog changeLog : changeLogs) {
            UserApplyInfoChangeLogResp.UserApplyChangeLog log = ChangeLogConvertUtil.convertToUserApplyChangeLog(changeLog);
            changeLogList.add(log);
        }
        resp.setChangeLogList(changeLogList);
        return ResponseUtil.success(resp);
    }

    /**
     * 根据用户ID删除该用户的信息。
     * 包括卡信息，客户信息
     *
     * @param uid 用户唯一标识符
     * @return 客户号 表示删除成功
     */
    @ApiOperation("by uid删除所有信息")
    @DeleteMapping(value = "/customer/{uid}")
    public ResponseData<String> deleteAllInfoByUid(@PathVariable("uid") String uid) {
        BaseReq baseReq = BaseReq.baseReqBuilder()
                .uid(uid)
                .bizSerial(UUID.randomUUID().toString())
                .scene(SceneEnum.TEST_BEACON_DELETE)
                .reason(SceneEnum.TEST_BEACON_DELETE.getDesc())
                .channel("HB")
                .buildBaseReq();
        Supplier<String> supplier = () -> customerService.deleteAllInfoByUid(baseReq);
        return ResponseUtil.success(customerSnapshotService.executeWithLockAndRecordLog(supplier, baseReq, ActionEnum.CUSTOMER_DELETE, ParameterThreadLocal.getName()));
    }

    /**
     * 查询客户号
     *
     * @param uid uid
     * @return 客户号
     */
    @GetMapping("/customerNo")
    @ApiOperation("查询客户号")
    public ResponseData<String> queryCustomerNo(@RequestParam("uid") String uid) {
        String customerNo = customerMainService.queryCustomerNo(uid);
        return ResponseUtil.success(customerNo);
    }

    /**
     * 多主体注销接口，无订单校验
     *
     * @param closeActionReq 关闭参数
     * @return 关闭结果
     */
    @PostMapping("/customer/close")
    @ApiOperation("多主体注销接口，无订单校验")
    @ApiMonitor(apiKey = "customer_close")
    public ResponseData<CustomerCloseActionResult> closeCustomerAction(@RequestBody CustomerCloseActionReq closeActionReq) {
        CustomerCloseActionResult result = customerService.customerCloseAction(closeActionReq);
        return ResponseUtil.success(result);
    }


    /**
     * 查询客户影像信息
     *
     * @param uid             客户UID，可选参数
     * @param customerNo      客户编号，可选参数
     * @param certificateNo   证件号码，可选参数
     * @param queryScore      是否查询评分信息，默认false
     * @param queryBase64     是否查询Base64编码数据，默认false
     * @param certificateType 证件类型，默认"ID_CARD"
     * @return 客户影像信息列表的响应数据
     */
    @GetMapping("/customer/images")
    @ApiOperation("查询客户影像信息")
    public ResponseData<List<CustomerImageDto>> queryCustomerImageInfo(@RequestParam(required = false) String uid,
                                                                       @RequestParam(required = false) String customerNo,
                                                                       @RequestParam(required = false) String certificateNo,
                                                                       @RequestParam(required = false,
                                                                               defaultValue = "false") boolean queryScore,
                                                                       @RequestParam(required = false,
                                                                               defaultValue = "false") boolean queryBase64,
                                                                       @RequestParam(required = false,
                                                                               defaultValue = "ID_CARD") String certificateType) {
        // 调用客户服务查询客户影像信息并返回成功响应
        return ResponseUtil.success(customerService.queryCustomerImageInfo(uid, customerNo, certificateNo, certificateType, queryScore, queryBase64));
    }


}
