package cn.caijiajia.customercenter.migration.controller;

import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.base.enums.HashTypeEnum;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.base.req.card.CardMobileUpdateReq;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.base.req.card.DefaultCardSetReq;
import cn.caijiajia.customercenter.base.req.card.RemoveBindRelationReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCertificateUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerQueryReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.customer.job.CustomerContactCollectionFixJob;
import cn.caijiajia.customercenter.customer.job.HistoryDataCheckJob;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerViewFeignClient;
import cn.caijiajia.customercenter.migration.consumer.TestIncrementDataBinLogKafkaMsgProducer;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.job.*;
import cn.caijiajia.customercenter.migration.job.datasyn.HistoryDataSynService;
import cn.caijiajia.customercenter.migration.job.datasyn.IncrementDataSynService;
import cn.caijiajia.customercenter.sdk.*;
import cn.caijiajia.customeroperation.common.resp.CustomerInfoMaskResp;
import cn.caijiajia.personas.common.bo.SupplementInfoBo;
import cn.caijiajia.personas.common.req.*;
import cn.caijiajia.personas.common.resp.*;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author 黄昊
 * @date 2024/7/8 2:53 PM
 */
@Slf4j
@RestController
public class TestMigrationController {

    @Resource
    private TestIncrementDataBinLogKafkaMsgProducer testIncrementDataBinLogKafkaMsgProducer;

    @Resource
    private IncrementDataSynService incrementDataSynService;

    @Resource
    private HistoryDataSynService historyDataSynService;
    @Resource
    private HistoryDataManualSynJob historyDataManualSynJob;

    @Resource
    private IncrementDataSynJob incrementDataSynJob;

    @Resource
    private HistoryDataCompareJob historyDataCompareJob;

    @Resource
    private DataCompareRetryJob dataCompareRetryJob;

    @Resource
    private IncrementDataCompareJob incrementDataCompareJob;

    @Resource
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Resource
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Autowired
    private CustomerParseAddressFeignClientProxy customerParseAddressFeignClientProxy;

    @Autowired
    private CustomerContactFeignClientProxy customerContactFeignClientProxy;
    @Autowired
    private CustomerSupplementFeignClientProxy customerSupplementFeignClientProxy;


    @Autowired
    private CustomerPropertyFeignClientProxy customerPropertyFeignClientProxy;

    @Autowired
    private ContactShardingVerifyJob contactShardingVerifyJob;

    @Autowired
    private DataRepairJob dataRepairJob;

    @Resource
    private CardFromAppNameFixJob cardFromAppNameFixJob;

    @Resource
    private CustomerHashFeignClientProxy customerHashFeignClientProxy;
    @Resource
    private CustomerOpenApiFeignClientProxy customerOpenApiFeignClientProxy;
    @Resource
    private CustomerFeignClient customerFeignClient;

    @Resource
    private CustomerContactCollectionFixJob ccustomerContactCollectionFixJob;

    @Resource
    private CustomerViewFeignClient customerViewFeignClient;

    @Resource
    private HistoryDataCheckJob historyDataCheckJob;

    @PostMapping(value = "/testQuerySupplementInfoV2")
    public List<SupplementInfoBo> querySupplementInfo(@RequestBody UserSupplementInfoReq req) {
        return customerSupplementFeignClientProxy.querySupplementInfoV2(req);
    }

    @GetMapping(value = "/testQuerySupplementInfo")
    public List<SupplementInfoBo> querySupplementInfo(@RequestParam(value = "uid") String uid,
                                                      @RequestParam(value = "type") String type,
                                                      @RequestParam(value = "scene",required = false) String scene,
                                                      @RequestParam(value = "secScene",required = false) String secScene) {
        return customerSupplementFeignClientProxy.querySupplementInfo(uid, type, scene, secScene);
    }

    @GetMapping(value = "/getGetCompanyInfoTest")
    public Map<String, Object> testGetCompanyInfo(String uid) {
        return customerPropertyFeignClientProxy.getCompanyInfo(uid);
    }

    @GetMapping(value = "/getLastContactInfoTest")
    public UserContactInfoResp getLastContactInfoTest(String uid) {
        return customerContactFeignClientProxy.getLastContactInfo(uid);
    }

