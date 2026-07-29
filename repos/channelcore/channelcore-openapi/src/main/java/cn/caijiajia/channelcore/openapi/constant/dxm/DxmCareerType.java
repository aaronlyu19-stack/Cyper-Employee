package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author wuxiaoxing
 * @date 2023/7/27 14:45
 */
@Getter
@AllArgsConstructor
public enum DxmCareerType {
    /**
     * 党政机关/事业单位
     */
    CAREER_01("01", "EXECUTIVES"),
    /**
     * 公司职员
     */
    CAREER_02("02", "PROFESSIONALS"),
    /**
     * 工人/服务人员
     */
    CAREER_03("03", "SALES_OR_SERVICE_WORKERS"),
    /**
     * 生意人/个体户
     */
    CAREER_04("04", "SALES_OR_SERVICE_WORKERS"),
    /**
     * 学生
     */
    CAREER_05("05", "OTHERS"),
    /**
     * 其它
     */
    CAREER_06("06", "OTHERS"),
    /**
     * 自由职业
     */
    CAREER_07("07", "OTHERS"),
    /**
     * 律师/会计师
     */
    CAREER_08("08", "CLERICA_STAFF"),
    /**
     * 金融行业从业人员
     */
    CAREER_09("09", "SALES_OR_SERVICE_WORKERS"),
    /**
     * 农/林/牧/渔从业人员
     */
    CAREER_10("10", "AGRICULTURAL_WORKERS"),
    /**
     * 新发地商户
     */
    CAREER_11("11", "SALES_OR_SERVICE_WORKERS"),
    /**
     * 种植/养殖/其他农业生产
     */
    CAREER_12("12", "AGRICULTURAL_WORKERS"),
    /**
     * 小微企业
     */
    CAREER_13("13", "CLERICA_STAF"),
    /**
     * 商业/服务业人员
     */
    CAREER_14("14", "SALES_OR_SERVICE_WORKERS"),
    /**
     * 办事人员和有关人员
     */
    CAREER_15("15", "CLERICA_STAFF"),
    /**
     * 国家机关/党群组织/企业/事业单位负责人
     */
    CAREER_16("16", "EXECUTIVES"),
    /**
     * 专业技术人员
     */
    CAREER_17("17", "PROFESSIONALS"),
    /**
     * 农、林、牧、渔、水利业生产人员
     */
    CAREER_18("18", "AGRICULTURAL_WORKERS"),
    /**
     * 生产、运输设备操作人员及有关人员
     */
    CAREER_19("19", "OPERATORS_OR_DRIVERS"),
    /**
     * 军人
     */
    CAREER_20("20", "MILITARY"),
    /**
     * 不便分类的其他从业人员
     */
    CAREER_21("21", "OTHERS"),

    ;
    private final String code;
    private final String workTyp;

    public static DxmCareerType valueFrom(String code) {
        return Arrays.stream(DxmCareerType.values())
                .filter(careerType -> careerType.getCode().equals(code))
                .findFirst()
                .orElse(CAREER_21);
    }
}
