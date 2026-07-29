package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借款用途
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbLoanPurpose {
    BUY_RAW_MATERIALS("购买原材料"),
    PURCHASE("进货"),
    BUY_EQUIPMENT("购买设备"),
    BUY_ELECTRICAL_INSTRUMENTS("购买电子设备"),
    BUY_FURNITURE("购买家具"),
    BUY_APPLIANCES("购买家电"),
    STUDY("教育学习"),
    CONSUMPTION("个人或家庭消费"),
    CASH_FLOW("资金周转"),
    OTHER("其他"),
    FURNISH("装修"),
    TRAVEL("旅游"),
    WEDDING("婚庆"),
    HEALTH("健康医疗"),
    RENT("租房"),
    ;

    private String desc;

}
