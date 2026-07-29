package cn.caijiajia.channelcore.service.common.datafix;

/**
 * <pre>
 * API通用数据修复服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/17
 */
public interface IApiDataFixService {

    /**
     * 修复类型
     * @return
     */
    String fixType();

    /**
     * 获取job传参执行
     *
     * @param externalData
     */
    void fixByJob(String externalData);

    /**
     * 读取dp数据批量执行
     *
     * @param externalData
     */
    void fixByDp(String externalData);
}
