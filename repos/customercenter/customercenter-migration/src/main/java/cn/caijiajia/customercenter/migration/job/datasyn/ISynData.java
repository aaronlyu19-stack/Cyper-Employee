package cn.caijiajia.customercenter.migration.job.datasyn;

/**
 * 需要同步的数据
 *
 * @author 付晓飞
 * @date 2024/6/24 6:58 下午
 */
public interface ISynData {

    /**
     * 获取主键
     * @return  主键
     */
    Object getId();

    /**
     * 获取用户ID
     * @return  用户id
     */
    String getUid();

}