    @GetMapping(value = "/testIncrementDataBinLogKafkaMsg")
    public void testIncrementDataBinLogKafkaMsg(String msg) {
        testIncrementDataBinLogKafkaMsgProducer.sendMsg(msg);
    }

    @PostMapping(value = "/testIncrementMqMsg")
    public void testIncrementMqMsg(@RequestBody JSONObject object) {
        String taskSource = object.getString("taskSource");
        Integer dataNumber = object.getInteger("dataNumber");
        Integer shardingItem = object.getInteger("shardingItem");
        Integer shardingTotal = object.getInteger("shardingTotal");
        String dataType = object.getString("dataType");
        incrementDataSynService.incrementDataSyn(dataType, EnumUtils.getEnum(TaskSourceEnum.class, taskSource),
                shardingItem, shardingTotal, dataNumber, false);
    }

    @PostMapping(value = "/testCardCreateSdk")
    public ResponseData<CardPutResp> create(@RequestBody CardPutReq cardPutReq) {
        return customerCardFeignClientProxy.create(cardPutReq);
    }

    @PostMapping(value = "/testUpdateCardSdk")
    public ResponseData<String> updateCard(@RequestParam("cardId") String cardId, @RequestBody CardPutReq cardPutReq) {
        return customerCardFeignClientProxy.updateCard(cardId, cardPutReq);
    }

    @PostMapping(value = "/testUpdateCardMobileSdk")
    public ResponseData<String> updateCardMobile(@RequestBody CardMobileUpdateReq cardMobileUpdateReq) {
        return customerCardFeignClientProxy.updateCardMobile(cardMobileUpdateReq);
    }

    @PostMapping(value = "/testRemoveBindRelationSdk")
    public ResponseData<String> removeBindRelation(RemoveBindRelationReq req) {
        return customerCardFeignClientProxy.removeBindRelation(req);
    }

    @PostMapping(value = "/testDefaultCardSdk")
    public ResponseData<String> defaultCard(DefaultCardSetReq req) {
        return customerCardFeignClientProxy.defaultCard(req);
    }

    @PostMapping(value = "/testHistoryDateSyn")
    public void testHistoryDateSyn(@RequestBody JSONObject object) {
        String dataType = object.getString("dataType");
        Integer dataNumber = object.getInteger("dataNumber");
        historyDataSynService.dataSyn(EnumUtils.getEnum(DataType.class, dataType), dataNumber);
    }

    @GetMapping(value = "/testHistoryDataManualSynJob")
    public void historyDataManualSynJob(@RequestParam String param) {
        dataCompareRetryJob.execute(param);
    }

    @GetMapping(value = "/incrementDataSynJob")
    public void incrementDataSynJob(@RequestParam String param) {
        incrementDataSynJob.execute(param);
    }

    @GetMapping(value = "/testIncrementDataSynJob")
    public void IncrementDataSynJob(@RequestParam String param) {
        incrementDataSynJob.execute(param);
    }


//    @PostMapping(value = "/testParseAddressInfoGray")
//    public ResponseData<CustomerParseAddressInfoResp> testParseAddressInfoGray(@RequestBody JSONObject object) {
//        String uid = object.getString("uid");
//        Integer addressType = object.getInteger("addressType");
//        boolean online = object.getBoolean("online");
//        return customerParseAddressFeignClientProxy.queryCustomerAddressInfo(uid, addressType, online);
//    }

    /**
     * 创建客户，适用于未实名但发生交易的客户
     *
     * @param customerCreateReq 实名客户创建请求
     * @return 客户号
     */
    @PostMapping("/test/customer")
    @ApiOperation("创建实名客户")
    public ResponseData<String> createCustomer(@RequestBody CustomerCreateReq customerCreateReq) {
        return customerFeignClientProxy.createCustomer(customerCreateReq);
    }

    /**
     * 更新个人信息
     *
     * @param req 更新个人信息请求
     * @return 是否成功
     */
    @PutMapping("/test/customer")
    @ApiOperation("更新个人信息")
    public ResponseData<Boolean> updateCommonInfo(@RequestBody CustomerUpdateReq req) {
        return customerFeignClientProxy.updateCommonInfo(req);
    }

    /**
     * 更新身份证
     *
     * @param req 更新身份证请求
     * @return 是否成功
     */
    @PutMapping("/test/customer/certificate")
    @ApiOperation("更新身份证")
    public ResponseData<Boolean> updateCertificate(@RequestBody CustomerCertificateUpdateReq req) {
        return customerFeignClientProxy.updateCertificate(req);
    }

