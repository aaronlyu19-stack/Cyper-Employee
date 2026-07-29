package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.channelcore.integration.http.feign.assemblingengine.AssetAccountDelegator;
import cn.caijiajia.channelcore.service.defaults.IAssetAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <pre>
 * 查询产品工厂相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Service
public class AssetAccountServiceImpl implements IAssetAccountService {

    @Autowired
    private AssetAccountDelegator assetAccountDelegator;

    @Override
    public List<PFProductSubItem> queryProductSub(String businessType) {
        return assetAccountDelegator.queryProductSub(businessType);
    }
}
