package cn.caijiajia.fundcore.service.gateway.fundgw;

/**
 * 资方信息存储
 *
 * @Author wangjingyuan
 * @Date 2020/12/3 2:21 下午
 * @Version 1.0
 **/
public class AssetInfoThreadLocal {

    private static final ThreadLocal<String> assetIdThreadLocal = new ThreadLocal<>();

    /**
     * 获取资方标记
     *
     * @return
     */
    public static String getAssetIdThreadLocal() {
        return assetIdThreadLocal.get();
    }

    /**
     * 设置资方标记
     *
     * @param assetId
     */
    public static void setAssetIdThreadLocal(String assetId) {
        assetIdThreadLocal.set(assetId);
    }

    /**
     * 清空资方标记
     */
    public static void clearAssetIdThreadLocal() {
        assetIdThreadLocal.remove();
    }


}
