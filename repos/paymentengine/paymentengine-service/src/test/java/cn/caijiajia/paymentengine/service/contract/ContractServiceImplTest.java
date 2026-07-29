package cn.caijiajia.paymentengine.service.contract;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.ContractStatusEnum;
import cn.caijiajia.paymentengine.common.enums.RealNameStatusEnum;
import cn.caijiajia.paymentengine.common.request.CreatedContractReq;
import cn.caijiajia.paymentengine.common.request.RealNameCreateCardContract;
import cn.caijiajia.paymentengine.domain.bo.contract.CardContractBo;
import cn.caijiajia.paymentengine.domain.bo.contract.ContractTrans;
import cn.caijiajia.paymentengine.feign.impl.ContractSignFeignClient;
import cn.caijiajia.paymentengine.service.contract.impl.ContractServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/11 13:49
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class ContractServiceImplTest {

    @InjectMocks
    private ContractServiceImpl contractService;
    @Mock
    private ContractSignFeignClient contractSignFeignClient;
    @Mock
    private IContractTransService contractTransService;

    @Test
    public void test(){
        Mockito.when(contractSignFeignClient.commonContract(Mockito.any())).thenReturn(null);
        contractService.createdContract(CreatedContractReq.builder().build());
        HashMap<String, Object> objectObjectHashMap = Maps.newHashMap();
        objectObjectHashMap.put("sdf","sdfsdf");
        contractService.createdContract(CreatedContractReq.builder().sceneParamMap(objectObjectHashMap).build());

        ContractCreatedRespV2 contractCreatedRespV2 = new ContractCreatedRespV2();
        ContractCreatedRespV2.SnapshotResp snapshotResp = new ContractCreatedRespV2.SnapshotResp();
        snapshotResp.setBizSerial("sdfsfsd");
        contractCreatedRespV2.setSnapshotRespList(Lists.newArrayList(snapshotResp));
        Mockito.when(contractSignFeignClient.commonContract(Mockito.any())).thenReturn(contractCreatedRespV2);
        contractService.createdContract(CreatedContractReq.builder().build());


        Mockito.when(contractSignFeignClient.commonContractV2(Mockito.any())).thenReturn(null);;
        Mockito.when(contractTransService.insert(Mockito.any())).thenReturn(Boolean.TRUE);

        Map<String,Object> map = Maps.newHashMap();
        map.put(CommonConst.R_C,"hb");

        contractService.createCardContract(CardContractBo.builder().extInfo(map).cardId("asdgfawergq3dasd231332rd").cardNo("222222222222222222").realNameFinished(Boolean.TRUE).build());

        map.put(CommonConst.APP_MARKET,"IOS");
        map.put(CommonConst.IV,"3423423");
        map.put(CommonConst.OPERATION_SYSTEM,"O");
        contractService.createCardContract(CardContractBo.builder().extInfo(map).cardId("asdgfawergq3dasd231332rd").cardNo("222222222222222222").realNameFinished(Boolean.FALSE).build());
        contractService.createCardContract(CardContractBo.builder().extInfo(map).cardId("asdgfawergq3dasd231332rd").cardNo("222222222222222222").realNameFinished(Boolean.TRUE).build());

        contractService.createCardContract(CardContractBo.builder().extInfo(map).cardId("asdgfawergq3dasd231332rd").cardNo("222222222222222222").cardChannel(Function.BALANCE_TRANSFER.name()).realNameFinished(Boolean.TRUE).build());
        contractService.createCardContract(CardContractBo.builder().extInfo(map).cardId("asdgfawergq3dasd231332rd").cardNo("222222222222222222").cardChannel(Function.PPD.name()).realNameFinished(Boolean.TRUE).build());



        Mockito.when(contractTransService.selectByUid(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(null);
        contractService.realNameCreateCardContract(RealNameCreateCardContract.builder().identificationNo("sdfsdf").channel("hb").uid("234234").realNameStatus(RealNameStatusEnum.FAILURE).build());

        ContractTrans tContractTrans = new ContractTrans();
        tContractTrans.setUid("12312");
        tContractTrans.setContractStatus(ContractStatusEnum.PROCESSING);

        Mockito.when(contractTransService.selectByUid(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList(tContractTrans));
        Mockito.doNothing().when(contractTransService).updByTransSerial(Mockito.any(),Mockito.any());
        contractService.realNameCreateCardContract(RealNameCreateCardContract.builder().identificationNo("sdfsdf").channel("hb").uid("234234").realNameStatus(RealNameStatusEnum.FAILURE).build());

        Mockito.when(contractTransService.selectByUid(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList());
        Mockito.doNothing().when(contractTransService).updByTransSerial(Mockito.any(),Mockito.any());
        contractService.realNameCreateCardContract(RealNameCreateCardContract.builder().identificationNo("sdfsdf").channel("hb").uid("234234").realNameStatus(RealNameStatusEnum.SUCCESS).build());



    }
}
