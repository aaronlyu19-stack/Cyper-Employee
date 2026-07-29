package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.TransTagEnum;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.OneClickBindCardApplyBo;
import cn.caijiajia.paymentengine.domain.context.OneClickBindCardContext;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.contract.IContractService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/08/13 20:14
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class OneClickBindCardP070020V1ServiceImplTest {

    @InjectMocks
    private OneClickBindCardP070020V1ServiceImpl oneClickBindCardP070020V1Service;
    @Mock
    private ICardTransService cardTransService;
    @Mock
    private IContractService contractService;
    @Mock
    private CustomerCenterFeignClient customerCenterFeignClient;


    @Test
    public void jtest(){
        Mockito.when(cardTransService.getByTransSerial(Mockito.any())).thenReturn(CardTrans.builder().systemNo(Function.BALANCE_TRANSFER).transStatus(TransStatus.SUCCESS).build());
        oneClickBindCardP070020V1Service.process(OneClickBindCardContext.builder().oneClickBindCardApplyBo(OneClickBindCardApplyBo.builder().build()).build());

        Mockito.when(cardTransService.getByTransSerial(Mockito.any())).thenReturn(CardTrans.builder().transStatus(TransStatus.PROCESSING).transTag(TransTagEnum.SIGN_FAILED).build());
        oneClickBindCardP070020V1Service.process(OneClickBindCardContext.builder().oneClickBindCardApplyBo(OneClickBindCardApplyBo.builder().build()).build());

        Mockito.when(cardTransService.getByTransSerial(Mockito.any())).thenReturn(CardTrans.builder().transStatus(TransStatus.PROCESSING).transTag(TransTagEnum.SIGN_FAILED).build());
        oneClickBindCardP070020V1Service.process(OneClickBindCardContext.builder().oneClickBindCardApplyBo(OneClickBindCardApplyBo.builder().build()).build());

        Mockito.when(customerCenterFeignClient.createCard(Mockito.any())).thenReturn(CardPutResp.builder().cardId("TransStatus.PROCESSIN").build());
        Mockito.doNothing().when(contractService).createCardContract(Mockito.any());
        oneClickBindCardP070020V1Service.process(OneClickBindCardContext.builder().oneClickBindCardApplyBo(OneClickBindCardApplyBo.builder().build()).build());

        Mockito.when(customerCenterFeignClient.createCard(Mockito.any())).thenReturn(CardPutResp.builder().cardId("").build());
        Mockito.doNothing().when(contractService).createCardContract(Mockito.any());
        oneClickBindCardP070020V1Service.process(OneClickBindCardContext.builder().oneClickBindCardApplyBo(OneClickBindCardApplyBo.builder().build()).build());



    }
}
