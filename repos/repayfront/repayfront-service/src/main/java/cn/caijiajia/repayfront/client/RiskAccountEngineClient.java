package cn.caijiajia.repayfront.client;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.RiskAccountReq;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.common.resp.RiskAccountResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/22 14:04
 */
@Service
public class RiskAccountEngineClient {

    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    public List<String> getBlockCode(String uid, BusinessTypeEnum businessType){
        List<BlockCodeQueryResp> blockCodeQueryList = blockCodeFeignClient.listBlockCodes(uid, cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum.valueOf(businessType.name()), null);
        if(CollectionUtils.isNotEmpty(blockCodeQueryList)){
            return blockCodeQueryList.stream().map(BlockCodeQueryResp::getBlockCodeNew).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }


    /**
     * 获取用户最大逾期状态
     * @param uid 用户表示
     * @return 最大逾期状态
     */
    public String getMaxExceedStatus(String uid){
        List<RiskAccountResp> riskAccounts = creditAccountFeignClient.riskAccountList(RiskAccountReq.builder().uid(uid).build());
        if(CollectionUtils.isEmpty(riskAccounts)){
            return null;
        }
        //返回用户所有类型的逾期状态，取最大。因该参数固定为Mn，eg：M0，M3，按照此规则排序即可。
        List<RiskAccountResp> accountRespList = riskAccounts.stream()
                .sorted(Comparator.comparing(RiskAccountResp::getExceedStatus, Comparator.nullsFirst(String::compareTo)).reversed())
                .limit(1)
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(accountRespList)){
            return null;
        }
        return accountRespList.get(0).getExceedStatus();
    }

}
