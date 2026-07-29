package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.FenqileUploadFileResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.MockDataBuilder;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static cn.caijiajia.fundcore.service.pipeline.upload.UploadFileProcess.FACEING;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class UploadFileProcessTest extends BaseMockTest {

    @InjectMocks
    private UploadFileProcess process;
    @Mock
    private UploadDataService uploadDataService;

    @Test
    public void testDoProcess() {
        LendForm lendForm = new LendForm();
        lendForm.setBank("bank");
        LendTransBo lendTransBo = LendTransBo.builder()
                .lendProcess(LendProcessParam.builder().idCard("idcard").custName("custname").build())
                .lendForm(lendForm).build();

        ProcessContext context = new MockDataBuilder.InnerProcessContext(new ProcessInfo());

        FenqileUploadFileResult successResult = FenqileUploadFileResult.builder().status(StatusEnum.SUCCESS).build();
        when(uploadDataService.uploadDataForFenqile(any(), any(),any())).thenReturn(successResult);
        process.doProcess(context,lendTransBo);

    }
}