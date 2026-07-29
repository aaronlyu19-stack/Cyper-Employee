package cn.sunline.cls.param.facility;

import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.ApprovalStatus;
import cn.sunline.cls.param.infrastructure.model.bo.BClsBpmProcess;
import cn.sunline.cls.param.infrastructure.server.repos.RClsBpmProcess;
import cn.sunline.cls.param.infrastructure.server.repos.RClsBpmProcessHis;
import cn.sunline.cls.param.infrastructure.server.repos.RPcmPrmObject;
import cn.sunline.cls.param.infrastructure.shared.enums.BpmProcessStatusDef;
import cn.sunline.cls.param.infrastructure.shared.enums.OptTypeDef;
import cn.sunline.cls.param.infrastructure.shared.model.*;
import cn.sunline.common.KC;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.rmi.server.ExportException;
import java.util.*;

/**
 * bpm平台配置业务审核流程，每个业务流程需要配置一套BPM流程
 * 流程处理统一工具类BpmProcessFacility主要方法有
 * 【kcBpmProcess startProcess(流程key,List<{操作类型，变更前，变更后}>)】、
 * 【List<kcBpmProcess> queryProcessData(流程key,流程实例编码)】、
 * 【void completeProcess(流程key,流程实例编码,流程状态)】
 * @author Lenovo
 *
 */
@Component
public class BpmProcessFacility {


    private Logger logger = LoggerFactory.getLogger(this.getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	FlowplusFeignDelegator flowplusFeignDelegator;
	@Autowired
	private RClsBpmProcess rClsBpmProcess;


    @Autowired
    RPcmPrmObject rPcmPrmObject ;


    /**
     * @return  返回工单号
     * @exception
     * @author zzq
     * @date 2020/6/22 10:34 上午
     * <p>
     *      发起流程
     * </p>
     */
	public String startProcess(String processKey, ProcessData processData,ProcessDataReq req, String newParamJson, String oldParamJson) throws ExportException {
			Map<String, Object> variables = new HashMap<>();
			Map<String,Object> dataMap = new HashMap<>(5);

            dataMap.put("OPTTYPE", processData.getOptType());
            dataMap.put("contentOld", processData.getContentOld());
            dataMap.put("contentNew", processData.getContentNew());
            String differenceField = processData.getDifferenceField();
            if(StringUtils.isNotBlank(differenceField)){
            	differenceField = differenceField.replace("advSettleFeeDef_capCharge", "chargeFeeIRRInd");
            }
            dataMap.put("differenceField",differenceField);
            dataMap.put("boName", selectBpmTabName(processKey));

            variables.put("dataMap", dataMap);
			ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
					// 流程唯一标识，必填
					.processKey(processKey)
					// 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
					.issue(req.getIssue())
					// 任务描述
					.description(req.getDescription())
					// 任务简要说明（用于移动端显示）
					.summary(req.getSummary())
					// 任务过期时间，Date类型
					.dueDate(req.getDueDate())
					// 流程变量，这些数据会在回调的时候全部返回
					.variables(variables).build();
			logger.info("processInstanceReq>>>>>>[{}]",KC.json.serializerNoType(processInstanceReq));
			ParameterThreadLocal.setUid(KC.threadLocal.getUserId());
			logger.info("user id: [{}]", ParameterThreadLocal.getUid());
			ProcessInstanceResp processInstanceResp = flowplusFeignDelegator.startProcess(processInstanceReq);
			saveProcessInstanceResp(processInstanceResp,processKey,processData, newParamJson, oldParamJson);

			return processInstanceResp.getOrderNo();

	}

	private void saveProcessInstanceResp(ProcessInstanceResp processInstanceResp,String  processKey,ProcessData data, String newParamJson, String oldParamJson){
        ClsBpmProcess kcBpmProcess = new ClsBpmProcess();
        kcBpmProcess.setBpmProcessInstCd(processInstanceResp.getOrderNo());
        kcBpmProcess.setOptType(data.getOptType());
        kcBpmProcess.setContentNew(newParamJson);
        kcBpmProcess.setContentOld(oldParamJson);
        kcBpmProcess.setDifferencePoint(data.getDifferenceField());
        kcBpmProcess.setBpmProcessKey(processKey);
        kcBpmProcess.setCreatedAt(processInstanceResp.getStartTime());
        kcBpmProcess.setCreatedBy(processInstanceResp.getStartUserId());
        kcBpmProcess.setUpdatedAt(new Date());
        kcBpmProcess.setUpdatedBy(processInstanceResp.getStartUserId());
        kcBpmProcess.setBpmProcessStatus(BpmProcessStatusDef.STATUS_APPROVING);
        kcBpmProcess.setOrg(KC.threadLocal.getCurrentOrg());
        logger.info("receive message  processInstanceResp:[{}]",processInstanceResp);
        rClsBpmProcess.save(kcBpmProcess);
    }


    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/5/26 3:13 下午
     * <p>
     *      查询bpm 对应的表
     * </p>
     */
    private String selectBpmTabName(String processKey) {
        if ("product".equals(processKey)) {
            return "BO_EU_AP_PRODUCT";
        }else if ("subProduct".equals(processKey)){
            return "BO_EU_AP_PRODUCTSUB";
        }else if ("productGroup".equals(processKey)){
            return "BO_EU_AP_PRODUCTGROUP";
        }else {
            logger.warn("processKey:[{}]没有对应的表,请检查processKey",processKey);
            throw  new RuntimeException();
        }
    }




}
