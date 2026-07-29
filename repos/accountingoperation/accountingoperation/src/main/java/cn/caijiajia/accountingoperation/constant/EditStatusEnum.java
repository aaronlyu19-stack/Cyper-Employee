package cn.caijiajia.accountingoperation.constant;

/**
 * @Date 2019/2/22
 * @Time 下午2:23
 * @Author LiLongsheng
 */
public enum EditStatusEnum {
    /*
     * 初始化状态
     * 此时无编辑内容，只是为了便于后续解锁操作
     * */
    INIT,
    /*
     * 编辑完成状态
     * */
    DONE,
    /*
     * 默认解锁状态
     * */
    DEFAULT_UNLOCK
}
