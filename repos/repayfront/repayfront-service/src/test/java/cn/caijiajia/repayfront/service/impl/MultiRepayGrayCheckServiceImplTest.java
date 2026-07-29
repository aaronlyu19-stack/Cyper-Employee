package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.repayfront.common.enums.RepayGrayCheckMode;
import cn.caijiajia.repayfront.common.req.RepayOrderModeGrayReq;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.GrayCheckModeConfig;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.graycheckmode.MultiRepayGrayCheckServiceImpl;
import cn.caijiajia.repayfront.util.FiledUtil;
import cn.caijiajia.repayfront.util.ResourceUtil;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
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
import static org.mockito.Mockito.when;

class MultiRepayGrayCheckServiceImplTest {

    @InjectMocks
    private MultiRepayGrayCheckServiceImpl multiRepayGrayCheckService;

    @Mock
    private Configs configs;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        FiledUtil.setSuperField("modelMapper", multiRepayGrayCheckService, new ModelMapper());
    }

    @Test
    void checkMode() {
        String expected = RepayGrayCheckMode.MULTI_REPAY.name();
        String actual = multiRepayGrayCheckService.checkMode();
        assertEquals(expected, actual);
    }

    @Test
    void buildRepayOrderByMode() throws IOException {
        // 创建测试数据
        final RepayOrderModeGrayReq repayOrderModeGrayReq = ResourceUtil.load("repayordermodegrayreq/多期还款-单订单-多分期-包含首期.json", RepayOrderModeGrayReq.class);
        final List<StagePlanDom> stagePlanDoms = ResourceUtil.loadList("tradeorder/queryStagePlan_CH202206291000109.json", StagePlanDom.class);
        final List<RepayOrderVo> repayOrderVoList = repayOrderModeGrayReq.getRepayOrderVoList();
        final Map<String, List<StagePlanDom>> stagePlanDomGroup = stagePlanDoms.stream().collect(Collectors.groupingBy(StagePlanDom::getOrderNo));

        // 配置Mock行为
        GrayCheckModeConfig grayCheckModeConfig = new GrayCheckModeConfig();
        grayCheckModeConfig.setPrintLog(true);
        when(configs.getGrayCheckModeConfig()).thenReturn(grayCheckModeConfig);

        // 执行测试方法
        RepayOrderVo result = multiRepayGrayCheckService.buildRepayOrderByMode(repayOrderVoList.get(0), stagePlanDomGroup);

        // 验证结果
        assertNotNull(result);
        assertEquals("CH202206291000109", result.getOrderNo());
        List<StagePlanVo> stagePlanVos = result.getStagePlanVos();
        assertNotNull(stagePlanVos);
        assertFalse(stagePlanVos.isEmpty());
        assertEquals(11, stagePlanVos.size());
        assertEquals(1, stagePlanVos.get(0).getStageNo());

    }

    @Test
    void buildRepayOrderByMode_WithEmptyStagePlanDoms() {
        RepayOrderVo repayOrderSource = new RepayOrderVo();
        repayOrderSource.setOrderNo("order123");

        Map<String, List<StagePlanDom>> stagePlanDomGroup = new HashMap<>();

        Exception exception = assertThrows(RepayFrontBizException.class, () -> {
            multiRepayGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);
        });

        assertEquals(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR.getMsg(), exception.getMessage());
    }

    @Test
    void buildRepayOrderByMode_WithNullMaxStagePlanDom() {
        RepayOrderVo repayOrderSource = new RepayOrderVo();
        repayOrderSource.setOrderNo("order123");

        List<StagePlanDom> stagePlanDoms = new ArrayList<>();
        StagePlanDom stagePlanDom1 = new StagePlanDom();
        // currStage为空时,应该抛出异常
        stagePlanDoms.add(stagePlanDom1);

        Map<String, List<StagePlanDom>> stagePlanDomGroup = new HashMap<>();
        stagePlanDomGroup.put("order123", stagePlanDoms);

        Exception exception = assertThrows(RepayFrontBizException.class, () -> {
            multiRepayGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);
        });

        assertEquals(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR.getMsg(), exception.getMessage());
    }

    @Test
    void buildRepayOrderByMode_WithSingleStagePlanVo() {
        RepayOrderVo repayOrderSource = new RepayOrderVo();
        repayOrderSource.setOrderNo("order123");

        List<StagePlanDom> stagePlanDoms = new ArrayList<>();
        StagePlanDom stagePlanDom1 = new StagePlanDom();
        stagePlanDom1.setCurrStage(1);
        stagePlanDoms.add(stagePlanDom1);

        Map<String, List<StagePlanDom>> stagePlanDomGroup = new HashMap<>();
        stagePlanDomGroup.put("order123", stagePlanDoms);

        List<StagePlanVo> stagePlanVos = new ArrayList<>();
        StagePlanVo stagePlanVo = new StagePlanVo();
        stagePlanVo.setStageNo(1);
        stagePlanVos.add(stagePlanVo);
        repayOrderSource.setStagePlanVos(stagePlanVos);

        Exception exception = assertThrows(RepayFrontBizException.class, () -> {
            multiRepayGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);
        });

        assertEquals(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR.getMsg(), exception.getMessage());
    }
}