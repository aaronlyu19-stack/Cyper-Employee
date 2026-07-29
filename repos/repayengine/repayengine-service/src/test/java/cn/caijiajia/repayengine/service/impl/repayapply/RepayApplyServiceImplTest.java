package cn.caijiajia.repayengine.service.impl.repayapply;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyExample;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengine.repository.slaveMapper.TRepayApplySlaveMapper;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.HBaseQueryConfig;
import cn.caijiajia.repayengine.service.hbase.HBaseService;
import cn.caijiajia.repayengine.service.repay.IRepayArchUserService;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static javax.management.Query.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/03/04 14:01
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplyServiceImplTest {

    @InjectMocks
    private RepayApplyServiceImpl repayApplyService;

    @Mock
    private TRepayApplyMapper tRepayApplyMapper;

    @Mock
    private TRepayApplySlaveMapper tRepayApplySlaveMapper;

    @Mock
    private Configs configs;

    @Mock
    private TRepayApplyStagePlanItemMapper tRepayApplyStagePlanItemMapper;

    @Mock
    private HBaseService hBaseService;

    @Mock
    private IRepayArchUserService repayArchUserService;

    @Mock
    private ModelMapper modelMapper;

    private List<TRepayApply> mockRepayApplyList;
    private QueryRepayApplyDef mockQueryDef;

    @Test
    public void dealRepayExceptionData(){

        //查询无数据分支
        repayApplyService.dealRepayExceptionData(20,18, Lists.newArrayList("INIT","PRE_DEDUCT"),10);

        //查询有数据分支
        repayApplyService.dealRepayExceptionData(2,1, Lists.newArrayList("INIT","PRE_DEDUCT"),1);
    }

    @Before
    public void setUp() {
        // 初始化测试数据
        mockRepayApplyList = new ArrayList<>();
        TRepayApply repayApply1 = new TRepayApply();
        repayApply1.setId(1L);
        repayApply1.setUid("USER123");
        repayApply1.setRepayApplyNo("APPLY001");
        repayApply1.setRepayAmount(1000);
        repayApply1.setRepayStatus(RepayStatus.SUCCESS.name());
        repayApply1.setRepayType(RepayCategory.STAGE.name());
        repayApply1.setRepayWay(RepayWay.AUTO_DEDUCT.name());
        repayApply1.setCreateAt(new Date());
        repayApply1.setExtField("{\"key\":\"value\"}");
        mockRepayApplyList.add(repayApply1);

        TRepayApply repayApply2 = new TRepayApply();
        repayApply2.setId(2L);
        repayApply2.setUid("USER123");
        repayApply2.setRepayApplyNo("APPLY002");
        repayApply2.setRepayAmount(2000);
        repayApply2.setRepayStatus(RepayStatus.FAILURE.name());
        repayApply2.setRepayType(RepayCategory.STAGE.name());
        repayApply2.setRepayWay(RepayWay.MANUAL_REPAY.name());
        repayApply2.setCreateAt(new Date());
        mockRepayApplyList.add(repayApply2);

        // 初始化查询条件
        mockQueryDef = new QueryRepayApplyDef();
        mockQueryDef.setUid("USER123");
        mockQueryDef.setPageNum(1);
        mockQueryDef.setPageSize(10);
    }

    @Test
    public void getByDef_fromMaster_success() {
        // 配置mock行为 - 从主库查询
        when(configs.getQueryFromSlaveSwitch()).thenReturn(false);
        when(tRepayApplyMapper.selectByExample(any(TRepayApplyExample.class))).thenReturn(mockRepayApplyList);
        when(configs.getHBaseQueryConfig()).thenReturn(new HBaseQueryConfig());

        // 配置modelMapper行为
        when(modelMapper.map(any(),any())).thenAnswer(invocation -> {
            TRepayApply source = invocation.getArgument(0);
            RepayApplyVo target = new RepayApplyVo();
            target.setId(source.getId());
            target.setUid(source.getUid());
            target.setRepayApplyNo(source.getRepayApplyNo());
            target.setRepayAmount(source.getRepayAmount());
            target.setCreateAt(source.getCreateAt());
            return target;
        });

        // 执行测试
        PagingResult<RepayApplyVo> result = repayApplyService.getByDef(mockQueryDef);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.getRecords().size());
    }


    @Test
    public void getByDef_emptyResult() {
        // 配置mock行为 - 查询无结果
        when(configs.getQueryFromSlaveSwitch()).thenReturn(false);
        when(tRepayApplyMapper.selectByExample(any(TRepayApplyExample.class))).thenReturn(Collections.emptyList());
        when(configs.getHBaseQueryConfig()).thenReturn(new HBaseQueryConfig());

        // 执行测试
        PagingResult<RepayApplyVo> result = repayApplyService.getByDef(mockQueryDef);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.getRecordCount());
        Assert.assertTrue(result.getRecords().isEmpty());
    }
}
