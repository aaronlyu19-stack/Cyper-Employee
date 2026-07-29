package cn.caijiajia.lendengine.common.bo;

import lombok.Data;

/**
 * 重转轻sparking输出实体模型
 * @author fuxiaofei
 * at 2022/5/19 3:57 下午
 */
@Data
public class HeavyToLightSparkingResultEntity {

    /**
     * 正确返回结果标识
     */
    public static final String LIGHT_ROUTE_BOTTOM_RESULT_TRUE_TAG = "T";

    /**
     * 路由结果
     */
    private String decisionResult;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * bank
     */
    private String assetBank;

}
