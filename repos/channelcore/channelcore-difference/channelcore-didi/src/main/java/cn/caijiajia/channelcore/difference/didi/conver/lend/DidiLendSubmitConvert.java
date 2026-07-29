package cn.caijiajia.channelcore.difference.didi.conver.lend;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendSubmitRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendSubmitResponse;
import cn.caijiajia.channelcore.difference.didi.enums.DidiEducationEnum;
import cn.caijiajia.channelcore.difference.didi.enums.DidiJobTypeEnum;
import cn.caijiajia.channelcore.difference.didi.enums.DidiLoanUsageEnum;
import cn.caijiajia.channelcore.difference.didi.enums.DidiMaritalStatusEnum;
import cn.caijiajia.channelcore.difference.didi.service.DidiLendInfoService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.AddressUtil;
import cn.caijiajia.channelcore.utils.MobileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant.RouteName_Code;

@HttpHandlerConvertor(routeName = RouteName_Code, routeKey = "lendSubmit")
public class DidiLendSubmitConvert extends DidiGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ContactCheckUtil contactCheckUtil;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Autowired
    private DidiLendInfoService didiLendInfoService;
    @Autowired
    private RepayPlanServiceImpl repayPlanService;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Autowired
    private CreditcoreDelegator creditcoreDelegator;
    @Autowired
    private LendTrackingService lendTrackingService;

    private static final String CONTEXT_LOANNO = "LendSubmitConvert-loanNo";

    /**
     * 请求转换
     * @param obj 请求信息
     * @return 请求request对象
     */
    @Override
    public Request convertorToRequest(Object obj) {
        DidiLendSubmitRequest didiLendSubmitRequest = JSON
                .parseObject(obj.toString(), DidiLendSubmitRequest.class);
        ValidateUtil.validate(validator, didiLendSubmitRequest);
        //去转义
        didiLendSubmitRequest.setWithdrawContactInfo(StringEscapeUtils.unescapeJavaScript(didiLendSubmitRequest.getWithdrawContactInfo()));
        //
        DidiLendSubmitResponse didiLendSubmitResponse = DidiLendSubmitResponse.builder()
                .loanOrderId(didiLendSubmitRequest.getLoanOrderId())
                .build();
        HttpReqContextLocal.getArgs().put("didiLendSubmitResponse", didiLendSubmitResponse);

        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(didiLendSubmitRequest.getApplicationId(), channel);
        if (ua == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));
        /////渠道方要求幂等
        LendOrder lendOrder = lendBasicService
                .queryBySerialAndChannel(didiLendSubmitRequest.getLoanOrderId(), channel);
        if (lendOrder != null) {
            int loanStatus = didiLendInfoService.getLendStatus(lendOrder.getLoanStatus());
            didiLendSubmitResponse.setStatus(loanStatus);
            if (loanStatus == 2) {
                didiLendSubmitResponse.setCode("22001");
                didiLendSubmitResponse.setMessage(lendOrder.getMessage());
            }
            throw new ServiceException(ChannelBusinessErrorEnum.REPEAT_ORDER);
        }

        //贷中补件
        lendTrackingService.tracking(Pair.of(didiLendSubmitRequest,ua),this::sceneSupplyment,
                LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,
                ua.getUid(),ua.getChannel(),null);

        JSONObject extInfoObj = new JSONObject();
        extInfoObj.put("mobile", didiLendSubmitRequest.getMobile());
        extInfoObj.put("channel", channel);
        HttpReqContextLocal.get().getArguments().put(CONTEXT_LOANNO, didiLendSubmitRequest.getLoanOrderId());
        LendSubmitRequest request = new LendSubmitRequest();
        request.setUserId(ua.getCuid());
        request.setThirdOrderNo(didiLendSubmitRequest.getLoanOrderId());
        request.setProductId(channelParam.getString("productId"));
        request.setAmount(didiLendSubmitRequest.getLoanAmount());
        request.setStage(didiLendSubmitRequest.getTotalInstallment());
        request.setTermUnit(2);
        request.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(RouteName_Code,
                        didiLendSubmitRequest.getLoanUsage(),
                        DidiLoanUsageEnum.getDidiLoanUsageEnumByCode(didiLendSubmitRequest.getLoanUsage()).getDesc()));
        request.setBankCard(didiLendSubmitRequest.getBankCardNo());
        request.setExtInfo(extInfoObj.toJSONString());
        request.setOriginRequest(JSON.toJSONString(didiLendSubmitRequest));

        return request;
    }

    /**
     * 贷中补件
     */
    private void sceneSupplyment(Pair<DidiLendSubmitRequest,UserApply> params){
        DidiLendSubmitRequest didiLendSubmitRequest = params.getLeft();
        UserApply ua = params.getRight();
        SceneSupplymentReq sceneSupplymentReq = this.getWithdrawContactInfo(ua.getChannel(), ua.getUid(), didiLendSubmitRequest);
        try {
            applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
        } catch (Exception e) {
            logger.warn("Didi借款前推送额外授信信息失败：{}", JSON.toJSON(didiLendSubmitRequest));
        }
    }

    @Override
    public Response convertToDto(Object obj) {
        String loanNo = (String) HttpReqContextLocal.getArgs().get(CONTEXT_LOANNO);
        return DidiLendSubmitResponse.builder()
                .loanOrderId(loanNo)
                //status 1: 放款成功     2: 放款失败      3: 处理中
                .status(3)
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        DidiLendSubmitResponse didiLendSubmitResponse = (DidiLendSubmitResponse) HttpReqContextLocal.getArgs().get("didiLendSubmitResponse");
        if (didiLendSubmitResponse != null) {
            if (throwable instanceof ServiceException) {
                ServiceException se = (ServiceException) throwable;
                if (ChannelBusinessErrorEnum.REPEAT_ORDER.getCode().equals(se.getErrorCode())) {
                    // 借款成功返回时加 还款计划
                    if (didiLendSubmitResponse.getStatus() == 1) {
                        return this.getResponseWithRepayPlan(didiLendSubmitResponse.getLoanOrderId());
                    }
                    return didiLendSubmitResponse;
                }
            }

            didiLendSubmitResponse.setStatus(2);
            didiLendSubmitResponse.setCode("22001");
            didiLendSubmitResponse.setMessage(throwable.getMessage());
            return didiLendSubmitResponse;
        }
        return DidiOutDTO.failure(null, throwable.getMessage());


    }


    /**
     * 贷中补件信息处理
     * 按照 cn.caijiajia.personas.common.req.UserApplyInfoSaveReq 来处理 map ，底层是通过这个map转这个对象的
     */
    private SceneSupplymentReq getWithdrawContactInfo(String channel, String uid, DidiLendSubmitRequest didiLendSubmitRequest) {
        SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
        sceneSupplymentReq.setUid(uid);
        sceneSupplymentReq.setChannel(channel);
        sceneSupplymentReq.setSupplymentScene("LOAN");
        sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
        //补件信息
        DidiLendSubmitRequest.WithdrawContactInfo withdrawContactInfo = JSONObject.parseObject(didiLendSubmitRequest.getWithdrawContactInfo(), DidiLendSubmitRequest.WithdrawContactInfo.class);

        JSONObject channelParam = configsUtil.getChannelParam(channel);

        //申请人城市，包含省、市、区
        String city = withdrawContactInfo.getCity();
        Map<String, String> addressInfo = AddressUtil.getAddressInfo(city);

        Map<String, Object> userApplyInfo = new HashMap<>();
        creditcoreDelegator.dataCollect(uid,channel,withdrawContactInfo.getAddress(),addressInfo.get("province"),addressInfo.get("city"),
                addressInfo.get("district"), userApplyInfo,channelParam.getString("creditCoreTokenId"));

        //省、市、区
        userApplyInfo.put("province", addressInfo.get("province"));

        userApplyInfo.put("city", addressInfo.get("city"));

        userApplyInfo.put("countryTown", addressInfo.get("district"));

        //申请人地址
        userApplyInfo.put("address", withdrawContactInfo.getCity() + withdrawContactInfo.getAddress());

        //婚姻状况
        userApplyInfo.put("marriage", DidiMaritalStatusEnum.transMarriageEnum(withdrawContactInfo.getMaritalStatus()).getDesc());

        //职业
        userApplyInfo.put("workType", DidiJobTypeEnum.getDidiJobDesc(withdrawContactInfo.getJobType()));

        //学历
        userApplyInfo.put("academic", DidiEducationEnum.transEducationEnum(withdrawContactInfo.getEducation()).getDesc());

        //公司名称
        userApplyInfo.put("companyName", withdrawContactInfo.getCompanyName());

        //联系人
        List<SupplementContact> supplementContacts = new ArrayList<>();
        List<DidiLendSubmitRequest.ContactInfo> contactInfoList = withdrawContactInfo.getContactInfoList();
        if (CollectionUtils.isNotEmpty(contactInfoList)) {
            List<String> contactMobileList = contactInfoList.stream().map(DidiLendSubmitRequest.ContactInfo::getMobile).collect(Collectors.toList());
            contactCheckUtil.checkMoblieRepeat(contactMobileList);
            int order = 1;
            for (DidiLendSubmitRequest.ContactInfo contactInfo : contactInfoList) {
                if (!MobileUtil.checkMobile(contactInfo.getMobile())) {
                    throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_MOBILE_INVALID);
                }
                contactCheckUtil.contactNameCheck(contactInfo.getName());
                supplementContacts.add(
                        SupplementContact.builder()
                                .order(String.valueOf(order))
                                .name(contactInfo.getName())
                                .mobile(contactInfo.getMobile())
                                .contactRel(this.getContactRel(contactInfo.getRelation()))
                                .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                                .build()
                );
                order++;
            }
        }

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
                        .build()
        );

        return sceneSupplymentReq;
    }


    // 带还款计划的返回报文
    private DidiLendSubmitResponse getResponseWithRepayPlan(String loanNo) {
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(loanNo, RouteName_Code);
        DidiLendSubmitResponse.DidiLendSubmitResponseBuilder builder = DidiLendSubmitResponse.builder();
        if (LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus())) {
            //查询还款计划
            OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
            Map repayInfos = didiLendInfoService.getRepayPlanInfos(loanNo, orderInfoResp);
            builder.repayPlanList(JSONArray.parseArray(JSONObject.toJSONString(repayInfos.get("submitRepayPlanList")), DidiLendSubmitRequest.RepayPlan.class));
        }

        builder.loanOrderId(loanNo)
                //status 1: 放款成功     2: 放款失败      3: 处理中
                .status(didiLendInfoService.getLendStatus(lendOrder.getLoanStatus()));
        return builder.build();
    }


    /**
     * 联系人关系，1：父母、2：配偶、3：子女、4：兄弟姐妹
     **/
    private String getContactRel(String relation) {
        switch (relation) {
            case "1":
                return "父母";
            case "2":
                return "夫妻";
            case "3":
                return "家人";
            case "4":
                return "家人";
            default:
                return "其他";
        }
    }

}
