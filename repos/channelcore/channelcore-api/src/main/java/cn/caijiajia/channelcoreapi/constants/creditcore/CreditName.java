package cn.caijiajia.channelcoreapi.constants.creditcore;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 资信采集名称
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/14
 */
@Getter
@AllArgsConstructor
public enum CreditName {

    /**
     * 经纬信息
     */
    LBS_GEO("LbsGetGeo"),
    
    /**
     * 融担资信
     */
    RONGDAN_RH_MODEL("RongdanRhModel"),
    
    /**
     * 身份证OCR-正面
     */
    ID_CARD_FRONT_OCR("ID_CARD_FRONT_OCR"),
    
    /**
     * 身份证OCR-反面
     */
    ID_CARD_BACK_OCR("ID_CARD_BACK_OCR"),
    
    ;

    private final String out;
}
