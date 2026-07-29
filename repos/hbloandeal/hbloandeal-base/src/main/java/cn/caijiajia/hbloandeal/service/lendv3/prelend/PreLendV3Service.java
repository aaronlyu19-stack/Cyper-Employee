package cn.caijiajia.hbloandeal.service.lendv3.prelend;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.ExecutionItemInfo;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolverContainer;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.prelend.AgreePbcAgreementResolver;
import cn.caijiajia.hbloandeal.service.lendv2.prelend.OpenAccountResolver;
import cn.caijiajia.hbloandeal.service.lendv4.preLend.LendSubmitResolver;
import cn.caijiajia.hbloandeal.service.lendv4.preLend.PreLendV4Manage;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：
 * 借款提交步骤改造，策略和执行项分开
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/3/4 5:11 下午
 */


@Service
public class PreLendV3Service {
    @Autowired
    private AgreePbcAgreementResolver agreePbcAgreementResolver;

    @Autowired
    private OpenAccountResolver openAccountResolver;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Resource
    private RiskBlockPostResolver riskBlockPostResolver;

    @Autowired
    private Configs configs;

    @Autowired
    private LendSubmitResolver lendSubmitResolver;

    @Autowired
    private PreLendV4Manage preLendV4Manage;

    @Autowired
    private LightLendLocationResolver lightLendLocationResolver;


    private static final String HEAVY = "heavy";

    private static final String LIGHT = "light";


    /**
     * 借款提交
     *
     * @param req 借款提交请求参数
     * @return PreLendV2Resp 借款提交返回参数
     */
    public PreLendV2Resp preLend(PreLendV2Req req) {
        //获取轻重标识
        String accountType = lendV2CacheService.getAccountType(req.getLoanLifeToken());
        //轻重分支
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
            return lightProcessing(req);
        } else if (AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            return heavyProcessing(req);
        } else {
            //do nothing
        }
        return null;
    }

    //轻资产分支
        private PreLendV2Resp lightProcessing(PreLendV2Req req) {
            return new LendResolverContainer<PreLendV2Req, PreLendV2Resp>()
                .ofLendResolver(
                        resolve(LIGHT,req)
                ).resolveLendProcess(req);
    }

    //重资产分支
    private PreLendV2Resp heavyProcessing(PreLendV2Req req) {
        return new LendResolverContainer<PreLendV2Req, PreLendV2Resp>()
                .ofLendResolver(
                       resolve(HEAVY,req)
                ).resolveLendProcess(req);
    }


    public List<LendResolver<PreLendV2Req,PreLendV2Resp>> resolve(String type,PreLendV2Req req){
        List<LendResolver<PreLendV2Req,PreLendV2Resp>> result = Lists.newArrayList();
        //轻资产不用结合LE返回的补件项
        if (LIGHT.equals(type)) {
            ExecutionItemInfo lightLendV4ExecutionItem = configs.getLightLendV4ExecutionItem();
            lightLendV4ExecutionItem.getItems().stream().sorted(Comparator.comparing(ExecutionItemInfo.ItemInfo::getOrder)).map(itemInfo -> result.add(get(itemInfo.getName()))).collect(Collectors.toList());
            return result;
        }
        //重资产通用流程管理
        return preLendV4Manage.preLendProcessManage(result,req);
    }

    public LendResolver<PreLendV2Req, PreLendV2Resp> get(String itemNameStr){
        switch (itemNameStr){
            case "agreePbcAgreementResolver":
                return agreePbcAgreementResolver;
            case "openAccountResolver":
                return openAccountResolver;
            case "riskBlockPostResolver":
                return riskBlockPostResolver;
            case "lendSubmitResolver":
                return lendSubmitResolver;
            case "lightLendLocationResolver":
                return lightLendLocationResolver;
                default:
                    return null;
        }
    }
}
