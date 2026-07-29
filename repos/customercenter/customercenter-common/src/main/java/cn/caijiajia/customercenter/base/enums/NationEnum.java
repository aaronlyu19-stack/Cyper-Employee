package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 民族枚举
 *
 * @author 付晓飞
 * @date 2025/8/5 16:59
 */
@Getter
public enum NationEnum {
    HAN_NATIONALITY("汉", "汉族", "汉"),
    ZHUANG_NATIONALITY("壮", "壮族", "壮"),
    HUI_NATIONALITY("回", "回族", "回"),
    CHAOXIAN_NATIONALITY("朝鲜", "朝鲜族", "朝鲜"),
    MANCHU_NATIONALITY("满", "满族", "满"),
    UYGHUR_NATIONALITY("维吾尔", "维吾尔族", "维吾尔"),
    MIAO_NATIONALITY("苗", "苗族", "苗"),
    YI_NATIONALITY("彝", "彝族", "彝"),
    TUNGA_NATIONALITY("土家", "土家族", "土家"),
    TIBETAN_NATIONALITY("藏", "藏族", "藏"),
    MONGOLIAN_NATIONALITY("蒙古", "蒙古族", "蒙古"),
    BUYEI_NATIONALITY("布依", "布依族", "布依"),
    DONG_NATIONALITY("侗", "侗族", "侗"),
    YAO_NATIONALITY("瑶", "瑶族", "瑶"),
    BAI_NATIONALITY("白", "白族", "白"),
    HANI_NATIONALITY("哈尼", "哈尼族", "哈尼"),
    KAZAKH_NATIONALITY("哈萨克", "哈萨克族", "哈萨克"),
    DAI_NATIONALITY("傣", "傣族", "傣"),
    LI_NATIONALITY("黎", "黎族", "黎"),
    LISHU_NATIONALITY("傈僳", "傈僳族", "傈僳"),
    WA_NATIONALITY("佤", "佤族", "佤"),
    SHE_NATIONALITY("畲", "畲族", "畲"),
    GAO_SHAN_NATIONALITY("高山", "高山族", "高山"),
    LAHU_NATIONALITY("拉祜", "拉祜族", "拉祜"),
    SHUI_NATIONALITY("水", "水族", "水"),
    DONGXIANG_NATIONALITY("东乡", "东乡族", "东乡"),
    NAXI_NATIONALITY("纳西", "纳西族", "纳西"),
    JINGPO_NATIONALITY("景颇", "景颇族", "景颇"),
    KYRGYZ_NATIONALITY("柯尔克孜", "柯尔克孜族", "柯尔克孜"),
    TURKIC_NATIONALITY("土", "土族", "土"),
    DAGUR_NATIONALITY("达斡尔", "达斡尔族", "达斡尔"),
    MAONAN_NATIONALITY("仫佬", "仫佬族", "仫佬"),
    QIANG_NATIONALITY("羌", "羌族", "羌"),
    BLANG_NATIONALITY("布朗", "布朗族", "布朗"),
    SALAR_NATIONALITY("撒拉", "撒拉族", "撒拉"),
    MANDA_NATIONALITY("毛南", "毛南族", "毛南"),
    GELAO_NATIONALITY("仡佬", "仡佬族", "仡佬"),
    XIBE_NATIONALITY("锡伯", "锡伯族", "锡伯"),
    ACHANG_NATIONALITY("阿昌", "阿昌族", "阿昌"),
    PUMI_NATIONALITY("普米", "普米族", "普米"),
    TAJIK_NATIONALITY("塔吉克", "塔吉克族", "塔吉克"),
    NU_NATIONALITY("怒", "怒族", "怒"),
    UZBEK_NATIONALITY("乌孜别克", "乌孜别克族", "乌孜别克"),
    RUSSIAN_NATIONALITY("俄罗斯", "俄罗斯族", "俄罗斯"),
    EWEIK_NATIONALITY("鄂温克", "鄂温克族", "鄂温克"),
    DEANG_NATIONALITY("德昂", "德昂族", "德昂"),
    BAOAN_NATIONALITY("保安", "保安族", "保安"),
    YUGUR_NATIONALITY("裕固", "裕固族", "裕固"),
    KIN_NATIONALITY("京", "京族", "京"),
    TATAR_NATIONALITY("塔塔尔", "塔塔尔族", "塔塔尔"),
    DRUNG_NATIONALITY("独龙", "独龙族", "独龙"),
    ELOCHEUNG_NATIONALITY("鄂伦春", "鄂伦春族", "鄂伦春"),
    HEZHE_NATIONALITY("赫哲", "赫哲族", "赫哲"),
    MENBA_NATIONALITY("门巴", "门巴族", "门巴"),
    LUOBA_NATIONALITY("珞巴", "珞巴族", "珞巴"),
    KINO_NATIONALITY("基诺", "基诺族", "基诺"),
    MOSUO_NATIONALITY("摩梭人", "摩梭人族", "摩梭人"),
    CHUANQING_NATIONALITY("穿青人", "穿青人族", "穿青人"),
    ;

    NationEnum(String name, String alias, String code) {
        this.name = name;
        this.alias = alias;
        this.code = code;
    }

    /**
     * 名称
     */
    private final String name;

    /**
     * 别名
     */
    private final String alias;

    /**
     * 编码
     */
    private final String code;

    /**
     * 根据编码获取枚举
     *
     * @param nationName 名族名称
     * @return 枚举
     */
    public static NationEnum getByName(String nationName) {
        if (StringUtils.isBlank(nationName)) {
            return null;
        }
        for (NationEnum value : values()) {
            if (StringUtils.equals(value.name, nationName)) {
                return value;
            }
            if (StringUtils.equals(value.alias, nationName)) {
                return value;
            }
        }
        return null;
    }

}
