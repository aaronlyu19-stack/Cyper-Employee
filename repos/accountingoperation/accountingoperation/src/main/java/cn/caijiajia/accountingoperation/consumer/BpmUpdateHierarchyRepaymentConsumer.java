package cn.caijiajia.accountingoperation.consumer;

import cn.caijiajia.accountingoperation.common.bo.hierarchy.BpmChildrenBO;
import cn.caijiajia.accountingoperation.common.bo.hierarchy.BpmHierarchyRepaymentBo;
import cn.caijiajia.accountingoperation.common.bo.hierarchy.BpmNewAndOldBo;
import cn.caijiajia.accountingoperation.common.msg.BpmUpdateHierarchyRepaymentMsg;
import cn.caijiajia.accountingoperation.consumer.BpmEnum;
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
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-10-30
 * Time: 11:10 上午
 *
 * @author liuxinkai
 */
@Component
@Slf4j
public class BpmUpdateHierarchyRepaymentConsumer {

    @Autowired
    private HierarchyRepaymentEntryMapper hierarchyRepaymentEntryMapper;

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private HierarchyTradeLogService repayTradeLogService;

    private static final String Y = "1";
    private static final String F = "0";

    private static final String BPMSTATUSAPPROVED = "STATUS_APPROVED";

    /**
     * 接受冲帐顺序审批完成后的消息，进行新增和编辑
     *
     * @param message
     */
    public void updateReceiveHierarchyRepaymentMessage(@Payload BpmUpdateHierarchyRepaymentMsg message) {
        try {
            log.info("消费消息队列:{}", JSON.toJSONString(message));
            if (message == null) {
                log.warn("获取BPM返回数据异常");
                return;
            }

            JSONArray bpmDiyJsonArray = JSONObject.parseArray(message.getDiy());
            JSONObject bpmDataMapJsonArray = JSONObject.parseObject(message.getDataMap());
            //用json的方法toJavaList，参数放入想转的集合对象就可以了
            List<BpmNewAndOldBo> bpmDiyBo = bpmDiyJsonArray.toJavaList(BpmNewAndOldBo.class);
            String updateby = bpmDataMapJsonArray.getString("updateby");
            updateHierarchyRepaymentByBpm(bpmDiyBo.get(0), message.getStatus(), updateby);

        } catch (Exception e) {
            log.warn("接收bpm消息异常", e);
        }
    }

    private void updateHierarchyRepaymentByBpm(BpmNewAndOldBo bpmNewAndOldBo, String start, String updateby) {

        List<BpmChildrenBO> children = bpmNewAndOldBo.getChildren();
        BpmHierarchyRepaymentBo bpmHierarchyRepaymentBo = new BpmHierarchyRepaymentBo();
        children.forEach(
                (item) -> {
                    if (item.getColumnName().equals(BpmEnum.HierarchyRepaymentEntryCode.getName())) {
                        bpmHierarchyRepaymentBo.setHierarchyRepaymentEntryCode(item.getNewValue());
                    }
                    if (item.getColumnName().equals(BpmEnum.HierarchyRepaymentEntryName.getName())) {

                        bpmHierarchyRepaymentBo.setHierarchyRepaymentEntryName(item.getNewValue());
                    }
                    if (item.getColumnName().equals(BpmEnum.HierarchyRepaymentEntryDesciption.getName())) {
                        bpmHierarchyRepaymentBo.setHierarchyRepaymentEntryDesciption(item.getNewValue());
                    }
                    if (item.getColumnName().equals(BpmEnum.HierarchyRepaymentEntryOrder.getName())) {
                        bpmHierarchyRepaymentBo.setHierarchyRepaymentEntryOrder(item.getNewValue());
                    }
                }
        );
        if (BPMSTATUSAPPROVED.equals(start)) {
            HierarchyRepaymentEntry hierarchyRepaymentEntry = modelMapper.map(bpmHierarchyRepaymentBo, HierarchyRepaymentEntry.class);
            hierarchyRepaymentEntry.setStart(Y);
            hierarchyRepaymentEntry.setUpdatedBy(updateby);
            hierarchyRepaymentEntry.setFlage(F);
            hierarchyRepaymentConsumer(hierarchyRepaymentEntry);
        } else {
            HierarchyRepaymentEntryExample hierarchyRepaymentEntryExample = new HierarchyRepaymentEntryExample();
            HierarchyRepaymentEntryExample.Criteria criteria = hierarchyRepaymentEntryExample.createCriteria();
            criteria.andHierarchyRepaymentEntryCodeEqualTo(bpmHierarchyRepaymentBo.getHierarchyRepaymentEntryCode());
            List<HierarchyRepaymentEntry> repaymentEntryList = hierarchyRepaymentEntryMapper.selectByExample(hierarchyRepaymentEntryExample);
            HierarchyRepaymentEntry hierarchyRepaymentEntry = repaymentEntryList.get(0);
            hierarchyRepaymentEntry.setFlage(F);
            hierarchyRepaymentEntryMapper.updateByPrimaryKeySelective(hierarchyRepaymentEntry);
        }
    }

    private void hierarchyRepaymentConsumer(HierarchyRepaymentEntry hierarchyRepaymentEntry) {
        HierarchyRepaymentEntryExample hierarchyRepaymentEntryExample = new HierarchyRepaymentEntryExample();
        HierarchyRepaymentEntryExample.Criteria criteria = hierarchyRepaymentEntryExample.createCriteria();
        criteria.andHierarchyRepaymentEntryCodeEqualTo(hierarchyRepaymentEntry.getHierarchyRepaymentEntryCode());
        List<HierarchyRepaymentEntry> repaymentEntryList = hierarchyRepaymentEntryMapper.selectByExample(hierarchyRepaymentEntryExample);
        hierarchyRepaymentEntry.setId(repaymentEntryList.get(0).getId());

        String hierarchyRepaymentEntryOrder = HierarchyOderParsingUtil.acceptParseCharacters(hierarchyRepaymentEntry.getHierarchyRepaymentEntryOrder());
        hierarchyRepaymentEntry.setHierarchyRepaymentEntryOrder(hierarchyRepaymentEntryOrder);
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
