package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 职业类型
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbOccupation {
    /**
     * 一般职业
     */
    NORMAL("CLERICA_STAFF"),
    /**
     * 工厂
     */
    FACTORY("OPERATORS_OR_DRIVERS"),
    /**
     * 农牧业
     */
    FARMING("AGRICULTURAL_WORKERS"),
    /**
     * 渔业
     */
    FISHING("AGRICULTURAL_WORKERS"),
    /**
     * 木材、森林业
     */
    FORESTRY("AGRICULTURAL_WORKERS"),
    /**
     * 矿业、采石业
     */
    MINING("PROFESSIONALS"),
    /**
     * 交通运输业
     */
    TRANSPORTATION("OPERATORS_OR_DRIVERS"),
    /**
     * 旅游业
     */
    TOURISM("SALES_OR_SERVICE_WORKERS"),
    /**
     * 餐饮业
     */
    CATERING("SALES_OR_SERVICE_WORKERS"),
    /**
     * 制造业
     */
    MANUFACTURING("OPERATORS_OR_DRIVERS"),
    /**
     * 医院、诊所
     */
    MEDICAL("PROFESSIONALS"),
    /**
     * 娱乐业
     */
    ENTERTAINMENT("SALES_OR_SERVICE_WORKERS"),
    /**
     * 金融业
     */
    EDUCATION("CLERICA_STAFF"),
    /**
     * 金融业
     */
    FINANCE("CLERICA_STAFF"),
    /**
     * 邮政
     */
    POST("CLERICA_STAFF"),
    /**
     * 零售业
     */
    RETAIL("SALES_OR_SERVICE_WORKERS"),
    /**
     * 服务业
     */
    SERVICE("SALES_OR_SERVICE_WORKERS"),
    /**
     * 家庭主妇
     */
    HOUSEWIFE("CLERICA_STAFF"),
    /**
     * 保姆、家庭护理
     */
    HOUSE_KEEPING("CLERICA_STAFF"),
    /**
     * 治安人员
     */
    SECURITY("CLERICA_STAFF"),
    /**
     * 体育
     */
    SPORT("PROFESSIONALS"),
    /**
     * 资讯
     */
    JOURNALISM("PROFESSIONALS"),
    /**
     * 个体商贩
     */
    INDIVIDUAL("SALES_OR_SERVICE_WORKERS"),
    /**
     * 国家机关、党群组织、企业负责人
     */
    CHARGE("EXECUTIVES"),
    /**
     * 专业技术人员
     */
    TECHNICIANS("PROFESSIONALS"),
    /**
     * 行政机构、企事业单位管理人员
     */
    GOVERNMENT("EXECUTIVES"),
    /**
     * 保安/防损
     */
    DEFENSE("PROFESSIONALS"),
    /**
     * 军人
     */
    SOLDIER("PROFESSIONALS"),
    /**
     * 其他
     */
    OTHER("OTHERS"),
    /**
     * 建筑工程业
     */
    CONSTRUCTION("SALES_OR_SERVICE_WORKERS"),
    /**
     * 公务员，文职人员
     */
    CLERK("CLERICA_STAFF"),
    /**
     * 学生
     */
    STUDENT("OTHERS"),
    /**
     * 自由职业者
     */
    FREELANCER("OTHERS"),

    ;
    private String desc;

}
