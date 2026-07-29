package cn.caijiajia.paymentengine.service.contract;

import cn.caijiajia.paymentengine.common.enums.ContractStatusEnum;
import cn.caijiajia.paymentengine.domain.bo.contract.ContractTrans;
import cn.caijiajia.paymentengine.repository.dto.TContractTrans;
import cn.caijiajia.paymentengine.repository.master.TContractTransMapper;
import cn.caijiajia.paymentengine.service.contract.impl.ContractTransServiceImpl;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/07/10 18:30
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class ContractTransServiceImplTest {

    @InjectMocks
    private ContractTransServiceImpl contractTransService;
    @Mock
    private TContractTransMapper contractTransMapper;
    @Mock
    private ModelMapper modelMapper;


    @Test
    public void jTest(){
        Mockito.when(modelMapper.map(Mockito.any(),Mockito.any())).thenReturn(1);
        Mockito.when(contractTransMapper.insert(Mockito.any())).thenReturn(1);

        contractTransService.insert(ContractTrans.builder().build());

        Mockito.when(contractTransMapper.updateByExampleSelective(Mockito.any(),Mockito.any())).thenReturn(1);
        contractTransService.updateByContractSerial("contractSerial",ContractTrans.builder().build());

        TContractTrans tContractTrans = new TContractTrans();
        tContractTrans.setUid("12312");
        tContractTrans.setContractStatus("PROCESSING");

        Mockito.when(contractTransMapper.selectByExample(Mockito.any())).thenReturn(null);
        contractTransService.selectByUid("contractSerial","2342135213", Lists.newArrayList(ContractStatusEnum.PROCESSING),"hb");
        contractTransService.selectByTransSerialList(Lists.newArrayList("2222222222222222"));


         Mockito.when(contractTransMapper.selectByExample(Mockito.any())).thenReturn(Lists.newArrayList(tContractTrans));
        contractTransService.selectByUid("contractSerial","2342135213", Lists.newArrayList(ContractStatusEnum.PROCESSING),"hb");
        contractTransService.selectByTransSerialList(Lists.newArrayList("2222222222222222"));

        Mockito.when(contractTransMapper.updateByExampleSelective(Mockito.any(),Mockito.any())).thenReturn(1);
        contractTransService.updByTransSerial("contractSerial",ContractTrans.builder().build());


        contractTransService.selectForShardingJob(10,1,ContractStatusEnum.PROCESSING);



    }

}
