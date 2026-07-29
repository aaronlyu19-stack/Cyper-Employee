package cn.sunline.cls.own.batch.datafix;

/**
 * <pre>
 * 修复分期数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/24
 */
public interface ClsTermDataFixService {

    /**
     * 根据修数类型修复数据
     * @param fixType
     */
    void fixData(String fixType);
}
