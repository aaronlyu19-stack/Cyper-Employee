package cn.caijiajia.channelcoreapi.integration.applycenter.impl;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.constant.SceneEnum;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.constant.supplement.CertificateType;
import cn.caijiajia.applycenter.common.req.api.ApplyReq;
import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.applycenter.common.resp.ApplySubmitRecordResp;
import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.applycenter.common.resp.audit.AuditStatusResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.CreditApplyMapping;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.applycenter.AuditStatusBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.credit.ContactInfo;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.imagedata.ImageDataBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSupplymentBo;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.applycenter.IApplyCenterDelegator;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.hutool.core.bean.BeanUtil;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * <pre>
 * 调用ApplyCenter应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class HbApplyCenterDelegator extends BaseHbDelegator implements IApplyCenterDelegator {

    @Autowired
    private ApplycenterFeignClient applycenterFeignClient;

    @Override
    public CreditApplySubmitBO channelApply(CreditApplyBO creditApplyBO) {
        return super.apply(() -> {
            final ApplyReq applyReq = CreditApplyMapping.INSTANCE.toCreditApplyReq(creditApplyBO);
            final ApplyResp applyResp = applycenterFeignClient.channelApply(applyReq);
            return CreditApplyMapping.INSTANCE.convertCreditApplySubmitBO(applyResp);
        });
    }

    @Override
    public void supplementInfoV1(LendSubmitBO lendSubmitBO) {
        if(Objects.isNull(lendSubmitBO)) return;
        CustomerReq customerReq = buildSupplyIdentificationInfo(lendSubmitBO.getIdentificationInfo(), lendSubmitBO.getUid(), lendSubmitBO.getChannel());
        if (customerReq == null) {
            log.warn("无身份证信息，不进行补充");
            return;
        }
        super.apply(() -> applycenterFeignClient.supplementInfoV1(customerReq));
    }

    @Override
    public void sceneSupplyment(LendSubmitBO lendSubmitBO) {
        if (Objects.isNull(lendSubmitBO)) {
            return;
        }

        ContactInfo contactInfo = lendSubmitBO.getContactInfo();

        if (Objects.isNull(lendSubmitBO.getUserBaseInfo())
                && Objects.isNull(lendSubmitBO.getLbsInfo())
                && Objects.isNull(contactInfo)) {
            return;
        }
        LendSupplymentBo lendSupplymentBo = LendMapping.INSTANCE.covertToLendSupplymentBo(lendSubmitBO);
        List<SupplementContact> supplementContactList = buildSupplementContacts(contactInfo);
        super.apply(() -> {
            SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
            sceneSupplymentReq.setUid(lendSubmitBO.getUid());
            sceneSupplymentReq.setChannel(lendSubmitBO.getChannel());
            sceneSupplymentReq.setSupplymentScene("LOAN");
            sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
            sceneSupplymentReq.setPersonInfo(
                    PersonInfo.builder()
                            .userApplyInfo(BeanUtil.beanToMap(lendSupplymentBo))
                            .supplementContacts(supplementContactList)
                            .build());
            applycenterFeignClient.sceneSupplyment(sceneSupplymentReq);
        });
    }

    @Override
    public void sceneSupplyment(CreditSupplementInfoBo supplementInfoBo) {

    }

    @Override
    public CreditApplyAuditBO getApplySubmitRecord(String uid, String lawId) {
        return super.apply(() -> {
            final ApplySubmitRecordResp applySubmitRecord = applycenterFeignClient.getApplySubmitRecord(uid, lawId);
            return CreditApplyMapping.INSTANCE.convertCreditApplyAuditBO(applySubmitRecord);
        });
    }

    @Override
    public CreditApplyAuditBO syncAuditResult(CreditApplyAuditBO creditApplyAuditBO) {
        return null;
    }

    @Override
    public void supplementInformation(CreditApplyBO creditApplyBO, ImageDataBO imageDataBO, String supplier) {
        super.apply(() -> {
            ParameterThreadLocal.setRequestChannel(creditApplyBO.getChannel());
            ParameterThreadLocal.setUid(creditApplyBO.getUid());
            CustomerReq customerReq = CreditApplyMapping.INSTANCE.convertCustomerReq(creditApplyBO, imageDataBO, supplier);
            applycenterFeignClient.supplementInfoV1(customerReq);
        });
    }

    @Override
    public AuditStatusBO auditStatus(String uid) {
        return super.apply(() -> {
            final AuditStatusResp auditStatusResp = applycenterFeignClient.auditStatus(uid);
            return CreditApplyMapping.INSTANCE.convertAuditStatusBO(auditStatusResp);
        });
    }

    @Override
    protected String callError() {
        return CallError.CALL_APPLY_CENTER_ERROR.getMsg();
    }

    private List<SupplementContact>  buildSupplementContacts(ContactInfo contactInfo){
        List<SupplementContact> supplementContactList = Lists.newArrayList();
        if (Objects.nonNull(contactInfo)
                && !StringUtils.isAnyBlank(contactInfo.getCloseName(), contactInfo.getCloseMobile(),
                contactInfo.getCommonName(), contactInfo.getCommonMobile())
                && ObjectUtils.allNotNull(contactInfo.getContactRelFst(),contactInfo.getContactRelSec())){
            //亲密联系人
            SupplementContact closeContact = SupplementContact.builder()
                    .order(String.valueOf(1))
                    .name(contactInfo.getCloseName())
                    .mobile(contactInfo.getCloseMobile())
                    .contactRel(contactInfo.getContactRelFst().name())
                    .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                    .build();
            supplementContactList.add(closeContact);

            //一般联系人
            SupplementContact commonContact = SupplementContact.builder()
                    .order(String.valueOf(2))
                    .name(contactInfo.getCommonName())
                    .mobile(contactInfo.getCommonMobile())
                    .contactRel(contactInfo.getContactRelSec().name())
                    .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                    .build();

            supplementContactList.add(commonContact);
        }
        return supplementContactList;
    }

    private CustomerReq buildSupplyIdentificationInfo(IdentificationInfo identificationInfo, String uid, String channel) {
        if (Objects.nonNull(identificationInfo)
                && !StringUtils.isAllBlank(identificationInfo.getValidDate(), identificationInfo.getName())){
            CustomerReq customerReq = new CustomerReq();
            customerReq.setUid(uid);
            customerReq.setName(identificationInfo.getName());
            customerReq.setCertificateNo(identificationInfo.getIdentificationNo());
            customerReq.setBizSerial(UUID.randomUUID().toString());
            customerReq.setCertificateType(CertificateType.IDENTIFICATION.name());
            customerReq.setScene(SceneEnum.CHANNEL_SUPPLEMENT.name());
            customerReq.setChannel(channel);
            customerReq.setNation(identificationInfo.getNation());
            customerReq.setIssueGroup(identificationInfo.getIssueGroup());
            customerReq.setIdentAddress(identificationInfo.getIdentificationAddress());
            if(StringUtils.isNotEmpty(identificationInfo.getValidDate())){
                String[] validDateArr = StringUtils.split(identificationInfo.getValidDate(), "-");
                customerReq.setCertificateValidFrom(validDateArr[0]);
                customerReq.setCertificateValidTo(DateUtil.ID_CARD_LONG_TERM.equals(validDateArr[1]) ? DateUtil.LONG_TERM_FORMAT_VALUE : validDateArr[1]);
            }
            return customerReq;
        }
        return null;
    }

}
