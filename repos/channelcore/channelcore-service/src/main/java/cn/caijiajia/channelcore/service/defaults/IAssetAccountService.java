package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;

import java.util.List;

/**
 * <pre>
 * 查询产品工厂相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
public interface IAssetAccountService {

    /**
     * 查询businessType下所有子产品
     *
     * @param businessType
     * @return
     */
    List<PFProductSubItem> queryProductSub(String businessType);
}
