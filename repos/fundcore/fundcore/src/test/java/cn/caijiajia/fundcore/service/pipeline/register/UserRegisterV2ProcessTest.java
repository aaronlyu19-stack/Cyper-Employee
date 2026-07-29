package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.MockDataBuilder;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.common.impl.FenqileOperatorDataBaseService;
import cn.caijiajia.fundcore.service.fundcore.register.CommonUserRegisterService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class UserRegisterV2ProcessTest extends BaseMockTest {

    @InjectMocks
    private UserRegisterV2Process process;

    @Mock
    private CommonUserRegisterService commonUserRegisterService;

    @Mock
    private SequenceUtil sequenceUtil;

    @Mock
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Mock
    private FenqileOperatorDataBaseService operatorDataBaseService;

    @Test
    public void testDoProcess() {
        LendProcessParam processParam = LendProcessParam.builder().registerNo("111").build();
        LendTransBo lendTransBo = LendTransBo.builder().bank("bank")
                .lendProcess(processParam).lendForm(new LendForm()).build();

        when(sequenceUtil.getSeqNo("bank", BizSupportEnum.REGISTER)).thenReturn("1111");
        when(commonUserRegisterService.userRegister(lendTransBo)).thenReturn(null);

        ProcessContext<LendTransBo> context = new MockDataBuilder.InnerProcessContext(new ProcessInfo());
        process.doProcess(context,lendTransBo);
        Mockito.verify(commonUserRegisterService,times(1)).userRegister(lendTransBo);

        //测试success
        UserRegisterResult result = UserRegisterResult.builder().status(StatusEnum.SUCCESS).code("code").build();
        when(commonUserRegisterService.userRegister(lendTransBo)).thenReturn(result);
        when(operatorDataBaseFactory.findConcreteService(lendTransBo.getBank())).thenReturn(operatorDataBaseService);
        Mockito.doNothing().when(operatorDataBaseService).doHandleSpecificResult(Mockito.any(ProcessContext.class), Mockito.any(UserRegisterResult.class), any(TransCodeEnum.class));
        process.doProcess(context,lendTransBo);
        Mockito.verify(commonUserRegisterService,times(2)).userRegister(lendTransBo);

        //测试fail
        UserRegisterResult failResult = UserRegisterResult.builder().status(StatusEnum.FAIL).code("code").build();
        when(commonUserRegisterService.userRegister(lendTransBo)).thenReturn(failResult);
        when(operatorDataBaseFactory.findConcreteService(lendTransBo.getBank())).thenReturn(operatorDataBaseService);
        Mockito.doNothing().when(operatorDataBaseService).doHandleSpecificResult(Mockito.any(ProcessContext.class), Mockito.any(UserRegisterResult.class), any(TransCodeEnum.class));
        process.doProcess(context,lendTransBo);
        Mockito.verify(commonUserRegisterService,times(3)).userRegister(lendTransBo);

        try {
            when(commonUserRegisterService.userRegister(lendTransBo)).thenThrow(new RuntimeException());
            process.doProcess(context,lendTransBo);
        }catch (Exception e){}

        lendTransBo.setLendProcess(null);
        process.doProcess(context,lendTransBo);
    }
}