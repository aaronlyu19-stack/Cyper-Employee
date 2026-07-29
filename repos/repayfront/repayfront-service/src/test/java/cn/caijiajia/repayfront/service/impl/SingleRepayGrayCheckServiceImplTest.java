package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.repayfront.common.enums.RepayGrayCheckMode;
import cn.caijiajia.repayfront.common.req.RepayOrderModeGrayReq;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.common.vo.RefusedRepayPlanVo;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.GrayCheckModeConfig;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.graycheckmode.SingleRepayGrayCheckServiceImpl;
import cn.caijiajia.repayfront.util.FiledUtil;
import cn.caijiajia.repayfront.util.ResourceUtil;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SingleRepayGrayCheckServiceImplTest {

    @InjectMocks
    private SingleRepayGrayCheckServiceImpl singleRepayGrayCheckService;

    @Mock
    private Configs configs;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        FiledUtil.setSuperField("modelMapper", singleRepayGrayCheckService, new ModelMapper());
    }

    @Test
    void checkMode() {
        String expectedMode = RepayGrayCheckMode.SINGLE_REPAY.name();
        String actualMode = singleRepayGrayCheckService.checkMode();
        assertEquals(expectedMode, actualMode, "The checkMode method should return SINGLE_REPAY");
    }

    @Test
    void buildRepayOrderByMode() throws IOException {
        final RepayOrderModeGrayReq repayOrderModeGrayReq = ResourceUtil.load("repayordermodegrayreq/单期还款-单订单-多分期-包含首期.json", RepayOrderModeGrayReq.class);
        final List<StagePlanDom> stagePlanDoms = ResourceUtil.loadList("tradeorder/queryStagePlan_CH202206291000109.json", StagePlanDom.class);
        final List<RepayOrderVo> repayOrderVoList = repayOrderModeGrayReq.getRepayOrderVoList();
        final RepayOrderVo repayOrderSource = repayOrderVoList.get(0);
        final Map<String, List<StagePlanDom>> stagePlanDomGroup = stagePlanDoms.stream().collect(Collectors.groupingBy(StagePlanDom::getOrderNo));

        // Configure mocks
        GrayCheckModeConfig grayCheckModeConfig = new GrayCheckModeConfig();
        when(configs.getGrayCheckModeConfig()).thenReturn(grayCheckModeConfig);

        // Execute the test
        RepayOrderVo result = singleRepayGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);

        // Verify the result
        assertNotNull(result, "The buildRepayOrderByMode method should return a non-null result");
        assertEquals(1, result.getStagePlanVos().size(), "The buildRepayOrderByMode method should return a result with one stage plan VO");
        assertEquals(1, result.getStagePlanVos().get(0).getStageNo(), "The buildRepayOrderByMode method should return the stage plan with stage no. 1");

        // Verify interactions with mocks
        verify(configs).getGrayCheckModeConfig();
        verifyNoMoreInteractions(configs);
    }

    @Test
    void buildRepayOrderByModeWithEmptyStagePlanDoms() {
        // Prepare input data
        RepayOrderVo repayOrderSource = new RepayOrderVo();
        Map<String, List<StagePlanDom>> stagePlanDomGroup = new HashMap<>();

        // Execute the test and verify the exception
        assertThrows(RepayFrontBizException.class, () -> {
            singleRepayGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);
        }, "The buildRepayOrderByMode method should throw a RepayFrontBizException when stagePlanDoms is empty");
    }

    @Test
    void buildRepayOrderByModeWithNullStagePlanDom() {
        // Prepare input data
        RepayOrderVo repayOrderSource = new RepayOrderVo();
        Map<String, List<StagePlanDom>> stagePlanDomGroup = new HashMap<>();
        List<StagePlanDom> stagePlanDoms = new ArrayList<>();

        stagePlanDoms.add(null);

        stagePlanDomGroup.put("orderNo1", stagePlanDoms);

        // Execute the test and verify the exception
        assertThrows(RepayFrontBizException.class, () -> {
            singleRepayGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);
        }, "The buildRepayOrderByMode method should throw a RepayFrontBizException when stagePlanDoms contains null");
    }

}