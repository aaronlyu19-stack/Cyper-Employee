package cn.caijiajia.accountingoperation.consumer;

import cn.caijiajia.accountingoperation.common.msg.BpmAddHierarchyRepaymentMsg;
import cn.caijiajia.accountingoperation.domain.HierarchyRepaymentEntry;
import cn.caijiajia.accountingoperation.domain.HierarchyRepaymentEntryExample;
import cn.caijiajia.accountingoperation.mapper.HierarchyRepaymentEntryMapper;
import cn.caijiajia.accountingoperation.service.hierarchy.HierarchyTradeLogService;
import cn.caijiajia.accountingoperation.service.hierarchy.repository.HierarchyRepository;
import cn.caijiajia.accountingoperation.util.HierarchyOderParsingUtil;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import cn.caijiajia.tradecommon.tradelog.constant.ActionTypes;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-15
 * Time: 4:01 下午
 */
@Component
@Slf4j
public class BpmDisableOrEnableHierarchyRepaymentConsumer {
    @Autowired
    private HierarchyTradeLogService repayTradeLogService;

    @Autowired
    private HierarchyRepaymentEntryMapper hierarchyRepaymentEntryMapper;

    private static final String Y = "1";
    private static final String F = "0";

    private static final String N = "3";
    /**
     * 接受冲帐顺序审批完成后的消息，进行新增和编辑
     *
     * @param message
     */
    public void disableOrEnableReceiveHierarchyRepaymentMessage(@Payload BpmAddHierarchyRepaymentMsg message) {
        try {
            log.info("消费消息队列:{}", JSON.toJSONString(message));
            if (message == null) {
                log.warn("获取BPM返回数据异常");
                return;
            }
            String dataMap = message.getDataMap();
            JSONObject hierarchyJsonObject = JSON.parseObject(dataMap);
            String Order = (String) hierarchyJsonObject.get("hierarchy_Repayment_Order");
            String start = (String) hierarchyJsonObject.get("start");
            if(start.equals("启用")){
                start=Y;
            }else {
                start=N;
            }
            String hierarchyRepaymentEntryOrder = HierarchyOderParsingUtil.acceptParseCharacters(Order);
            HierarchyRepaymentEntry hierarchyRepaymentEntry = HierarchyRepaymentEntry.builder()
                    .hierarchyRepaymentEntryCode((String) hierarchyJsonObject.get("hierarchy_Repayment_Code"))
                    .hierarchyRepaymentEntryName((String) hierarchyJsonObject.get("hierarchy_Repayment_Name"))
                    .hierarchyRepaymentEntryDesciption((String) hierarchyJsonObject.get("hierarchy_Repayment_Desciption"))
                    .hierarchyRepaymentEntryOrder(hierarchyRepaymentEntryOrder)
                    .updatedBy((String) hierarchyJsonObject.get("updateBy"))
                    .start(start)
                    .flage(F)
                    .build();
            disableOrEnableHierarchyRepaymentByBpm(hierarchyRepaymentEntry, message.getStatus());
        } catch (Exception e) {
            log.warn("接收bpm消息异常", e);
        }
    }

    public void disableOrEnableHierarchyRepaymentByBpm(HierarchyRepaymentEntry hierarchyRepaymentEntry, String start) {
        //审核通过
        if (start.equals("STATUS_APPROVED")) {
            HierarchyRepaymentConsumer(hierarchyRepaymentEntry);
        }else {
            HierarchyRepaymentEntryExample hierarchyRepaymentEntryExample = new HierarchyRepaymentEntryExample();
            HierarchyRepaymentEntryExample.Criteria criteria = hierarchyRepaymentEntryExample.createCriteria();
            criteria.andHierarchyRepaymentEntryCodeEqualTo(hierarchyRepaymentEntry.getHierarchyRepaymentEntryCode());
            List<HierarchyRepaymentEntry> repaymentEntryList = hierarchyRepaymentEntryMapper.selectByExample(hierarchyRepaymentEntryExample);
            hierarchyRepaymentEntry.setId(repaymentEntryList.get(0).getId());
            hierarchyRepaymentEntryMapper.updateByPrimaryKeySelective(hierarchyRepaymentEntry);
        }
    }

    private void HierarchyRepaymentConsumer(HierarchyRepaymentEntry hierarchyRepaymentEntry) {
        HierarchyRepaymentEntryExample hierarchyRepaymentEntryExample = new HierarchyRepaymentEntryExample();
        HierarchyRepaymentEntryExample.Criteria criteria = hierarchyRepaymentEntryExample.createCriteria();
        criteria.andHierarchyRepaymentEntryCodeEqualTo(hierarchyRepaymentEntry.getHierarchyRepaymentEntryCode());
        List<HierarchyRepaymentEntry> repaymentEntryList = hierarchyRepaymentEntryMapper.selectByExample(hierarchyRepaymentEntryExample);
        hierarchyRepaymentEntry.setId(repaymentEntryList.get(0).getId());
        hierarchyRepaymentEntryMapper.updateByPrimaryKeySelective(hierarchyRepaymentEntry);
        HierarchyRepaymentEntry hierarchyRepaymentEntryAfter = hierarchyRepaymentEntryMapper.selectByPrimaryKey(repaymentEntryList.get(0).getId());
        addHierarchyTradeLog(repaymentEntryList.get(0).getId().toString(), JSON.toJSONString(repaymentEntryList.get(0)), JSON.toJSONString(hierarchyRepaymentEntryAfter), ActionTypes.UPDATE);
    }

    private void addHierarchyTradeLog(String id, String before, String after, String action) {
        TradeLog.TradeLogBuilder tradeLogBuilder = TradeLog.builder()
                .bizType(HierarchyRepository.BIZTYP)
                .bizNo(id)
                .action(action)
                .systemCode(HierarchyRepository.SYSTENCODE)
                .after(JSON.toJSONString(after))
                .before(before);
        repayTradeLogService.addLog(tradeLogBuilder.build());
    }


}
