package cn.caijiajia.channelcore.openapi.constant.msxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 职业信息
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjWorkType {

    OCCUPATION_0("0","党的机关、国家机关、群众团体和社会组织、企事业单位负责人"),
    OCCUPATION_1("1","专业技术人员"),
    OCCUPATION_3("3","办事人员和有关人员"),
    OCCUPATION_4("4","社会生产服务和生活服务人员"),
    OCCUPATION_5("5","农、林、牧、渔业生产及辅助人员"),
    OCCUPATION_6("6","生产制造及有关人员"),
    OCCUPATION_X("X","军人"),
    OCCUPATION_Y("Y","不便分类的其他从业人员");

    private final String code;
    private final String msg;
}
