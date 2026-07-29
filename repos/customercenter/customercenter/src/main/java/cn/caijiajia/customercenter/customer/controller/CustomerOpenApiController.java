package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.resp.CheckAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.CheckIdCardValidDateResp;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.customer.service.ICustomerOpenApiService;
import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 客户开放接口
 * 只返回处理后的结果，不返回原数据
 *
 * @author 黄士民
 * @date 2024/5/24 11:16
 */
@RestController
@Api(tags = "客户中心数据的处理接口")
public class CustomerOpenApiController {

    @Resource
    private ICustomerOpenApiService customerInfoAuxiliaryService;

    @GetMapping(value = "/consumer/internal-staff")
    @ApiOperation("是否是内部员工")
    public ResponseData<String> isInternalStaff(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        String internalStaff = customerInfoAuxiliaryService.isInternalStaff(uid, customerNo);
        return ResponseUtil.success(internalStaff);
    }

    @GetMapping(value = "/user-age")
    @ApiOperation("获取用户年龄")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<String> getAgeByCertificateNo(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        String ageByCertificateNo = customerInfoAuxiliaryService.getAgeByCertificateNo(uid, customerNo);
        return ResponseUtil.success(ageByCertificateNo);
    }

    @GetMapping(value = "/user-idNo-validity-day")
    @ApiOperation("获取用户身份证有效天数")
    @HttpLogControlConfig(subSampleRate = {"magicquery:10"})
    public ResponseData<Integer> getIdNoValidityDay(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        int idNoValidityDay = customerInfoAuxiliaryService.getIdNoValidityDay(uid, customerNo);
        return ResponseUtil.success(idNoValidityDay);
    }

    @GetMapping(value = "/user-name-isExist-sensitive-word")
    @ApiOperation("姓名是否存在敏感字段，1：存在 0：不存在 D#999: 未知")
    public ResponseData<String> userNameIsExistSensitiveWord(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        String nameIsExistSensitiveWord = customerInfoAuxiliaryService.userNameIsExistSensitiveWord(uid, customerNo);
        return ResponseUtil.success(nameIsExistSensitiveWord);
    }

    @GetMapping(value = "/user-check-idCard-invalid-date")
    @ApiOperation("验证身份证有效期")
    public ResponseData<CheckIdCardValidDateResp> checkIdCardInvalidDate(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        CheckIdCardValidDateResp checkIdCardValidDateResp = customerInfoAuxiliaryService.checkIdCardInvalidDate(uid, customerNo);
        return ResponseUtil.success(checkIdCardValidDateResp);
    }

    @GetMapping(value = "/user-same-audit-mobile-count")
    @ApiOperation("查找审核手机号的重复数量")
    public ResponseData<Map<String,Integer>> getSameAuditMobileCount(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        Map<String, Integer> sameAuditMobileCount = customerInfoAuxiliaryService.getSameAuditMobileCount(uid, customerNo);
        return ResponseUtil.success(sameAuditMobileCount);
    }

    @GetMapping(value = "/user-check-lbs-isAbroad")
    @ApiOperation("校验LBS定位是否在国外")
    @HttpLogControlConfig(sampleRate = 1)
    public ResponseData<String> checkLbsIsAbroad(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        String isAbroad = customerInfoAuxiliaryService.checkLbsIsAbroad(uid, customerNo);
        return ResponseUtil.success(isAbroad);
    }


    @GetMapping(value = "/user-check-addressInfo-village")
    @ApiOperation("校验地址是否同时含有乡镇村庄中的两个字及以上")
    public ResponseData<CheckAddressInfoResp> checkAddressInfoVillage(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        CheckAddressInfoResp checkResult = customerInfoAuxiliaryService.checkAddressInfoVillage(uid, customerNo);
        return ResponseUtil.success(checkResult);
    }

    @GetMapping(value = "/user-check-companyName")
    @ApiOperation("校验公司名是否存在敏感字段")
    public ResponseData<Integer> checkCompanyName(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        Integer checkResult = customerInfoAuxiliaryService.checkCompanyName(uid, customerNo);
        return ResponseUtil.success(checkResult);
    }

    @GetMapping(value = "/user-active-count")
    @ApiOperation("查询当前uid使用的身份证号未注销还呗uid个数")
    public ResponseData<Integer> getActiveCountByIdCardNumber(@RequestParam String uid, @RequestParam(required = false) String customerNo) {
        Integer activeCount = customerInfoAuxiliaryService.getActiveCount(uid,customerNo);
        return ResponseUtil.success(activeCount);
    }

    @GetMapping(value = "/user-status")
    @ApiOperation("根据身份证号查询客户状态")
    public ResponseData<Map<String,String>> getUserStatus(@RequestParam String idCardNumber) {
        Map<String,String> userStatus = customerInfoAuxiliaryService.getUserStatus(idCardNumber);
        return ResponseUtil.success(userStatus);
    }

    @RequestMapping(value = "/users/{uid}", method = RequestMethod.GET)
    @ApiOperation("根据uid获取客户实名信息")
    public ResponseData<CustomerMainDto> getUserInfoByUid(@PathVariable String uid, @RequestParam(required = false) String customerNo) {
        CustomerMainDto result =  customerInfoAuxiliaryService.getUserInfo(uid,customerNo);
        return ResponseUtil.success(result);
    }

    @RequestMapping(value = "/users", method = RequestMethod.GET)
    @ApiOperation("根据证件号获取客户实名信息")
    public ResponseData<CustomerMainDto> getUserInfoByCertInfo(@RequestParam String certificateNo, @RequestParam Integer certificateType) {
        CustomerMainDto result =  customerInfoAuxiliaryService.getUserInfo(certificateNo, certificateType);
        return ResponseUtil.success(result);
    }

    @RequestMapping(value = "/isValidLastName", method = RequestMethod.GET)
    @ApiOperation("姓是否合法")
    public ResponseData<Boolean> isValidLastName(@RequestParam String name) {
        Boolean isValid =  customerInfoAuxiliaryService.isValidLastName(name);
        return ResponseUtil.success(isValid);
    }

    @RequestMapping(value = "/checkMailBox", method = RequestMethod.POST)
    @ApiOperation("校验邮箱格式")
    public ResponseData<Boolean> checkMailBox(@RequestParam String mail,@RequestParam String scene) {
        customerInfoAuxiliaryService.checkMailBox(mail,scene);
        return ResponseUtil.success(Boolean.TRUE);

    }
    @GetMapping(value = "/user-occupationInfo-list")
    @ApiOperation("查询职业信息枚举列表")
    public ResponseData<Map<String,String>> getOccupationInfoList() {
        Map<String,String> resultMap =customerInfoAuxiliaryService.getOccupationInfoList();
        return ResponseUtil.success(resultMap);
    }

    /**
     * 老personas迁移，获取客户信息(仅输入项使用)
     *
     * @param req 客户信息查询参数
     * @return 客户信息
     */
    @PostMapping("/input-item-customer")
    @ApiOperation("获取客户信息")
    @HttpLogControlConfig(subSampleRate = {"magicquery:1"})
    public List<UserApplyInfoResp> getCustomer(@RequestBody UserApplyInfoReq req){
        return customerInfoAuxiliaryService.getCustomer(req);
    }
}
