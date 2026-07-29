package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 所属行业，
 枚举值：【
 101：农业/林业/畜牧业/渔业，
 102：采矿业，
 103：制造业，
 104：电力/热力/燃气/水生产/供应业，
 105：建筑业，
 106：批发/零售业，
 107：交通运输/仓储业/邮政业，
 108：住宿/餐饮业，
 109：信息传输/软件/信息技术服务业，
 110：金融业，
 111：房地产业，
 112：租赁/商务服务业，
 113：科学研究/技术服务业，
 114：水利/环境/公共设施管理业，
 115：居民服务/修理/其他服务业，
 116：教育，
 117：卫生/社会工作，
 118：文化/体育/娱乐业，
 119：公共管理/社会保障/社会组织/国际组织】

 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum NwdWorkType {

    /**
     * 农业/林业/畜牧业/渔业
     */
    WORK_1("101", "农业/林业/畜牧业/渔业"),
    /**
     * 采矿业
     */
    WORK_2("102", "采矿业"),
    /**
     * 制造业
     */
    WORK_3("103", "制造业"),
    /**
     * 电力/热力/燃气/水生产/供应业
     */
    WORK_4("104", "电力/热力/燃气/水生产/供应业"),
    /**
     * 建筑业
     */
    WORK_5("105", "建筑业"),
    /**
     * 批发/零售业
     */
    WORK_6("106", "批发/零售业"),
    /**
     * 交通运输/仓储业/邮政业
     */
    WORK_7("107", "交通运输/仓储业/邮政业"),
    /**
     * 住宿/餐饮业
     */
    WORK_8("108", "住宿/餐饮业"),
    /**
     * 信息传输/软件/信息技术服务业
     */
    WORK_9("109", "信息传输/软件/信息技术服务业"),
    /**
     * 金融业
     */
    WORK_10("110", "金融业"),
    /**
     * 房地产业
     */
    WORK_11("111", "房地产业"),
    /**
     * 租赁/商务服务业
     */
    WORK_12("112", "租赁/商务服务业"),
    /**
     * 科学研究/技术服务业
     */
    WORK_13("113", "科学研究/技术服务业"),
    /**
     * 水利/环境/公共设施管理业
     */
    WORK_14("114", "水利/环境/公共设施管理业"),
    /**
     * 居民服务/修理/其他服务业
     */
    WORK_15("115", "居民服务/修理/其他服务业"),
    /**
     * 教育
     */
    WORK_16("116", "教育"),
    /**
     * 卫生/社会工作
     */
    WORK_17("117", "卫生/社会工作"),
    /**
     * 文化/体育/娱乐业
     */
    WORK_18("118", "文化/体育/娱乐业"),
    /**
     * 公共管理/社会保障/社会组织/国际组织
     */
    WORK_19("119", "公共管理/社会保障/社会组织/国际组织"),

    ;
    private final String code;
    private final String workTyp;

    /**
     * string转换为工作类型枚举
     * @param code code
     * @return NwdWorkType
     */
    public static NwdWorkType valueFrom(String code) {
        return Arrays.stream(NwdWorkType.values())
                .filter(nature -> nature.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

}
