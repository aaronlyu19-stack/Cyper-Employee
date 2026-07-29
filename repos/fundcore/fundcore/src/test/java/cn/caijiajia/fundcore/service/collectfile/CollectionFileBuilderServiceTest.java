package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class CollectionFileBuilderServiceTest extends BaseMockTest {

    @InjectMocks
    private CollectionFileBuilderService collectionFileBuilderService;
    @Test
    public void builderV2() {
        collectionFileBuilderService.builderV2(new LendTransBo(), new JSONObject(), new ArrayList<>());
    }

    @Test
    public void builder() {
        collectionFileBuilderService.builder(new LendTransBo(), new JSONObject());
    }

    @Test
    public void getFileName() {
        collectionFileBuilderService.getFileName(new LendTransBo(), new JSONObject());
    }
}