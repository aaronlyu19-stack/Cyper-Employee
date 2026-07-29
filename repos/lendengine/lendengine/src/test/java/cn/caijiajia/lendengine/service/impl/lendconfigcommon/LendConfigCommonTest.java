package cn.caijiajia.lendengine.service.impl.lendconfigcommon;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.middleware.metric.dto.MetricQueryDto;
import cn.caijiajia.lendengine.lendapply.service.middleware.metric.service.MetricQueryService;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionGeneralPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.resolver.output.BizDecisionHoldFuseAutomaticOutputBankInfoRespResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.resolver.output.BizDecisionHoldFuseAutomaticOutputFlagResolver;
import cn.caijiajia.lendengine.service.impl.configcommon.LendHoldFuseAutomaticService;
import cn.caijiajia.metricquery.common.resp.MetricRecordQueryResp;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.mockito.Mockito;

/**
 * @author handian
 * @Date 2022/8/18 17:46
 * @Description:
 */
public class LendConfigCommonTest extends BaseMockTest {

    @InjectMocks
    private LendHoldFuseAutomaticService lendHoldFuseAutomaticService;

    @Mock
    private MetricQueryService metricQueryService;

    private List<MetricQueryDto> list = Lists.newArrayList();

    @Mock
    private Configs configs;

    @Mock
    private BizDecisionGeneralPerformer bizDecisionGeneralPerformer;

    @Mock
    private BizDecisionHoldFuseAutomaticOutputBankInfoRespResolver bizDecisionHoldFuseAutomaticOutputBankInfoRespResolver;

    @Mock
    private BizDecisionHoldFuseAutomaticOutputFlagResolver bizDecisionHoldFuseAutomaticOutputFlagResolver;

    /**
     * 测试 可放置test
     *
     * @return
     */

