package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingRepayReconAgentAdapterTest extends BaseMockTest {

    @InjectMocks
    ClearingRepayReconAgentAdapter service;
    @Mock
    private ClearingRepayReconAgent clearingRepayReconAgent;


    @Test
    public void handleMargin() {
        doNothing().when(clearingRepayReconAgent).handle(anyList(), any());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, "1");
        service.handleMargin(jsonObject, ClearingRepayLabelEnum.COMPENSATORY);
    }
}