package cn.caijiajia.customercenter.migration.synservice;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.po.UserContactChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserContactInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserContactLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 客户信息比对服务
 *
 * @author 付晓飞
 * @date 2024/9/3 下午4:52
 */
@Component
@Slf4j
public class CustomerContactCompareService {

    /**
     * 客户联系人信息比对
     *
     * @param data         客户联系人数据
     * @param contactInfos 客户中心联系人信息
     */
    public void compareContactInfo(UserContactInfo data, List<CustomerContactInfo> contactInfos) {
        String uid = data.getUid();
        StringBuilder notEqualsFields = new StringBuilder();
        if (StringUtils.isNotBlank(data.getContactNameFst())) {
            compareFirstContactInfo(data, contactInfos, notEqualsFields);
        }
        if (StringUtils.isNotBlank(data.getContactNameSec())) {
            compareSecondContactInfo(data, contactInfos, notEqualsFields);
        }
        if (StringUtils.isNotBlank(data.getContactNameThd())) {
            compareThirdContactInfo(data, contactInfos, notEqualsFields);
        }
        if (StringUtils.isNotBlank(data.getContactNameFor())) {
            compareForthContactInfo(data, contactInfos, notEqualsFields);
        }
        if (StringUtils.isNotBlank(notEqualsFields)) {
            notEqualsFields.deleteCharAt(notEqualsFields.length() - 1);
            log.warn("客户联系人信息数据比对异常，uid:" + uid + "，异常数据:" + notEqualsFields);
            throw IDataSynHandle.CompareException.of("客户联系人信息数据比对异常，异常数据:" + notEqualsFields);
        }
    }

