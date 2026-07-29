package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.filetransform.FileReTransResultBo;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.context.ApplicationContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

public class AbbreviationExecutorMapperTest extends BaseMockTest {

    @InjectMocks
    AbbreviationExecutorMapper service;
    @Mock
    private ApplicationContext applicationContext;


    @Test
    public void refresh() {
        Map<String, FileTransExecutor> beansOfType = new HashMap<>();
        FileTransExecutor fileTransExecutor = new FileTransExecutor() {
            @Override
            public FileReTransResultBo exec(Object e) {
                return null;
            }
        };
        beansOfType.put("sss", fileTransExecutor);
        doReturn(beansOfType).when(applicationContext).getBeansOfType(any());
        service.refresh();
    }
}