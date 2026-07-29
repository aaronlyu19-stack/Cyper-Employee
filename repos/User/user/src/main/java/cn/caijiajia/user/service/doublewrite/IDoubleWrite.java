package cn.caijiajia.user.service.doublewrite;

/**
 * @author luzhenyu
 * @date 2020/05/28
 */
public interface IDoubleWrite {

    /**
     * 抛出双写消息
     */
    void sendDoubleWriteMsg(String methodName, Object[] args);
}
