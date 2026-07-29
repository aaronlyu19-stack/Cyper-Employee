package cn.caijiajia.feecalculator.service.configs;

import cn.caijiajia.feecalculator.service.Configs;
import org.junit.Before;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class FundConfigsServiceTest {

    @Mock
    private Configs configs;
    @InjectMocks
    private FundConfigsService fundConfigsService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

}