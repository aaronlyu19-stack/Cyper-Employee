package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.resp.CheckAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.CheckIdCardValidDateResp;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


/**
 * 客户开放接口FeignClient
 *
 * @author chenjingxuan
 * @date 2024/10/18 10:39
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CustomerOpenApiFeignClient {

    /**
     * 是否为内部员工
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return Y: 是 N: 不是
     */
    @GetMapping(value = "/consumer/internal-staff")
    ResponseData<String> isInternalStaff(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 根据身份证，计算年龄
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 返回计算后的年龄
     */
    @GetMapping(value = "/user-age")
    ResponseData<String> getAgeByCertificateNo(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 获取用户身份证有效天数
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 返回具体有效天数
     */
    @GetMapping(value = "/user-idNo-validity-day")
    ResponseData<Integer> getIdNoValidityDay(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 判断客户姓名是否包含敏感词
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 1 包含 0 不包含 D#999 未知
     */
    @GetMapping(value = "/user-name-isExist-sensitive-word")
    ResponseData<String> userNameIsExistSensitiveWord(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 检验身份证有效期
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 验证结果与相关原因
     */
    @GetMapping(value = "/user-check-idCard-invalid-date")
    ResponseData<CheckIdCardValidDateResp> checkIdCardInvalidDate(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 查找审核手机号重复数量
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 还呗和京东审核手机号重复数量
     */
    @GetMapping(value = "/user-same-audit-mobile-count")
    ResponseData<Map<String,Integer>> getSameAuditMobileCount(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 校验LBS定位是否在国外
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 字符串值为true: 在国外 false: 在国内
     */
    @GetMapping(value = "/user-check-lbs-isAbroad")
    ResponseData<String> checkLbsIsAbroad(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 校验地址是否同时含有乡镇村庄中的两个字及以上
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 身份证地址和LBS地址中的乡镇村庄的校验结果
     */
    @GetMapping(value = "/user-check-addressInfo-village")
    ResponseData<CheckAddressInfoResp> checkAddressInfoVillage(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);


    /**
     * 校验公司名称敏感字段
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 1：存在 0：不存在，作为准入输入项使用
     */
    @GetMapping(value = "/user-check-companyName")
    ResponseData<Integer> checkCompanyName(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 根据当前uid使用的身份证查询未注销的uid个数
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 未注销uid个数
     */
    @GetMapping(value = "/user-active-count")
    ResponseData<Integer> getActiveCountByIdCardNumber(@RequestParam("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 根据身份证号查询uid状态
     *
     * @param idCardNumber 身份证号
     * @return key:uid value:客户状态
     * 状态解释：
     *  NO_PASSWORD      ： 正常状态
     *  空字符 “”         ： 正常状态
     *  CLOSED          ： 已注销
     *  CHANGE_MOBILE   ： 被修改手机号
     */
    @GetMapping(value = "/user-status")
    ResponseData<Map<String,String>> getUserStatus(@RequestParam("idCardNumber") String idCardNumber);

    /**
     * 查询用户实名信息
     *
     * @param uid 用户uid
     * @return 实名信息
     */
    @RequestMapping(value = "/users/{uid}", method = RequestMethod.GET)
    ResponseData<CustomerMainDto> getUserInfoByUid(@PathVariable("uid") String uid, @RequestParam(value = "customerNo", required = false) String customerNo);

    /**
     * 查询用户实名信息
     *
     * @param certificateNo 证件号
     * @param certificateType 证件类型
     * @return 实名信息
     */
    @RequestMapping(value = "/users", method = RequestMethod.GET)
    ResponseData<CustomerMainDto> getUserInfoByCertInfo(@RequestParam("certificateNo") String certificateNo, @RequestParam("certificateType") Integer certificateType);

    /**
     * 校验姓是否合法
     *
     * @param name 姓名
     * @return true:合法 false:不合法
     */
    @RequestMapping(value = "/isValidLastName", method = RequestMethod.GET)
    @ApiOperation("姓是否合法")
    ResponseData<Boolean> isValidLastName(@RequestParam("name") String name);

    /**
     * 校验邮箱格式是否正确
     *
     * @param mail 邮箱
     * @param scene 场景
     * @return true:格式正确 false:格式错误
     */
    @RequestMapping(value = "/checkMailBox", method = RequestMethod.POST)
    ResponseData<Boolean> checkMailBox(@RequestParam("mail") String mail, @RequestParam("scene") String scene);

    /**
     * 查询职业信息枚举列表
     *
     * @return 职业信息枚举
     */
    @GetMapping(value = "/user-occupationInfo-list")
    ResponseData<Map<String,String>> getOccupationInfoList();

    /**
     * 名字是否命中黑名单
     *
     * @param name 需要检查的名字
     * @return boolean 返回true表示名字合法，不在黑名单中；返回false表示名字不合法，存在于黑名单中。
     */
    @GetMapping("/operation/system/isValidName")
    ResponseData<Boolean> isValidName(@RequestParam("name") String name);
}
