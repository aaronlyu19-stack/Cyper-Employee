package cn.caijiajia.fundcore.bo.fundcorebo.enhance;

/**
 * 用于实现动态数据源切换支持
 * 以资方作为路由的依据，开启路由选择
 *
 * @Author wangjingyuan
 * @Date 2019-05-11 14:32
 * @Version 1.0
 **/
public interface IBankAware {

    /**
     * 获取资方字段
     *
     * @return
     */
    String getBank();

    /**
     * 设置资方字段
     *
     * @param bank
     */
    void setBank(String bank);

}
