package cn.caijiajia.hbloandeal.service.base;

import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

@RunWith(MockitoJUnitRunner.Silent.class)
@ActiveProfiles("local")
@Slf4j
public abstract class BaseMockSilentTest extends BaseMock {

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

}