    /**
     * 添加客户联系方式
     *
     * @param req 添加客户联系方式请求
     * @return 是否成功
     */
    @PostMapping("/test/mobile")
    @ApiOperation("添加客户联系方式")
    public ResponseData<Boolean> addMobile(@RequestBody CustomerMobileReq req) {
        return customerFeignClientProxy.addMobile(req);
    }

    /**
     * 新增联系人
     *
     * @param contactCreateReq 联系人信息
     * @return 更新成功条数
     */
    @ApiOperation("新增联系人")
    @PostMapping("/test/contact")
    public ResponseData<Integer> addContact(@RequestBody CustomerContactCreateReq contactCreateReq) {
        return customerFeignClientProxy.addContact(contactCreateReq);
    }

    /**
     * 新增用户地址
     *
     * @param addressCreateReq 地址信息
     * @return 更新成功条数
     */
    @ApiOperation("新增用户地址")
    @PostMapping("/test/address")
    public ResponseData<Integer> addAddress(@RequestBody CustomerAddressCreateReq addressCreateReq) {
        return customerFeignClientProxy.addAddress(addressCreateReq);
    }

    @ApiOperation("号码服务批量保存")
    @PostMapping(value = "/test/contactCollectionBatch")
    public ResponseData<Boolean> contactCollectionBatch(@RequestBody List<ContactCollectionSaveReq> contactCollectionForms) {
        return customerContactFeignClientProxy.saveContactCollectionBatch(contactCollectionForms);
    }

    @ApiOperation("号码服务单个保存")
    @PostMapping(value = "/test/contactCollection")
    public ResponseData<Boolean> contactCollection(@RequestBody ContactCollectionSaveReq contactCollectionReq) {
        return customerContactFeignClientProxy.saveContactCollection(contactCollectionReq);
    }

    @GetMapping(value = "/test/contactCollectionSharding/{uid}")
    public void contactCollectionSharding(@PathVariable String uid) {
        contactShardingVerifyJob.execute(uid);
    }

    @PostMapping(value = "/testHistoryDateCompare")
    public void testHistoryDateCompare(@RequestParam String param) {
        historyDataCompareJob.execute(param);
    }

    @GetMapping(value = "/testHistoryDataManualCompareJob")
    public void historyDataManualCompareJob(@RequestParam String param) {
        historyDataCompareJob.execute(param);
    }

    @GetMapping(value = "/incrementDataCompareJob")
    public void incrementDataCompareJob(@RequestParam String param) {
        incrementDataCompareJob.execute(param);
    }

    @GetMapping(value = "/testDataCompareRetryJob")
    public void dataCompareRetryJob(@RequestParam String param) {
        dataCompareRetryJob.execute(param);
    }

    @ApiOperation("补件信息保存")
    @PostMapping(value = "/test/saveSupplementInfo")
    public ResponseData<Boolean> saveSupplementInfo(@RequestBody CustomerSupplementDto customerSupplementDto) {
        return customerSupplementFeignClientProxy.submitSupplementData(customerSupplementDto);
    }

    @ApiOperation("补件信息更新")
    @PostMapping(value = "/test/updateSupplementInfo")
    public ResponseData<Boolean> updateSupplementInfo(@RequestBody CustomerSupplementDto customerSupplementDto) {
        return customerSupplementFeignClientProxy.updateSupplementData(customerSupplementDto);
    }

    @ApiOperation("保存客户公司资产信息")
    @PostMapping(value = "/test/saveCompanyInfo")
    public ResponseData<Boolean> saveCompanyInfo(@RequestBody CustomerPropertyInfoReq customerPropertyInfoReq) {
        return customerPropertyFeignClientProxy.saveCompanyPropertyInfo(customerPropertyInfoReq);
    }

    @GetMapping(value = "/dataRepairJobTest")
    public void dataRepairJobTest(@RequestParam String param) {
        dataRepairJob.execute(param);
    }

    /**
     * 解析用户地址信息
     * 灰度控制使用公参
     *
     * @param req 地址请求的req
     * @return 返回客户的地址相关信息
     */
    @PostMapping("/parseAddressInfo")
    public ParseAddressInfoResp parseAddressInfo(@RequestBody @Validated ParseAddressInfoReq req, @RequestParam String uid){
        return customerParseAddressFeignClientProxy.parseAddressInfo(req,uid);
    }

