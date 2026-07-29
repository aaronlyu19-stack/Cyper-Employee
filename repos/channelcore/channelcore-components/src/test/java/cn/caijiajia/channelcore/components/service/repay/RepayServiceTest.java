package cn.caijiajia.channelcore.components.service.repay;

import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.UserLendInfoBO;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class RepayServiceTest {

    private RepayService repayService;
    private LendDbService lendDbServiceMock;

    @BeforeEach
    void setUp() {
        repayService = new RepayService();
        lendDbServiceMock = mock(LendDbService.class);
    }

    /**
     * TC01: repayOrderInfoBoList 为空
     */
    @Test
    void testEnhanceOrderInfo_EmptyOrderList() {
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepayOrderInfoBoList(Collections.emptyList());

        repayService.enhanceOrderInfo(repayApplyBo);

        verify(lendDbServiceMock, never()).findOneByOrderNo(anyString());
    }

    /**
     * TC02: findOneByOrderNo 返回 null
     */
    @Test
    void testEnhanceOrderInfo_LendOrderNotFound() {
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        RepayOrderInfoBo orderInfoBo = new RepayOrderInfoBo();
        orderInfoBo.setOrderNo("ORDER123");
        repayApplyBo.setRepayOrderInfoBoList(Collections.singletonList(orderInfoBo));

        when(lendDbServiceMock.findOneByOrderNo("ORDER123")).thenReturn(null);

        repayService.enhanceOrderInfo(repayApplyBo);

        verify(lendDbServiceMock).findOneByOrderNo("ORDER123");
        // repayResultBo 可能为 null，不会抛异常
    }

    /**
     * TC03: LendOrderExt.getRequestInfo() 为 null
     */
    @Test
    void testEnhanceOrderInfo_RequestInfoNull() {
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        RepayOrderInfoBo orderInfoBo = new RepayOrderInfoBo();
        orderInfoBo.setOrderNo("ORDER123");
        repayApplyBo.setRepayOrderInfoBoList(Collections.singletonList(orderInfoBo));

        LendOrderExt lendOrderExt = new LendOrderExt();
        when(lendDbServiceMock.findOneByOrderNo("ORDER123")).thenReturn(lendOrderExt);

        repayService.enhanceOrderInfo(repayApplyBo);

        // 不会设置任何字段
        verify(lendDbServiceMock).findOneByOrderNo("ORDER123");
    }

    /**
     * TC04: LendApplyInfoBo.getUserLendInfo() 为 null
     */
    @Test
    void testEnhanceOrderInfo_UserLendInfoNull() {
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        RepayOrderInfoBo orderInfoBo = new RepayOrderInfoBo();
        orderInfoBo.setOrderNo("ORDER123");
        repayApplyBo.setRepayOrderInfoBoList(Collections.singletonList(orderInfoBo));
        repayApplyBo.setRepayResultBo(new RepayResultBo());

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setRequestInfo("{}"); // 空 JSON

        when(lendDbServiceMock.findOneByOrderNo("ORDER123")).thenReturn(lendOrderExt);

        repayService.enhanceOrderInfo(repayApplyBo);

        // 不会设置 jointLoan/assetBank/assetId
        assertThat(repayApplyBo.getRepayResultBo().getJointLoan()).isNull();
        assertThat(repayApplyBo.getRepayResultBo().getAssetBank()).isNull();
        assertThat(repayApplyBo.getRepayResultBo().getAssetId()).isNull();
    }

    /**
     * TC05: 所有数据完整，正常赋值
     */
    @Test
    void testEnhanceOrderInfo_SuccessfulEnhancement() {
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        RepayOrderInfoBo orderInfoBo = new RepayOrderInfoBo();
        orderInfoBo.setOrderNo("ORDER123");
        repayApplyBo.setRepayOrderInfoBoList(Collections.singletonList(orderInfoBo));
        repayApplyBo.setRepayResultBo(new RepayResultBo());

        UserLendInfoBO userLendInfoBO = new UserLendInfoBO();
        userLendInfoBO.setAssetBank("ABC Bank");
        userLendInfoBO.setAssetId("ASSET123");

        LendApplyInfoBo lendApplyInfoBo = new LendApplyInfoBo();
        lendApplyInfoBo.setUserLendInfo(userLendInfoBO);

        String requestInfo = JSON.toJSONString(lendApplyInfoBo);

        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setRequestInfo(requestInfo);

        when(lendDbServiceMock.findOneByOrderNo("ORDER123")).thenReturn(lendOrderExt);

        repayService.enhanceOrderInfo(repayApplyBo);

        // 验证字段是否正确设置
        assertThat(repayApplyBo.getRepayResultBo().getAssetBank()).isEqualTo("ABC Bank");
        assertThat(repayApplyBo.getRepayResultBo().getAssetId()).isEqualTo("ASSET123");
    }
}
