package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.UserIdentifyCheckResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.IdentifyCheckService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;


public class AddEmergencyProcessTest extends BaseMockTest {


    @InjectMocks
    private AddEmergencyProcess process;

    @Mock
    private IdentifyCheckService service;

    @Test
    public void testDoProcess() {
        List<JSONObject> verifyRes = new ArrayList<>();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("item","contact_verify");
        jsonObject.put("is_verify",false);
        verifyRes.add(jsonObject);
        LendTransBo lendTransBo = LendTransBo.builder()
                .lendProcess(LendProcessParam.builder()
                        .identifyCheckResult(UserIdentifyCheckResult.builder()
                                .verifyRes(verifyRes)
                                .build())
                        .build())
                .build();

        ProcessContext<LendTransBo> context = null;
        process.doProcess(context,lendTransBo);

        when(service.addEmergencyContact(lendTransBo)).thenReturn(UserIdentifyCheckResult.builder().status(StatusEnum.SUCCESS).build());
        jsonObject.put("is_verify",true);
        verifyRes.add(jsonObject);
        process.doProcess(context,lendTransBo);

        when(service.addEmergencyContact(lendTransBo)).thenReturn(UserIdentifyCheckResult.builder().status(StatusEnum.FAIL).build());
        process.doProcess(context,lendTransBo);

        try {
            when(service.addEmergencyContact(lendTransBo)).thenThrow(new RuntimeException());
            process.doProcess(context,lendTransBo);
        }catch (Exception e){

        }
    }
}