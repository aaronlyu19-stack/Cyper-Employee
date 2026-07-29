package cn.caijiajia.fundcore.service.fundcore.obtaindata.exception;

/**
 * 必需参数缺失异常
 * 当配置了必需参数，但ObtainParamBo中对应参数为空时抛出
 * 此异常表示由于参数缺失导致的失败，不应进行重试
 *
 * @author 黄士民
 * @date 2025/12/23
 */
public class MissingRequiredParamException extends RuntimeException {

    /**
     * 缺失的参数名称
     */
    private final String paramName;

    public MissingRequiredParamException(String paramName) {
        super(String.format("必需参数[%s]缺失，无法执行取数操作", paramName));
        this.paramName = paramName;
    }

    public MissingRequiredParamException(String paramName, String message) {
        super(message);
        this.paramName = paramName;
    }

    public String getParamName() {
        return paramName;
    }
}
