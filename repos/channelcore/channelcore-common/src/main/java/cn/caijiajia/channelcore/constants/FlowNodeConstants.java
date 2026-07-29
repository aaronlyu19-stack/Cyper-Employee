package cn.caijiajia.channelcore.constants;

public class FlowNodeConstants {

    public static final String ACCESS_START = "00001";

    public static final String ACCESS_CHECK = "00005";

    public static final String ACCESS_INPUT = "000010";

    /**
     * 风险撞库接口
     */
    public static final String ACCESS_RISK = "00015";

    /**
     * 撞库手机号md5解码
     */
    public static final String ACCESS_ETUNNEL = "00016";

    /**
     * 撞库redis输入项
     */
    public static final String ACCESS_REDIS = "00017";

    /**
     * 客户信息输入项
     */
    public static final String ACCESS_CUSTOMER = "00018";

    /**
     * 用户管制输入项
     */
    public static final String ACCESS_BLOCK = "00019";

    /**
     * 用户中心实名输入项
     */
    public static final String ACCESS_PERSONAS_AUTH = "00020";

    /**
     * 卡中心实名输入项
     */
    public static final String ACCESS_CARD_AUTH = "00021";

    /**
     * 授信开始
     */
    public static final String CREDIT_START = "10001";

    /**
     * 注册用户
     */
    public static final String CREDIT_REGISTER_USER = "10002";

    /**
     * 授信撞库开始
     */
    public static final String CREDIT_ACCESS = "10003";

    /**
     * 获取定位信息
     */
    public static final String CREDIT_PUSH_AND_GET_LBS = "10004";

    /**
     * 异步处理
     */
    public static final String CREDIT_ASYNC_HANDLE = "10005";

    /**
     * 上传影像件
     */
    public static final String CREDIT_ENHANCE_APPLY_INFO = "10006";

    /**
     * 授信申请
     */
    public static final String CREDIT_APPLY = "10007";

    /**
     * 处理授信结果
     */
    public static final String CREDIT_HANDLE_RESULT = "10008";

    /**
     * 回调资方
     */
    public static final String CREDIT_APPLY_NOTIFY = "10009";

    /**
     * 授信撞库结束
     */
    public static final String CREDIT_ACCESS_END = "10010";

    /**
     * 授信校验拒绝
     */
    public static final String CREDIT_CHECK_INVALID = "20001";


}
