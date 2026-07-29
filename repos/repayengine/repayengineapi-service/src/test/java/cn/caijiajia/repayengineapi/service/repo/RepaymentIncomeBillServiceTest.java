package cn.caijiajia.repayengineapi.service.repo;

import cn.caijiajia.repayengineapi.bo.RepaymentIncomeBill;
import cn.caijiajia.repayengineapi.utils.ConvertUtil;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/25 15:03
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepaymentIncomeBillServiceTest {

    @InjectMocks
    private RepaymentIncomeBillService repaymentIncomeBillService;


    @Test
    public void batchSaveIncomeBill(){
        try {
            Mockito.when(ConvertUtil.convert(Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList());
            repaymentIncomeBillService.batchSaveIncomeBill(Lists.newArrayList(RepaymentIncomeBill.builder().assetBank("banK").build()));

        } catch (Exception e){

        }

    }

}