    /**
     * 批量查询用户地址信息 （实时计算）
     * @param uid, 客户uid
     * @param addressTypes 地址类型 {@link CustomerParseAddressTypeEnum}
     * @return 返回客户的地址相关信息
     */
    @GetMapping("/listUserAddressInfoOnline")
    public List<ParseUserAddressInfoResp> listUserAddressInfoOnline(@RequestParam("uid") String uid,
                                                                    @RequestParam("addressTypes") List<Integer> addressTypes){
        return customerParseAddressFeignClientProxy.listUserAddressInfoOnline(uid, addressTypes);
    }

    /**
     * 根据hash类型 + md5查询匹配的所有数据返回
     *
     * @param md5  上游加密后的md5
     * @param type hash的类型 {@link HashTypeEnum}
     * @return 返回查询到的所有结果返回
     */
    @RequestMapping(value = "/getUserHashByMd5", method = RequestMethod.GET)
    public List<UserHashResp> getUserHashByMd5(@RequestParam @NotNull String md5, @RequestParam @NotNull String type,@RequestParam String uid) {
        return customerHashFeignClientProxy.getUserHashByMd5(md5,type,uid);
    }

    /**
     * Card系统中的撞库查询SDK
     *
     * @param md5  上游加密后的md5
     * @param type hash的类型 {@link HashTypeEnum}
     * @return 用户撞库信息
     */
    @RequestMapping(value = "/getUserCertificateHashByMd5", method = RequestMethod.GET)
    public UserCertificateHashResp getUserCertificateHashByMd5(@RequestParam @NotNull String md5, @RequestParam @NotNull String type, @RequestParam String uid) {
        return customerHashFeignClientProxy.getUserCertificateHashByMd5(md5,type,uid);
    }

    /**
     * 查找客户手机号
     *
     * @param queryLatestForm 查询参数
     * @return 客户手机号信息
     */
    @PostMapping("/contact/query/latest")
    public Map<String, List<ConstactResponse>> queryLatest(@RequestBody QueryLatestForm queryLatestForm) {
        return customerContactFeignClientProxy.queryLatest(queryLatestForm);
    }

    /**
     * 查询用户地址信息
     * @param uid 用户uid
     * @param addressType 地址类型 {@link  CustomerParseAddressTypeEnum}
     * @param online true:在线解析, false:从数据查，查不到则在线解析并将结构保存到数据库
     * @return 返回客户地址省市区行政区信息
     */
    @GetMapping("/getUserAddressInfo")
    public ParseUserAddressInfoResp queryUserAddressInfo(@RequestParam("uid") String uid,
                                                         @RequestParam("addressType") Integer addressType,
                                                         @RequestParam(value = "online", required = false, defaultValue = "false") boolean online){
        return customerParseAddressFeignClientProxy.queryUserAddressInfo(uid, addressType, online);
    }

    /**
     * 根据身份证计算年龄
     *
     * @param uid 客户uid
     * @return 客户信息不存在 返回D#999
     */
    @RequestMapping(value = "/getAgeByPsptNo" ,method = RequestMethod.GET)
    public String getAgeByPsptNo (@RequestParam("uid") String uid) {
        return customerOpenApiFeignClientProxy.getAgeByPsptNo(uid);
    }

    /**
     * 获取用户身份证有效天数
     *
     * @param uid 客户uid
     * @return 返回具体有效天数
     */
    @RequestMapping(value = "/getIdNoValidityDay" ,method = RequestMethod.GET)
    public Integer getIdNoValidityDay (@RequestParam("uid") String uid) {
        return customerOpenApiFeignClientProxy.getIdNoValidityDay(uid);
    }

    /**
     * 查找审核手机号重复数量
     *
     * @param uid        客户uid
     * @return 还呗和京东审核手机号重复数量
     */
    @RequestMapping(value = "/getSameAuditMobileCount" ,method = RequestMethod.GET)
    public Map<String, Object> getSameAuditMobileCount(@RequestParam("uid") String uid) {
        return customerOpenApiFeignClientProxy.getSameAuditMobileCount(uid);
    }

