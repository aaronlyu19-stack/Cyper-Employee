package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.bo.IpAssetBo;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.domain.LendIpProxy;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.proxyroute.IpProxyRouteService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.mapper.LendIpProxyMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * 放款前IP代理路由（重资产）：
 * 对需要做 IP 代理的资方，进行IP代理路由，并保存放款时的资方的虚拟IP地址
 *
 * @author 付晓飞
 * @date 2024/3/11 3:15 下午
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DO_LEND_PREVIOUS_IP_PROXY_ROUTE)
public class BfLendApplyDoLendPreviousIpProxyRouteModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private Configs configs;

    @Autowired
    private IpProxyRouteService ipProxyRouteService;

    @Autowired
    private LendIpProxyMapper lendIpProxyMapper;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        final String bank = context.getLendApplyBo().getLendRecordDataBo().getBank();

        Map<String, List<String>> proxyRandomBankEndList = configs.getManyIpAssetList();
        List<String> manyIpAssets = proxyRandomBankEndList.get(bank);
        if (CollectionUtils.isNotEmpty(manyIpAssets)) {
            // 飘多ip处理
            dealManyIpProxy(context,manyIpAssets);
        } else {
            // 飘单ip处理
            dealOneIpProxy(context, bank);
        }
        return createSuccessProcessResult();
    }

    /**
     * 飘多ip处理
     *
     * @param context      放款流程上下文
     * @param manyIpAssets 多ip资方code
     */
    private void dealManyIpProxy(LendApplyCommitContext context,List<String> manyIpAssets) {
        manyIpAssets.forEach(asset -> dealOneIpProxy(context, asset));
    }

    /**
     * 飘单ip处理
     *
     * @param context 放款流程上下文
     * @param bank    当前放款资方
     */
    private void dealOneIpProxy(LendApplyCommitContext context, String bank) {
        // 1. 判断是否需要进行 IP 代理路由
        IpAssetBo ipAssetBo = configs.getProxyRandomBankEndList().stream().filter(x -> x.getAssetBank().equals(bank)).findFirst().orElse(null);
        if (ipAssetBo == null) {
            return;
        }
        try {
            // 2. 若需要进行 IP 代理路由，进行路由
            String randomIp = ipProxyRouteService.queryRandomIp(bank);
            // 3. 数据保存
            lendIpProxyInsert(context, ipAssetBo.getProxyCode(), randomIp);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("IP代理路由异常", bank));
        }
    }

    /**
     * 插入放款时使用的虚拟IP地址
     *
     * @param context       放上下文
     * @param zoneProxyTag  ip 代理 tag
     * @param remoteAddress ip 代理地址
     */
    public void lendIpProxyInsert(LendApplyCommitContext context, String zoneProxyTag, String remoteAddress) {
        final LendApplyBo lendApplyBo = context.getLendApplyBo();
        String assetBank = lendApplyBo.getLendRecordDataBo().getBank();
        LendIpProxy lendIpProxy = new LendIpProxy();
        lendIpProxy.setUid(context.getInput().getUid());
        lendIpProxy.setBizSerial(lendApplyBo.getParentBizSerial());
        lendIpProxy.setIpv6(remoteAddress);
        lendIpProxy.setAssetBank(assetBank);
        lendIpProxy.setProxyCode(zoneProxyTag);
        lendIpProxyMapper.insertSelective(lendIpProxy);
    }

}
