package cn.caijiajia.channelcore.difference.bairong.conver.lend;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongInDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendSubmitRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend.BairongLendSubmitResponse;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay.BairongRepaySubmitResponse;
import cn.caijiajia.channelcore.difference.bairong.enums.BairongLoanPurposeEnum;
import cn.caijiajia.channelcore.difference.bairong.enums.ContactRelationEnum;
import cn.caijiajia.channelcore.difference.bairong.service.BairongCreditQueryService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Triple;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.*;

import static cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant.*;
import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.PARAM_ERROR;

@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "lendSubmit")
public class BairongLendSubmitConvert extends BairongGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Autowired
    private BairongCreditQueryService bairongCreditQueryService;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Autowired
    private LendTrackingService lendTrackingService;

    @Override
    public Request convertorToRequest(Object obj) {
        BairongLendSubmitRequest bairongLendSumit = JSON
                .parseObject(obj.toString(), BairongLendSubmitRequest.class);
        ValidateUtil.validate(validator, bairongLendSumit);
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(bairongLendSumit.getApplyId().toString(), channel);
        if (ua == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }

        //补件
        lendTrackingService.tracking(Triple.of(bairongLendSumit,ua,channelParam),this::supplyment,
                LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,ua.getUid(),ua.getChannel(),null);

        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));
        JSONObject extInfoObj = new JSONObject();
        extInfoObj.put("phone", bairongLendSumit.getPhone());
        extInfoObj.put("name", bairongLendSumit.getName());
        BairongInDTO inDto = (BairongInDTO) HttpReqContextLocal.get().getRequest();
        logger.info("BairongInDTO inDto={}", JSONObject.toJSON(inDto));
        extInfoObj.put(API_APPEND_AUDIT_BRYC_PID, inDto.getPid());

        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(ua.getCuid());
        lendSubmitRequest.setThirdOrderNo(bairongLendSumit.getLoanId().toString());
        HttpReqContextLocal.getArgs().put("loanId", bairongLendSumit.getLoanId().toString());
        lendSubmitRequest.setProductId(channelParam.getString("productId"));
        lendSubmitRequest.setAmount(bairongLendSumit.getLoanAmount().intValue() * 100);
        lendSubmitRequest.setStage(bairongLendSumit.getLoanPeriod());
        lendSubmitRequest.setTermUnit(2);
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(BairongSystemConstant.RouteName_Code,
                        bairongLendSumit.getLoanReason(),
                        BairongLoanPurposeEnum.valueOf("CODE_" + bairongLendSumit.getLoanReason()).getDesc()));
        lendSubmitRequest.setBankCard(bairongLendSumit.getBankCardNum());
        lendSubmitRequest.setExtInfo(extInfoObj.toJSONString());
        //贷中绑卡相关字段
        lendSubmitRequest.setVerifyCode(bairongLendSumit.getCaptcha());
        lendSubmitRequest.setName(bairongLendSumit.getName());
        lendSubmitRequest.setMobile(bairongLendSumit.getPhone());
        lendSubmitRequest.setCertificateNo(bairongLendSumit.getCid());
        lendSubmitRequest.setBankArea(bairongLendSumit.getLoanArea());
        // 获取百融二级渠道
        final Integer agentId = bairongCreditQueryService.queryAgentIdByApplyId(String.valueOf(bairongLendSumit.getApplyId()));
        if (agentId != null
                && channelParam.containsKey(BIND_CARD_V2_AGENTID_LIST)
                && channelParam.getJSONArray(BIND_CARD_V2_AGENTID_LIST).contains(agentId)) {
            lendSubmitRequest.setNeedVcode(false);
        } else {
            lendSubmitRequest.setNeedVcode(true);
        }
        return lendSubmitRequest;
    }

    /**
     * 补件
     */
    private void supplyment(Triple<BairongLendSubmitRequest,UserApply,JSONObject> params){
        UserApply ua = params.getMiddle();
        BairongLendSubmitRequest bairongLendSumit = params.getLeft();
        JSONObject channelParam = params.getRight();
        if (BooleanUtils.isTrue(configsUtil.commonInGray(CommonGraySwitch.BRYC_CREDIT_INFO_TO_LEND_SUBMIT, ua.getChannel(), ua.getUid()))) {
            this.supplymentInfo(bairongLendSumit, ua);
        } else {
            this.sceneSupplyment(channelParam, bairongLendSumit);
        }
    }

    /**
     * 进件信息后置
     *
     * @param request
     * @param ua
     */
    private void supplymentInfo(BairongLendSubmitRequest request, UserApply ua) {

        PreconditionUtil.checkArgument(Objects.nonNull(request.getBasicInfo()), () -> new ServiceException(PARAM_ERROR.getCode(), "基本信息不为空"));
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(request.getContactInfo()), () -> new ServiceException(PARAM_ERROR.getCode(), "紧急联系人信息不为空"));
        PreconditionUtil.checkArgument(Objects.nonNull(request.getSupplementInfo()), () -> new ServiceException(PARAM_ERROR.getCode(), "补充信息不为空"));

        PreconditionUtil.checkArgument(StringUtils.isNotBlank(request.getBasicInfo().getMarriage()), () -> new ServiceException(PARAM_ERROR.getCode(), "婚姻状况不为空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(request.getBasicInfo().getDegree()), () -> new ServiceException(PARAM_ERROR.getCode(), "学历不为空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(request.getBasicInfo().getHouseProvince()), () -> new ServiceException(PARAM_ERROR.getCode(), "住宅所在省不为空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(request.getBasicInfo().getHouseCity()), () -> new ServiceException(PARAM_ERROR.getCode(), "住宅所在市不为空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(request.getBasicInfo().getHouseDistrict()), () -> new ServiceException(PARAM_ERROR.getCode(), "住宅所在区不为空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(request.getBasicInfo().getHouseAddress()), () -> new ServiceException(PARAM_ERROR.getCode(), "住宅详细地址不为空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(request.getSupplementInfo().getOccupation()), () -> new ServiceException(PARAM_ERROR.getCode(), "职业不为空"));

        SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
        sceneSupplymentReq.setUid(ua.getUid());
        sceneSupplymentReq.setChannel(ua.getChannel());
        sceneSupplymentReq.setSupplymentScene("LOAN");
        sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
        Map<String, Object> userApplyInfo = new HashMap<>();

        //婚姻状况
        userApplyInfo.put("marriage", MARRY_STATUS.containsKey(request.getBasicInfo().getMarriage()) ?
                MARRY_STATUS.get(request.getBasicInfo().getMarriage()).getDesc() : ApplyMarriageEnum.OTHERS.getDesc());

        //职业
        userApplyInfo.put("workType", WORK_TYPS.get(request.getSupplementInfo().getOccupation()));

        //学历
        userApplyInfo.put("academic", EDUCATIONS.get(request.getBasicInfo().getDegree()).getDesc());

        //省、市、区
        userApplyInfo.put("province", request.getBasicInfo().getHouseProvince());
        userApplyInfo.put("city", request.getBasicInfo().getHouseCity());
        userApplyInfo.put("countryTown", request.getBasicInfo().getHouseDistrict());

        //住宅详细地址
        userApplyInfo.put("residenceAddress", request.getBasicInfo().getHouseAddress());

        //公司名称
        userApplyInfo.put("companyName", request.getBasicInfo().getCompanyName());

        //联系人
        List<SupplementContact> supplementContacts = new ArrayList<>();

        // 按 sort 升序排序
        request.getContactInfo().sort(Comparator.comparing(BairongLendSubmitRequest.ContactInfo::getSort));

        request.getContactInfo().stream()
                .sorted(Comparator.comparing(BairongLendSubmitRequest.ContactInfo::getSort))
                .forEach(contactInfo -> supplementContacts.add(SupplementContact.builder()
                        .order(String.valueOf(contactInfo.getSort()))
                        .name(contactInfo.getName())
                        .mobile(contactInfo.getPhone())
                        .contactRel(ContactRelationEnum.relationShipConvert(contactInfo.getRelation()).name())
                        .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                        .build()));

        if (CollectionUtils.isNotEmpty(supplementContacts)) {
            // 亲密联系人
            userApplyInfo.put("closeMobile", supplementContacts.get(0).getMobile());
            userApplyInfo.put("closeName", supplementContacts.get(0).getName());
            if (supplementContacts.size() > 1) {
                // 一般联系人
                userApplyInfo.put("commonMobile", supplementContacts.get(1).getMobile());
                userApplyInfo.put("commonName", supplementContacts.get(1).getName());
            }
        }

        sceneSupplymentReq.setPersonInfo(
                PersonInfo.builder()
                        .userApplyInfo(userApplyInfo)
                        .supplementContacts(supplementContacts)
                        .build());

        applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);

    }

    @Override
    public Response convertToDto(Object obj) {
        return BairongLendSubmitResponse.builder().build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("百融借款提交异常", throwable);

        //捕捉到借款需要验证码异常，返回特定标识
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.LEND_NEED_VCODE.getCode().equals(se.getErrorCode())) {
                return BairongRepaySubmitResponse.builder()
                        .status(4004)
                        .remark(se.getErrorMessage())
                        .build();
            } else {
                //根据流水号获取订单号，如果不存在借款订单，返回4002让对方用相同流水号再次请求借款
                String loanId = (String) HttpReqContextLocal.getArgs().get("loanId");
                LendOrder lendOrder = lendOrderWrapMapper.queryBySerialAndChannel(loanId, HttpReqContextLocal.getChannel());
                if (lendOrder != null) {
                    return BairongRepaySubmitResponse.builder()
                            .status(4003)
                            .remark(se.getErrorMessage())
                            .build();
                } else {
                    return BairongRepaySubmitResponse.builder()
                            .status(4002)
                            .remark(se.getErrorMessage())
                            .build();
                }

            }

        }

        return super.exceptionConvert(throwable);
    }

    //  hello 二级渠道补件
    private void sceneSupplyment(JSONObject channelParam, BairongLendSubmitRequest bairongLendSumit) {
        Integer helloId = channelParam.getInteger("bryc_hello_id");
        JSONArray jsonArray = channelParam.getJSONArray("bryc_zhuanzhuan_id");
        List<Integer> zhuanZhuanId = jsonArray.toJavaList(Integer.class);
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(bairongLendSumit.getApplyId().toString(), HttpReqContextLocal.getChannel());
        Object agentId = JsonPathBuildUtils.read(userApplyLog.getApplyInfo(), new StringBuilder("channelParams").append(".").append(API_APPEND_AUDIT_BRYC_AGENT_ID).toString(), "");
        // hello 、zhuanzhuan 二级渠道补件
        if (agentId != null && (agentId.equals(helloId) || zhuanZhuanId.contains(agentId))) {
            BairongLendSubmitRequest.ExtendInfo extendInfo = bairongLendSumit.getExtendInfo();
            //参数校验
            if (extendInfo == null || StringUtils.isEmpty(extendInfo.getCompanyAddress())) {
                throw new ServiceException(PARAM_ERROR.getCode(), "公司详细地址不为空");
            }
            if (StringUtils.isEmpty(extendInfo.getCompanyName())) {
                throw new ServiceException(PARAM_ERROR.getCode(), "公司名称不为空");
            }
            if (StringUtils.isEmpty(extendInfo.getOccupation())) {
                throw new ServiceException(PARAM_ERROR.getCode(), "职业不为空");
            }

            if (agentId.equals(helloId) && StringUtils.isEmpty(extendInfo.getMarriage())) {
                throw new ServiceException(PARAM_ERROR.getCode(), "婚姻状况不为空");
            }

            if (zhuanZhuanId.contains(agentId) && StringUtils.isEmpty(extendInfo.getHouseAddress())) {
                throw new ServiceException(PARAM_ERROR.getCode(), "住宅详细地址不为空");
            }

            SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
            try {
                sceneSupplymentReq.setUid(userApplyLog.getUid());
                sceneSupplymentReq.setChannel(userApplyLog.getChannel());
                sceneSupplymentReq.setSupplymentScene("LOAN");
                sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
                Map<String, Object> userApplyInfo = new HashMap<>();

                //职业
                userApplyInfo.put("workType", WORK_TYPS.get(extendInfo.getOccupation()));

                //公司名称
                userApplyInfo.put("companyName", extendInfo.getCompanyName());

                //公司地址
                userApplyInfo.put("companyAddress", extendInfo.getCompanyAddress());

                //婚姻状况 --哈罗
                if (agentId.equals(helloId)) {
                    userApplyInfo.put("marriage", MARRY_STATUS.get(extendInfo.getMarriage()) == null ?
                            ApplyMarriageEnum.OTHERS.getDesc() : MARRY_STATUS.get(extendInfo.getMarriage()).getDesc());
                }
                //住宅详细地址 --转转
                if (zhuanZhuanId.contains(agentId)) {
                    userApplyInfo.put("residenceAddress", extendInfo.getHouseAddress());
                }
                sceneSupplymentReq.setPersonInfo(
                        PersonInfo.builder()
                                .userApplyInfo(userApplyInfo)
                                .build()
                );
                applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
            } catch (Exception e) {
                logger.warn("BRYC借款前推送额外授信信息失败：{}", JSON.toJSON(sceneSupplymentReq));
            }
        }
    }
}
