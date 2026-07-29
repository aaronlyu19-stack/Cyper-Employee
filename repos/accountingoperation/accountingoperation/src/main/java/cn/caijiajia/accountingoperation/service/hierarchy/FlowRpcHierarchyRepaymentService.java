package cn.caijiajia.accountingoperation.service.hierarchy;

import cn.caijiajia.accountingoperation.common.bo.hierarchy.BpmAddHierarchyRepaymentBo;
import cn.caijiajia.accountingoperation.common.bo.hierarchy.BpmChildrenBO;
import cn.caijiajia.accountingoperation.common.bo.hierarchy.BpmNewAndOldBo;
import cn.caijiajia.accountingoperation.common.req.hierarchy.BpmHierarchyRepaymentReq;
import cn.caijiajia.accountingoperation.util.HierarchyOderParsingUtil;
import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-10-30
 * Time: 2:34 下午
 *
 * @author liuxinkai
 */
@Component
@Slf4j
public class FlowRpcHierarchyRepaymentService {

    @Autowired
    private FlowplusFeignDelegator flowplusFeignDelegator;

    public ProcessInstanceResp sendApproval(BpmHierarchyRepaymentReq before, BpmHierarchyRepaymentReq after, String updateBy, String type) {

        LocalDate localDate = new LocalDate();
        Date date = localDate.toDate();
        ProcessInstanceReq processInstanceReq = null;
        //为添加消息
        if (type.equals("ADDFLOW")) {
            Map<String, Object> variables = sendSaveMessage(after, updateBy);
            processInstanceReq = ProcessInstanceReq.builder()
                    // 流程唯一标识，必填
                    .processKey("hierarchy_rule_add")
                    // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
                    .issue(updateBy + date + "发起的冲帐顺序审批")
                    // 任务描述
                    .description("添加冲帐顺序")
                    //任务简要说明（用于移动端显示）
                    .summary("添加冲帐顺序")
                    // 任务过期时间，Date类型
                    .dueDate(date)
                    // 流程变量，这些数据会在回调的时候全部返回
                    .variables(variables)
                    .build();

        }
        //为启用或暂停
        if (type.equals("DISABLEORENABLE")) {
            Map<String, Object> variables = sendSaveMessage(after, updateBy);
            processInstanceReq = ProcessInstanceReq.builder()
                    // 流程唯一标识，必填
                    .processKey("hierarchy_rule_change")
                    // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
                    .issue(updateBy + date + "发起的冲帐顺序审批")
                    // 任务描述
                    .description("更改冲帐顺序状态")
                    //任务简要说明（用于移动端显示）
                    .summary("更改冲帐顺序状态")
                    // 任务过期时间，Date类型
                    .dueDate(date)
                    // 流程变量，这些数据会在回调的时候全部返回
                    .variables(variables)
                    .build();

        }
        //为修改消息
        if (type.equals("UPDATEFLOW")) {
            Map<String, Object> variables = sendUpdateMessage(before, after, updateBy);
            processInstanceReq = ProcessInstanceReq.builder()
                    // 流程唯一标识，必填
                    .processKey("hierarchy_rule_update")
                    // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
                    .issue(updateBy + date + "发起的冲帐顺序审批")
                    // 任务描述
                    .description("添加冲帐顺序")
                    //任务简要说明（用于移动端显示）
                    .summary("添加冲帐顺序")
                    // 任务过期时间，Date类型
                    .dueDate(date)
                    // 流程变量，这些数据会在回调的时候全部返回
                    .variables(variables)
                    .build();
        }
        log.info("发送审批工单{}", JSON.toJSON(processInstanceReq));
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }


