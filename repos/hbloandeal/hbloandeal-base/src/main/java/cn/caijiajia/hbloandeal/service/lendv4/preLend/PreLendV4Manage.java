package cn.caijiajia.hbloandeal.service.lendv4.preLend;

import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.ExecutionItemInfo;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.prelend.PreLendV3Service;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.ExecutionItemTypeV2;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 借款4.0 提交管理
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class PreLendV4Manage {

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private PreLendV3Service preLendV3Service;


    /**
     *  第三步重资产流程管理
     * @param result 需要执行的流程
     * @param req 借款第三步入参
     * @return List<LendResolver<PreLendV2Req,PreLendV2Resp>>
     */
    public List<LendResolver<PreLendV2Req,PreLendV2Resp>> preLendProcessManage(List<LendResolver<PreLendV2Req,PreLendV2Resp>> result,PreLendV2Req req){
        return lendV4Process(result,req.getLoanLifeToken(),req);
    }


    /**
     * 借款4.0流程
     * @param result 需要执行的流程
     * @param loanLifeToken 借款生命周期
     * @return List<LendResolver<PreLendV2Req,PreLendV2Resp>>
     */
    private List<LendResolver<PreLendV2Req,PreLendV2Resp>> lendV4Process(List<LendResolver<PreLendV2Req,PreLendV2Resp>> result,String loanLifeToken,PreLendV2Req req){
        LendMatchV2Resp lendMatchV2Resp = cacheService.queryLendMatchV2(loanLifeToken);
        if (null == lendMatchV2Resp){
            throw new CjjClientException(ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_CODE, ErrorResponseConstants.LEND_AVAILABLE_CACHE_ERROR_MSG);
        }
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp = lendMatchV2Resp.getLendRiskBlockResp();
        List<ExecutionItemV2> executionItemV2List = lendRiskBlockResp.getExecutionItemV2List();
        //获取产品补件项
        List<ExecutionItemV2> businessItemList = executionItemV2List.stream().filter(x -> ExecutionItemTypeV2.BUSINESS.name().equals(x.getType())).collect(Collectors.toList());
        //获取借款4.0产品补件项流程配置
        Map<String, ExecutionItemInfo.ItemInfo> executionItemConfig = configs.getLendV4ExecutionItem();
        //极速借款，只需要强制阅读和提交
        if (null != req.getScene() && LendSchemeSceneEnum.isConvenientLend(req.getScene().name())){
            List<ExecutionItemInfo.ItemInfo> fastItems = Lists.newArrayList();
            fastItems.add(executionItemConfig.get("PEOPLE_CREDIT"));
            fastItems.add(executionItemConfig.get("DYNAMIC_VERIFICATION_CODE"));
            fastItems.stream().sorted(Comparator.comparing(ExecutionItemInfo.ItemInfo::getOrder)).map(itemInfo -> result.add(preLendV3Service.get(itemInfo.getName()))).collect(Collectors.toList());
            return result;
        }
        //初始化需要执行的补件项
        List<ExecutionItemInfo.ItemInfo> resultItemList = Lists.newArrayList();
        //结合配置和Le返回的放入结果集中
        businessItemList.forEach(executionItemV2 -> {
            String code = executionItemV2.getCode();
            if (null != executionItemConfig.get(code)){
                resultItemList.add(executionItemConfig.get(code));
            }
        });
        //组装补件项
        resultItemList.stream().sorted(Comparator.comparing(ExecutionItemInfo.ItemInfo::getOrder)).map(itemInfo ->  result.add(preLendV3Service.get(itemInfo.getName()))).collect(Collectors.toList());
        return result;
    }
}