    /**
     * 客户渠道联系人信息比对
     *
     * @param data         渠道联系人数据
     * @param contactInfos 客户中心联系人信息
     */
    public void compareContactChannelInfo(UserContactChannelInfo data, List<CustomerContactInfo> contactInfos) {
        String uid = data.getUid();
        if (CollectionUtils.isEmpty(contactInfos)) {
            log.info("客户渠道联系人信息比对异常，uid:" + uid + "，迁移后的数据为空");
            throw IDataSynHandle.CompareException.of("客户渠道联系人信息比对异常，迁移后的数据为空");
        }
        StringBuilder notEqualsFields = new StringBuilder();
        if (StringUtils.isNotBlank(data.getContactNbrFst())) {
            boolean notExistContactFst = contactInfos.stream()
                    .noneMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrFst()));
            if (notExistContactFst) {
                notEqualsFields.append("第一联系人号码不存在,");
            }
        }
        if (StringUtils.isNotBlank(data.getContactNbrSec())) {
            boolean notExistContactSec = contactInfos.stream()
                    .noneMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrSec()));
            if (notExistContactSec) {
                notEqualsFields.append("第二联系人号码不存在,");
            }
        }
        if (StringUtils.isNotBlank(data.getContactNbrThd())) {
            boolean notExistContactSec = contactInfos.stream()
                    .noneMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrThd()));
            if (notExistContactSec) {
                notEqualsFields.append("第三联系人号码不存在,");
            }
        }
        if (StringUtils.isNotBlank(data.getContactNbrFor())) {
            boolean notExistContactSec = contactInfos.stream()
                    .noneMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrFor()));
            if (notExistContactSec) {
                notEqualsFields.append("第四联系人号码不存在,");
            }
        }
        if (StringUtils.isNotBlank(notEqualsFields)) {
            notEqualsFields.deleteCharAt(notEqualsFields.length() - 1);
            log.info("客户渠道联系人信息比对异常，uid:" + uid + ",异常数据:" + notEqualsFields);
            throw IDataSynHandle.CompareException.of("客户渠道联系人信息比对异常，异常数据:" + notEqualsFields);
        }
    }


    /**
     * 比对第一联系人信息
     *
     * @param userContactInfo 原有联系人渠道数据
     * @param contactInfos    迁移后的联系人渠道数据
     * @param notEqualsFields 错误信息
     */
    private void compareFirstContactInfo(UserContactInfo userContactInfo, List<CustomerContactInfo> contactInfos, StringBuilder notEqualsFields) {
        boolean equalsResult;
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactName(), userContactInfo.getContactNameFst())
        );
        if (!equalsResult) {
            notEqualsFields.append("第一联系人姓名有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                judgeContactRelation(contactInfo.getContactRelation(), userContactInfo.getContactRelFst())
        );
        if (!equalsResult) {
            notEqualsFields.append("第一联系人关系有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactSourceType(), userContactInfo.getInfoTypeFst())
        );
        if (!equalsResult) {
            notEqualsFields.append("第一联系人来源有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactMobile(), userContactInfo.getContactNbrFst())
        );
        if (!equalsResult) {
            notEqualsFields.append("第一联系人号码有误,");
        }
    }

    /**
     * 比对第二联系人信息
     *
     * @param userContactInfo 原有联系人渠道数据
     * @param contactInfos    迁移后的联系人渠道数据
     * @param notEqualsFields 错误信息
     */
    private void compareSecondContactInfo(UserContactInfo userContactInfo, List<CustomerContactInfo> contactInfos, StringBuilder notEqualsFields) {
        boolean equalsResult;
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactName(), userContactInfo.getContactNameSec())
        );
        if (!equalsResult) {
            notEqualsFields.append("第二联系人姓名有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                judgeContactRelation(contactInfo.getContactRelation(), userContactInfo.getContactRelSec())
        );
        if (!equalsResult) {
            notEqualsFields.append("第二联系人关系有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactSourceType(), userContactInfo.getInfoTypeSec())
        );
        if (!equalsResult) {
            notEqualsFields.append("第二联系人来源有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactMobile(), userContactInfo.getContactNbrSec())
        );
        if (!equalsResult) {
            notEqualsFields.append("第二联系人号码有误,");
        }
    }

    /**
     * 比对第三联系人信息
     *
     * @param data            原有联系人渠道数据
     * @param contactInfos    迁移后的联系人渠道数据
     * @param notEqualsFields 错误信息
     */
    private void compareThirdContactInfo(UserContactInfo data, List<CustomerContactInfo> contactInfos, StringBuilder notEqualsFields) {
        boolean equalsResult;
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactName(), data.getContactNameThd())
        );
        if (!equalsResult) {
            notEqualsFields.append("第三联系人姓名有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                judgeContactRelation(contactInfo.getContactRelation(), data.getContactRelThd())
        );
        if (!equalsResult) {
            notEqualsFields.append("第三联系人关系有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactSourceType(), data.getInfoTypeThd())
        );
        if (!equalsResult) {
            notEqualsFields.append("第三联系人来源有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrThd())
        );
        if (!equalsResult) {
            notEqualsFields.append("第三联系人号码有误,");
        }
    }

    /**
     * 比对第四联系人信息
     *
     * @param data            原有联系人渠道数据
     * @param contactInfos    迁移后的联系人渠道数据
     * @param notEqualsFields 错误信息
     */
    private void compareForthContactInfo(UserContactInfo data, List<CustomerContactInfo> contactInfos, StringBuilder notEqualsFields) {
        boolean equalsResult;
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactName(), data.getContactNameFor())
        );
        if (!equalsResult) {
            notEqualsFields.append("第四联系人姓名有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                judgeContactRelation(contactInfo.getContactRelation(), data.getContactRelFor())
        );
        if (!equalsResult) {
            notEqualsFields.append("第四联系人关系有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactSourceType(), data.getInfoTypeFor())
        );
        if (!equalsResult) {
            notEqualsFields.append("第四联系人来源有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrFor())
        );
        if (!equalsResult) {
            notEqualsFields.append("第四联系人号码有误,");
        }
    }


    /**
     * 比对第一联系人信息
     *
     * @param data            原有联系人渠道数据
     * @param contactInfos    迁移后的联系人渠道数据
     * @param notEqualsFields 错误信息
     */
    private void compareChannelFirstContact(UserContactChannelInfo data, List<CustomerContactInfo> contactInfos, StringBuilder notEqualsFields) {
        boolean equalsResult;
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactName(), data.getContactNameFst())
        );
        if (!equalsResult) {
            notEqualsFields.append("第一联系人姓名有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                judgeContactRelation(contactInfo.getContactRelation(), data.getContactRelFst())
        );
        if (!equalsResult) {
            notEqualsFields.append("第一联系人关系有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactSourceType(), data.getInfoTypeFst())
        );
        if (!equalsResult) {
            notEqualsFields.append("第一联系人来源有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrFst())
        );
        if (!equalsResult) {
            notEqualsFields.append("第一联系人号码有误,");
        }
    }

    /**
     * 比对第二联系人信息
     *
     * @param data            原有联系人渠道数据
     * @param contactInfos    迁移后的联系人渠道数据
     * @param notEqualsFields 错误信息
     */
    private void compareChannelSecondContact(UserContactChannelInfo data, List<CustomerContactInfo> contactInfos, StringBuilder notEqualsFields) {
        boolean equalsResult;
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactName(), data.getContactNameSec())
        );
        if (!equalsResult) {
            notEqualsFields.append("第二联系人姓名有误,");
        }
        equalsResult = contactInfos.stream()
                .anyMatch(contactInfo -> judgeContactRelation(contactInfo.getContactRelation(), data.getContactRelSec()));
        if (!equalsResult) {
            notEqualsFields.append("第二联系人关系有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactSourceType(), data.getInfoTypeSec())
        );
        if (!equalsResult) {
            notEqualsFields.append("第二联系人来源有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrSec())
        );
        if (!equalsResult) {
            notEqualsFields.append("第二联系人号码有误,");
        }
    }

    /**
     * 比对第三联系人信息
     *
     * @param data            原有联系人渠道数据
     * @param contactInfos    迁移后的联系人渠道数据
     * @param notEqualsFields 错误信息
     */
    private void compareChannelThirdContact(UserContactChannelInfo data, List<CustomerContactInfo> contactInfos, StringBuilder notEqualsFields) {
        boolean equalsResult;
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactName(), data.getContactNameThd())
        );
        if (!equalsResult) {
            notEqualsFields.append("第三联系人姓名有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                judgeContactRelation(contactInfo.getContactRelation(), data.getContactRelThd())
        );
        if (!equalsResult) {
            notEqualsFields.append("第三联系人关系有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactSourceType(), data.getInfoTypeThd())
        );
        if (!equalsResult) {
            notEqualsFields.append("第三联系人来源有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrThd())
        );
        if (!equalsResult) {
            notEqualsFields.append("第三联系人号码有误,");
        }
    }

    /**
     * 比对第四联系人信息
     *
     * @param data            原有联系人渠道数据
     * @param contactInfos    迁移后的联系人渠道数据
     * @param notEqualsFields 错误信息
     */
    private void compareChannelForthContact(UserContactChannelInfo data, List<CustomerContactInfo> contactInfos, StringBuilder notEqualsFields) {
        boolean equalsResult;
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactName(), data.getContactNameFor())
        );
        if (!equalsResult) {
            notEqualsFields.append("第四联系人姓名有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                judgeContactRelation(contactInfo.getContactRelation(), data.getContactRelFor())
        );
        if (!equalsResult) {
            notEqualsFields.append("第四联系人关系有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactSourceType(), data.getInfoTypeFor())
        );
        if (!equalsResult) {
            notEqualsFields.append("第四联系人来源有误,");
        }
        equalsResult = contactInfos.stream().anyMatch(contactInfo ->
                StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrFor())
        );
        if (!equalsResult) {
            notEqualsFields.append("第四联系人号码有误,");
        }
    }

    /**
     * 联系人日志表数据比对
     *
     * @param data         原有数据
     * @param contactInfos 迁移后的联系人信息
     */
    public void compareContactLogInfo(UserContactLog data, List<CustomerContactInfo> contactInfos) {
        String uid = data.getUid();
        if (CollectionUtils.isEmpty(contactInfos)) {
            log.info("客户联系人日志信息比对异常，uid:" + uid + "，迁移后的数据为空");
            throw IDataSynHandle.CompareException.of("客户联系人日志信息比对异常，迁移后的数据为空");
        }
    }


    /**
     * 判断联系人关系是否一致
     *
     * @param ccContactRelation       customercenter联系人关系
     * @param personasContactRelation personas联系人关系
     * @return true：一致  false：不一致
     */
    private boolean judgeContactRelation(String ccContactRelation, String personasContactRelation) {
        ContactRelationEnum contactRelationEnum = ContactRelationEnum.valueOf(ccContactRelation);
        ContactRelationEnum personasContactRelationEnum = ContactRelationEnum.covertUserRelation(personasContactRelation);
        if (Objects.isNull(personasContactRelationEnum)) {
            return false;
        }
        return contactRelationEnum == personasContactRelationEnum;
    }
}
