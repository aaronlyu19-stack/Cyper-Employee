package cn.caijiajia.fundcore.constant.feature;

/**
 * 特征key常量
 *
 * @author 黄士民
 * @date 2025/11/18 10:58
 */
public abstract class FeatureKeyConstant {

    /**
     * 空值默认值标识
     */
    public static final String EMPTY_VALUE = "D#999";

    // ========================== 用户申请信息相关 ==========================

    /**
     * 用户首次申请时间
     */
    public static final String AUDIT_FIRST_APPLY_TIME = "r_autoaudit_r_first_apply_time";

    /**
     * 用户申请信息
     */
    public static final String PERSONAS_USER_APPLY_INFO = "r_personas_r_userApplyInfo_API";

    /**
     * 是否为农村用户
     */
    public static final String PERSONAS_IS_COUNTRYSIDE = "r_personas_r_is_countryside";

    // ========================== 影像数据相关 ==========================

    /**
     * 腾讯云人脸照片
     */
    public static final String IMAGE_DATA_FACE_PHOTO = "r_imagedata_r_qcloud_face_photo_API";

    // ========================== 地址信息相关 ==========================

    /**
     * 行政区划代码
     */
    public static final String DIVISION_CODE = "r_divisioncode_r_getAddressCode_API";

    /**
     * 查询借款地点
     */
    public static final String QUERY_LEND_LOCATION = "r_hbloandeal_r_queryLendLocation";

    /**
     * 查询借款地点API接口
     */
    public static final String API_QUERY_LEND_LOCATION = "r_channelcore_r_queryLendLocation_API";

    // ========================== 业务相关 ==========================

    /**
     * 查询业务营业额
     */
    public static final String QUERY_LEND_BUSINESS_TURNOVER = "r_hbapplycollector_r_business_turnover";

    /**
     * IPv6代理编码映射
     */
    public static final String QUERY_IPV6_PROXY_CODE_MAP = "r_hbloandeal_r_Ipv6_proxy_code_map";

    // ========================== 授信相关 ==========================

    /**
     * 重资产用户首次授信时间
     */
    public static final String R_RISKACCOUNTENGINE_R_HEAVYASSETFIRSTCREDITTIME = "r_riskaccountengine_r_heavyAssetFirstCreditTime";

    /**
     * 最新人脸识别分数
     */
    public static final String R_CREDITCORE_R_LASTEST_FACESCORE = "r_creditcore_r_lastest_facescore";

    // ========================== 卡片信息相关 ==========================

    /**
     * 查询用户最后一次人脸照片模板ID
     */
    public static final String QUERY_USER_LAST_FACE_PHOTO_TMPL_ID = "r_imagedata_r_getLastFacePhoto_API";

    /**
     * 已关闭用户的卡片信息
     */
    public static final String CARD_WITH_CLOSED_USER = "r_card_r_card_with_closed_user_API";

    /**
     * 用户所有卡片信息
     */
    public static final String CARD_ALL_CARDS = "r_card_r_all_cards_API";

    /**
     * 地址解析编码
     */
    public static final String PARSE_ADDRESS_CODE_KEY = "r_personas_r_parseAddressInfo_API";

    // ========================== 设备信息相关 ==========================

    /**
     * 设备详情（已迁移灰度，直接调用新接口）
     */
    public static final String DEVICE_DETAIL_KEY = "r_deviceinfo_r_deviceDetail_API";

    /**
     * 用户最新设备信息（已迁移灰度，直接调用新接口）
     */
    public static final String LAST_DEVICE_INFO_KEY = "r_deviceinfo_r_userLatestDevice_API";

    // ========================== 行业与营业执照相关 ==========================

    /**
     * 行业投向输入项
     */
    public static final String PERSONAS_INDUSTRY_CODE = "r_personas_r_industryCode";

    /**
     * 营业执照信息输入项（已废弃）
     */
    public static final String IMAGE_DATA_LICENCE_INFO_KEY = "r_imagedata_r_businessLicenseInfo";

    // 营业执照信息最新输入项获取
    public static final String BUSI_LICENSE_IMAGE = "r_imagedata_r_getLastestSuccessBusinessLicenseOcrInfo_API";

    // ========================== 人脸识别相关 ==========================

    /**
     * 人脸最新采集时间（字符串格式）
     */
    public static final String CREDIT_CORE_FACE_CREATED_AT_STR_KEY = "r_creditcore_r_lastest_face_created_at_str";

    /**
     * 人脸最新采集时间（时间戳格式）
     */
    public static final String CREDIT_CORE_FACE_CREATED_AT_KEY = "r_creditcore_r_lastest_face_created_at";

    /**
     * 新活体检测人脸照片
     */
    public static final String IMAGE_DATA_LAST_FACE_PHOTO_KEY = "r_imagedata_r_getLastFacePhoto";

    /**
     * 新身份证影像
     */
    public static final String IMAGE_DATA_LAST_ID_CARD_PHOTO_KEY = "r_imagedata_r_getLastIdCardPhoto_API";

    /**
     * 人脸识别分数
     */
    public static final String FACE_SCORE_KEY = "r_creditdata_r_lastTimeFaceVerifyScoreDF_API";

    // ========================== 客户标签与分层相关 ==========================

    /**
     * 查询总部客户标签
     */
    public static final String QUERY_HQ_CUST_TAG_KEY = "r_listhub_r_G202110181_value";

    /**
     * 客户等级模板ID
     */
    public static final String CUSTOMER_LEVEL_TMPL_ID = "r_listhub_r_hlm_by_scene";

    /**
     * 客户资质分层等级
     */
    public static final String CUSTOMER_RIST_QUALITY_LEVEL = "r_riskbizcore_r_last_quality_cus_level";

    /**
     * 优质导流用户客群类别
     */
    public static final String CUSTOMER_PREMIUM_DIVERTED_CATEGORY = "off_usr_premium_diverted_category";

    // ========================== 手机号相关 ==========================

    /**
     * 手机号归属省份
     */
    public static final String MOBILE_PROVINCE = "r_infoconverter_r_mobile_province";

    /**
     * 手机号归属地省份（详细信息）
     */
    public static final String MOBILE_HOME_PROVINCE = "r_infoconverter_r_infoconverterPhoneHomeRespOB_API";

    // ========================== 贷款与风控相关 ==========================

    /**
     * 贷款试算
     */
    public static final String LOAN_LOAN_TRIAL_KEY = "r_loan_r_loan_trial_API";

    /**
     * 用户近365天在银行类产品申请平台数
     */
    public static final String BANK_APPLY_YEAR_SUM = "r_featurecompute_r_wdBankApplyYearSumFE2";

    /**
     * 账户三项费率
     */
    public static final String ACCOUNT_FEE_RATE_KEY = "r_featurecompute_r_btAccountThreeFeeRateDF2_API";

    /**
     * 中信-信期贷产品前端传的风控信息
     */
    public static final String CITICCFC_ADDITIONAL_INFO = "r_zhongxinchannel_r_getAdditionalInfo_API";

    /**
     * 重资产用户的审核完成时间
     */
    public static final String ACCEPT_AUDIT_COMPLETE_AT = "r_raisecredit_r_heavyAcceptedAuditCompleteAt";

    /**
     * 重资产用户是否老用户
     */
    public static final String IS_OLDER_USER="r_efuel_r_hb_loan_old_user";

}
