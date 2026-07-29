package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.*;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerChangeLogDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerCloseActionResult;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.personas.common.resp.UserApplyInfoChangeLogResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;


/**
 * 客户信息相关feign
 *
 * @author 黄士民
 * @date 2024/7/19 10:39
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CustomerFeignClient {

    /**
     * 根据hash类型 + md5查询匹配的所有数据返回
     *
     * @param md5  上游加密后的md5
     * @param type hash的类型 {@link HashTypeEnum}
     * @return 返回查询到的所有结果返回
     */
    @GetMapping(value = "/customer/hashes")
    ResponseData<List<CustomerHashDto>> getUserHashByMd5(@RequestParam("md5") @NotNull String md5,
                                                         @RequestParam("type") @NotNull String type);

    /**
     * 创建客户，适用于未实名但发生交易的客户
     *
     * @param customerPreCreateReq 非实名客户创建请求
     * @return 客户号
     */
    @PostMapping("/customer/preCreate")
    ResponseData<String> preCreateCustomer(@RequestBody CustomerPreCreateReq customerPreCreateReq);

    /**
     * 创建客户，适用于未实名但发生交易的客户
     *
     * @param customerCreateReq 客户创建请求
     * @return 客户号
     */
    @PostMapping("/customer")
    @ApiOperation("创建客户")
    ResponseData<String> createCustomer(@RequestBody CustomerCreateReq customerCreateReq);

    /**
     * 客户实名
     *
     * @param realNameReq 客户实名请求
     * @return 客户号
     */
    @PostMapping("/customer/realname")
    @ApiOperation("客户实名")
    ResponseData<String> customerRealName(@RequestBody CustomerRealNameReq realNameReq);

    /**
     * 更新个人信息
     *
     * @param req 更新个人信息请求
     * @return 是否成功
     */
    @PutMapping("/customer")
    @ApiOperation("更新个人信息")
    ResponseData<Boolean> updateCommonInfo(@RequestBody CustomerUpdateReq req);

    /**
     * 更新身份证
     *
     * @param req 更新身份证请求
     * @return 是否成功
     */
    @PutMapping("/customer/certificate")
    @ApiOperation("更新身份证")
    ResponseData<Boolean> updateCertificate(@RequestBody CustomerCertificateUpdateReq req);

    /**
     * 添加客户联系方式
     *
     * @param req 添加客户联系方式请求
     * @return 是否成功
     */
    @PostMapping("/customer/mobile")
    @ApiOperation("添加客户联系方式")
    ResponseData<Boolean> addMobile(@RequestBody CustomerMobileReq req);

    /**
     * 新增联系人
     *
     * @param contactCreateReq 联系人信息
     * @return 更新成功条数
     */
    @ApiOperation("新增联系人")
    @PostMapping("/customer/contact")
    ResponseData<Integer> addContact(@RequestBody CustomerContactCreateReq contactCreateReq);

    /**
     * 新增用户地址
     *
     * @param addressCreateReq 地址信息
     * @return 更新成功条数
     */
    @ApiOperation("新增用户地址")
    @PostMapping("/customer/address")
    ResponseData<Integer> addAddress(@RequestBody CustomerAddressCreateReq addressCreateReq);

    /**
     * 查询客户信息
     *
     * @param customerQueryReq 客户查询请求
     * @return 客户信息
     */
    @GetMapping("/customer")
    ResponseData<CustomerInfoDto> queryInfo(@SpringQueryMap CustomerQueryReq customerQueryReq);

    /**
     * 查询客户主要信息。
     *
     * @param uid 用户唯一标识符
     * @return 客户一级信息
     */
    @GetMapping("/customer/mainInfo/{uid}")
    ResponseData<CustomerMainDto> queryMainInfo(@PathVariable(name = "uid") String uid);

    /**
     * 根据客户号查询客户主要信息。
     *
     * @param customerNo 客户号
     * @return 客户一级信息
     */
    @GetMapping("/customer/mainInfo")
    ResponseData<CustomerMainDto> queryMainInfoByCustomerNo(@RequestParam(value = "customerNo") String customerNo);

    /**
     * 客户管制
     *
     * @param req 客户管制请求
     * @return 管制结果
     */
    @PostMapping("/customer/block")
    ResponseData<Boolean> block(@RequestBody CustomerStatusReq req);

    /**
     * 客户解除管制
     *
     * @param req 客户解除管制请求
     * @return 解除管制结果
     */
    @PostMapping("/customer/unblock")
    ResponseData<Boolean> unblock(@RequestBody CustomerStatusReq req);

    /**
     * 批量查询客户主要信息
     * @param queryReq  查询请求
     * @return  客户主要信息
     */
    @PostMapping("/customers")
    ResponseData<List<CustomerInfoDto>> queryInfoBatch(@RequestBody CustomerBatchQueryReq queryReq);

    /**
     * 查询客户变更日志
     * @param uid       用户唯一标识符
     * @param from      开始时间
     * @param to        结束时间
     * @return  客户变更日志
     */
    @GetMapping("/customer/changelogs/{uid}")
    @ApiOperation("查询客户变更日志")
    ResponseData<List<CustomerChangeLogDto>> queryChangeLogByUid(@PathVariable("uid") String uid,
                                                                 @RequestParam(value = "from", required = false) Date from,
                                                                 @RequestParam(value = "to", required = false) Date to);

    /**
     * 查询客户变更日志
     * @param uid       用户唯一标识符
     * @return  客户变更日志
     */
    @GetMapping("/customer/changelogs")
    @ApiOperation("查询客户变更日志")
    ResponseData<UserApplyInfoChangeLogResp> queryChangeLogByUid(@RequestParam("uid") String uid);

    /**
     * 查询客户号映射信息（如果客户号不存在，则生成）
     *
     * @param uid 用户id
     * @return 客户号映射信息
     */
    @GetMapping("/customerNo")
    ResponseData<String> queryCustomerNo(@RequestParam("uid") String uid);

    /**
     * 根据用户ID删除该用户的信息。
     * 包括卡信息，客户信息
     *
     * @param uid 用户唯一标识符
     * @return TRUE 表示删除成功，FALSE表示删除失败。
     */
    @DeleteMapping(value = "/customer/{uid}")
    ResponseData<String> deleteAllInfoByUid(@PathVariable("uid") String uid);


    @PostMapping("/customer/close")
    @ApiOperation("多主体注销接口，无订单校验")
    ResponseData<CustomerCloseActionResult> closeCustomerAction(@RequestBody CustomerCloseActionReq closeActionReq) ;

}
