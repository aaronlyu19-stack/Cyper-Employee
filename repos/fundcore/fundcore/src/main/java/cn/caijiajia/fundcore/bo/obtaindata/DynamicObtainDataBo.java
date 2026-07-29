package cn.caijiajia.fundcore.bo.obtaindata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 资金标准获取数据，spel配置bo
 *
 * @author 黄士民
 * @date 2025/11/18 21:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DynamicObtainDataBo {

    /**
     * 获取方式
     * RPC、FEATURE、MYSQL、SPEL
     */
    private String obtainType;
    /**
     *  是否需要展开
     */
    private boolean isNeedFlatten;

    /**
     * 特征key
     */
    private String featureKey;

    /**
     * 默认值
     */
    private Object defaultValue;

    /**
     * 降级使用的取数key
     */
    private List<String> fallbackDataKeys;

    /**
     * spel表达式
     */
    private String spelExpression;

    /**
     * RPC服务ID（微服务名称，如：imagedata、customercenter）
     */
    private String serviceId;

    /**
     * RPC请求URL路径（如：/getLastFacePhoto/{uid}）
     */
    private String url;

    /**
     * RPC请求方法（GET、POST）
     */
    private String requestMethod;

    /**
     * 参数提取路径（使用JsonPath表达式，如：$.uid、$.photo1）
     */
    private List<String> outPutParams;

    /**
     * 请求参数映射配置
     * 用于指定哪些参数需要传递给接口，以及如何传递
     */
    private RequestParamConfig requestParamConfig;

    /**
     * 请求参数配置
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RequestParamConfig {
        /**
         * URL路径参数（会被替换到URL中的参数，如：["uid", "cardNo"]）
         * 如果不配置，会自动从URL中提取（推荐不配置，让系统自动识别）
         */
        private List<String> pathParams;

        /**
         * Query参数或Body参数（需要传递的参数列表）
         * - 如果为 null：传递所有非pathParams的参数（兼容旧配置）
         * - 如果为空 []：不传递任何参数（只使用URL路径参数）
         * - 如果指定了具体参数：只传递指定的参数
         */
        private List<String> requestParams;

        /**
         * 是否需要包装成对象
         * true: 所有参数会被包装成一个对象传递（适用于POST请求需要传递对象的场景）
         * false: 参数会被平铺传递（适用于GET请求或POST传递单个参数的场景）
         */
        private Boolean wrapAsObject;

        /**
         * 对象包装的key名称
         * 当wrapAsObject=true时，可以指定包装后的key名称
         * 例如：wrapKey="request"，则参数会被包装为 {"request": {...}}
         */
        private String wrapKey;

        /**
         * 固定参数配置（key-value形式）
         * 用于传递固定值参数，不需要从上下文中获取
         * 例如：{"type": "address", "version": "1.0", "source": "fundcore"}
         * 注意：固定参数优先级高于动态参数，会覆盖同名的动态参数
         */
        private Map<String, Object> fixedParams;
    }

    /**
     * 是否启用重试
     * 默认：false，只重试一次
     */
    private boolean retryEnabled;


    /**
     * 失败是否可忽略
     */
    private boolean ignoreFail;

    /**
     * 从结果中解析取数
     */
    private Map<String, String> resultParseKeyMap;

    /**
     * 必需参数列表
     * 配置取数时必须存在的参数名称（如：["cardNo", "uid"]）
     * 如果配置了必需参数，且 ObtainParamBo 中对应参数为空，则：
     * - 不会执行取数操作
     * - 不会进行重试
     * - 直接返回默认值或跳过
     * 使用场景：
     * - 获取card信息需要cardNo参数
     * - 获取订单信息需要orderNo参数
     * - 获取额度信息需要assetId参数
     */
    private List<String> requiredParams;
}
