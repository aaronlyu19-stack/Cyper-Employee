package cn.caijiajia.channelcore.openapi.handle.htjr;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit.CreditApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.service.htjr.HtjrBeforeLendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.MobileUtil;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

/**
 * Htjr授信信息补充
 *
 * @author xiayu
 * @date 2024/7/14 13:49
 */
@RestFulHandler(name = "htjrSupplyData", describe = "【接口】 授信信息补充")
@Slf4j
public class HtjrSupplyDataHandler extends AbsRestFulHandlerService<CreditApplyRequest, DefaultResponseBody> {

    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Autowired
    private HtjrBeforeLendSubmitServiceImpl htjrBeforeLendSubmitService;
   @Autowired
   private CreditApply htjrCreditSubmitService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private ContactCheckUtil contactCheckUtil;
    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;
    @Autowired
    private CreditcoreDelegator creditcoreDelegator;
    @Autowired
    private LendTrackingService lendTrackingService;

    /**
     * 根据业务需求，对传入的请求参数进行验证。
     * 此方法旨在对接收到的creditApplyRequest请求进行验证，确保请求参数的合法性和完整性。
     * 如果参数不合法，应抛出BizException异常，以提示调用方进行相应的处理。
     *
     * @param creditApplyRequest 需要验证的请求参数对象，包含具体的查询条件。
     * @throws BizException 如果参数验证失败，抛出此业务异常。
     */
    @Override
    public void verifyParameter(CreditApplyRequest creditApplyRequest) throws BizException {
        String userId = creditApplyRequest.getUserId();
        // 查询是否首借款
        List<LendOrder> lendOrders = lendBasicService.queryListByCuidAndChannel(userId, SystemConstant.HTJR_ROUTENAME, null);
        if (CollectionUtils.isNotEmpty(lendOrders))
            return;

        UserBaseInfoReq userBaseInfoBO = creditApplyRequest.getUserBaseInfoBO();
        PreconditionUtil.checkArgument(userBaseInfoBO != null, () -> new ParamCheckException("个人信息非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(userBaseInfoBO.getWorkType()), () -> new ParamCheckException("职业非空"));
        PreconditionUtil.checkArgument(userBaseInfoBO.getMarriageEnum() != null, () -> new ParamCheckException("婚姻非空"));
        PreconditionUtil.checkArgument(userBaseInfoBO.getEducationEnum() != null, () -> new ParamCheckException("教育非空"));

        LBSInfoReq lbsInfoBO = creditApplyRequest.getLbsInfoBO();
        PreconditionUtil.checkArgument(lbsInfoBO != null, () -> new ParamCheckException("地址信息非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(lbsInfoBO.getDetailAddress()), () -> new ParamCheckException("详细地址非空"));


        ContactInfoReq contactInfoBO = creditApplyRequest.getContactInfoBO();
        PreconditionUtil.checkArgument(contactInfoBO != null, () -> new ParamCheckException("通讯录信息非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCloseMobile()), () -> new ParamCheckException("亲密联系人电话非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCloseName()), () -> new ParamCheckException("亲密联系人姓名非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCommonMobile()), () -> new ParamCheckException("一般联系人电话非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getCommonName()), () -> new ParamCheckException("一般联系人姓名非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getContactRelFst()), () -> new ParamCheckException( "第一联系人关系非空"));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(contactInfoBO.getContactRelSec()), () -> new ParamCheckException("第二联系人关系非空"));

    }
    /**
     * 授信信息推送
     *
     * @param creditApplyRequest
     * @return DefaultResponseBody 返回结果
     * @throws ServiceException 如果处理过程中出现服务异常。
     */
    @Override
    public DefaultResponseBody handle(CreditApplyRequest creditApplyRequest) throws ServiceException {

        String loanLifeToken = lendTrackingService.queryLastLoanLifeToken(creditApplyRequest.getUid(), SystemConstant.HTJR_ROUTENAME);

        //贷中补件并埋点
        lendTrackingService.tracking(creditApplyRequest,this::sceneSupplyment,
                LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,
                creditApplyRequest.getUid(),SystemConstant.HTJR_ROUTENAME,loanLifeToken);

        //更新身份证图片
        lendTrackingService.tracking(creditApplyRequest,this::uploadImg,
                LendBizActionCode.TRADE_APILEND_LEND_IMAGE,
                creditApplyRequest.getUid(),SystemConstant.HTJR_ROUTENAME,loanLifeToken);

        return DefaultResponseBody.success();
    }

    private void uploadImg(CreditApplyRequest creditApplyRequest){
        // 判断更新身份认证信息
        if (BooleanUtils.isTrue(htjrBeforeLendSubmitService.needUpdateIdCardEndDate(creditApplyRequest.getUid()))) {
            // 更新身份证图片
            newImgDataBeforeCreditSubmit(creditApplyRequest);
            // 更新实名信息
            updateUserApplyInfo(creditApplyRequest.getUid(), creditApplyRequest.getIdentificationInfoBO(), creditApplyRequest);
        }
    }

    //贷中补件
    private void sceneSupplyment(CreditApplyRequest creditApplyRequest){
        // 参数校验
        verifyParameter(creditApplyRequest);
        //推送到ac
        SceneSupplymentReq sceneSupplymentReq = this.getWithdrawContactInfo(SystemConstant.HTJR_ROUTENAME, creditApplyRequest.getUid(), creditApplyRequest);
        applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
    }

    /**
     * 更新实名信息
     *
     * @param uid
     * @param identificationInfoBO
     * @param creditApplyRequest
     */
    private void updateUserApplyInfo(String uid, IdentificationInfoReq identificationInfoBO, CreditApplyRequest creditApplyRequest) {
        UserBaseInfoReq userBaseInfoBO = creditApplyRequest.getUserBaseInfoBO();
        List<String> validDate = (StringUtils.isNotBlank(identificationInfoBO.getValidDate()) && identificationInfoBO.getValidDate().contains("-"))
                ? Arrays.asList(identificationInfoBO.getValidDate().split("-")) : Lists.newArrayList();
        UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                .uid(uid)
                .identificationNo(identificationInfoBO.getIdentificationNo())
                .name(identificationInfoBO.getName())
                .nation(identificationInfoBO.getNation())
                .sex(userBaseInfoBO.getSex())
                .identAddress(identificationInfoBO.getIdentificationAddress())
                .build();
        if (validDate.size() >= 2) {
            userApplyInfoSaveReq.setCardValidDateBegin(validDate.get(0));
            userApplyInfoSaveReq.setCardValidDateEnd(validDate.get(1));
            userApplyInfoSaveReq.setCardValidDate(validDate.get(0) + "-" + validDate.get(1));
        }
        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq,SystemConstant.HTJR_ROUTENAME);
    }
    /**
     * 推送新图片信息
     * @param creditApplyRequest creditApplyRequest
     */
    private void newImgDataBeforeCreditSubmit(CreditApplyRequest creditApplyRequest) {
       htjrCreditSubmitService.fillCreditApplyRequest(SystemConstant.HTJR_ROUTENAME, creditApplyRequest);
    }

    /**
     * 请求转换
     *
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     *
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }



    /**
     * 贷中补件信息处理
     * @param channel 渠道
     * @param uid uid
     * @param creditApplyRequest creditApplyRequest
     * @return sceneSupplymentReq
     */
    public SceneSupplymentReq getWithdrawContactInfo(String channel, String uid, CreditApplyRequest creditApplyRequest) {
        SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
        sceneSupplymentReq.setUid(uid);
        sceneSupplymentReq.setChannel(channel);
        sceneSupplymentReq.setSupplymentScene("LOAN");
        sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
        //补件信息
        Map<String, Object> userApplyInfo = new HashMap<>();
        UserBaseInfoReq userBaseInfoBO = creditApplyRequest.getUserBaseInfoBO();
        LBSInfoReq lbsInfoBO = creditApplyRequest.getLbsInfoBO();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        if (Objects.nonNull(lbsInfoBO) && !StringUtils.isAllBlank(lbsInfoBO.getDetailAddress(), lbsInfoBO.getProvince(), lbsInfoBO.getCity(), lbsInfoBO.getCountryTown())) {

            creditcoreDelegator.dataCollect(uid,channel,lbsInfoBO.getDetailAddress(),lbsInfoBO.getProvince(),lbsInfoBO.getCity(),
                    lbsInfoBO.getCountryTown(), userApplyInfo,channelConfig.getCreditConfig().getCreditCoreTokenId());

            //省、市、区
            userApplyInfo.put("province", lbsInfoBO.getProvince());

            userApplyInfo.put("city", lbsInfoBO.getCity());

            userApplyInfo.put("countryTown", lbsInfoBO.getCountryTown());

            //申请人地址
            userApplyInfo.put("address", lbsInfoBO.getDetailAddress());

        }


        //基本信息构建

        //婚姻状况
        userApplyInfo.put("marriage",userBaseInfoBO.getMarriageEnum().getDesc());

        //职业
        userApplyInfo.put("workType", userBaseInfoBO.getWorkType());

		//月收入
		userApplyInfo.put("monthlyIncome",userBaseInfoBO.getMonthlyIncome());

        //学历
        userApplyInfo.put("academic", userBaseInfoBO.getEducationEnum().getDesc());

        //联系人
        List<SupplementContact> supplementContacts = new ArrayList<>();
        if (Objects.nonNull(creditApplyRequest.getContactInfoBO())) {
            ContactInfoReq contactInfoBO = creditApplyRequest.getContactInfoBO();
            if (!MobileUtil.checkMobile(contactInfoBO.getCloseMobile()) || !MobileUtil.checkMobile(contactInfoBO.getCommonMobile())) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_MOBILE_INVALID);
            }
            contactCheckUtil.contactNameCheck(contactInfoBO.getCloseName());
            contactCheckUtil.contactNameCheck(contactInfoBO.getCommonName());
            supplementContacts.add(
                    SupplementContact.builder()
                            .order(String.valueOf(1))
                            .name(contactInfoBO.getCloseName())
                            .mobile(contactInfoBO.getCloseMobile())
                            .contactRel(contactInfoBO.getContactRelFst())
                            .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                            .build());
            supplementContacts.add(
                    SupplementContact.builder()
                            .order(String.valueOf(2))
                            .name(contactInfoBO.getCommonName())
                            .mobile(contactInfoBO.getCommonMobile())
                            .contactRel(contactInfoBO.getContactRelSec())
                            .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                            .build());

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
}
