package cn.caijiajia.hbloandeal.service.function;


import cn.caijiajia.hbloandeal.bo.configs.UnionLoanBo;
import cn.caijiajia.hbloandeal.bo.loan.UnionLoanReq;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.lendengine.common.resp.PreLendApplyResp;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;


/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/5/30 9:33 PM
 */
public class UnionLoanServiceTest extends BaseMockTest {
    @InjectMocks
    private UnionLoanService unionLoanService;

    @Mock
    private Configs configs;

    @Mock
    private LendEngineFeignClient lendEngineFeignClient;

    @Test
    public void checkUnion(){
        Map<String, UnionLoanBo> unionLoanAssetMap = new HashMap<>();
        when(configs.getUnionLoanConfig()).thenReturn(unionLoanAssetMap);
        UnionLoanReq unionLoanReq = new UnionLoanReq();
        unionLoanService.checkUnion(unionLoanReq);
    }

    @Test
    public void checkUnionV2(){
        Map<String, UnionLoanBo> unionLoanAssetMap = new HashMap<>();
        UnionLoanBo unionLoanBo = new UnionLoanBo();
        unionLoanAssetMap.put("1",unionLoanBo);
        when(configs.getUnionLoanConfig()).thenReturn(unionLoanAssetMap);
        UnionLoanReq unionLoanReq = new UnionLoanReq();
        unionLoanService.checkUnion(unionLoanReq);
    }

    @Test
    public void checkUnionV3(){
        Map<String, UnionLoanBo> unionLoanAssetMap = new HashMap<>();
        UnionLoanBo unionLoanBo = new UnionLoanBo();
        unionLoanAssetMap.put("1",unionLoanBo);
        when(configs.getUnionLoanConfig()).thenReturn(unionLoanAssetMap);
        UnionLoanReq unionLoanReq = new UnionLoanReq();
        unionLoanReq.setBank("mx");
        unionLoanService.checkUnion(unionLoanReq);
    }

    @Test
    public void checkUnionV4(){
        Map<String, UnionLoanBo> unionLoanAssetMap = new HashMap<>();
        UnionLoanBo unionLoanBo = new UnionLoanBo();
        unionLoanAssetMap.put("1",unionLoanBo);
        when(configs.getUnionLoanConfig()).thenReturn(unionLoanAssetMap);
        UnionLoanReq unionLoanReq = new UnionLoanReq();
        unionLoanReq.setBank("1");
        unionLoanService.checkUnion(unionLoanReq);
    }

    @Test
    public void preLend(){
        PreLendApplyResp preLendApplyResp = new PreLendApplyResp();
        when(lendEngineFeignClient.preLend(Mockito.any())).thenReturn(preLendApplyResp);
        UnionLoanReq unionLoanReq = new UnionLoanReq();
        unionLoanService.preLend(unionLoanReq);
    }
}
