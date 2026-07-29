package cn.caijiajia.customercenter.customer.service.datafix;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.enums.ContactSourceSceneEnum;
import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.customer.po.CustomerContactCollection;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactInfoRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerContactCollectionService;
import com.google.common.base.Enums;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.base.enums.ContactRelationEnum.USER_RELATION_OTHER;

/**
 * 号码服务修复服务
 *
 * @author 付晓飞
 * @date 2025/4/3 11:18
 */
@Service
public class ContactCollectionFixService {

    @Resource
    private CustomerContactCollectionRepo customerContactCollectionRepo;

    @Resource
    private CustomerContactInfoRepo customerContactInfoRepo;

    @Resource
    private ICustomerContactCollectionService customerContactCollectionService;

    /**
     * 修复号码服务
     *
     * @param uids  用户uid列表
     * @param phoneTypes    号码类型列表
     */
    public void fixContactCollection(List<String> uids, List<String> phoneTypes) {
        if (CollectionUtils.isEmpty(uids) || CollectionUtils.isEmpty(phoneTypes)) {
            return;
        }
        // 1. 查询最新的号码服务数据
        List<CustomerContactCollection> customerContactCollections = customerContactCollectionRepo.selectByPhoneTypeLatestAndUidInAndPhoneTypeIn("1", uids, phoneTypes);
        // 2. 根据uid进行分组
        Map<String, List<CustomerContactCollection>> uidCollections = customerContactCollections.stream().collect(Collectors.groupingBy(CustomerContactCollection::getUid));
        // 3. 根据uid查询不到数据的，进行新增
        boolean containContact1 = phoneTypes.contains(PhoneTypeEnum.PHONE_TYPE_CONTACTS_1.name());
        boolean containContact2 = phoneTypes.contains(PhoneTypeEnum.PHONE_TYPE_CONTACTS_2.name());
        for (String uid : uids) {
            // 3-1. 第一第二联系人查询不到的数据，进行补偿
            if ((uidCollections == null || !uidCollections.containsKey(uid)) && (containContact1 || containContact2)) {
                List<CustomerContactInfo> infos = customerContactInfoRepo.findAllValid(uid, null);
                saveContactCollection(ContactSourceSceneEnum.SOURCE_SCENE_ADDITION_CONTACT, infos);
            }
        }

        uidCollections.forEach((uid, contactCollections) -> {
            // 3-1. 第一、第二联系人查询不到的数据，进行补偿
            Set<String> phoneTypesHave = contactCollections.stream().map(CustomerContactCollection::getPhoneType).collect(Collectors.toSet());
            boolean flag = (containContact1 && !phoneTypesHave.contains(PhoneTypeEnum.PHONE_TYPE_CONTACTS_1.name()))
                    || (containContact2 && !phoneTypesHave.contains(PhoneTypeEnum.PHONE_TYPE_CONTACTS_2.name()));
            if (flag) {
                List<CustomerContactInfo> infos = customerContactInfoRepo.findAllValid(uid, null);
                saveContactCollection(ContactSourceSceneEnum.SOURCE_SCENE_ADDITION_CONTACT, infos);
            }
        });
    }

    /**
     * 该函数用于保存联系人信息集合。
     * 根据传入的场景枚举和联系人信息列表，
     * 构建一个联系人信息集合业务对象 {@link ContactCollectionSaveReq} ，
     * 并调用客户联系人集合服务 {@link ICustomerContactCollectionService} 添加联系人集合。
     *
     * @param sceneEnum    号码服务来源场景
     * @param contactInfos 联系人信息列表
     */
    private void saveContactCollection(ContactSourceSceneEnum sceneEnum,
                                       List<CustomerContactInfo> contactInfos) {
        if (CollectionUtils.isEmpty(contactInfos)) {
            return;
        }
        Map<String, List<CustomerContactInfo>> collectMap = contactInfos.stream()
                .collect(Collectors.groupingBy(contactInfo -> contactInfo.getUid() + "_" + contactInfo.getChannel()));
        collectMap.forEach((uid, contactInfoList) -> {
            ContactCollectionSaveReq contactCollectionBo = ContactCollectionSaveReq.builder()
                    .uid(contactInfoList.get(0).getUid())
                    .customerNo(contactInfoList.get(0).getCustomerNo())
                    .channel(contactInfoList.get(0).getChannel())
                    .sourceScene(sceneEnum)
                    .sourceSystem(contactInfoList.get(0).getChannel())
                    .phoneInfoList(
                            contactInfoList.stream()
                                    .map(x -> ContactCollectionSaveReq.PhoneInfo.builder()
                                            .phone(x.getContactMobile())
                                            .useName(x.getContactName())
                                            .extendInfo(x.getContactInfoRemark())
                                            .useRelation(Enums.getIfPresent(ContactRelationEnum.class, x.getContactRelation()).or(USER_RELATION_OTHER))
                                            .phoneType(PhoneTypeEnum.valueByContactOrder(x.getContactOrder()))
                                            .build()).collect(Collectors.toList()))
                    .build();
            customerContactCollectionService.addContactCollection(contactCollectionBo);
        });
    }

}
