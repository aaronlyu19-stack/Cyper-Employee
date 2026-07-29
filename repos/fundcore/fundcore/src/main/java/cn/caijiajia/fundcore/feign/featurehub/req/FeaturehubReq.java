//package cn.caijiajia.fundcore.feign.featurehub.req;
//
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
///**
// * Created by huangshimin on 2020-08-25.
// */
//@Data
//@Builder
//@AllArgsConstructor
//@NoArgsConstructor
//public class FeaturehubReq {
//
//    /**
//     * 索引字段。
//     * 可为UID（用户ID）、DEV_ID（设备ID）、ACT_NO（账户ID）、STG_ORD_NO（订单ID）、STG_PLN_NO（分期订单ID）、LAW_ID（案件号）
//     */
//    private String idType;
//
//    /**
//     * 索引字段的值
//     */
//    private String identifier;
//
//    /**
//     * 标签值。可支持多个，逗号分隔。支持多个的前提是所有标签必须是在同个主题
//     */
//    private String featureList;
//}
