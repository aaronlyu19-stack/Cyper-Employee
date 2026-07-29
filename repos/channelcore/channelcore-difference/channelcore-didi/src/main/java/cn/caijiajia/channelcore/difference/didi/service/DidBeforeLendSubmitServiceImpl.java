package cn.caijiajia.channelcore.difference.didi.service;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendSubmitRequest;
import cn.caijiajia.channelcore.difference.didi.enums.DidiEducationEnum;
import cn.caijiajia.channelcore.difference.didi.enums.DidiJobTypeEnum;
import cn.caijiajia.channelcore.difference.didi.enums.DidiMaritalStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.channelcore.utils.AddressUtil;
import cn.caijiajia.channelcore.utils.MobileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant.RouteName_Code;

@Service
@Slf4j
public class DidBeforeLendSubmitServiceImpl implements IBeforeLendSubmitService {

    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ContactCheckUtil contactCheckUtil;
    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Autowired
    private CreditcoreDelegator creditcoreDelegator;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Override
    public String getCreditChannel() {
        return RouteName_Code;
    }

    /**
     * 贷中补件
     * @param lendParams 参数
     * @return 补件结果
     */
    @Override
    public Boolean beforeLendSubmit(LendParams lendParams) {
        //补件并埋点
        lendTrackingService.tracking(lendParams,this::sceneSupplyment,
                LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,
                lendParams.getUid(), lendParams.getChannel(),lendParams.getLoanLifeToken());
        return true;
    }

    private void sceneSupplyment(LendParams lendParams){
        DidiLendSubmitRequest didiLendSubmitRequest = JSONObject.parseObject(lendParams.getOriginRequest(),DidiLendSubmitRequest.class);
        //异步流程处理 贷中补件
        SceneSupplymentReq sceneSupplymentReq = this.getWithdrawContactInfo(lendParams.getMobile(),lendParams.getChannel(), lendParams.getUid(), didiLendSubmitRequest);
        try {
            applyCenterFeignClient.sceneSupplyment(sceneSupplymentReq);
        } catch (Exception e) {
            log.warn("Didi借款前推送额外授信信息失败：{}", JSON.toJSON(didiLendSubmitRequest));
        }
    }


    /**
     * 贷中补件信息处理
     * 按照 cn.caijiajia.personas.common.req.UserApplyInfoSaveReq 来处理 map ，底层是通过这个map转这个对象的
     */
    private SceneSupplymentReq getWithdrawContactInfo(String registerMobile,String channel, String uid, DidiLendSubmitRequest didiLendSubmitRequest) {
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
                contactCheckUtil.checkMobileNotEqual(contactInfo.getMobile(),registerMobile);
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
