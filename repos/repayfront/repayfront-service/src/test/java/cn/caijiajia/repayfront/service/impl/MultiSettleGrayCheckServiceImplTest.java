package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.repayfront.common.enums.RepayGrayCheckMode;
import cn.caijiajia.repayfront.common.req.RepayOrderModeGrayReq;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.GrayCheckModeConfig;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.graycheckmode.MultiSettleGrayCheckServiceImpl;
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

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MultiSettleGrayCheckServiceImplTest {

    @InjectMocks
    private MultiSettleGrayCheckServiceImpl multiSettleGrayCheckService;

    @Mock
    private Configs configs;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void checkMode() {
        String expected = RepayGrayCheckMode.MULTI_SETTLE.name();
        String actual = multiSettleGrayCheckService.checkMode();
        assertEquals(expected, actual);
    }

    @Test
    void buildRepayOrderByMode() throws IOException {
        // 准备输入数据
        final RepayOrderModeGrayReq repayOrderModeGrayReq = ResourceUtil.load("repayordermodegrayreq/多期结清-单订单-多分期-包含首期.json", RepayOrderModeGrayReq.class);
        final List<StagePlanDom> stagePlanDoms = ResourceUtil.loadList("tradeorder/queryStagePlan_CH202206291000109.json", StagePlanDom.class);
        final List<RepayOrderVo> repayOrderVoList = repayOrderModeGrayReq.getRepayOrderVoList();
        final RepayOrderVo repayOrderSource = repayOrderVoList.get(0);
        final Map<String, List<StagePlanDom>> stagePlanDomGroup = stagePlanDoms.stream().collect(Collectors.groupingBy(StagePlanDom::getOrderNo));

        // 配置Mock行为
        GrayCheckModeConfig grayCheckModeConfig = mock(GrayCheckModeConfig.class);
        when(configs.getGrayCheckModeConfig()).thenReturn(grayCheckModeConfig);
        when(grayCheckModeConfig.isPrintLog()).thenReturn(true);

        // 执行测试方法
        RepayOrderVo result = multiSettleGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);

        // 验证结果
        assertNotNull(result);
        assertEquals(repayOrderSource, result);
        verify(configs).getGrayCheckModeConfig();
        verify(grayCheckModeConfig).isPrintLog();
    }

    @Test
    void buildRepayOrderByMode_StagePlanDomsIsEmpty() {
        // 准备输入数据
        RepayOrderVo repayOrderSource = new RepayOrderVo();
        Map<String, List<StagePlanDom>> stagePlanDomGroup = new HashMap<>();

        // 执行测试方法并验证期望的异常
        assertThrows(RepayFrontBizException.class, () -> {
            multiSettleGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);
        });
    }

    @Test
    void buildRepayOrderByMode_MaxStagePlanDomIsNull() {
        // 准备输入数据
        RepayOrderVo repayOrderSource = new RepayOrderVo();
        Map<String, List<StagePlanDom>> stagePlanDomGroup = new HashMap<>();

        List<StagePlanDom> stagePlanDoms = new ArrayList<>();
        StagePlanDom stagePlanDom1 = new StagePlanDom(); // currStage为空
        StagePlanDom stagePlanDom2 = new StagePlanDom();
        stagePlanDom2.setCurrStage(2);
        stagePlanDoms.add(stagePlanDom1);
        stagePlanDoms.add(stagePlanDom2);
        stagePlanDomGroup.put("orderNo", stagePlanDoms);

        // 执行测试方法并验证期望的异常
        assertThrows(RepayFrontBizException.class, () -> {
            multiSettleGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);
        });
    }

    @Test
    void buildRepayOrderByMode_MinStagePlanDomIsNull() {
        // 准备输入数据
        RepayOrderVo repayOrderSource = new RepayOrderVo();
        Map<String, List<StagePlanDom>> stagePlanDomGroup = new HashMap<>();

        List<StagePlanDom> stagePlanDoms = new ArrayList<>();
        StagePlanDom stagePlanDom1 = new StagePlanDom();
        stagePlanDom1.setCurrStage(1);
        StagePlanDom stagePlanDom2 = new StagePlanDom(); // currStage为空
        stagePlanDoms.add(stagePlanDom1);
        stagePlanDoms.add(stagePlanDom2);
        stagePlanDomGroup.put("orderNo", stagePlanDoms);

        // 执行测试方法并验证期望的异常
        assertThrows(RepayFrontBizException.class, () -> {
            multiSettleGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);
        });
    }

    @Test
    void buildRepayOrderByMode_MaxOrMinStagePlanVoNotExist() {
        // 准备输入数据
        RepayOrderVo repayOrderSource = new RepayOrderVo();
        Map<String, List<StagePlanDom>> stagePlanDomGroup = new HashMap<>();

        List<StagePlanVo> stagePlanVos = new ArrayList<>();
        StagePlanVo stagePlanVo1 = new StagePlanVo();
        stagePlanVo1.setStageNo(3); // 与最大或最小期数不匹配
        StagePlanVo stagePlanVo2 = new StagePlanVo();
        stagePlanVo2.setStageNo(4);
        stagePlanVos.add(stagePlanVo1);
        stagePlanVos.add(stagePlanVo2);
        repayOrderSource.setStagePlanVos(stagePlanVos);

        List<StagePlanDom> stagePlanDoms = new ArrayList<>();
        StagePlanDom stagePlanDom1 = new StagePlanDom();
        stagePlanDom1.setCurrStage(1);
        StagePlanDom stagePlanDom2 = new StagePlanDom();
        stagePlanDom2.setCurrStage(2);
        stagePlanDoms.add(stagePlanDom1);
        stagePlanDoms.add(stagePlanDom2);
        stagePlanDomGroup.put("orderNo", stagePlanDoms);

        // 执行测试方法并验证期望的异常
        assertThrows(RepayFrontBizException.class, () -> {
            multiSettleGrayCheckService.buildRepayOrderByMode(repayOrderSource, stagePlanDomGroup);
        });
    }
}