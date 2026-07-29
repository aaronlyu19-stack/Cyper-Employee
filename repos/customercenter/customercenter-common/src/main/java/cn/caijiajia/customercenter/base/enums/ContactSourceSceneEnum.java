package cn.caijiajia.customercenter.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 号码服务：来源场景枚举，定义了该号码的来源
 *
 * @author 黄士民
 * @date 2024/5/8 17:01
 */
@AllArgsConstructor
@Getter
public enum ContactSourceSceneEnum {

    /**
     * 来源场景枚举，定义了该号码的来源
     */
    SOURCE_SCENE_BOND_CARD("SOURCE_SCENE_BOND_CARD","绑卡"),
    SOURCE_SCENE_CHANGER_CARD("SOURCE_SCENE_CHANGER_CARD","换卡"),
    SOURCE_SCENE_MODIFY_REGISTER_MOBILE("SOURCE_SCENE_MODIFY_REGISTER_MOBILE","app修改注册手机号"),
    SOURCE_SCENE_HB_REGISTER("SOURCE_SCENE_HB_REGISTER","还呗注册"),
    SOURCE_SCENE_NON_REAL_REGISTER("SOURCE_SCENE_NON_REAL_REGISTER","假注册"),
    SOURCE_SCENE_API_REGISTER("SOURCE_SCENE_API_REGISTER","API注册"),
    SOURCE_SCENE_MANUALREVIEW_COLLECTION("SOURCE_SCENE_1","人审收录关联手机号"),
    SOURCE_SCENE_RECALL_COLLECTION("SOURCE_SCENE_2","贷后收录关联手机号"),
    SOURCE_SCENE_CUSTOMERSERVICE_COLLECTION("SOURCE_SCENE_3","客服收录关联手机号"),
    SOURCE_SCENE_FIRSTApplication_CONTACT("SOURCE_SCENE_4","首次进件填写联系人"),
    SOURCE_SCENE_ADDITION_CONTACT("SOURCE_SCENE_5","补充联系人"),
    SOURCE_SCENE_MANUALREVEIW_ADDITION_CONTACT("SOURCE_SCENE_6","人审补充联系人"),
    SOURCE_SCENE_RECALL_CONTACT("SOURCE_SCENE_7","贷后补充联系人"),
    SOURCE_SCENE_CALLLOG_COLLECTION("SOURCE_SCENE_8","获取通话记录"),
    SOURCE_SCENE_PHONEBOOK_COLLECTION("SOURCE_SCENE_9","获取通讯录"),
    SOURCE_SCENE_CREDIT_CREDITREPORT("SOURCE_SCENE_10","授信进件查征信报告"),
    SOURCE_SCENE_TRADE_CREDITREPORT("SOURCE_SCENE_11","交易查征信报告"),
    SOURCE_SCENE_ADDRESS_CREATE("SOURCE_SCENE_12","创建收货地址"),
    SOURCE_SCENE_ADDRESS_MODIFY("SOURCE_SCENE_13","修改收货地址"),
    SOURCE_SCENE_API_COMPARE("SOURCE_SCENE_14","API比对"),
    SOURCE_SCENE_DEVICE("SOURCE_SCENE_DEVICE","设备信息采集场景"),

    ;
    /**
     * 来源场景枚举
     */
    private static final Map<String, ContactSourceSceneEnum> SOURCE_SCENE_MAP = new HashMap<>();

    static {
        for (ContactSourceSceneEnum scene : ContactSourceSceneEnum.values()) {
            SOURCE_SCENE_MAP.put(scene.name(), scene);
            SOURCE_SCENE_MAP.putIfAbsent(scene.getAlias(), scene);
        }
    }

    /**
     * 别名
     */
    private final String alias;

    /**
     * 描述
     */
    private final String desc;


    /**
     * 转换来源场景，根据传入的String转换枚举
     *
     * @param sourceScene
     * @return
     */
    public static ContactSourceSceneEnum covertSourceScene(String sourceScene) {
        return SOURCE_SCENE_MAP.get(sourceScene);
    }

    /**
     * 校验来源场景是否存在，不存在这边需要抛异常
     *
     * @param sourceScene
     * @return
     */
    public static boolean checkIsExist(String sourceScene) {
        return StringUtils.isNotBlank(sourceScene) && SOURCE_SCENE_MAP.containsKey(sourceScene);
    }
}