    /**
     * 校验LBS定位是否在国外
     *
     * @param uid        客户uid
     * @return 字符串值为true: 在国外 false: 在国内
     */
    @RequestMapping(value = "/checkLbsIsAbroad" ,method = RequestMethod.GET)
    public String checkLbsIsAbroad (@RequestParam("uid") String uid) {
        return customerOpenApiFeignClientProxy.checkLbsIsAbroad(uid);
    }

    /**
     * 校验地址是否同时含有乡镇村庄中的两个字及以上
     *
     * @param uid 客户uid
     * @return 身份证地址和LBS地址中的乡镇村庄的校验结果
     */
    @RequestMapping(value = "/checkAddressHasVillage" ,method = RequestMethod.GET)
    public UserAddressInfoResp checkAddressHasVillage (@RequestParam("uid") String uid) {
        return customerOpenApiFeignClientProxy.getUserAddressInfo(uid);
    }

    /**
     * 校验公司名称敏感字段
     *
     * @param uid 客户uid
     * @return 1：存在 0：不存在，作为准入输入项使用
     */
    @RequestMapping(value = "/companyIsExistSensitiveWord" ,method = RequestMethod.GET)
    public Integer companyIsExistSensitiveWord (@RequestParam("uid") String uid) {
        return customerOpenApiFeignClientProxy.companyIsExistSensitiveWord(uid);
    }

    /**
     * 根据当前uid使用的身份证查询未注销的uid个数
     *
     * @param uid 客户uid
     * @return 未注销uid个数
     */
    @RequestMapping(value = "/activeUserCountByIdCardNumber" ,method = RequestMethod.GET)
    public Integer activeUserCountByIdCardNumber (@RequestParam("uid") String uid) {
        return customerOpenApiFeignClientProxy.activeUserCountByIdCardNumber(uid);
    }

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
    @RequestMapping(value = "/queryUserStatusByIdCardNumber" ,method = RequestMethod.GET)
    public Map<String,String> queryUserStatusByIdCardNumber (@RequestParam("idCardNumber") String idCardNumber,
                                                             @RequestParam("uid") String uid) {
        return customerOpenApiFeignClientProxy.queryUserStatusByIdCardNumber(idCardNumber,uid);
    }

    /**
     * 校验邮箱格式是否正确
     *
     * @param req 请求参数，包括邮箱和情景
     */
    @RequestMapping(value = "/mailRuleCheck" ,method = RequestMethod.POST)
    public void mailRuleCheck (@RequestBody MailRuleCheckReq req, @RequestParam String uid) {
        customerOpenApiFeignClientProxy.mailRuleCheck(req, uid);
    }

    /**
     * 查询职业信息枚举列表
     *
     * @return 职业信息枚举
     */
    @RequestMapping(value = "/getOccupationInfoList" ,method = RequestMethod.GET)
    public Map<String,String> getOccupationInfoList (@RequestParam String uid) {
        return customerOpenApiFeignClientProxy.getOccupationInfoList(uid);
    }

    /**
     * 名字是否命中黑名单
     *
     * @param name 需要检查的名字
     * @return boolean 返回true表示名字合法，不在黑名单中；返回false表示名字不合法，存在于黑名单中。
     */
    @GetMapping({"/isValidName"})
    public Boolean isValidName(@RequestParam("name") String name, @RequestParam("uid") String uid){
        return customerOpenApiFeignClientProxy.isValidName(name,uid);
    }

    /**
     * 获取身份证地址所在城市
     *
     * @param uid 用户uid
     */
    @GetMapping({"/userApply/getIdentAddressCity"})
    public String getIdentAddressCity(@RequestParam("uid") String uid){
        return customerParseAddressFeignClientProxy.getIdentAddressCity(uid);
    }

    /**
     * 查询客户信息
     *
     * @param customerInfoReq 客户信息查询请求对象，包含客户的相关信息。
     * @return 返回客户信息
     */
    @PostMapping({"/personas/queryCustomer"})
    public CustomerInfoRes queryCustomerInfo(CustomerInfoReq customerInfoReq) {
        return customerFeignClientProxy.queryCustomerInfo(customerInfoReq);
    }

    /**
     * 批量查询客户信息
     *
     * @param req 客户信息查询请求对象，包含客户的相关信息。
     * @return 返回客户信息
     */
    @PostMapping(value = "/personas/queryCustomerInfoList")
    public List<CustomerInfoRes> queryCustomerInfoList(CustomerInfoListReq req) {
        return customerFeignClientProxy.queryCustomerInfoList(req);
    }