    static List<MetricQueryDto> getList2() {
        List<MetricQueryDto> list = Lists.newArrayList();
        List<String> sp = Lists.newArrayList();
        sp.add(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_ALL_STATUS_MINUTE_PRE_BASE);
        sp.add(LendHoldFuseAutomaticService.TRD_LE_APPLY_ALL_MINUTE_PRE_BASE);
        sp.add(LendHoldFuseAutomaticService.TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_BASE);

        MetricRecordQueryResp resp = new MetricRecordQueryResp();
        Map<String, MetricRecordQueryResp.MetricData> data = Maps.newLinkedHashMap();
        resp.setData(data);
        for (String pre : LendHoldFuseAutomaticService.PRE_KEY_MAP.values()) {
            ArrayList<String> strings = Lists.newArrayList(LendHoldFuseAutomaticService.AMOUNT, LendHoldFuseAutomaticService.RATE, LendHoldFuseAutomaticService.COUNT);
            if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_PRE_BASE)) {
                strings.remove(LendHoldFuseAutomaticService.AMOUNT);
            }
            if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_ALL_STATUS_MINUTE_PRE_BASE)) {

            }
            if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_FAILED_MINUTE_PRE_BASE)) {
                strings.remove(LendHoldFuseAutomaticService.AMOUNT);

            }
            if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_ALL_MINUTE_PRE_BASE)) {

            }
            if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_DCP_FAILED_MINUTE_PRE_BASE)) {
                strings.remove(LendHoldFuseAutomaticService.AMOUNT);

            }
            if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_DCP_ALL_MINUTE_PRE_BASE)) {

            }
            if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_CYCLE_NO_BANK_PRE_BASE)) {
                strings.removeAll(strings);
                strings.add(LendHoldFuseAutomaticService.ORDER_CNT);
                strings.add(LendHoldFuseAutomaticService.UID_CNT);
            }
            if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_HOLD_BASE)) {
                strings.remove(LendHoldFuseAutomaticService.RATE);
            }
            if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_ROUTE_NO_BANK_PRE_BASE)) {
                strings.remove(LendHoldFuseAutomaticService.RATE);
                strings.remove(LendHoldFuseAutomaticService.AMOUNT);
            }

            for (String string : strings) {
                List<MetricRecordQueryResp.Record> records = Lists.newLinkedList();
                MetricRecordQueryResp.MetricData metricData = new MetricRecordQueryResp.MetricData();
                metricData.setRecords(records);
                data.put(pre + string, metricData);
                for (int j = 0; j < 4; j++) {
                    //无标签
                    if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_CYCLE_NO_BANK_PRE_BASE) && j != 0) {
                        continue;
                    }
                    if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_HOLD_BASE) && j != 0) {
                        continue;
                    }
                    MetricRecordQueryResp.Record record = new MetricRecordQueryResp.Record();
                    records.add(record);
                    record.setId(Long.valueOf(j));
                    record.setEndProcessTime(Long.valueOf(j));
                    record.setName(pre + string);
                    Map<String, String> labels = Maps.newHashMap();
                    if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_PRE_BASE)
                            || pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_ALL_STATUS_MINUTE_PRE_BASE)) {
                        labels.put(LendHoldFuseAutomaticService.BANK, "资方");
                        if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_ALL_STATUS_MINUTE_PRE_BASE)) {
                            labels.put(LendHoldFuseAutomaticService.ASSET_ID, "资方id" + j);
                        }

                    }
                    String des = "错误描述" + j;
                    for (String s : sp) {
                        if (pre.startsWith(s)) {
                            if (j == 0) {
                                des = "放款成功";
                            }
                            if (j == 1) {
                                des = "放款失败";
                            }
                            if (j == 2) {
                                des = "放款中";
                            }
                            if (j == 3) {
                                des = "放款失败";
                            }
                            break;
                        }
                    }
                    labels.put(LendHoldFuseAutomaticService.DESC, des);
                    if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_CYCLE_NO_BANK_PRE_BASE)) {
                        labels.clear();
                    }
                    if (pre.startsWith(LendHoldFuseAutomaticService.TRD_LE_APPLY_HOLD_BASE)) {
                        labels.clear();
                        labels.put(LendHoldFuseAutomaticService.BANK, "ZYB");
                    }
                    record.setLabels(labels);
                    String v = j + "";
                    if (LendHoldFuseAutomaticService.AMOUNT.equals(string)) {
                        v = "10000" + j;
                    }
                    if (LendHoldFuseAutomaticService.RATE.equals(string)) {
                        v = "0.0" + j;
                    }
                    if (LendHoldFuseAutomaticService.ORDER_CNT.equals(string)) {
                        v = "10" + j;
                    }
                    if (LendHoldFuseAutomaticService.UID_CNT.equals(string)) {
                        v = "100" + j;
                    }
                    record.setValue(v);
                }
            }
        }
        list.addAll(resp.getData().values().stream()
                .map(MetricRecordQueryResp.MetricData::getRecords)
                .flatMap(records -> records.stream())
                .map(record -> {
                    MetricQueryDto dto = new MetricQueryDto();
                    dto.setName(record.getName());
                    dto.setLabels(record.getLabels());
                    dto.setValue(record.getValue());
                    return dto;
                })
                .collect(Collectors.toList()));
        return list;
    }

    @Test
    public void test() {

        String gray = "{\n" +
                "    \"switchMap\": {\n" +
                "        \"useOriginLendSourceSwitch\": {\n" +
                "            \"signal\": true        }\n" +
                "    }\n" +
                "}";
        FunSwitchSmartGrayConfig grayConfig = JSON.parseObject(gray, FunSwitchSmartGrayConfig.class);

        Mockito.when(metricQueryService.queryMetricRecords(Mockito.any())).thenReturn(list);
        Mockito.when(configs.getFunGraySwitchNew()).thenReturn(grayConfig);
        Mockito.when(bizDecisionGeneralPerformer.launch(Mockito.any())).thenReturn(new GeneralStrategyResp());
        Mockito.when(bizDecisionHoldFuseAutomaticOutputFlagResolver.resolve(Mockito.any())).thenReturn(true);
        Mockito.when(bizDecisionHoldFuseAutomaticOutputBankInfoRespResolver.resolve(Mockito.any())).thenReturn(new BizDecisionHoldFuseAutomaticParamResp());
        BizDecisionHoldFuseAutomaticParamResp resp = lendHoldFuseAutomaticService.doStrategy();
//        lendHoldFuseAutomaticService.handleStrategyResult(resp);

    }

    @Before
    public void getList() {
        list = getList2();
    }
}
