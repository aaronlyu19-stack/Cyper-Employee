package cn.caijiajia.lendengine.controller;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.req.GetLendResultReq;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.service.impl.lightasset.utils.LightAssetProxyService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Optional;

/**
 * @author handian
 * @Date 2022/5/30 15:07
 * @Description:
 */
public class LendControllerMockTest extends BaseMockTest {

    @InjectMocks
    private LendController lendController;

    @Mock
    private ILendApplyService iLendApplyService;

    @Mock
    private LendApplyProxyRepository proxyRepository;

    @Mock
    private Configs configs;

    @Mock
    private LightAssetProxyService lightAssetProxyService;


    @Test
    public void test() {
        GetLendResultReq req = GetLendResultReq.builder()
                .bizSerial("biz")
                .orderNo("orderNo")
                .build();
        LendApply lendApply = new LendApply();
        lendApply.setApplyStatus(LendApplyStatus.lent);
        lendApply.setAssetBank(BankEnum.TCQZC.name());
        lendApply.setAssetProductId(BankEnum.TCQZC.name());
        Mockito.when(iLendApplyService.getByBizSerialCompatible(Mockito.anyString(), Mockito.eq(Boolean.TRUE))).thenReturn(lendApply);
        Mockito.when(proxyRepository.fetchLendRecordByLendApply(lendApply)).thenReturn(Optional.empty());
        Mockito.when(configs.getRealRiskTECodeList()).thenReturn(null);
        Mockito.doNothing().when(lightAssetProxyService).handleForSingleLentStatus(Mockito.any());
        GetLendResultResp lendResult = lendController.getLendResult(req);
        Assert.assertNotNull(lendResult);
    }
}
