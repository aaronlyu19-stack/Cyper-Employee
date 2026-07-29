package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 胡彪
 * @date 2020-07-09
 */
public class FileTransferEntranceProcessTest extends BaseMockTest {

    @InjectMocks
    private FileTransferEntranceProcess fileTransferEntranceProcess;


    @Test
    public void testDoProcessCredit() {
        String key = "XISHBANK.FILE.CREDIT";
        Map<String, List<String>> config = new HashMap<>();
        config.put(key, new ArrayList<>());
        Mockito.doReturn(config).when(configs).getBankBizDecision();


        Map<String, Object> fact = new HashMap<>();
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .bank("XISHBANK")
                .lendProcess(LendProcessParam.builder().build())
                .build();
        ProcessResult processResult = fileTransferEntranceProcess.doProcess(context, lendTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(context.getFacts().size(), 0);
        Mockito.verify(configs, Mockito.times(2)).getBankBizDecision();
    }

    @Test
    public void testDoProcessLend() {
        String key = "XISHBANK.FILE.LEND";
        Map<String, List<String>> config = new HashMap<>();
        List<String> list = new ArrayList<>();
        list.add("1");
        config.put(key, list);
        Mockito.doReturn(config).when(configs).getBankBizDecision();


        Map<String, Object> fact = new HashMap<>();
        fact.put("2", "YES");
        fact.put("1", "NO");
        BizflowProcessContext context = BizflowProcessContext.builder().processInfo(ProcessInfo.builder().facts(fact).build()).build();
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.LEND)
                .bank("XISHBANK")
                .lendProcess(LendProcessParam.builder().build())
                .build();
        ProcessResult processResult = fileTransferEntranceProcess.doProcess(context, lendTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.SUCCESS);
        Assert.assertEquals(context.getFacts().size(), 2);
        Assert.assertEquals(context.getFacts().get("1").toString(), "YES");
        Mockito.verify(configs, Mockito.times(2)).getBankBizDecision();
    }

    @Test
    public void testDoProcessException() {
        LendForm lendForm = LendForm.builder().build();
        lendForm.setBank("XISHBANK");
        BizflowProcessContext context = BizflowProcessContext.builder().build();
        LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm)
                .bizSupport(BizSupportEnum.LPR_QUERY)
                .lendProcess(LendProcessParam.builder().build())
                .build();
        ProcessResult processResult = fileTransferEntranceProcess.doProcess(context, lendTransBo);
        Assert.assertEquals(processResult.getProcessExecStatus(), BizFlowStatus.PAUSED);
    }


}
