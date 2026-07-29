package cn.caijiajia.fundcore.util.redisson;

/**
 * @author liuchenglong
 * @date 2021/08/25 下午3:49
 */
public interface ReturnHandle<T> {

    /**
     * 业务处理
     *
     * @return 业务处理返回
     */
    T execute();
}
