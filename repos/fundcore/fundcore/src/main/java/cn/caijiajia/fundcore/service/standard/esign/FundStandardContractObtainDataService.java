package cn.caijiajia.fundcore.service.standard.esign;

import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.contract.StandFlowContractElementBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @desc ：标准 放款交易上下文 协议用数据服务类
 * @auth ：majc
 * @date ：2024/11/14
 **/
@Slf4j
@Service
public class FundStandardContractObtainDataService {

    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;

    public void setLprResult(LendTransBo lendTransBo) {
        StandFlowContractElementBo standFlowContractElementBo = Optional.ofNullable(lendTransBo.getStandFlowContractElementBo()).orElse(new StandFlowContractElementBo());
        if (standFlowContractElementBo.getLprQueryResult() == null) {
            LprQueryResult lprQueryResult = defaultLprInfoResolveService.getLprInfoDefault(lendTransBo.getBank(), "AIBANK");
            standFlowContractElementBo.setLprQueryResult(lprQueryResult);
        }
        lendTransBo.setStandFlowContractElementBo(standFlowContractElementBo);
    }

    public LprQueryResult getLprInfoDefault(LendTransBo lendTransBo) {
        StandFlowContractElementBo standFlowContractElementBo = Optional.ofNullable(lendTransBo.getStandFlowContractElementBo()).orElse(new StandFlowContractElementBo());
        if (standFlowContractElementBo.getLprQueryResult() == null) {
            return defaultLprInfoResolveService.getLprInfoDefault(lendTransBo.getBank(), "AIBANK");
        }
        return standFlowContractElementBo.getLprQueryResult();
    }

}