    /**
     * 查询客户实名信息
     *
     * @param uid 用户uid
     * @return 返回客户实名信息
     */
    @GetMapping(value = "/personas/users/{uid}")
    public UserRealInfo getUserRealInfoByUid(@PathVariable(value = "uid") String uid) {
        return customerFeignClientProxy.getUserRealInfoByUid(uid);
    }

    /**
     * 查询客户实名信息
     *
     * @param certificateNo    证件号
     * @param certificateType  证件类型
     * @return 返回客户实名信息
     */
    @PostMapping("/personas/customers")
    public UserRealInfo getUserRealInfoByCertInfo(String certificateNo, Integer certificateType) {
        return customerFeignClientProxy.getUserRealInfoByCertInfo(certificateNo, certificateType);
    }

    /**
     * 查询客户职业信息
     *
     * @param uid 用户uid
     * @return 返回客户职业信息
     */
    @GetMapping(value = {"/personas/getUserOccupationInfo"})
    public UserOccupationInfoResp getUserOccupationInfo(String uid) {
        return customerFeignClientProxy.getUserOccupationInfo(uid);
    }

    /**
     * 查询客户进件信息
     *
     * @param req 用户查询条件
     * @return 返回客户进件信息
     */
    @PostMapping({"/personas/userApply/getUserApplyInfo"})
    public List<UserApplyInfoResp> getUserApplyInfo(UserApplyInfoReq req) {
        return customerFeignClientProxy.getUserApplyInfo(req);
    }

    /**
     * 查询客户变更日志
     *
     * @param uid 用户uid
     * @return 返回客户变更日志
     */
    @GetMapping(value = {"/personas/userApply/listUserApplyInfo/changeLog/{uid}"})
    public UserApplyInfoChangeLogResp getUserApplyInfoChangeLog(@PathVariable(value = "uid") String uid) {
        return customerFeignClientProxy.getUserApplyInfoChangeLog(uid);
    }


    @GetMapping(value = "/cardFromAppNameFix")
    public void cardFromAppNameFix(@RequestParam String param){
        cardFromAppNameFixJob.execute(param);
    }

    @GetMapping("/test/customer")
    @ApiOperation("查询客户信息")
    public ResponseData<CustomerInfoDto> queryInfo(CustomerQueryReq customerQueryReq) {
        return customerFeignClient.queryInfo(customerQueryReq);
    }

    /**
     * 根据用户ID删除该用户的信息。
     * 包括卡信息，客户信息
     *
     * @param uid 用户唯一标识符
     * @return 客户号 表示删除成功
     */
    @ApiOperation("by uid删除所有信息")
    @DeleteMapping(value = "/personas/{uid}")
    public ResponseData<String> deleteAllInfoByUid(@PathVariable("uid") String uid) {
        Boolean b = customerFeignClientProxy.delTestUserInfo(uid);
        return ResponseUtil.success(String.valueOf(b));
    }

    /**
     * 联系人修复
     *
     * @param json  修复数据
     * @return  修复结果
     */
    @PostMapping(value = "/contactCollectionFix")
    public ResponseData<String> contactCollectionFix(@RequestBody String json) {
        ccustomerContactCollectionFixJob.execute(json);
        return ResponseUtil.success("success");
    }

    /**
     * 查询客户脱敏信息
     *
     * @param uid 用户uid
     * @return 返回客户脱敏信息
     */
    @GetMapping(value = "/test/customer/mask")
    public ResponseData<CustomerInfoMaskResp> queryCustomerInfoMask(@RequestParam(required = false) String uid,
                                                                    @RequestParam(required = false) String loginMobile,
                                                                    @RequestParam(required = false) String customerNo,
                                                                    @RequestParam(required = false) String certificateNo,
                                                                    @RequestParam(required = false,
                                                                            defaultValue = "身份证") String certificateType) {
        return customerViewFeignClient.queryCustomerInfoMask(uid, loginMobile, customerNo, certificateNo, certificateType);
    }
    /**
     * 历史数据修复
     *
     * @param param  修复数据
     * @return  修复结果
     */
    @GetMapping(value = "/test/historyDataCheck")
    public ResponseData<String> historyDataCheck(@RequestParam String param){
        historyDataCheckJob.execute(param);
        return ResponseUtil.success("success");
    }

}
