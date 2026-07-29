package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard;

/**
 * @author 黄士民
 * @date 2025/11/21 18:17
 */
public interface ResultHandler {
    /**
     * 处理返回结果
     * @param originalResult Feign调用的原始返回结果
     * @return 处理后的结果
     */
    Object handle(Object originalResult);

}