    /**
     * 添加状态下的消息发送
     *
     * @param bpmHierarchyRepaymentReq
     * @return
     */
    private Map<String, Object> sendSaveMessage(BpmHierarchyRepaymentReq bpmHierarchyRepaymentReq, String updateBy) {

        Map<String, Object> variables = new HashMap<>();
        BpmAddHierarchyRepaymentBo addBpmHierarchyRepaymentBo = bpmHierarchyRepaymentReq.getAddBpmHierarchyRepaymentBo();
        String parseCharacters = HierarchyOderParsingUtil.sendParseCharacters(addBpmHierarchyRepaymentBo.getHierarchy_Repayment_Order());
        addBpmHierarchyRepaymentBo.setHierarchy_Repayment_Order(parseCharacters);
        addBpmHierarchyRepaymentBo.setUpdateBy(updateBy);
        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("hierarchy_Repayment_Code",addBpmHierarchyRepaymentBo.getHierarchy_Repayment_Code());
        dataMap.put("hierarchy_Repayment_Name",addBpmHierarchyRepaymentBo.getHierarchy_Repayment_Name());
        dataMap.put("hierarchy_Repayment_Desciption",addBpmHierarchyRepaymentBo.getHierarchy_Repayment_Desciption());
        dataMap.put("hierarchy_Repayment_Order",addBpmHierarchyRepaymentBo.getHierarchy_Repayment_Order());
        dataMap.put("updateBy",addBpmHierarchyRepaymentBo.getUpdateBy());
        dataMap.put("start",addBpmHierarchyRepaymentBo.getStart());

        variables.put("dataMap", dataMap);
        return variables;
    }


    /**
     * 修改状态下的消息发送
     *
     * @param befor
     * @param after
     * @return
     */
    private Map<String, Object> sendUpdateMessage(BpmHierarchyRepaymentReq befor, BpmHierarchyRepaymentReq after, String updateCreate) {

        String beforOrder = HierarchyOderParsingUtil.sendParseCharacters(befor.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryOrder());
        String afterOrder = HierarchyOderParsingUtil.sendParseCharacters(after.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryOrder());
        befor.getBpmHierarchyRepaymentBo().setHierarchyRepaymentEntryOrder(beforOrder);
        after.getBpmHierarchyRepaymentBo().setHierarchyRepaymentEntryOrder(afterOrder);
        Map<String, Object> variables = new HashMap<>();

        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("updateby", updateCreate);

        List bpmNewAndOldBos = new ArrayList<BpmNewAndOldBo>();

        String[] columnName = {"还款入账顺序代码", "还款入账顺序名称", "描述", "还款入账顺序"};


        BpmNewAndOldBo bpmNewAndOldBo = new BpmNewAndOldBo();
        bpmNewAndOldBo.setGroupName("还款冲账顺序");

        ArrayList<BpmChildrenBO> bpmChildrenBOS = new ArrayList<>();

        for (int i = 0; i < columnName.length; i++) {

            BpmChildrenBO bpmChildrenBO = new BpmChildrenBO();
            bpmChildrenBO.setColumnName(columnName[i]);

            if (i == 0) {
                String newValue = after.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryCode();
                String oldValue = befor.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryCode();
                if(!newValue.equals(oldValue)){
                    bpmChildrenBO.setIsHighLight("true");
                }else {
                    bpmChildrenBO.setIsHighLight("flase");
                }
                bpmChildrenBO.setNewValue(newValue);
                bpmChildrenBO.setOldValue(oldValue);
            }
            if (i == 1) {
                String newValue = after.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryName();
                String oldValue = befor.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryName();
                if(!newValue.equals(oldValue)){
                    bpmChildrenBO.setIsHighLight("true");
                }else {
                    bpmChildrenBO.setIsHighLight("flase");
                }
                bpmChildrenBO.setNewValue(newValue);
                bpmChildrenBO.setOldValue(oldValue);
            }
            if (i == 2) {
                String newValue = after.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryDesciption();
                String oldValue = befor.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryDesciption();
                if(!newValue.equals(oldValue)){
                    bpmChildrenBO.setIsHighLight("true");
                }else {
                    bpmChildrenBO.setIsHighLight("flase");
                }
                bpmChildrenBO.setNewValue(newValue);
                bpmChildrenBO.setOldValue(oldValue);
            }
            if (i == 3) {
                String newValue = after.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryOrder();
                String oldValue = befor.getBpmHierarchyRepaymentBo().getHierarchyRepaymentEntryOrder();
                if(!newValue.equals(oldValue)){
                    bpmChildrenBO.setIsHighLight("true");
                }else {
                    bpmChildrenBO.setIsHighLight("flase");
                }
                bpmChildrenBO.setNewValue(newValue);
                bpmChildrenBO.setOldValue(oldValue);
            }

            bpmChildrenBOS.add(bpmChildrenBO);
        }

        bpmNewAndOldBo.setChildren(bpmChildrenBOS);

        bpmNewAndOldBos.add(bpmNewAndOldBo);
        variables.put("diy", bpmNewAndOldBos);
        variables.put("dataMap", dataMap);
        variables.put("type", "update");


        return variables;
    }
}
